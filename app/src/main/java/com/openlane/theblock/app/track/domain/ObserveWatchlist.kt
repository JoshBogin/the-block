package com.openlane.theblock.app.track.domain

import com.openlane.theblock.core.domain.BuyerId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveWatchlist @Inject constructor(
    private val watchlists: WatchlistRepository,
) {
    operator fun invoke(buyer: BuyerId): Flow<Watchlist> = watchlists.observe(buyer)
}
