package com.openlane.theblock.app.track.domain

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface WatchlistRepository {
    fun observe(buyer: BuyerId): Flow<Watchlist>
    suspend fun get(buyer: BuyerId): Watchlist
    suspend fun add(buyer: BuyerId, vehicleId: VehicleId, at: Instant)
    suspend fun remove(buyer: BuyerId, vehicleId: VehicleId)
}
