package com.openlane.theblock.app.track.domain

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class IsWatched @Inject constructor(
    private val watchlists: WatchlistRepository,
) {
    operator fun invoke(buyer: BuyerId, vehicleId: VehicleId): Flow<Boolean> =
        watchlists.observe(buyer).map { vehicleId in it }.distinctUntilChanged()
}
