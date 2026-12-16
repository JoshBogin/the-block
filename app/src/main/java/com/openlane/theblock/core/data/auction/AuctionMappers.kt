package com.openlane.theblock.core.data.auction

import com.openlane.theblock.core.data.remote.VehicleDto
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.core.domain.auction.Bid
import com.openlane.theblock.core.domain.auction.BidId
import com.openlane.theblock.core.domain.auction.Milestone
import java.time.Instant

fun VehicleDto.toAuctionOrNull(startsAt: Instant, now: Instant): Auction? = runCatching {
    val vehicleId = VehicleId(requireNotNull(id))
    val schedule = AuctionSchedule.startingAt(startsAt)
    // Upcoming lots can't have bids yet, so their seeded bid data is dropped.
    val started = !schedule.isUpcoming(now)
    val seedBid = currentBid?.takeIf { started }?.let {
        Bid(BidId("seed-${vehicleId.value}"), BuyerId.SeedBidders, Money(it), schedule.startsAt)
    }
    Auction(
        vehicleId = vehicleId,
        lot = requireNotNull(lot),
        schedule = schedule,
        startingBid = Money(requireNotNull(startingBid)),
        reserve = reservePrice?.let(::Money),
        buyNow = buyNowPrice?.let(::Money),
        bids = listOfNotNull(seedBid),
        seedBidCount = if (started) bidCount else 0,
        boughtNow = false,
        milestones = emptySet(),
    )
}.getOrNull()

fun Auction.toEntity() = AuctionEntity(
    vehicleId = vehicleId.value,
    lot = lot,
    startsAtMillis = schedule.startsAt.toEpochMilli(),
    endsAtMillis = schedule.endsAt.toEpochMilli(),
    lastExtendedAtMillis = schedule.lastExtendedAt?.toEpochMilli(),
    startingBid = startingBid.dollars,
    reserve = reserve?.dollars,
    buyNow = buyNow?.dollars,
    seedBidCount = seedBidCount,
    boughtNow = boughtNow,
    milestones = milestones.joinToString(",") { it.name },
)

fun Bid.toEntity(vehicleId: VehicleId) = BidEntity(
    id = id.value,
    vehicleId = vehicleId.value,
    bidder = bidder.value,
    amount = amount.dollars,
    placedAtMillis = placedAt.toEpochMilli(),
)

fun AuctionWithBids.toDomain() = Auction(
    vehicleId = VehicleId(auction.vehicleId),
    lot = auction.lot,
    schedule = AuctionSchedule(
        startsAt = Instant.ofEpochMilli(auction.startsAtMillis),
        endsAt = Instant.ofEpochMilli(auction.endsAtMillis),
        lastExtendedAt = auction.lastExtendedAtMillis?.let(Instant::ofEpochMilli),
    ),
    startingBid = Money(auction.startingBid),
    reserve = auction.reserve?.let(::Money),
    buyNow = auction.buyNow?.let(::Money),
    bids = bids
        .sortedWith(compareBy({ it.placedAtMillis }, { it.amount }))
        .map { Bid(BidId(it.id), BuyerId(it.bidder), Money(it.amount), Instant.ofEpochMilli(it.placedAtMillis)) },
    seedBidCount = auction.seedBidCount,
    boughtNow = auction.boughtNow,
    milestones = auction.milestones.split(",").filter { it.isNotEmpty() }.map(Milestone::valueOf).toSet(),
)
