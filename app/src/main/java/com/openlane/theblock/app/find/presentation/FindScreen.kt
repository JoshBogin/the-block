package com.openlane.theblock.app.find.presentation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openlane.theblock.R
import com.openlane.theblock.app.find.domain.CatalogStatus
import com.openlane.theblock.app.find.domain.VehicleQuery
import com.openlane.theblock.app.find.domain.VehicleSort
import com.openlane.theblock.app.find.domain.VehicleSummary
import com.openlane.theblock.app.find.presentation.components.AllFiltersDialog
import com.openlane.theblock.app.find.presentation.components.FilterSheet
import com.openlane.theblock.app.find.presentation.components.PreviewVehicles
import com.openlane.theblock.app.find.presentation.components.VehicleCard
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.presentation.CollapsibleEnter
import com.openlane.theblock.core.presentation.CollapsibleExit
import com.openlane.theblock.core.presentation.EmptyState
import com.openlane.theblock.core.presentation.IconSnackbarVisuals
import com.openlane.theblock.core.presentation.LocalSnackbarHostState
import com.openlane.theblock.core.presentation.ResultCountPill
import com.openlane.theblock.core.presentation.ScrollToTopOnChange
import com.openlane.theblock.core.presentation.SearchField
import com.openlane.theblock.core.presentation.SortMenu
import com.openlane.theblock.core.presentation.SortMenuOption
import com.openlane.theblock.core.presentation.TopBar
import com.openlane.theblock.core.presentation.rememberCollapseOnScroll
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import java.time.Instant
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun FindScreen(
    onVehicleClick: (VehicleId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FindViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
    val watchedIds by viewModel.watchedIds.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()
    val filterOptions by viewModel.filterOptions.collectAsStateWithLifecycle()
    val catalogStatus by viewModel.catalogStatus.collectAsStateWithLifecycle()
    val watchAdded by viewModel.watchAdded.collectAsStateWithLifecycle()
    val snackbarHostState = LocalSnackbarHostState.current
    val watchAddedText = stringResource(R.string.message_watched)
    val searchState = rememberTextFieldState()
    var openSheet by rememberSaveable { mutableStateOf<FilterGroup?>(null) }
    var showAllFilters by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.collectLatest(viewModel::onQueryChange)
    }

    LaunchedEffect(watchAdded) {
        if (watchAdded) {
            viewModel.onWatchAddedShown()
            snackbarHostState.showSnackbar(IconSnackbarVisuals(watchAddedText, R.drawable.ic_nav_track))
        }
    }

    FindContent(
        searchState = searchState,
        query = query,
        vehicles = vehicles,
        catalogStatus = catalogStatus,
        watchedIds = watchedIds,
        now = now,
        onSortSelected = viewModel::onSortSelected,
        onOpenFilters = { group -> if (group == null) showAllFilters = true else openSheet = group },
        onResetFilters = { viewModel.onResetFilters() },
        onRetry = viewModel::onRetry,
        onVehicleClick = onVehicleClick,
        onWatchToggle = viewModel::onWatchToggle,
        modifier = modifier,
    )

    val options = filterOptions ?: return
    if (showAllFilters) {
        AllFiltersDialog(
            query = query,
            options = options,
            resultCount = vehicles?.size,
            actions = viewModel,
            onOpenMakeModel = { openSheet = FilterGroup.MakeModel },
            onDismiss = { showAllFilters = false },
        )
    }
    openSheet?.let { group ->
        FilterSheet(
            group = group,
            query = query,
            options = options,
            resultCount = vehicles?.size,
            actions = viewModel,
            onDismiss = { openSheet = null },
        )
    }
}

@Composable
private fun FindContent(
    searchState: TextFieldState,
    query: VehicleQuery,
    vehicles: List<VehicleSummary>?,
    catalogStatus: CatalogStatus,
    watchedIds: Set<VehicleId>,
    now: Instant,
    onSortSelected: (VehicleSort) -> Unit,
    onOpenFilters: (FilterGroup?) -> Unit,
    onResetFilters: () -> Unit,
    onRetry: () -> Unit,
    onVehicleClick: (VehicleId) -> Unit,
    onWatchToggle: (VehicleId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    var collapsed by rememberSaveable { mutableStateOf(false) }
    val collapseOnScroll = rememberCollapseOnScroll(listState) { collapsed = it }
    val scope = rememberCoroutineScope()
    val scrollToTop: () -> Unit = { scope.launch { listState.animateScrollToItem(0) } }
    ScrollToTopOnChange(listState, key = query, items = vehicles)

    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.find_title),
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
            FindHeader(
                searchState = searchState,
                query = query,
                vehicleCount = vehicles?.size?.takeIf { catalogStatus == CatalogStatus.Ready },
                sortEnabled = catalogStatus != CatalogStatus.Failed,
                collapsed = collapsed,
                onExpand = {
                    collapsed = false
                    scrollToTop()
                },
                onSearchFocus = scrollToTop,
                onSortSelect = onSortSelected,
                onOpenFilters = onOpenFilters,
            )
            when {
                catalogStatus == CatalogStatus.Failed -> ErrorState(onRetry = onRetry, modifier = Modifier.weight(1f))
                vehicles == null || (vehicles.isEmpty() && catalogStatus == CatalogStatus.Loading) ->
                    LoadingState(Modifier.weight(1f))
                vehicles.isEmpty() -> NoMatchState(onClearFilters = onResetFilters, modifier = Modifier.weight(1f))
                else -> VehicleList(
                    vehicles = vehicles,
                    listState = listState,
                    watchedIds = watchedIds,
                    now = now,
                    onVehicleClick = onVehicleClick,
                    onWatchToggle = onWatchToggle,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FindHeader(
    searchState: TextFieldState,
    query: VehicleQuery,
    vehicleCount: Int?,
    sortEnabled: Boolean,
    collapsed: Boolean,
    onExpand: () -> Unit,
    onSearchFocus: () -> Unit,
    onSortSelect: (VehicleSort) -> Unit,
    onOpenFilters: (FilterGroup?) -> Unit,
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
                    label = stringResource(R.string.find_search_label),
                    hint = stringResource(R.string.find_search_hint),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .onFocusChanged { if (it.hasFocus) onSearchFocus() },
                )
            }
            FilterChipRow(query = query, showSearch = collapsed, onSearchClick = onExpand, onOpenFilters = onOpenFilters)
            AnimatedVisibility(visible = !collapsed, enter = CollapsibleEnter, exit = CollapsibleExit) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp),
                ) {
                    if (vehicleCount != null) {
                        ResultCountPill(pluralStringResource(R.plurals.vehicle_count, vehicleCount, vehicleCount))
                    } else {
                        Spacer(Modifier)
                    }
                    SortMenu(
                        options = SortOptions,
                        selected = query.sort,
                        onSelect = onSortSelect,
                        modifier = Modifier.alpha(if (sortEnabled) 1f else 0.4f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipRow(
    query: VehicleQuery,
    showSearch: Boolean,
    onSearchClick: () -> Unit,
    onOpenFilters: (FilterGroup?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier,
    ) {
        if (showSearch) item(key = "search") { SearchChip(onClick = onSearchClick) }
        item { AllFiltersChip(activeCount = query.activeFilterCount, onClick = { onOpenFilters(null) }) }
        items(FilterGroup.entries, key = { it }) { group ->
            GroupChip(label = group.title, active = query.isActive(group), onClick = { onOpenFilters(group) })
        }
    }
}

@Composable
private fun SearchChip(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = modifier.size(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.find_search_label), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun AllFiltersChip(activeCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = if (activeCount > 0) {
        stringResource(R.string.filters_active, activeCount)
    } else {
        stringResource(R.string.filters)
    }
    RowChip(
        active = activeCount > 0,
        onClick = onClick,
        contentPadding = PaddingValues(start = 10.dp, end = 14.dp),
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Icon(painter = painterResource(R.drawable.ic_tune), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.filters), style = chipTextStyle(activeCount > 0))
        if (activeCount > 0) {
            Spacer(Modifier.width(6.dp))
            Badge(containerColor = colorScheme.onTertiary, contentColor = colorScheme.tertiary) {
                Text(activeCount.toString())
            }
        }
    }
}

@Composable
private fun GroupChip(
    @StringRes label: Int,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RowChip(
        active = active,
        onClick = onClick,
        contentPadding = PaddingValues(start = 14.dp, end = 10.dp),
        modifier = modifier,
    ) {
        Text(stringResource(label), style = chipTextStyle(active))
        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun RowChip(
    active: Boolean,
    onClick: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (active) colorScheme.tertiary else colorScheme.outline),
        contentPadding = contentPadding,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (active) colorScheme.tertiary else Color.Transparent,
            contentColor = if (active) colorScheme.onTertiary else colorScheme.onSurface,
        ),
        modifier = modifier.height(36.dp),
        content = content,
    )
}

@Composable
private fun chipTextStyle(active: Boolean) =
    if (active) typography.labelMedium.copy(fontWeight = FontWeight.SemiBold) else typography.labelMedium

private val SortOptions = listOf(
    SortMenuOption(VehicleSort.EndingSoonest, R.string.sort_ending_soonest, R.drawable.ic_timer),
    SortMenuOption(VehicleSort.PriceLowToHigh, R.string.sort_price_low, R.drawable.ic_trending_up),
    SortMenuOption(VehicleSort.PriceHighToLow, R.string.sort_price_high, R.drawable.ic_trending_down),
    SortMenuOption(VehicleSort.YearNewest, R.string.sort_year_newest, R.drawable.ic_calendar),
    SortMenuOption(VehicleSort.MileageLowest, R.string.sort_mileage_lowest, R.drawable.ic_odometer),
)

@Composable
private fun VehicleList(
    vehicles: List<VehicleSummary>,
    listState: LazyListState,
    watchedIds: Set<VehicleId>,
    now: Instant,
    onVehicleClick: (VehicleId) -> Unit,
    onWatchToggle: (VehicleId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        items(vehicles, key = { it.vehicle.id.value }) { summary ->
            VehicleCard(
                summary = summary,
                now = now,
                isWatched = summary.vehicle.id in watchedIds,
                onClick = { onVehicleClick(summary.vehicle.id) },
                onWatchToggle = { onWatchToggle(summary.vehicle.id) },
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

@Composable
private fun NoMatchState(onClearFilters: () -> Unit, modifier: Modifier = Modifier) {
    EmptyState(
        icon = R.drawable.ic_search_off,
        title = stringResource(R.string.find_empty_title),
        body = stringResource(R.string.find_empty_body),
        actionLabel = stringResource(R.string.clear_filters),
        onAction = onClearFilters,
        actionIcon = Icons.Filled.Close,
        outlinedAction = true,
        modifier = modifier,
    )
}

@Composable
private fun ErrorState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    EmptyState(
        icon = R.drawable.ic_cloud_off,
        title = stringResource(R.string.find_error_title),
        body = stringResource(R.string.find_error_body),
        actionLabel = stringResource(R.string.try_again),
        onAction = onRetry,
        actionIcon = Icons.Filled.Refresh,
        iconContainerColor = colorScheme.errorContainer,
        iconTint = colorScheme.error,
        modifier = modifier,
    )
}

private fun VehicleQuery.isActive(group: FilterGroup): Boolean = this != reset(group)

@PreviewLightDark
@Composable
private fun FindContentPreview() {
    TheBlockAppTheme {
        FindContent(
            searchState = TextFieldState(),
            query = VehicleQuery(),
            vehicles = PreviewVehicles.all,
            catalogStatus = CatalogStatus.Ready,
            watchedIds = setOf(PreviewVehicles.live.vehicle.id),
            now = PreviewVehicles.now,
            onSortSelected = {},
            onOpenFilters = {},
            onResetFilters = {},
            onRetry = {},
            onVehicleClick = {},
            onWatchToggle = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun FindStatesPreview() {
    TheBlockAppTheme {
        Column(Modifier.background(colorScheme.background)) {
            NoMatchState(onClearFilters = {}, modifier = Modifier.weight(1f))
            ErrorState(onRetry = {}, modifier = Modifier.weight(1f))
        }
    }
}
