package com.openlane.theblock.app.find.domain

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

class ObserveFilterOptions @Inject constructor(
    private val searchVehicles: SearchVehicles,
) {
    operator fun invoke(query: VehicleQuery): Flow<FilterOptions> = invoke(flowOf(query))

    operator fun invoke(query: Flow<VehicleQuery>): Flow<FilterOptions> =
        combine(searchVehicles.visible(), query) { visible, current -> FilterOptions.from(visible, current) }
}
