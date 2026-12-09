package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.Category
import com.example.data.Product
import com.example.ui.CategoryDetailUiState
import com.example.ui.components.ProductCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
  categoryId: String?,
  uiState: CategoryDetailUiState,
  onLoadCategory: (String?) -> Unit,
  onRetry: () -> Unit,
  onNavigateBack: () -> Unit,
  onAddProduct: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(categoryId) {
    onLoadCategory(categoryId)
  }

  val effectiveState =
    when (uiState) {
      is CategoryDetailUiState.Success ->
        if (uiState.category.id == categoryId) uiState else CategoryDetailUiState.Loading
      is CategoryDetailUiState.Empty ->
        if (uiState.category.id == categoryId) uiState else CategoryDetailUiState.Loading
      is CategoryDetailUiState.NotFound ->
        if (uiState.requestedId == categoryId) uiState else CategoryDetailUiState.Loading
      is CategoryDetailUiState.Loading,
      is CategoryDetailUiState.Error, -> uiState
    }

  val topBarTitle =
    when (effectiveState) {
      is CategoryDetailUiState.Loading -> stringResource(R.string.category_loading_title)
      is CategoryDetailUiState.Success -> effectiveState.category.name
      is CategoryDetailUiState.Empty -> effectiveState.category.name
      is CategoryDetailUiState.NotFound,
      is CategoryDetailUiState.Error, -> stringResource(R.string.category_fallback_title)
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = topBarTitle,
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("category_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
      )
    },
  ) { innerPadding ->
    when (effectiveState) {
      is CategoryDetailUiState.Loading -> {
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("category_loading_view"),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = "Fetching aisle inventory…",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      is CategoryDetailUiState.Error -> {
        CategoryErrorView(
          message = effectiveState.message,
          onRetry = onRetry,
          onReturnHome = onNavigateBack,
          modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
      }

      is CategoryDetailUiState.NotFound -> {
        InvalidCategoryView(
          categoryId = effectiveState.requestedId,
          onReturnHome = onNavigateBack,
          modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
      }

      is CategoryDetailUiState.Empty -> {
        BoxWithConstraints(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          val columnCount = if (maxWidth >= 600.dp) 3 else 2

          LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "category_header") {
              CategoryDetailHeader(category = effectiveState.category, itemCount = 0)
            }
            item(span = { GridItemSpan(maxLineSpan) }, key = "empty_category_state") {
              EmptyCategoryState(onReturnHome = onNavigateBack)
            }
          }
        }
      }

      is CategoryDetailUiState.Success -> {
        val category = effectiveState.category
        val categoryProducts = effectiveState.products

        BoxWithConstraints(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          val columnCount = if (maxWidth >= 600.dp) 3 else 2

          LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "category_header") {
              CategoryDetailHeader(category = category, itemCount = categoryProducts.size)
            }

            items(items = categoryProducts, key = { it.id }) { product ->
              ProductCard(
                product = product,
                onAdd = onAddProduct,
              )
            }

            // Layout-only empty cell(s) for odd counts so the last card never stretches or shifts
            val remainder = categoryProducts.size % columnCount
            if (remainder != 0) {
              val spacerCount = columnCount - remainder
              items(count = spacerCount, key = { index -> "layout_empty_cell_$index" }) {
                Box(modifier = Modifier.fillMaxWidth().testTag("layout_empty_cell"))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryDetailHeader(
  category: Category,
  itemCount: Int,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag("category_detail_header"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier
            .size(72.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        if (category.image.isNotBlank()) {
          SubcomposeAsyncImage(
            model =
              ImageRequest.Builder(LocalContext.current)
                .data(category.image)
                .crossfade(true)
                .build(),
            contentDescription = category.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            loading = { HeaderThumbFallback(categoryName = category.name) },
            error = { HeaderThumbFallback(categoryName = category.name) },
          )
        } else {
          HeaderThumbFallback(categoryName = category.name)
        }
      }
      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = category.name,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (category.subtitle.isNotBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = category.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = if (itemCount == 1) "1 item available" else "$itemCount items available",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun HeaderThumbFallback(categoryName: String) {
  Icon(
    imageVector = Icons.Rounded.Storefront,
    contentDescription = categoryName,
    tint = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier = Modifier.size(30.dp),
  )
}

@Composable
private fun EmptyCategoryState(onReturnHome: () -> Unit) {
  Surface(
    shape = MaterialTheme.shapes.extraLarge,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("empty_category_view"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Inventory2,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(30.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = stringResource(R.string.empty_category_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.empty_category_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(16.dp))
      Button(
        onClick = onReturnHome,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("empty_back_button"),
      ) {
        Text(text = stringResource(R.string.return_home))
      }
    }
  }
}

@Composable
private fun CategoryErrorView(
  message: String,
  onRetry: () -> Unit,
  onReturnHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.padding(24.dp).testTag("category_error_view"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = MaterialTheme.shapes.extraLarge,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.size(64.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.CloudOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.size(30.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = stringResource(R.string.error_loading_catalogue_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = onReturnHome,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("category_error_back_button"),
          ) {
            Text(text = stringResource(R.string.return_home))
          }
          Button(
            onClick = onRetry,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("category_retry_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.retry_button))
          }
        }
      }
    }
  }
}

@Composable
private fun InvalidCategoryView(
  categoryId: String?,
  onReturnHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.padding(24.dp).testTag("invalid_category_view"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = MaterialTheme.shapes.extraLarge,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.size(68.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.SearchOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.size(32.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = stringResource(R.string.category_not_found_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text =
            "${stringResource(R.string.category_not_found_body)} (ID: ${categoryId ?: "unknown"})",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
          onClick = onReturnHome,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("invalid_back_button"),
        ) {
          Text(text = stringResource(R.string.return_home))
        }
      }
    }
  }
}
