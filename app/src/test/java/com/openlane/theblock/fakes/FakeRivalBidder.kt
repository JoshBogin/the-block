package com.openlane.theblock.fakes

import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.RivalBidder
import com.openlane.theblock.core.domain.auction.RivalMove
import java.time.Duration
import java.time.Instant

class FakeRivalBidder(
    private val delay: Duration = Duration.ofSeconds(3),
    var willBid: Boolean = true,
) : RivalBidder {
    override fun respondTo(auction: Auction, now: Instant): RivalMove? =
        if (willBid) RivalMove(auction.minimumNextBid, delay) else null
}
