package com.openlane.theblock.app.track.domain

import com.openlane.theblock.app.find.domain.VehicleRepository
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.VehicleId
import javax.inject.Inject

class ToggleWatch @Inject constructor(
    private val watchlists: WatchlistRepository,
    private val vehicles: VehicleRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(buyer: BuyerId, vehicleId: VehicleId): Boolean {
        if (vehicles.get(vehicleId) == null) return false
        if (vehicleId in watchlists.get(buyer)) {
            watchlists.remove(buyer, vehicleId)
            return false
        }
        watchlists.add(buyer, vehicleId, clock.now())
        return true
    }
}
