package com.openlane.theblock.app.track.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openlane.theblock.R
import com.openlane.theblock.app.find.presentation.components.PreviewVehicles
import com.openlane.theblock.app.find.presentation.components.VehicleCard
import com.openlane.theblock.app.track.domain.TrackedVehicle
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.presentation.CollapsibleEnter
import com.openlane.theblock.core.presentation.CollapsibleExit
import com.openlane.theblock.core.presentation.EmptyState
import com.openlane.theblock.core.presentation.ResultCountPill
import com.openlane.theblock.core.presentation.ScrollToTopOnChange
import com.openlane.theblock.core.presentation.SearchField
import com.openlane.theblock.core.presentation.SegmentedTab
import com.openlane.theblock.core.presentation.SegmentedTabs
import com.openlane.theblock.core.presentation.SortMenu
import com.openlane.theblock.core.presentation.SortMenuOption
import com.openlane.theblock.core.presentation.TopBar
import com.openlane.theblock.core.presentation.rememberCollapseOnScroll
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun TrackScreen(
    onVehicleClick: (VehicleId) -> Unit,
    onFindCars: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TrackViewModel = hiltViewModel(),
) {
    val tab by viewModel.tab.collectAsStateWithLifecycle()
    val sort by viewModel.sort.collectAsStateWithLifecycle()
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
    val counts by viewModel.counts.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()
    val searchState = rememberTextFieldState()

    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.collectLatest(viewModel::onQueryChange)
    }

    TrackContent(
        searchState = searchState,
        tab = tab,
        sort = sort,
        vehicles = vehicles,
        counts = counts,
        now = now,
        onTabSelect = viewModel::onTabSelect,
        onSortSelect = viewModel::onSortSelect,
        onVehicleClick = onVehicleClick,
        onUntrack = viewModel::onUntrack,
        onFindCars = onFindCars,
        modifier = modifier,
    )
}

@Composable
private fun TrackContent(
    searchState: TextFieldState,
    tab: TrackTab,
    sort: TrackSort,
    vehicles: List<TrackedVehicle>?,
    counts: TrackCounts,
    now: Instant,
    onTabSelect: (TrackTab) -> Unit,
    onSortSelect: (TrackSort) -> Unit,
    onVehicleClick: (VehicleId) -> Unit,
    onUntrack: (VehicleId) -> Unit,
    onFindCars: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    var collapsed by rememberSaveable { mutableStateOf(false) }
    val collapseOnScroll = rememberCollapseOnScroll(listState) { collapsed = it }
    val scope = rememberCoroutineScope()
    val scrollToTop: () -> Unit = { scope.launch { listState.animateScrollToItem(0) } }
    ScrollToTopOnChange(listState, key = Triple(searchState.text.toString(), tab, sort), items = vehicles)

    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.track_title),
            )
        },
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        modifier = modifier,
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .nestedScroll(collapseOnScroll),
        ) {
            TrackHeader(
                searchState = searchState,
                tab = tab,
                sort = sort,
                counts = counts,
                listSize = vehicles?.size,
                collapsed = collapsed,
                onExpand = {
                    collapsed = false
                    scrollToTop()
                },
                onSearchFocus = scrollToTop,
                onTabSelect = onTabSelect,
                onSortSelect = onSortSelect,
            )
            when {
                vehicles == null -> LoadingState(Modifier.weight(1f))
                vehicles.isEmpty() -> EmptyState(
                    icon = R.drawable.ic_nav_track,
                    title = stringResource(
                        if (tab == TrackTab.Sold) R.string.track_empty_sold_title else R.string.track_empty_available_title,
                    ),
                    body = stringResource(
                        if (tab == TrackTab.Sold) R.string.track_empty_sold_body else R.string.track_empty_available_body,
                    ),
                    actionLabel = stringResource(R.string.find_cars),
                    onAction = onFindCars,
                    modifier = Modifier.weight(1f),
                )
                else -> TrackedList(
                    vehicles = vehicles,
                    listState = listState,
                    now = now,
                    onVehicleClick = onVehicleClick,
                    onUntrack = onUntrack,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TrackHeader(
    searchState: TextFieldState,
    tab: TrackTab,
    sort: TrackSort,
    counts: TrackCounts,
    listSize: Int?,
    collapsed: Boolean,
    onExpand: () -> Unit,
    onSearchFocus: () -> Unit,
    onTabSelect: (TrackTab) -> Unit,
    onSortSelect: (TrackSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = colorScheme.surface, shadowElevation = 2.dp, modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
        ) {
            AnimatedVisibility(visible = !collapsed, enter = CollapsibleEnter, exit = CollapsibleExit) {
                SearchField(
                    state = searchState,
                    label = stringResource(R.string.track_search_label),
                    hint = stringResource(R.string.track_search_hint),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .onFocusChanged { if (it.hasFocus) onSearchFocus() },
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AnimatedVisibility(visible = collapsed) {
                    SearchButton(onClick = onExpand)
                }
                SegmentedTabs(
                    tabs = listOf(
                        SegmentedTab(TrackTab.Available, stringResource(R.string.track_tab_available), counts.available),
                        SegmentedTab(TrackTab.Sold, stringResource(R.string.track_tab_sold), counts.sold),
                    ),
                    selected = tab,
                    onSelect = onTabSelect,
                    modifier = Modifier.weight(1f),
                )
            }
            AnimatedVisibility(visible = !collapsed, enter = CollapsibleEnter, exit = CollapsibleExit) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp),
                ) {
                    if (listSize != null) {
                        ResultCountPill(pluralStringResource(R.plurals.car_count, listSize, listSize))
                    } else {
                        Spacer(Modifier)
                    }
                    SortMenu(options = SortOptions, selected = sort, onSelect = onSortSelect)
                }
            }
        }
    }
}

@Composable
private fun SearchButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.track_search_label), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TrackedList(
    vehicles: List<TrackedVehicle>,
    listState: LazyListState,
    now: Instant,
    onVehicleClick: (VehicleId) -> Unit,
    onUntrack: (VehicleId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        items(vehicles, key = { it.summary.vehicle.id.value }) { tracked ->
            val id = tracked.summary.vehicle.id
            VehicleCard(
                summary = tracked.summary,
                now = now,
                isWatched = true,
                onClick = { onVehicleClick(id) },
                onWatchToggle = { onUntrack(id) },
            )
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
        CircularProgressIndicator(color = colorScheme.tertiary)
    }
}

private val SortOptions = listOf(
    SortMenuOption(TrackSort.RecentlyAdded, R.string.sort_recently_added, R.drawable.ic_recent),
    SortMenuOption(TrackSort.OldestAdded, R.string.sort_oldest_added, R.drawable.ic_oldest),
    SortMenuOption(TrackSort.EndingSoon, R.string.sort_ending_soonest, R.drawable.ic_timer),
    SortMenuOption(TrackSort.PriceLowToHigh, R.string.sort_price_low, R.drawable.ic_trending_up),
    SortMenuOption(TrackSort.PriceHighToLow, R.string.sort_price_high, R.drawable.ic_trending_down),
)

@PreviewLightDark
@Composable
private fun TrackContentPreview() {
    TheBlockAppTheme {
        TrackContent(
            searchState = TextFieldState(),
            tab = TrackTab.Available,
            sort = TrackSort.RecentlyAdded,
            vehicles = PreviewVehicles.all.mapIndexed { i, summary ->
                TrackedVehicle(summary, PreviewVehicles.now - Duration.ofHours(i.toLong()))
            },
            counts = TrackCounts(available = 2, sold = 1),
            now = PreviewVehicles.now,
            onTabSelect = {},
            onSortSelect = {},
            onVehicleClick = {},
            onUntrack = {},
            onFindCars = {},
        )
    }
}
