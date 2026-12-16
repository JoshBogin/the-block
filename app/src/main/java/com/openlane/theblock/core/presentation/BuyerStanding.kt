package com.openlane.theblock.core.presentation

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionStatus
import java.time.Instant

enum class BuyerStanding { None, Winning, Outbid, Won, Lost }

fun Auction.standingOf(buyer: BuyerId?, now: Instant): BuyerStanding {
    if (buyer == null || bids.none { it.bidder == buyer }) return BuyerStanding.None
    return when {
        statusAt(now) is AuctionStatus.Ended -> if (winnerAt(now) == buyer) BuyerStanding.Won else BuyerStanding.Lost
        highBidder == buyer -> BuyerStanding.Winning
        else -> BuyerStanding.Outbid
    }
}

val Auction.acceptsBids: Boolean
    get() = buyNow?.let { minimumNextBid < it } ?: true
