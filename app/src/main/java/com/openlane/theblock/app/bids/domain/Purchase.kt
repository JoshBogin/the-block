package com.openlane.theblock.app.bids.domain

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import java.time.Instant

data class Purchase(val bid: MyBidSummary, val price: Money, val boughtNow: Boolean, val at: Instant)

fun List<MyBidSummary>.purchasesBy(buyer: BuyerId, now: Instant): List<Purchase> =
    mapNotNull { bid ->
        val auction = bid.auction
        val price = auction.currentBid
        if (auction.winnerAt(now) != buyer || price == null) return@mapNotNull null
        val at = if (auction.boughtNow) auction.bids.last().placedAt else auction.schedule.endsAt
        Purchase(bid, price, auction.boughtNow, at)
    }.sortedByDescending { it.at }

fun List<MyBidSummary>.carsBidOnBy(buyer: BuyerId): Int = count { it.hasBidFrom(buyer) }

// A buy now purchase records the buyer's only bid at the buy now price, which isn't a bid they placed.
private fun MyBidSummary.hasBidFrom(buyer: BuyerId): Boolean {
    val placed = if (auction.boughtNow) auction.bids.dropLast(1) else auction.bids
    return placed.any { it.bidder == buyer }
}
