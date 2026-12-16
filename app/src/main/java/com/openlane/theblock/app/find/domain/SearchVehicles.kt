package com.openlane.theblock.app.find.domain

import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.auction.AuctionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

class SearchVehicles @Inject constructor(
    private val vehicles: VehicleRepository,
    private val auctions: AuctionRepository,
    private val clock: Clock,
) {
    operator fun invoke(query: VehicleQuery): Flow<List<VehicleSummary>> = invoke(flowOf(query))

    operator fun invoke(query: Flow<VehicleQuery>): Flow<List<VehicleSummary>> =
        combine(visible(), query) { visible, current -> current.apply(visible) }

    fun visible(): Flow<List<VehicleSummary>> =
        combine(vehicles.observeAll(), auctions.observeAll()) { vehicles, auctions ->
            val now = clock.now()
            val auctionsById = auctions.associateBy { it.vehicleId }
            vehicles
                .mapNotNull { vehicle -> auctionsById[vehicle.id]?.let { VehicleSummary.from(vehicle, it, now) } }
                .filterNot { it.isSold }
        }
}
