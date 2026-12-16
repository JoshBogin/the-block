package com.openlane.theblock.app.detail.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.presentation.PreviewDetail
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionResult
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.core.presentation.BuyerStanding
import com.openlane.theblock.core.presentation.compact
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.core.presentation.rememberRecentlyExtended
import com.openlane.theblock.core.presentation.shortDate
import com.openlane.theblock.core.presentation.textColor
import com.openlane.theblock.core.presentation.timeUrgency
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Duration
import java.time.Instant

private data class Stat(val label: String, val value: String, val color: Color? = null, val caption: String? = null)

@Composable
fun AuctionStats(
    auction: Auction,
    standing: BuyerStanding,
    now: Instant,
    modifier: Modifier = Modifier,
) {
    val status = auction.statusAt(now)
    val isSold = status == AuctionStatus.Ended(AuctionResult.Sold) || status == AuctionStatus.Ended(AuctionResult.SoldBuyNow)
    val price = auction.currentBid ?: auction.startingBid
    val recentlyExtended = rememberRecentlyExtended(auction.schedule.lastExtendedAt, now)
    val stats = listOf(
        Stat(
            label = stringResource(
                when {
                    isSold -> R.string.sold_for
                    auction.currentBid != null -> R.string.high_bid
                    else -> R.string.starting_bid
                },
            ),
            value = price.format(),
            color = if (standing == BuyerStanding.Outbid) colorScheme.error else null,
        ),
        Stat(stringResource(R.string.bids), auction.bidCount.toString()),
        when (status) {
            AuctionStatus.Upcoming -> Stat(
                stringResource(R.string.starts_in_label),
                Duration.between(now, auction.schedule.startsAt).compact(),
            )
            AuctionStatus.Live -> Stat(
                label = stringResource(R.string.time_left_label),
                value = auction.schedule.timeRemaining(now).compact(),
                color = timeUrgency(auction.schedule.timeRemaining(now)).textColor(normal = colorScheme.secondary),
                caption = when {
                    recentlyExtended -> stringResource(R.string.time_added)
                    auction.schedule.isExtended -> stringResource(R.string.time_extended)
                    else -> null
                },
            )
            is AuctionStatus.Ended -> Stat(
                stringResource(R.string.auction_ended),
                auction.schedule.endsAt.shortDate(),
            )
        },
        Stat(
            stringResource(R.string.reserve),
            stringResource(if (auction.reserveMet) R.string.reserve_met else R.string.reserve_not_met),
        ),
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            stats.chunked(2).forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = colorScheme.outlineVariant)
                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                    StatCell(row[0], Modifier.weight(1f))
                    VerticalDivider(color = colorScheme.outlineVariant, modifier = Modifier.fillMaxHeight())
                    StatCell(row[1], Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatCell(stat: Stat, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Text(stat.label, style = typography.labelSmall, color = colorScheme.onSurfaceVariant)
        Text(stat.value, style = typography.titleMedium, color = stat.color ?: colorScheme.secondary)
        if (stat.caption != null) {
            Text(stat.caption, style = typography.labelSmall, color = stat.color ?: colorScheme.onSurfaceVariant)
        }
    }
}

@PreviewLightDark
@Composable
private fun AuctionStatsPreview() {
    TheBlockAppTheme {
        AuctionStats(auction = PreviewDetail.live.auction, standing = BuyerStanding.Outbid, now = PreviewDetail.now)
    }
}
