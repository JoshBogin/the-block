package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Clock
import javax.inject.Inject
import kotlin.time.toKotlinDuration
import kotlinx.coroutines.delay

class RivalResponder @Inject constructor(
    private val auctions: AuctionRepository,
    private val rival: RivalBidder,
    private val placeBid: PlaceBid,
    private val clock: Clock,
) {
    suspend fun onBidPlaced(event: BidPlaced) {
        if (event.bid.bidder.isSimulated) return
        val auction = auctions.get(event.vehicleId) ?: return
        val move = rival.respondTo(auction, clock.now()) ?: return
        delay(move.delay.toKotlinDuration())
        placeBid(event.vehicleId, BuyerId.Rival, move.amount)
    }
}
