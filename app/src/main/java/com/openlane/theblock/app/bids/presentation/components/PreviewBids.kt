package com.openlane.theblock.app.bids.presentation.components

import com.openlane.theblock.app.bids.domain.MyBidSummary
import com.openlane.theblock.app.bids.presentation.BidItem
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.app.find.presentation.components.PreviewVehicles
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.core.domain.auction.Bid
import com.openlane.theblock.core.domain.auction.BidId
import com.openlane.theblock.core.presentation.standingOf
import java.time.Duration
import java.time.Instant

internal object PreviewBids {
    val now: Instant = PreviewVehicles.now
    private val buyer = BuyerId("preview-buyer")
    private val rival = BuyerId("preview-rival")

    val winning = item(PreviewVehicles.live.vehicle, endsIn = Duration.ofMinutes(134), buyer to 21_000)
    val outbid = item(PreviewVehicles.upcomingSalvage.vehicle, endsIn = Duration.ofHours(12), buyer to 12_000, rival to 12_500)
    val lost = item(PreviewVehicles.upcomingSalvage.vehicle, endsIn = Duration.ofDays(-2), buyer to 11_000, rival to 11_500)
    val purchased = item(PreviewVehicles.live.vehicle, endsIn = Duration.ofHours(-6), buyer to 33_500, boughtNow = true)

    val active = listOf(winning, outbid)
    val ended = listOf(purchased, lost)
    val all = active + ended

    private fun item(
        vehicle: Vehicle,
        endsIn: Duration,
        vararg bids: Pair<BuyerId, Long>,
        boughtNow: Boolean = false,
    ): BidItem {
        val endsAt = now + endsIn
        val placedAt = minOf(now, endsAt) - Duration.ofMinutes(30)
        val auction = Auction(
            vehicleId = vehicle.id,
            lot = vehicle.lot,
            schedule = AuctionSchedule(endsAt - AuctionSchedule.Length, endsAt),
            startingBid = Money(10_000),
            reserve = null,
            buyNow = if (boughtNow) Money(33_500) else null,
            bids = bids.mapIndexed { i, (bidder, amount) -> Bid(BidId("preview-$i"), bidder, Money(amount), placedAt) },
            seedBidCount = 0,
            boughtNow = boughtNow,
            milestones = emptySet(),
        )
        val mine = bids.filter { it.first == buyer }.maxOf { it.second }
        return BidItem(
            bid = MyBidSummary(vehicle, auction, Money(mine), placedAt),
            status = auction.statusAt(now),
            standing = auction.standingOf(buyer, now),
        )
    }
}
