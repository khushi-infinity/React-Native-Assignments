package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Product
import com.example.data.ProductVisualType

@Composable
fun ProductCard(
  product: Product,
  onAdd: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedCard(
    modifier = modifier.fillMaxWidth().testTag("product_card_${product.id}"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
      ProductArtwork(
        product = product,
        modifier = Modifier.fillMaxWidth().height(118.dp),
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = product.name,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.height(40.dp),
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = product.quantity,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "₹${product.price}",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary,
        )

        Button(
          onClick = { onAdd(product) },
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .height(40.dp)
              .testTag("add_product_${product.id}"),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.size(4.dp))
          Text(
            text = stringResource(R.string.add_button),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}

@Composable
private fun ProductArtwork(product: Product, modifier: Modifier = Modifier) {
  val (containerColor, accentColor, icon) = visualStyleFor(product.visualType)

  Box(
    modifier =
      modifier
        .clip(MaterialTheme.shapes.medium)
        .background(
          Brush.linearGradient(
            colors =
              listOf(
                containerColor,
                containerColor.copy(alpha = 0.65f),
              ),
          ),
        ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        color = accentColor.copy(alpha = 0.14f),
        radius = size.minDimension * 0.45f,
        center = Offset(size.width * 0.85f, size.height * 0.2f),
      )
      drawCircle(
        color = accentColor.copy(alpha = 0.09f),
        radius = size.minDimension * 0.35f,
        center = Offset(size.width * 0.15f, size.height * 0.88f),
      )
    }

    Surface(
      shape = RoundedCornerShape(50),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
      modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
    ) {
      Text(
        text = product.tag,
        style = MaterialTheme.typography.labelSmall,
        color = accentColor,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      )
    }

    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
      tonalElevation = 2.dp,
      modifier = Modifier.size(56.dp).align(Alignment.Center).padding(top = 8.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = product.name,
          tint = accentColor,
          modifier = Modifier.size(28.dp),
        )
      }
    }
  }
}

@Composable
private fun visualStyleFor(type: ProductVisualType): Triple<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color, ImageVector> {
  val primaryBg = MaterialTheme.colorScheme.primaryContainer
  val primaryFg = MaterialTheme.colorScheme.primary
  val amberBg = MaterialTheme.colorScheme.secondaryContainer
  val amberFg = MaterialTheme.colorScheme.secondary
  val sageBg = MaterialTheme.colorScheme.tertiaryContainer
  val sageFg = MaterialTheme.colorScheme.tertiary

  return when (type) {
    ProductVisualType.NOTEBOOK -> Triple(primaryBg, primaryFg, Icons.Rounded.AutoStories)
    ProductVisualType.HIGHLIGHTER -> Triple(amberBg, amberFg, Icons.Rounded.Brush)
    ProductVisualType.GEL_PENS -> Triple(primaryBg, primaryFg, Icons.Rounded.Create)
    ProductVisualType.STICKY_NOTES -> Triple(amberBg, amberFg, Icons.Rounded.StickyNote2)
    ProductVisualType.COLD_BREW -> Triple(primaryBg, primaryFg, Icons.Rounded.LocalCafe)
    ProductVisualType.GRANOLA_BAR -> Triple(amberBg, amberFg, Icons.Rounded.Cookie)
    ProductVisualType.TRAIL_MIX -> Triple(sageBg, sageFg, Icons.Rounded.Bolt)
    ProductVisualType.MATCHA_BITES -> Triple(sageBg, sageFg, Icons.Rounded.Coffee)
    ProductVisualType.DESK_LAMP -> Triple(amberBg, amberFg, Icons.Rounded.LightMode)
    ProductVisualType.HEADPHONES -> Triple(sageBg, sageFg, Icons.Rounded.Headphones)
    ProductVisualType.LAPTOP_STAND -> Triple(primaryBg, primaryFg, Icons.Rounded.LaptopMac)
    ProductVisualType.USB_HUB -> Triple(primaryBg, primaryFg, Icons.Rounded.Cable)
    ProductVisualType.WATER_FLASK -> Triple(primaryBg, primaryFg, Icons.Rounded.LocalDrink)
    ProductVisualType.CERAMIC_MUG -> Triple(amberBg, amberFg, Icons.Rounded.LocalCafe)
    ProductVisualType.DESK_TRAY -> Triple(sageBg, sageFg, Icons.Rounded.DashboardCustomize)
    ProductVisualType.BOOK_LIGHT -> Triple(amberBg, amberFg, Icons.Rounded.EditNote)
  }
}
