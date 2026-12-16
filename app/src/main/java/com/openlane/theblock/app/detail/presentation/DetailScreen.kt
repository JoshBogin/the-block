package com.openlane.theblock.app.detail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.domain.VehicleDetail
import com.openlane.theblock.app.detail.presentation.components.AuctionStats
import com.openlane.theblock.app.detail.presentation.components.BidSheet
import com.openlane.theblock.app.detail.presentation.components.BuyNowDialog
import com.openlane.theblock.app.detail.presentation.components.ConditionCard
import com.openlane.theblock.app.detail.presentation.components.PhotoHeader
import com.openlane.theblock.app.detail.presentation.components.PhotoHeaderHeight
import com.openlane.theblock.app.detail.presentation.components.SpecsCard
import com.openlane.theblock.app.detail.presentation.components.StandingBanner
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionResult
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.core.domain.auction.Rejection
import com.openlane.theblock.core.presentation.AppSnackbarHost
import com.openlane.theblock.core.presentation.BuyerStanding
import com.openlane.theblock.core.presentation.IconSnackbarVisuals
import com.openlane.theblock.core.presentation.LightStatusBarIcons
import com.openlane.theblock.core.presentation.acceptsBids
import com.openlane.theblock.core.presentation.compact
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.core.presentation.formatKm
import com.openlane.theblock.core.presentation.vehicleTitle
import com.openlane.theblock.ui.theme.DetailTitleStyle
import com.openlane.theblock.ui.theme.SchibstedGrotesk
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Duration
import java.time.Instant

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val detail by viewModel.detail.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()
    val isWatched by viewModel.isWatched.collectAsStateWithLifecycle()
    val standing by viewModel.standing.collectAsStateWithLifecycle()
    val buyerId by viewModel.buyerId.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showBidSheet by rememberSaveable { mutableStateOf(false) }
    var showBuyNow by rememberSaveable { mutableStateOf(false) }

    message?.let {
        val text = it.text()
        LaunchedEffect(it) {
            if (it == DetailMessage.Watched) {
                snackbarHostState.showSnackbar(IconSnackbarVisuals(text, R.drawable.ic_nav_track))
            } else {
                snackbarHostState.showSnackbar(text)
            }
            viewModel.onMessageShown()
        }
    }

    DetailContent(
        detail = detail,
        now = now,
        isWatched = isWatched,
        standing = standing,
        buyerId = buyerId,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onWatchToggle = viewModel::onWatchToggle,
        onBidClick = { showBidSheet = true },
        onBuyNowClick = { showBuyNow = true },
        modifier = modifier,
    )

    val current = detail ?: return
    if (showBidSheet) {
        BidSheet(
            auction = current.auction,
            onPlaceBid = viewModel::onPlaceBid,
            onDismiss = { showBidSheet = false },
        )
    }
    val buyNowPrice = current.auction.buyNow
    if (showBuyNow && buyNowPrice != null) {
        BuyNowDialog(
            title = vehicleTitle(current.vehicle),
            price = buyNowPrice,
            onConfirm = viewModel::onBuyNow,
            onDismiss = { showBuyNow = false },
        )
    }
}

@Composable
private fun DetailContent(
    detail: VehicleDetail?,
    now: Instant,
    isWatched: Boolean,
    standing: BuyerStanding,
    buyerId: BuyerId?,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onWatchToggle: () -> Unit,
    onBidClick: () -> Unit,
    onBuyNowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        bottomBar = {
            if (detail != null) {
                ActionBar(
                    auction = detail.auction,
                    standing = standing,
                    now = now,
                    onBidClick = onBidClick,
                    onBuyNowClick = onBuyNowClick,
                )
            }
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        modifier = modifier,
    ) { contentPadding ->
        if (detail == null) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(color = colorScheme.tertiary)
            }
            return@Scaffold
        }
        val vehicle = detail.vehicle
        val auction = detail.auction
        val scrollState = rememberScrollState()
        val density = LocalDensity.current
        val statusBarHeight = WindowInsets.statusBars.getTop(density)
        val photoHeight = with(density) { PhotoHeaderHeight.roundToPx() }
        val photoUnderStatusBar by remember(statusBarHeight, photoHeight) {
            derivedStateOf { scrollState.value < photoHeight - statusBarHeight }
        }
        LightStatusBarIcons(enabled = photoUnderStatusBar)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(scrollState),
        ) {
            PhotoHeader(
                title = vehicleTitle(vehicle),
                photos = vehicle.photos,
                isSold = auction.statusAt(now).isSold(),
                isWatched = isWatched,
                onBack = onBack,
                onWatchToggle = onWatchToggle,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 28.dp),
            ) {
                Heading(vehicle)
                StandingBanner(auction = auction, standing = standing, buyerId = buyerId, now = now)
                AuctionStats(auction = auction, standing = standing, now = now)
                ConditionCard(vehicle)
                SpecsCard(vehicle)
            }
        }
    }
}

@Composable
private fun Heading(vehicle: Vehicle, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        Text(
            text = stringResource(R.string.lot_and_dealer, vehicle.lot, vehicle.dealership.name),
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
        )
        Text(
            text = buildAnnotatedString {
                append(vehicleTitle(vehicle))
                if (vehicle.trim.isNotBlank()) {
                    withStyle(
                        SpanStyle(
                            fontFamily = SchibstedGrotesk,
                            fontWeight = typography.bodyLarge.fontWeight,
                            fontSize = typography.titleMedium.fontSize,
                            color = colorScheme.onSurfaceVariant,
                        ),
                    ) { append(" ${vehicle.trim}") }
                }
            },
            style = DetailTitleStyle,
            color = colorScheme.secondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.Place, contentDescription = null, tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Text(
                    stringResource(R.string.city_province, vehicle.location.city, vehicle.location.province),
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    painterResource(R.drawable.ic_odometer),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(formatKm(vehicle.odometer.km), style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ActionBar(
    auction: Auction,
    standing: BuyerStanding,
    now: Instant,
    onBidClick: () -> Unit,
    onBuyNowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = colorScheme.surface, modifier = modifier) {
        Column {
            HorizontalDivider(color = colorScheme.outlineVariant)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
            ) {
                when (auction.statusAt(now)) {
                    AuctionStatus.Upcoming -> DisabledAction(
                        stringResource(R.string.bidding_opens_in, Duration.between(now, auction.schedule.startsAt).compact()),
                        Modifier.weight(1f),
                    )
                    is AuctionStatus.Ended -> DisabledAction(stringResource(R.string.bidding_closed), Modifier.weight(1f))
                    AuctionStatus.Live -> {
                        val buyNow = auction.buyNow?.takeIf { it > (auction.currentBid ?: Money.Zero) }
                        if (buyNow != null) {
                            OutlinedButton(
                                onClick = onBuyNowClick,
                                contentPadding = ActionPadding,
                                modifier = Modifier.weight(1f).height(52.dp),
                            ) {
                                ActionText(stringResource(R.string.buy_now_amount, buyNow.format()), color = colorScheme.secondary)
                            }
                        }
                        if (standing == BuyerStanding.Winning) {
                            DisabledAction(stringResource(R.string.you_are_high_bidder), Modifier.weight(1f))
                        } else if (auction.acceptsBids) {
                            Button(
                                onClick = onBidClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorScheme.tertiary,
                                    contentColor = colorScheme.onTertiary,
                                ),
                                contentPadding = ActionPadding,
                                modifier = Modifier.weight(1f).height(52.dp),
                            ) {
                                ActionText(stringResource(if (standing == BuyerStanding.Outbid) R.string.raise_bid else R.string.place_bid))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisabledAction(text: String, modifier: Modifier = Modifier) {
    Button(onClick = {}, enabled = false, contentPadding = ActionPadding, modifier = modifier.height(52.dp)) {
        ActionText(text)
    }
}

private val ActionPadding = PaddingValues(horizontal = 12.dp)

@Composable
private fun ActionText(text: String, color: Color = Color.Unspecified) {
    Text(
        text = text,
        style = typography.labelLarge,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun AuctionStatus.isSold() =
    this == AuctionStatus.Ended(AuctionResult.Sold) || this == AuctionStatus.Ended(AuctionResult.SoldBuyNow)

@Composable
private fun DetailMessage.text(): String = when (this) {
    is DetailMessage.BidPlaced -> stringResource(R.string.message_bid_placed, amount.format())
    DetailMessage.Purchased -> stringResource(R.string.message_purchased)
    DetailMessage.Watched -> stringResource(R.string.message_watched)
    is DetailMessage.Rejected -> when (val reason = reason) {
        Rejection.NotFound -> stringResource(R.string.rejection_not_found)
        Rejection.NotLive -> stringResource(R.string.rejection_not_live)
        Rejection.AlreadyHighBidder -> stringResource(R.string.rejection_already_high)
        Rejection.BuyNowUnavailable -> stringResource(R.string.rejection_buy_now_unavailable)
        is Rejection.BelowMinimum -> stringResource(R.string.rejection_below_minimum, reason.minimum.format())
        is Rejection.AtOrAboveBuyNow -> stringResource(R.string.rejection_at_buy_now, reason.buyNow.format())
    }
}

@PreviewLightDark
@Composable
private fun DetailContentPreview() {
    TheBlockAppTheme {
        DetailContent(
            detail = PreviewDetail.live,
            now = PreviewDetail.now,
            isWatched = true,
            standing = BuyerStanding.Outbid,
            buyerId = PreviewDetail.buyer,
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onWatchToggle = {},
            onBidClick = {},
            onBuyNowClick = {},
        )
    }
}
