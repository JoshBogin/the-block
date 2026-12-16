package com.openlane.theblock.app.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.presentation.PreviewDetail
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionResult
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.core.presentation.BuyerStanding
import com.openlane.theblock.core.presentation.compact
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.ui.theme.LocalExtendedColors
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Duration
import java.time.Instant

@Composable
fun StandingBanner(
    auction: Auction,
    standing: BuyerStanding,
    buyerId: BuyerId?,
    now: Instant,
    modifier: Modifier = Modifier,
) {
    val high = auction.currentBid?.format().orEmpty()
    val myBid = auction.bids.lastOrNull { it.bidder == buyerId }?.amount?.format().orEmpty()
    val success = LocalExtendedColors.current
    when (standing) {
        BuyerStanding.Winning -> Banner(
            title = stringResource(R.string.banner_winning_title),
            body = stringResource(R.string.banner_winning_body, myBid),
            icon = Icons.Outlined.CheckCircle,
            container = success.successContainer,
            content = success.onSuccessContainer,
            modifier = modifier,
        )
        BuyerStanding.Outbid -> Banner(
            title = stringResource(R.string.banner_outbid_title),
            body = stringResource(R.string.banner_outbid_body, myBid, high),
            icon = Icons.Outlined.Warning,
            container = colorScheme.errorContainer,
            content = colorScheme.onErrorContainer,
            modifier = modifier,
        )
        BuyerStanding.Won -> Banner(
            title = stringResource(R.string.banner_won_title),
            body = if (auction.boughtNow) {
                stringResource(R.string.banner_won_buy_now_body, high)
            } else {
                stringResource(R.string.banner_won_body, high)
            },
            icon = Icons.Outlined.ShoppingCart,
            container = colorScheme.primaryContainer,
            content = colorScheme.onPrimaryContainer,
            modifier = modifier,
        )
        BuyerStanding.Lost -> Banner(
            title = stringResource(R.string.banner_lost_title),
            body = stringResource(
                if (auction.statusAt(now) == AuctionStatus.Ended(AuctionResult.ReserveNotMet)) {
                    R.string.banner_reserve_not_met_body
                } else {
                    R.string.banner_lost_body
                },
            ),
            icon = Icons.Outlined.Info,
            container = colorScheme.surfaceVariant,
            content = colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
        BuyerStanding.None -> if (auction.statusAt(now) == AuctionStatus.Upcoming) {
            Banner(
                title = stringResource(R.string.bidding_opens_in, Duration.between(now, auction.schedule.startsAt).compact()),
                body = stringResource(R.string.banner_upcoming_body),
                painter = R.drawable.ic_timer,
                container = colorScheme.primaryContainer,
                content = colorScheme.onPrimaryContainer,
                modifier = modifier,
                announce = false,
            )
        }
    }
}

@Composable
private fun Banner(
    title: String,
    body: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    painter: Int? = null,
    announce: Boolean = true,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(container, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) { if (announce) liveRegion = LiveRegionMode.Polite },
    ) {
        when {
            icon != null -> Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
            painter != null -> Icon(painterResource(painter), contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = typography.titleSmall, color = content)
            Text(body, style = typography.bodyMedium, color = content)
        }
    }
}

@PreviewLightDark
@Composable
private fun StandingBannerPreview() {
    TheBlockAppTheme {
        StandingBanner(
            auction = PreviewDetail.live.auction,
            standing = BuyerStanding.Outbid,
            buyerId = PreviewDetail.buyer,
            now = PreviewDetail.now,
        )
    }
}
