package com.openlane.theblock.app.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.presentation.PreviewDetail
import com.openlane.theblock.core.domain.BidIncrement
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.ui.theme.TheBlockAppTheme

private val DigitsOnly = InputTransformation.maxLengthReject(7).then {
    if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BidSheet(
    auction: Auction,
    onPlaceBid: (Money) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val minimum = auction.minimumNextBid
    val increment = auction.currentBid?.let(BidIncrement::forBid) ?: BidIncrement.forBid(minimum)
    val amountState = rememberTextFieldState(minimum.dollars.toString())
    val amount = amountState.text.toString().toLongOrNull()?.let(::Money)
    val buyNow = auction.buyNow
    val error = when {
        amount == null || amount < minimum -> stringResource(R.string.bid_error_minimum, minimum.format())
        buyNow != null && amount >= buyNow -> stringResource(R.string.bid_error_buy_now, buyNow.format())
        else -> null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colorScheme.surface,
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.place_a_bid), style = typography.titleLarge, color = colorScheme.secondary)
                Text(
                    text = stringResource(
                        R.string.bid_sheet_summary,
                        (auction.currentBid ?: auction.startingBid).format(),
                        minimum.format(),
                    ),
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            OutlinedTextField(
                state = amountState,
                label = { Text(stringResource(R.string.your_bid)) },
                prefix = { Text(stringResource(R.string.currency_prefix)) },
                inputTransformation = DigitsOnly,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = typography.headlineSmall,
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = colorScheme.tertiary),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 5).forEach { multiple ->
                    val step = Money(increment.dollars * multiple)
                    OutlinedButton(
                        onClick = {
                            val base = amount?.takeIf { it >= minimum } ?: minimum
                            amountState.setTextAndPlaceCursorAtEnd((base + step).dollars.toString())
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) {
                        Text(
                            stringResource(R.string.bid_bump, step.format()),
                            style = typography.labelMedium,
                            color = colorScheme.onSurface,
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    painterResource(R.drawable.ic_timer),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = buyNow?.let { stringResource(R.string.bid_steps_buy_now, increment.format(), it.format()) }
                        ?: stringResource(R.string.bid_steps, increment.format()),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    modifier = Modifier.height(52.dp),
                ) {
                    Text(stringResource(R.string.cancel), style = typography.labelLarge, color = colorScheme.secondary)
                }
                Button(
                    onClick = {
                        amount?.let(onPlaceBid)
                        onDismiss()
                    },
                    enabled = error == null,
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.tertiary, contentColor = colorScheme.onTertiary),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text(
                        text = amount?.let { stringResource(R.string.place_bid_amount, it.format()) } ?: stringResource(R.string.place_bid),
                        style = typography.labelLarge,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BidSheetPreview() {
    TheBlockAppTheme {
        BidSheet(auction = PreviewDetail.live.auction, onPlaceBid = {}, onDismiss = {})
    }
}
