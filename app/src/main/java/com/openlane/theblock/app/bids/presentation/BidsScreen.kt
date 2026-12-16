package com.openlane.theblock.app.bids.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openlane.theblock.R
import com.openlane.theblock.app.bids.presentation.components.BidCard
import com.openlane.theblock.app.bids.presentation.components.PreviewBids
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.presentation.EmptyState
import com.openlane.theblock.core.presentation.SegmentedTab
import com.openlane.theblock.core.presentation.SegmentedTabs
import com.openlane.theblock.core.presentation.SortMenu
import com.openlane.theblock.core.presentation.SortMenuOption
import com.openlane.theblock.core.presentation.TopBar
import com.openlane.theblock.ui.theme.CompactLabelStyle
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Instant

@Composable
fun BidsScreen(
    onVehicleClick: (VehicleId) -> Unit,
    onFindCars: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BidsViewModel = hiltViewModel(),
) {
    val tab by viewModel.tab.collectAsStateWithLifecycle()
    val sort by viewModel.sort.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val bids by viewModel.bids.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    BidsContent(
        tab = tab,
        sort = sort,
        filter = filter,
        bids = bids,
        stats = stats,
        now = now,
        onTabSelect = viewModel::onTabSelect,
        onFilterSelect = viewModel::onFilterSelect,
        onSortSelect = viewModel::onSortSelect,
        onVehicleClick = onVehicleClick,
        onFindCars = onFindCars,
        modifier = modifier,
    )
}

@Composable
private fun BidsContent(
    tab: BidsTab,
    sort: BidSort,
    filter: BidFilter,
    bids: List<BidItem>?,
    stats: BidStats,
    now: Instant,
    onTabSelect: (BidsTab) -> Unit,
    onFilterSelect: (BidFilter) -> Unit,
    onSortSelect: (BidSort) -> Unit,
    onVehicleClick: (VehicleId) -> Unit,
    onFindCars: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.bids_title),
            )
        },
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        modifier = modifier,
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            val tabCount = if (tab == BidsTab.Active) stats.active else stats.ended
            BidsHeader(
                tab = tab,
                sort = sort,
                filter = filter,
                stats = stats,
                showFilters = bids != null && tabCount > 0,
                onTabSelect = onTabSelect,
                onFilterSelect = onFilterSelect,
                onSortSelect = onSortSelect,
            )
            when {
                bids == null -> LoadingState(Modifier.weight(1f))
                bids.isEmpty() && tabCount > 0 -> FilterEmptyState(
                    filter,
                    onShowAll = { onFilterSelect(BidFilter.All) },
                    modifier = Modifier.weight(1f),
                )
                bids.isEmpty() -> EmptyState(
                    icon = R.drawable.ic_nav_bid,
                    title = stringResource(if (tab == BidsTab.Ended) R.string.bids_empty_ended_title else R.string.bids_empty_active_title),
                    body = stringResource(if (tab == BidsTab.Ended) R.string.bids_empty_ended_body else R.string.bids_empty_active_body),
                    actionLabel = stringResource(R.string.find_cars),
                    onAction = onFindCars,
                    modifier = Modifier.weight(1f),
                )
                else -> BidList(bids = bids, now = now, onVehicleClick = onVehicleClick, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BidsHeader(
    tab: BidsTab,
    sort: BidSort,
    filter: BidFilter,
    stats: BidStats,
    showFilters: Boolean,
    onTabSelect: (BidsTab) -> Unit,
    onFilterSelect: (BidFilter) -> Unit,
    onSortSelect: (BidSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = colorScheme.surface, shadowElevation = 2.dp, modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
        ) {
            SegmentedTabs(
                tabs = listOf(
                    SegmentedTab(BidsTab.Active, stringResource(R.string.bids_tab_active), stats.active),
                    SegmentedTab(BidsTab.Ended, stringResource(R.string.bids_tab_ended), stats.ended),
                ),
                selected = tab,
                onSelect = onTabSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp),
            ) {
                if (showFilters) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .horizontalScroll(rememberScrollState())
                            .selectableGroup(),
                    ) {
                        filterChips(tab, stats).forEach { (value, label, count) ->
                            StatusChip(
                                label = stringResource(R.string.label_with_count, label, count),
                                selected = value == filter,
                                onClick = { onFilterSelect(value) },
                            )
                        }
                    }
                } else {
                    Spacer(Modifier)
                }
                SortMenu(options = sortOptions(tab), selected = sort, onSelect = onSortSelect)
            }
        }
    }
}

@Composable
private fun BidList(
    bids: List<BidItem>,
    now: Instant,
    onVehicleClick: (VehicleId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        items(bids, key = { it.bid.vehicle.id.value }) { item ->
            BidCard(item = item, now = now, onClick = { onVehicleClick(item.bid.vehicle.id) })
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
        CircularProgressIndicator(color = colorScheme.tertiary)
    }
}

@Composable
private fun StatusChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(30.dp)
            .clip(RoundedCornerShape(15.dp))
            .then(
                if (selected) {
                    Modifier.background(colorScheme.primaryContainer)
                } else {
                    Modifier.border(1.dp, colorScheme.outline, RoundedCornerShape(15.dp))
                },
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 10.dp),
    ) {
        Text(
            text = label,
            style = CompactLabelStyle.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
            color = if (selected) colorScheme.secondary else colorScheme.onSurface,
        )
    }
}

@Composable
private fun FilterEmptyState(filter: BidFilter, onShowAll: () -> Unit, modifier: Modifier = Modifier) {
    val (title, body) = when (filter) {
        BidFilter.Winning -> R.string.bids_filter_empty_winning to R.string.bids_filter_empty_winning_body
        BidFilter.Outbid -> R.string.bids_filter_empty_outbid to R.string.bids_filter_empty_outbid_body
        BidFilter.Won -> R.string.bids_filter_empty_won to R.string.bids_filter_empty_won_body
        BidFilter.Lost, BidFilter.All -> R.string.bids_filter_empty_lost to R.string.bids_filter_empty_lost_body
    }
    EmptyState(
        icon = R.drawable.ic_nav_bid,
        title = stringResource(title),
        body = stringResource(body),
        actionLabel = stringResource(R.string.bids_filter_show_all),
        onAction = onShowAll,
        actionIcon = null,
        modifier = modifier,
    )
}

private data class FilterChipSpec(val value: BidFilter, val label: String, val count: Int)

@Composable
private fun filterChips(tab: BidsTab, stats: BidStats): List<FilterChipSpec> = when (tab) {
    BidsTab.Active -> listOf(
        FilterChipSpec(BidFilter.All, stringResource(R.string.bids_filter_all), stats.active),
        FilterChipSpec(BidFilter.Winning, stringResource(R.string.bids_filter_winning), stats.winning),
        FilterChipSpec(BidFilter.Outbid, stringResource(R.string.bids_filter_outbid), stats.outbid),
    )
    BidsTab.Ended -> listOf(
        FilterChipSpec(BidFilter.All, stringResource(R.string.bids_filter_all), stats.ended),
        FilterChipSpec(BidFilter.Won, stringResource(R.string.bids_filter_won), stats.won),
        FilterChipSpec(BidFilter.Lost, stringResource(R.string.bids_filter_lost), stats.lost),
    )
}

private fun sortOptions(tab: BidsTab) = listOf(
    if (tab == BidsTab.Ended) {
        SortMenuOption(BidSort.EndingSoon, R.string.bids_sort_recently_ended, R.drawable.ic_timer, R.string.bids_sort_short_recent)
    } else {
        SortMenuOption(BidSort.EndingSoon, R.string.bids_sort_ending_soon, R.drawable.ic_timer)
    },
    SortMenuOption(BidSort.MostRecent, R.string.bids_sort_most_recent, R.drawable.ic_recent, R.string.bids_sort_short_latest),
    SortMenuOption(BidSort.HighestBid, R.string.bids_sort_highest, R.drawable.ic_trending_up, R.string.bids_sort_short_highest),
    SortMenuOption(BidSort.LowestBid, R.string.bids_sort_lowest, R.drawable.ic_trending_down, R.string.bids_sort_short_lowest),
)

@PreviewLightDark
@Composable
private fun BidsContentPreview() {
    TheBlockAppTheme {
        BidsContent(
            tab = BidsTab.Active,
            sort = BidSort.EndingSoon,
            filter = BidFilter.All,
            bids = PreviewBids.active,
            stats = BidStats(active = 2, ended = 2, winning = 1, outbid = 1, won = 1, lost = 1),
            now = PreviewBids.now,
            onTabSelect = {},
            onFilterSelect = {},
            onSortSelect = {},
            onVehicleClick = {},
            onFindCars = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun BidsEmptyPreview() {
    TheBlockAppTheme {
        BidsContent(
            tab = BidsTab.Active,
            sort = BidSort.EndingSoon,
            filter = BidFilter.All,
            bids = emptyList(),
            stats = BidStats(),
            now = PreviewBids.now,
            onTabSelect = {},
            onFilterSelect = {},
            onSortSelect = {},
            onVehicleClick = {},
            onFindCars = {},
        )
    }
}
