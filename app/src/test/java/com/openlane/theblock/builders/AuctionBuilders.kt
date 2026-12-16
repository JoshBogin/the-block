package com.openlane.theblock.builders

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionOutcome
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.core.domain.auction.Bid
import com.openlane.theblock.core.domain.auction.BidId
import com.openlane.theblock.core.domain.auction.Milestone
import java.time.Duration
import java.time.Instant

val T0: Instant = Instant.parse("2026-12-14T12:00:00Z")
val TheBuyer = BuyerId("buyer-1")
val OtherBuyer = BuyerId("buyer-2")
val VehicleA = VehicleId("vehicle-a")
val VehicleB = VehicleId("vehicle-b")

fun liveSchedule(now: Instant = T0) = AuctionSchedule(
    startsAt = now - Duration.ofHours(1),
    endsAt = now + Duration.ofHours(23),
)

fun aBid(
    bidder: BuyerId = BuyerId.SeedBidders,
    amount: Money = Money(21_000),
    placedAt: Instant = T0 - Duration.ofMinutes(30),
) = Bid(id = BidId.new(), bidder = bidder, amount = amount, placedAt = placedAt)

fun anAuction(
    vehicleId: VehicleId = VehicleA,
    lot: String = "A-0001",
    schedule: AuctionSchedule = liveSchedule(),
    startingBid: Money = Money(20_000),
    reserve: Money? = null,
    buyNow: Money? = null,
    bids: List<Bid> = emptyList(),
    seedBidCount: Int = 0,
    boughtNow: Boolean = false,
    milestones: Set<Milestone> = emptySet(),
) = Auction(
    vehicleId = vehicleId,
    lot = lot,
    schedule = schedule,
    startingBid = startingBid,
    reserve = reserve,
    buyNow = buyNow,
    bids = bids,
    seedBidCount = seedBidCount,
    boughtNow = boughtNow,
    milestones = milestones,
)

fun AuctionOutcome.accepted(): AuctionOutcome.Accepted =
    this as? AuctionOutcome.Accepted ?: throw AssertionError("Expected Accepted but was $this")

fun AuctionOutcome.rejected(): AuctionOutcome.Rejected =
    this as? AuctionOutcome.Rejected ?: throw AssertionError("Expected Rejected but was $this")

fun Auction.withBid(bidder: BuyerId, amount: Money, now: Instant = T0): Auction =
    placeBid(bidder, amount, now).accepted().auction
