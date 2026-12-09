package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.CampusStoreViewModel
import com.example.ui.components.CartComingSoonDialog
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen

object CampusRoutes {
  const val ROUTE_HOME = "home"
  const val ROUTE_EXPLORE = "explore"
  const val ARG_CATEGORY_ID = "categoryId"
  const val ROUTE_CATEGORY_DETAIL = "category/{$ARG_CATEGORY_ID}"

  fun categoryDetail(categoryId: String): String = "category/$categoryId"
}

private data class TopLevelTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val topLevelTabs =
  listOf(
    TopLevelTab(
      route = CampusRoutes.ROUTE_HOME,
      labelRes = R.string.nav_home,
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
    ),
    TopLevelTab(
      route = CampusRoutes.ROUTE_EXPLORE,
      labelRes = R.string.nav_explore,
      selectedIcon = Icons.Rounded.Explore,
      unselectedIcon = Icons.Outlined.Explore,
    ),
  )

@Composable
fun CampusStoreApp(
  viewModel: CampusStoreViewModel = viewModel(),
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val isTabDestination =
    topLevelTabs.any { tab -> currentDestination?.hierarchy?.any { it.route == tab.route } == true }

  val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
  val featuredProductsState by viewModel.featuredProductsState.collectAsStateWithLifecycle()
  val categoryDetailState by viewModel.categoryDetailState.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedProductForAlert by viewModel.selectedProductForAlert.collectAsStateWithLifecycle()

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (isTabDestination && useNavigationRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          topLevelTabs.forEach { tab ->
            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
            val label = stringResource(tab.labelRes)
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = label,
                )
              },
              label = { Text(text = label) },
              modifier = Modifier.testTag("nav_rail_${tab.route}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (isTabDestination && !useNavigationRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              topLevelTabs.forEach { tab ->
                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                val label = stringResource(tab.labelRes)
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTab(tab.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = label,
                    )
                  },
                  label = { Text(text = label) },
                  modifier = Modifier.testTag("nav_bar_${tab.route}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        val contentModifier =
          if (isTabDestination) {
            Modifier.fillMaxSize().padding(innerPadding)
          } else {
            Modifier.fillMaxSize()
          }

        NavHost(
          navController = navController,
          startDestination = CampusRoutes.ROUTE_HOME,
          modifier = contentModifier,
        ) {
          composable(CampusRoutes.ROUTE_HOME) {
            HomeScreen(
              categoriesState = categoriesState,
              searchQuery = searchQuery,
              onSearchQueryChange = viewModel::onSearchQueryChange,
              onClearSearch = viewModel::clearSearch,
              onRetryCategories = viewModel::refreshCatalogue,
              onCategoryClick = { category ->
                navController.navigate(CampusRoutes.categoryDetail(category.id))
              },
              modifier = Modifier.statusBarsPadding(),
            )
          }

          composable(CampusRoutes.ROUTE_EXPLORE) {
            ExploreScreen(
              categoriesState = categoriesState,
              featuredProductsState = featuredProductsState,
              onRetryExplore = viewModel::refreshCatalogue,
              onCategoryNavigate = { categoryId ->
                navController.navigate(CampusRoutes.categoryDetail(categoryId))
              },
              onAddProduct = viewModel::onAddProductClick,
              modifier = Modifier.statusBarsPadding(),
            )
          }

          composable(
            route = CampusRoutes.ROUTE_CATEGORY_DETAIL,
            arguments =
              listOf(
                navArgument(CampusRoutes.ARG_CATEGORY_ID) { type = NavType.StringType },
              ),
          ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString(CampusRoutes.ARG_CATEGORY_ID)
            CategoryDetailScreen(
              categoryId = categoryId,
              uiState = categoryDetailState,
              onLoadCategory = viewModel::loadCategoryDetail,
              onRetry = { viewModel.loadCategoryDetail(categoryId) },
              onNavigateBack = { navController.popBackStack() },
              onAddProduct = viewModel::onAddProductClick,
            )
          }
        }
      }
    }
  }

  CartComingSoonDialog(
    product = selectedProductForAlert,
    onDismiss = viewModel::dismissAddAlert,
  )
}
