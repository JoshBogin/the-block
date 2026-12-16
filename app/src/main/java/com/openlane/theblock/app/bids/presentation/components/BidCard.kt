package com.openlane.theblock.app.bids.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.openlane.theblock.R
import com.openlane.theblock.app.bids.presentation.BidItem
import com.openlane.theblock.core.domain.auction.AuctionResult
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.core.presentation.BuyerStanding
import com.openlane.theblock.core.presentation.compact
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.core.presentation.rememberRecentlyExtended
import com.openlane.theblock.core.presentation.textColor
import com.openlane.theblock.core.presentation.timeUrgency
import com.openlane.theblock.ui.theme.LocalExtendedColors
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun BidCard(
    item: BidItem,
    now: Instant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vehicle = item.bid.vehicle
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            AsyncImage(
                model = vehicle.photos.firstOrNull()?.value,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceContainerHighest),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = "${vehicle.year.value} ${vehicle.make} ${vehicle.model}",
                    style = typography.titleSmall,
                    color = colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AmountLine(item)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    StatusPill(item)
                    TimeLabel(item, now)
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AmountLine(item: BidItem) {
    val auction = item.bid.auction
    val sold = (item.status as? AuctionStatus.Ended)?.result.let { it == AuctionResult.Sold || it == AuctionResult.SoldBuyNow }
    val behind = item.standing == BuyerStanding.Outbid || item.standing == BuyerStanding.Lost
    val strong = SpanStyle(fontWeight = FontWeight.SemiBold, color = colorScheme.onSurface)
    Text(
        text = buildAnnotatedString {
            append(stringResource(if (item.isPurchased) R.string.bids_paid else R.string.bids_you))
            append(" ")
            withStyle(strong) { append(item.bid.myBid.format()) }
            append(" · ")
            append(
                stringResource(
                    when {
                        sold -> R.string.bids_sold
                        item.status == AuctionStatus.Ended(AuctionResult.ReserveNotMet) -> R.string.bids_top_bid
                        else -> R.string.bids_high
                    },
                ),
            )
            append(" ")
            withStyle(if (behind) strong.copy(color = colorScheme.error) else strong) {
                append((auction.currentBid ?: item.bid.myBid).format())
            }
        },
        style = typography.bodyMedium,
        color = colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun StatusPill(item: BidItem) {
    val success = LocalExtendedColors.current.successContainer to LocalExtendedColors.current.onSuccessContainer
    val (label, colors) = when {
        item.isPurchased -> R.string.bids_status_purchased to (colorScheme.tertiary to colorScheme.onTertiary)
        item.standing == BuyerStanding.Winning -> R.string.bids_status_winning to success
        item.standing == BuyerStanding.Won -> R.string.bids_status_won to success
        item.standing == BuyerStanding.Outbid -> R.string.bids_status_outbid to (colorScheme.errorContainer to colorScheme.onErrorContainer)
        item.status == AuctionStatus.Ended(AuctionResult.ReserveNotMet) ->
            R.string.bids_status_not_sold to (colorScheme.surfaceVariant to colorScheme.onSurfaceVariant)
        else -> R.string.bids_status_lost to (colorScheme.surfaceVariant to colorScheme.onSurfaceVariant)
    }
    val (container, content) = colors
    Text(
        text = stringResource(label),
        style = typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = content,
        modifier = Modifier
            .background(container, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun TimeLabel(item: BidItem, now: Instant) {
    val schedule = item.bid.auction.schedule
    val extended = rememberRecentlyExtended(schedule.lastExtendedAt, now)
    val text = when (item.status) {
        AuctionStatus.Upcoming -> stringResource(R.string.starts_in, Duration.between(now, schedule.startsAt).compact())
        AuctionStatus.Live -> {
            val left = stringResource(R.string.time_left, Duration.between(now, schedule.endsAt).compact())
            if (extended) stringResource(R.string.time_left_extended, left) else left
        }
        is AuctionStatus.Ended -> {
            val date = DateFormat.format(item.endedAt)
            stringResource(if (item.isPurchased) R.string.bids_bought_on else R.string.bids_ended_on, date)
        }
    }
    val color = if (item.status == AuctionStatus.Live) {
        timeUrgency(schedule.timeRemaining(now)).textColor(normal = colorScheme.onSurfaceVariant)
    } else {
        colorScheme.onSurfaceVariant
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(painterResource(R.drawable.ic_timer), contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(text, style = typography.bodySmall, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private val DateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d").withZone(ZoneId.systemDefault())

@PreviewLightDark
@Composable
private fun BidCardPreview() {
    TheBlockAppTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            PreviewBids.all.forEach { BidCard(item = it, now = PreviewBids.now, onClick = {}) }
        }
    }
}
