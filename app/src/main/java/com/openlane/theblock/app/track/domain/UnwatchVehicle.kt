package com.openlane.theblock.app.track.domain

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import javax.inject.Inject

class UnwatchVehicle @Inject constructor(
    private val watchlists: WatchlistRepository,
) {
    suspend operator fun invoke(buyer: BuyerId, vehicleId: VehicleId) = watchlists.remove(buyer, vehicleId)
}
