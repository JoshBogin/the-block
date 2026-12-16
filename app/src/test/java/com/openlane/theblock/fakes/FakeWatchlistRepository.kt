package com.openlane.theblock.fakes

import com.openlane.theblock.app.track.domain.Watchlist
import com.openlane.theblock.app.track.domain.WatchlistRepository
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeWatchlistRepository(vararg initial: Watchlist) : WatchlistRepository {
    private val watchlists = MutableStateFlow(initial.associateBy { it.buyer })

    override fun observe(buyer: BuyerId): Flow<Watchlist> = watchlists.map { it[buyer] ?: Watchlist(buyer) }

    override suspend fun get(buyer: BuyerId): Watchlist = watchlists.value[buyer] ?: Watchlist(buyer)

    override suspend fun add(buyer: BuyerId, vehicleId: VehicleId, at: Instant) =
        watchlists.update { it + (buyer to (it[buyer] ?: Watchlist(buyer)).add(vehicleId, at)) }

    override suspend fun remove(buyer: BuyerId, vehicleId: VehicleId) =
        watchlists.update { all -> all[buyer]?.let { all + (buyer to it.copy(addedAt = it.addedAt - vehicleId)) } ?: all }

    fun save(watchlist: Watchlist) = watchlists.update { it + (watchlist.buyer to watchlist) }
}
