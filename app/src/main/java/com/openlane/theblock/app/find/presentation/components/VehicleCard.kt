package com.openlane.theblock.app.find.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.openlane.theblock.R
import com.openlane.theblock.app.find.domain.VehicleSummary
import com.openlane.theblock.app.find.presentation.label
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.core.presentation.compact
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.core.presentation.formatKm
import com.openlane.theblock.core.presentation.pillColor
import com.openlane.theblock.core.presentation.rememberRecentlyExtended
import com.openlane.theblock.core.presentation.timeUrgency
import com.openlane.theblock.ui.theme.LocalExtendedColors
import com.openlane.theblock.ui.theme.PillNavy
import com.openlane.theblock.ui.theme.PillRed
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Duration
import java.time.Instant

@Composable
fun VehicleCard(
    summary: VehicleSummary,
    now: Instant,
    isWatched: Boolean,
    onClick: () -> Unit,
    onWatchToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            CardPhoto(summary = summary, now = now, isWatched = isWatched, onWatchToggle = onWatchToggle)
            CardDetails(summary = summary)
        }
    }
}

@Composable
private fun CardPhoto(
    summary: VehicleSummary,
    now: Instant,
    isWatched: Boolean,
    onWatchToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(168.dp)
            .background(colorScheme.surfaceContainerHighest),
    ) {
        AsyncImage(
            model = summary.vehicle.photos.firstOrNull()?.value,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Pill(
            text = timeLabel(summary, now),
            container = when {
                summary.isSold -> PillRed
                summary.status == AuctionStatus.Live -> timeUrgency(Duration.between(now, summary.endsAt)).pillColor
                else -> PillNavy
            },
            icon = R.drawable.ic_timer,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
        )
        WatchButton(
            title = summary.title,
            isWatched = isWatched,
            onClick = onWatchToggle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
        )
    }
}

@Composable
private fun CardDetails(summary: VehicleSummary, modifier: Modifier = Modifier) {
    val vehicle = summary.vehicle
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = "${vehicle.year.value} ${vehicle.make} ${vehicle.model}",
                style = typography.titleMedium,
                color = colorScheme.secondary,
            )
            Text(
                text = buildAnnotatedString {
                    if (vehicle.trim.isNotBlank()) {
                        append(vehicle.trim)
                        withStyle(SpanStyle(color = colorScheme.onSurfaceVariant)) { append(" · ") }
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(formatKm(vehicle.odometer.km)) }
                },
                style = typography.bodyLarge.copy(fontSize = 15.sp),
                color = colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Icon(Icons.Outlined.Place, contentDescription = null, tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Text(vehicle.location.city, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
                if (summary.hasTitleWarning) {
                    val warning = LocalExtendedColors.current.warning
                    Text(" · ", style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
                    Icon(Icons.Outlined.Warning, contentDescription = null, tint = warning, modifier = Modifier.size(13.dp))
                    Text(
                        text = stringResource(vehicle.titleStatus.label),
                        style = typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = warning,
                    )
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(top = 2.dp),
        ) {
            Text(
                text = stringResource(
                    when {
                        summary.isSold -> R.string.sold_for
                        summary.hasBids -> R.string.current_bid
                        else -> R.string.starting_bid
                    },
                ),
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
            Text(
                text = summary.price.format(),
                style = typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun timeLabel(summary: VehicleSummary, now: Instant): String {
    val extended = rememberRecentlyExtended(summary.lastExtendedAt, now)
    return when (summary.status) {
        AuctionStatus.Upcoming -> stringResource(R.string.starts_in, Duration.between(now, summary.startsAt).compact())
        AuctionStatus.Live -> {
            val left = stringResource(R.string.time_left, Duration.between(now, summary.endsAt).compact())
            if (extended) stringResource(R.string.time_left_extended, left) else left
        }
        is AuctionStatus.Ended -> stringResource(if (summary.isSold) R.string.auction_sold else R.string.auction_ended)
    }
}

@Composable
private fun Pill(
    text: String,
    container: Color,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .height(26.dp)
            .background(container, RoundedCornerShape(13.dp))
            .padding(horizontal = 10.dp),
    ) {
        if (icon != null) Icon(painterResource(icon), contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        Text(text = text, style = typography.labelSmall, color = Color.White)
    }
}

@Composable
fun WatchButton(
    title: String,
    isWatched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = if (isWatched) colorScheme.tertiary else colorScheme.surface
    val description = stringResource(if (isWatched) R.string.remove_from_track else R.string.add_to_track, title)
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(containerColor = container),
        modifier = modifier
            .size(44.dp)
            .shadow(4.dp, CircleShape)
            .semantics { contentDescription = description },
    ) {
        TireTrackIcon(
            glyph = if (isWatched) TireTrackGlyph.Check else TireTrackGlyph.Plus,
            color = if (isWatched) colorScheme.onTertiary else colorScheme.secondary,
            gapColor = container,
        )
    }
}

@PreviewLightDark
@Composable
private fun VehicleCardPreview() {
    TheBlockAppTheme {
        VehicleCard(
            summary = PreviewVehicles.live,
            now = PreviewVehicles.now,
            isWatched = true,
            onClick = {},
            onWatchToggle = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
