package com.openlane.theblock.app.detail.domain

import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.app.find.domain.VehicleRepository
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

data class VehicleDetail(val vehicle: Vehicle, val auction: Auction)

class ObserveVehicleDetail @Inject constructor(
    private val vehicles: VehicleRepository,
    private val auctions: AuctionRepository,
) {
    operator fun invoke(vehicleId: VehicleId): Flow<VehicleDetail?> =
        combine(
            vehicles.observeAll().map { all -> all.firstOrNull { it.id == vehicleId } }.distinctUntilChanged(),
            auctions.observe(vehicleId),
        ) { vehicle, auction ->
            if (vehicle != null && auction != null) VehicleDetail(vehicle, auction) else null
        }
}
