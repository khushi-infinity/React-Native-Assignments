package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Product
import com.example.ui.CategoriesUiState
import com.example.ui.FeaturedProductsUiState
import com.example.ui.components.ProductCard

@Composable
fun ExploreScreen(
  categoriesState: CategoriesUiState,
  featuredProductsState: FeaturedProductsUiState,
  onRetryExplore: () -> Unit,
  onCategoryNavigate: (String) -> Unit,
  onAddProduct: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  val liveCategories = (categoriesState as? CategoriesUiState.Success)?.categories.orEmpty()
  val emptyCategory =
    liveCategories.firstOrNull {
      it.name.contains("Drops", ignoreCase = true) || it.name.contains("Empty", ignoreCase = true)
    }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    val columnCount = if (maxWidth >= 600.dp) 3 else 2

    LazyVerticalGrid(
      columns = GridCells.Fixed(columnCount),
      modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(span = { GridItemSpan(maxLineSpan) }, key = "explore_intro") {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Explore,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
              text = "Explore Campus Aisles",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Jump straight into any department or browse trending student picks.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))

          if (liveCategories.isNotEmpty()) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              liveCategories.forEach { category ->
                AssistChip(
                  onClick = { onCategoryNavigate(category.id) },
                  label = {
                    Text(
                      text = category.name,
                      style = MaterialTheme.typography.labelLarge,
                    )
                  },
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("explore_chip_${category.id}"),
                  colors =
                    AssistChipDefaults.assistChipColors(
                      containerColor = MaterialTheme.colorScheme.surface,
                      labelColor = MaterialTheme.colorScheme.primary,
                    ),
                )
              }
            }
          }
        }
      }

      item(span = { GridItemSpan(maxLineSpan) }, key = "featured_header") {
        Text(
          text = "Popular Across Campus",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      when (featuredProductsState) {
        is FeaturedProductsUiState.Loading -> {
          item(span = { GridItemSpan(maxLineSpan) }, key = "explore_loading") {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(32.dp))
            }
          }
        }
        is FeaturedProductsUiState.Error -> {
          item(span = { GridItemSpan(maxLineSpan) }, key = "explore_error") {
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
              modifier = Modifier.fillMaxWidth().testTag("explore_error_view"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = featuredProductsState.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                  onClick = onRetryExplore,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("explore_retry_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.size(6.dp))
                  Text(text = stringResource(R.string.retry_button))
                }
              }
            }
          }
        }
        is FeaturedProductsUiState.Empty -> {
          item(span = { GridItemSpan(maxLineSpan) }, key = "explore_empty") {
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "No featured products available right now.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp),
              )
            }
          }
        }
        is FeaturedProductsUiState.Success -> {
          val featuredProducts = featuredProductsState.products
          items(items = featuredProducts, key = { it.id }) { product ->
            ProductCard(
              product = product,
              onAdd = onAddProduct,
            )
          }
          val remainder = featuredProducts.size % columnCount
          if (remainder != 0) {
            val spacerCount = columnCount - remainder
            items(count = spacerCount, key = { index -> "explore_layout_spacer_$index" }) {
              Box(modifier = Modifier.fillMaxWidth())
            }
          }
        }
      }

      item(span = { GridItemSpan(maxLineSpan) }, key = "route_test_card") {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                text = "Aisle Route Edge States",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Verify how CampusStore handles a restocking empty category vs. an invalid route ID.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              if (emptyCategory != null) {
                OutlinedButton(
                  onClick = { onCategoryNavigate(emptyCategory.id) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("test_empty_category_btn"),
                ) {
                  Text("Empty Aisle", style = MaterialTheme.typography.labelMedium)
                }
              }
              OutlinedButton(
                onClick = { onCategoryNavigate("999999") },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("test_invalid_category_btn"),
              ) {
                Text("Invalid ID (/999999)", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    }
  }
}
