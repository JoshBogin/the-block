package com.openlane.theblock.app.detail.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.presentation.PreviewDetail
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.core.presentation.vehicleTitle
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun BuyNowDialog(
    title: String,
    price: Money,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        icon = { Icon(Icons.Outlined.ShoppingCart, contentDescription = null) },
        title = { Text(stringResource(R.string.buy_now_confirm_title, price.format())) },
        text = { Text(stringResource(R.string.buy_now_confirm_body, title)) },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.tertiary, contentColor = colorScheme.onTertiary),
            ) { Text(stringResource(R.string.buy_now)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = colorScheme.primary) }
        },
        containerColor = colorScheme.surface,
        iconContentColor = colorScheme.secondary,
        titleContentColor = colorScheme.secondary,
        textContentColor = colorScheme.onSurfaceVariant,
    )
}

@PreviewLightDark
@Composable
private fun BuyNowDialogPreview() {
    TheBlockAppTheme {
        BuyNowDialog(title = vehicleTitle(PreviewDetail.live.vehicle), price = Money(51_500), onConfirm = {}, onDismiss = {})
    }
}
