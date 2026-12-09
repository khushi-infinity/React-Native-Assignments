package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.Product

@Composable
fun CartComingSoonDialog(
  product: Product?,
  onDismiss: () -> Unit,
) {
  if (product == null) return

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Rounded.ShoppingBag,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text = stringResource(R.string.cart_coming_soon_title),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Text(
        text =
          "${product.name} (${product.quantity} • ${product.formattedPrice()}) selected. Cart and checkout features are coming in a future update.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("alert_dismiss_button"),
      ) {
        Text(text = stringResource(R.string.cart_coming_soon_ok))
      }
    },
  )
}
