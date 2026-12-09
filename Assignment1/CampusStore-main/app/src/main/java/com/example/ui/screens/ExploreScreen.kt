package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Category
import com.example.data.Product
import com.example.ui.components.ProductCard

@Composable
fun ExploreScreen(
  categories: List<Category>,
  products: List<Product>,
  onCategoryNavigate: (String) -> Unit,
  onAddProduct: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  val featuredProducts = remember(products) { products.take(6) }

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
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            categories.forEach { category ->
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

      item(span = { GridItemSpan(maxLineSpan) }, key = "featured_header") {
        Text(
          text = "Popular Across Campus",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      items(items = featuredProducts, key = { it.id }) { product ->
        ProductCard(
          product = product,
          onAdd = onAddProduct,
        )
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
              OutlinedButton(
                onClick = { onCategoryNavigate("semester-drops") },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("test_empty_category_btn"),
              ) {
                Text("Empty Aisle", style = MaterialTheme.typography.labelMedium)
              }
              OutlinedButton(
                onClick = { onCategoryNavigate("999") },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("test_invalid_category_btn"),
              ) {
                Text("Invalid ID (/999)", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    }
  }
}
