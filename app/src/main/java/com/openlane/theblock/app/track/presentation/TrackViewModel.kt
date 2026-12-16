package com.openlane.theblock.app.track.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openlane.theblock.app.find.domain.VehicleQuery
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.track.domain.ObserveTrackedVehicles
import com.openlane.theblock.app.track.domain.TrackedVehicle
import com.openlane.theblock.app.track.domain.UnwatchVehicle
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.core.presentation.ticks
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TrackTab { Available, Sold }

enum class TrackSort { RecentlyAdded, OldestAdded, EndingSoon, PriceLowToHigh, PriceHighToLow }

data class TrackCounts(val available: Int = 0, val sold: Int = 0)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TrackViewModel @Inject constructor(
    observeTrackedVehicles: ObserveTrackedVehicles,
    observeCurrentBuyer: ObserveCurrentBuyer,
    private val unwatchVehicle: UnwatchVehicle,
    clock: Clock,
) : ViewModel() {

    private val buyer = observeCurrentBuyer().filterNotNull().map { it.id }

    private val searchText = MutableStateFlow("")

    private val _tab = MutableStateFlow(TrackTab.Available)
    val tab: StateFlow<TrackTab> = _tab.asStateFlow()

    private val _sort = MutableStateFlow(TrackSort.RecentlyAdded)
    val sort: StateFlow<TrackSort> = _sort.asStateFlow()

    private val tracked: StateFlow<List<TrackedVehicle>?> = buyer
        .flatMapLatest { observeTrackedVehicles(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val vehicles: StateFlow<List<TrackedVehicle>?> = combine(tracked, searchText, _tab, _sort) { tracked, text, tab, sort ->
        val query = VehicleQuery(text = text)
        tracked
            ?.filter { it.tab == tab && query.matches(it.summary) }
            ?.sortedWith(sort.comparator)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val counts: StateFlow<TrackCounts> = tracked
        .map { list ->
            val byTab = list.orEmpty().groupingBy { it.tab }.eachCount()
            TrackCounts(available = byTab[TrackTab.Available] ?: 0, sold = byTab[TrackTab.Sold] ?: 0)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrackCounts())

    val now: StateFlow<Instant> = clock
        .ticks(vehicles.map { list -> list.orEmpty().flatMap { listOf(it.summary.startsAt, it.summary.endsAt) } })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), clock.now())

    fun onQueryChange(text: String) {
        searchText.value = text
    }

    fun onTabSelect(tab: TrackTab) {
        _tab.value = tab
    }

    fun onSortSelect(sort: TrackSort) {
        _sort.value = sort
    }

    fun onUntrack(vehicleId: VehicleId) {
        viewModelScope.launch { unwatchVehicle(buyer.first(), vehicleId) }
    }
}

val TrackedVehicle.tab: TrackTab
    get() = if (summary.status is AuctionStatus.Ended) TrackTab.Sold else TrackTab.Available

private val TrackSort.comparator: Comparator<TrackedVehicle>
    get() = when (this) {
        TrackSort.RecentlyAdded -> compareByDescending { it.addedAt }
        TrackSort.OldestAdded -> compareBy { it.addedAt }
        TrackSort.EndingSoon -> compareBy { it.summary.endsAt }
        TrackSort.PriceLowToHigh -> compareBy { it.summary.price }
        TrackSort.PriceHighToLow -> compareByDescending { it.summary.price }
    }
