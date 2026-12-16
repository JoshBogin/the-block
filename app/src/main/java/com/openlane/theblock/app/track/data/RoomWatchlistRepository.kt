package com.openlane.theblock.app.track.data

import com.openlane.theblock.app.track.domain.Watchlist
import com.openlane.theblock.app.track.domain.WatchlistRepository
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class RoomWatchlistRepository @Inject constructor(
    private val dao: WatchlistDao,
) : WatchlistRepository {
    override fun observe(buyer: BuyerId): Flow<Watchlist> = dao.observe(buyer.value).map { it.toWatchlist(buyer) }.distinctUntilChanged()

    override suspend fun get(buyer: BuyerId): Watchlist = dao.get(buyer.value).toWatchlist(buyer)

    override suspend fun add(buyer: BuyerId, vehicleId: VehicleId, at: Instant) =
        dao.insert(WatchEntity(buyer.value, vehicleId.value, at.toEpochMilli()))

    override suspend fun remove(buyer: BuyerId, vehicleId: VehicleId) = dao.delete(buyer.value, vehicleId.value)

    private fun List<WatchEntity>.toWatchlist(buyer: BuyerId) =
        Watchlist(buyer, associate { VehicleId(it.vehicleId) to Instant.ofEpochMilli(it.addedAt) })
}
