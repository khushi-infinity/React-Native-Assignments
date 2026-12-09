package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Category
import com.example.data.CategoryTone

@Composable
fun CategoryCard(
  category: Category,
  productCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val toneContainer =
    when (category.tone) {
      CategoryTone.NAVY -> MaterialTheme.colorScheme.primaryContainer
      CategoryTone.AMBER -> MaterialTheme.colorScheme.secondaryContainer
      CategoryTone.SAGE -> MaterialTheme.colorScheme.tertiaryContainer
      CategoryTone.TERRACOTTA -> MaterialTheme.colorScheme.secondaryContainer
      CategoryTone.SLATE -> MaterialTheme.colorScheme.surfaceVariant
    }

  val onToneContainer =
    when (category.tone) {
      CategoryTone.NAVY -> MaterialTheme.colorScheme.onPrimaryContainer
      CategoryTone.AMBER -> MaterialTheme.colorScheme.onSecondaryContainer
      CategoryTone.SAGE -> MaterialTheme.colorScheme.onTertiaryContainer
      CategoryTone.TERRACOTTA -> MaterialTheme.colorScheme.onSecondaryContainer
      CategoryTone.SLATE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  ElevatedCard(
    onClick = onClick,
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("category_card_${category.id}"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp, pressedElevation = 6.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .padding(8.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(toneContainer),
      ) {
        if (category.imageRes != null) {
          Image(
            painter = painterResource(id = category.imageRes),
            contentDescription = category.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
          )
        } else {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(
                  Brush.linearGradient(
                    colors =
                      listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                      ),
                  ),
                ),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
              modifier = Modifier.size(52.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = category.name,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(26.dp),
                )
              }
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
          modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        ) {
          Text(
            text = if (productCount > 0) "$productCount items" else "Restocking",
            style = MaterialTheme.typography.labelSmall,
            color = if (productCount > 0) onToneContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = category.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = category.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
