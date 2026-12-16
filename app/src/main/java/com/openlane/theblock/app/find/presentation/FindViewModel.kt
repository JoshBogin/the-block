package com.openlane.theblock.app.find.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.CatalogStatus
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FilterOptions
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.MakeModel
import com.openlane.theblock.app.find.domain.ObserveCatalogStatus
import com.openlane.theblock.app.find.domain.ObserveFilterOptions
import com.openlane.theblock.app.find.domain.RefreshVehicles
import com.openlane.theblock.app.find.domain.SearchVehicles
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.app.find.domain.Transmission
import com.openlane.theblock.app.find.domain.VehicleQuery
import com.openlane.theblock.app.find.domain.VehicleSort
import com.openlane.theblock.app.find.domain.VehicleSummary
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.track.domain.ObserveWatchlist
import com.openlane.theblock.app.track.domain.ToggleWatch
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.presentation.ticks
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FindViewModel @Inject constructor(
    searchVehicles: SearchVehicles,
    observeFilterOptions: ObserveFilterOptions,
    observeWatchlist: ObserveWatchlist,
    observeCatalogStatus: ObserveCatalogStatus,
    observeCurrentBuyer: ObserveCurrentBuyer,
    private val toggleWatch: ToggleWatch,
    private val refreshVehicles: RefreshVehicles,
    private val clock: Clock,
) : ViewModel(), FilterActions {

    private val _query = MutableStateFlow(VehicleQuery())
    val query: StateFlow<VehicleQuery> = _query.asStateFlow()

    val vehicles: StateFlow<List<VehicleSummary>?> = searchVehicles(_query)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val filterOptions: StateFlow<FilterOptions?> = observeFilterOptions(_query)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val catalogStatus: StateFlow<CatalogStatus> = observeCatalogStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogStatus.Loading)

    private val _watchAdded = MutableStateFlow(false)
    val watchAdded: StateFlow<Boolean> = _watchAdded.asStateFlow()

    private val buyer = observeCurrentBuyer().filterNotNull()

    val watchedIds: StateFlow<Set<VehicleId>> = buyer
        .flatMapLatest { observeWatchlist(it.id) }
        .map { it.vehicleIds }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val now: StateFlow<Instant> = clock.ticks(vehicles.map { list -> list.orEmpty().flatMap { listOf(it.startsAt, it.endsAt) } })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), clock.now())

    fun onRetry() {
        viewModelScope.launch { refreshVehicles() }
    }

    fun onQueryChange(text: String) = _query.update { it.copy(text = text) }
    fun onSortSelected(sort: VehicleSort) = _query.update { it.copy(sort = sort) }

    override fun onMakeToggle(make: String) = _query.update { query ->
        val makes = query.makes.toggle(make)
        query.copy(makes = makes, models = query.models.filterTo(mutableSetOf()) { it.make in makes })
    }
    override fun onModelToggle(model: MakeModel) = _query.update { it.copy(models = it.models.toggle(model)) }
    override fun onBodyStyleToggle(style: BodyStyle) = _query.update { it.copy(bodyStyles = it.bodyStyles.toggle(style)) }
    override fun onFuelTypeToggle(fuel: FuelType) = _query.update { it.copy(fuelTypes = it.fuelTypes.toggle(fuel)) }
    override fun onTitleStatusToggle(status: TitleStatus) = _query.update { it.copy(titleStatuses = it.titleStatuses.toggle(status)) }
    override fun onDrivetrainToggle(drivetrain: Drivetrain) = _query.update { it.copy(drivetrains = it.drivetrains.toggle(drivetrain)) }
    override fun onTransmissionToggle(transmission: Transmission) =
        _query.update { it.copy(transmissions = it.transmissions.toggle(transmission)) }
    override fun onMinGradeSelect(min: Double?) = _query.update { it.copy(minGrade = min) }
    override fun onPriceRangeChange(min: Money?, max: Money?) = _query.update { it.copy(minPrice = min, maxPrice = max) }
    override fun onYearRangeChange(min: Int?, max: Int?) = _query.update { it.copy(minYear = min, maxYear = max) }
    override fun onKmRangeChange(min: Int?, max: Int?) = _query.update { it.copy(minKm = min, maxKm = max) }

    override fun onResetFilters(group: FilterGroup?) = _query.update { it.reset(group) }

    fun onWatchToggle(vehicleId: VehicleId) {
        viewModelScope.launch {
            if (toggleWatch(buyer.first().id, vehicleId)) _watchAdded.value = true
        }
    }

    fun onWatchAddedShown() {
        _watchAdded.value = false
    }

    private fun <T> Set<T>.toggle(value: T) = if (value in this) this - value else this + value
}
