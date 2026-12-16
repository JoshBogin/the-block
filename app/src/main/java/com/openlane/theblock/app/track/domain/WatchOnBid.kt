package com.openlane.theblock.app.track.domain

import com.openlane.theblock.core.domain.auction.BidPlaced
import javax.inject.Inject

class WatchOnBid @Inject constructor(
    private val watchlists: WatchlistRepository,
) {
    suspend fun onBidPlaced(event: BidPlaced) {
        val buyer = event.bid.bidder
        if (buyer.isSimulated) return
        watchlists.add(buyer, event.vehicleId, event.bid.placedAt)
    }
}
