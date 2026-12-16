package com.openlane.theblock.app.profile.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.openlane.theblock.R
import com.openlane.theblock.app.bids.domain.Purchase
import com.openlane.theblock.app.bids.presentation.components.PreviewBids
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.profile.domain.ThemeMode
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.presentation.LocalSnackbarHostState
import com.openlane.theblock.core.presentation.SegmentedTab
import com.openlane.theblock.core.presentation.SegmentedTabs
import com.openlane.theblock.core.presentation.TopBar
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.core.presentation.shortDate
import com.openlane.theblock.core.presentation.vehicleTitle
import com.openlane.theblock.ui.theme.LocalExtendedColors
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun ProfileScreen(
    onVehicleClick: (VehicleId) -> Unit,
    onSeeAllBids: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val buyer by viewModel.buyer.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val purchases by viewModel.purchases.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = LocalSnackbarHostState.current
    val messageText = message?.let { stringResource(it.text) }

    LaunchedEffect(message) {
        if (messageText != null) {
            viewModel.onMessageShown()
            snackbarHostState.showSnackbar(messageText)
        }
    }

    ProfileContent(
        buyer = buyer,
        stats = stats,
        purchases = purchases,
        themeMode = themeMode,
        onVehicleClick = onVehicleClick,
        onSeeAllBids = onSeeAllBids,
        onThemeSelect = viewModel::onThemeSelect,
        onSignOutClick = { confirmSignOut = true },
        modifier = modifier,
    )

    if (confirmSignOut) {
        SignOutDialog(
            onConfirm = viewModel::onSignOut,
            onDismiss = { confirmSignOut = false },
        )
    }
}

@Composable
private fun ProfileContent(
    buyer: Buyer?,
    stats: ProfileStats,
    purchases: List<Purchase>,
    themeMode: ThemeMode,
    onVehicleClick: (VehicleId) -> Unit,
    onSeeAllBids: () -> Unit,
    onThemeSelect: (ThemeMode) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.profile_title),
            )
        },
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        modifier = modifier,
    ) { contentPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            if (buyer != null) BuyerCard(buyer)
            StatsRow(stats)
            if (purchases.isNotEmpty()) PurchasedCard(purchases, onVehicleClick, onSeeAllBids)
            SettingsCard(themeMode, onThemeSelect)
            OutlinedButton(
                onClick = onSignOutClick,
                border = BorderStroke(1.dp, colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = colorScheme.surface, contentColor = colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.ExitToApp, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out), style = typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SectionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
private fun StatsRow(stats: ProfileStats, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier.fillMaxWidth()) {
        StatTile(stats.carsBought.toString(), stringResource(R.string.profile_stat_bought), Modifier.weight(1f))
        StatTile(stats.carsBidOn.toString(), stringResource(R.string.profile_stat_bid_on), Modifier.weight(1f))
        StatTile(stats.totalSpent.format(), stringResource(R.string.profile_stat_spent), Modifier.weight(1f))
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    SectionCard(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(12.dp)) {
            Text(value, style = typography.titleLarge, color = colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(label, style = typography.labelMedium, color = colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun PurchasedCard(
    purchases: List<Purchase>,
    onVehicleClick: (VehicleId) -> Unit,
    onSeeAllBids: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 4.dp),
        ) {
            Text(
                stringResource(R.string.profile_purchased),
                style = typography.titleMedium,
                color = colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onSeeAllBids,
                colors = ButtonDefaults.textButtonColors(contentColor = LocalExtendedColors.current.link),
            ) {
                Text(stringResource(R.string.profile_see_all_bids))
            }
        }
        purchases.take(MaxPurchases).forEachIndexed { index, purchase ->
            if (index > 0) HorizontalDivider(color = colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
            PurchaseRow(purchase, onClick = { onVehicleClick(purchase.bid.vehicle.id) })
        }
    }
}

@Composable
private fun PurchaseRow(purchase: Purchase, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val vehicle = purchase.bid.vehicle
    val meta = stringResource(
        if (purchase.boughtNow) R.string.purchase_meta_buy_now else R.string.purchase_meta_won,
        purchase.price.format(),
        purchase.at.shortDate(),
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        AsyncImage(
            model = vehicle.photos.firstOrNull()?.value,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surfaceContainerHighest),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = vehicleTitle(vehicle),
                style = typography.titleSmall,
                color = colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(meta, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsCard(themeMode: ThemeMode, onThemeSelect: (ThemeMode) -> Unit, modifier: Modifier = Modifier) {
    val tabs = listOf(
        SegmentedTab(ThemeMode.System, stringResource(R.string.theme_system)),
        SegmentedTab(ThemeMode.Light, stringResource(R.string.theme_light)),
        SegmentedTab(ThemeMode.Dark, stringResource(R.string.theme_dark)),
    )
    SectionCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.profile_settings), style = typography.titleMedium, color = colorScheme.secondary)
            Text(stringResource(R.string.profile_theme), style = typography.labelLarge, color = colorScheme.onSurfaceVariant)
            SegmentedTabs(tabs, selected = themeMode, onSelect = onThemeSelect, modifier = Modifier.fillMaxWidth())
        }
    }
}

private const val MaxPurchases = 3

@Composable
private fun BuyerCard(buyer: Buyer, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .background(colorScheme.tertiary, CircleShape)
                    .clearAndSetSemantics {},
            ) {
                Text(
                    text = buyer.displayName.take(1).uppercase(),
                    style = typography.headlineSmall,
                    color = colorScheme.onTertiary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(buyer.displayName, style = typography.titleLarge, color = colorScheme.secondary)
                Text(stringResource(R.string.openlane_buyer), style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SignOutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sign_out_confirm_title)) },
        text = { Text(stringResource(R.string.sign_out_confirm_body)) },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onConfirm()
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.error, contentColor = colorScheme.onError),
            ) { Text(stringResource(R.string.sign_out)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = colorScheme.primary) }
        },
        containerColor = colorScheme.surface,
        titleContentColor = colorScheme.secondary,
        textContentColor = colorScheme.onSurfaceVariant,
    )
}

@PreviewLightDark
@Composable
private fun ProfileContentPreview() {
    TheBlockAppTheme {
        ProfileContent(
            buyer = Buyer(BuyerId("buyer-1"), "jordan"),
            stats = ProfileStats(carsBought = 1, carsBidOn = 2, totalSpent = Money(33_500)),
            purchases = listOf(PreviewBids.purchased.bid.let { Purchase(it, Money(33_500), boughtNow = true, at = PreviewBids.now) }),
            themeMode = ThemeMode.System,
            onVehicleClick = {},
            onSeeAllBids = {},
            onThemeSelect = {},
            onSignOutClick = {},
        )
    }
}

@get:StringRes
private val ProfileMessage.text: Int
    get() = when (this) {
        ProfileMessage.ThemeNotSaved -> R.string.profile_theme_not_saved
        ProfileMessage.SignOutFailed -> R.string.profile_sign_out_failed
    }
