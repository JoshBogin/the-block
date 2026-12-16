package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.BidIncrement
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import java.time.Duration
import java.time.Instant

class Auction(
    val vehicleId: VehicleId,
    val lot: String,
    val schedule: AuctionSchedule,
    val startingBid: Money,
    internal val reserve: Money?,
    val buyNow: Money?,
    val bids: List<Bid>,
    val seedBidCount: Int,
    val boughtNow: Boolean,
    val milestones: Set<Milestone>,
) {
    init {
        require(seedBidCount >= 0)
    }

    val currentBid: Money? get() = bids.lastOrNull()?.amount
    val highBidder: BuyerId? get() = bids.lastOrNull()?.bidder
    val bidCount: Int get() = seedBidCount + bids.count { it.bidder != BuyerId.SeedBidders }

    val minimumNextBid: Money
        get() = currentBid?.let { it + BidIncrement.forBid(it) } ?: startingBid

    val reserveMet: Boolean
        get() {
            val current = currentBid ?: return false
            return reserve == null || current >= reserve
        }

    fun statusAt(now: Instant): AuctionStatus = when {
        boughtNow -> AuctionStatus.Ended(AuctionResult.SoldBuyNow)
        schedule.isUpcoming(now) -> AuctionStatus.Upcoming
        schedule.isLive(now) -> AuctionStatus.Live
        bids.isEmpty() -> AuctionStatus.Ended(AuctionResult.NoBids)
        reserveMet -> AuctionStatus.Ended(AuctionResult.Sold)
        else -> AuctionStatus.Ended(AuctionResult.ReserveNotMet)
    }

    fun winnerAt(now: Instant): BuyerId? = when (statusAt(now)) {
        AuctionStatus.Ended(AuctionResult.Sold),
        AuctionStatus.Ended(AuctionResult.SoldBuyNow),
        -> highBidder
        else -> null
    }

    fun placeBid(bidder: BuyerId, amount: Money, now: Instant): AuctionOutcome {
        val rejection = when {
            statusAt(now) != AuctionStatus.Live -> Rejection.NotLive
            highBidder == bidder -> Rejection.AlreadyHighBidder
            amount < minimumNextBid -> Rejection.BelowMinimum(minimumNextBid)
            buyNow != null && amount >= buyNow -> Rejection.AtOrAboveBuyNow(buyNow)
            else -> null
        }
        if (rejection != null) return AuctionOutcome.Rejected(rejection)

        val bid = Bid(BidId.new(), bidder, amount, now)
        val previousLeader = highBidder
        val updated = copy(bids = bids + bid, schedule = schedule.extendedForBidAt(now))
        val events = buildList {
            add(BidPlaced(vehicleId, bid))
            if (previousLeader != null && !previousLeader.isSimulated) {
                add(Outbid(vehicleId, previousLeader, bid.id))
            }
            if (!reserveMet && updated.reserveMet) add(ReserveMet(vehicleId))
        }
        return AuctionOutcome.Accepted(updated, events)
    }

    fun buyNow(buyer: BuyerId, now: Instant): AuctionOutcome {
        val price = buyNow
        if (statusAt(now) != AuctionStatus.Live) return AuctionOutcome.Rejected(Rejection.NotLive)
        if (price == null || (currentBid ?: Money.Zero) >= price) {
            return AuctionOutcome.Rejected(Rejection.BuyNowUnavailable)
        }
        val updated = copy(
            bids = bids + Bid(BidId.new(), buyer, price, now),
            boughtNow = true,
            milestones = milestones + Milestone.Started + Milestone.Closed,
        )
        return AuctionOutcome.Accepted(updated, updated.closingEvents(now))
    }

    fun dueMilestones(now: Instant, endingSoonWithin: Duration): Set<Milestone> {
        val status = statusAt(now)
        val reached = buildSet {
            if (status != AuctionStatus.Upcoming) add(Milestone.Started)
            if (status == AuctionStatus.Live && schedule.timeRemaining(now) <= endingSoonWithin) {
                add(Milestone.EndingSoon)
            }
            if (status is AuctionStatus.Ended) add(Milestone.Closed)
        }
        return reached - milestones
    }

    fun advance(now: Instant, endingSoonWithin: Duration): AuctionOutcome.Accepted {
        val due = dueMilestones(now, endingSoonWithin)
        val updated = copy(milestones = milestones + due)
        val events = buildList {
            // An auction that started and ended while the app was closed only reports its result.
            if (Milestone.Started in due && Milestone.Closed !in due) add(AuctionStarting(vehicleId))
            if (Milestone.EndingSoon in due) add(AuctionEndingSoon(vehicleId))
            if (Milestone.Closed in due) addAll(updated.closingEvents(now))
        }
        return AuctionOutcome.Accepted(updated, events)
    }

    private fun closingEvents(now: Instant): List<AuctionEvent> {
        val winner = winnerAt(now)
        val price = currentBid
        val realBidders = bids.map { it.bidder }.filterNot { it.isSimulated }.toSet()
        return buildList {
            if (winner != null && price != null && !winner.isSimulated) {
                add(AuctionWon(vehicleId, winner, price))
            }
            (realBidders - setOfNotNull(winner)).forEach { add(AuctionLost(vehicleId, it)) }
        }
    }

    private fun copy(
        schedule: AuctionSchedule = this.schedule,
        bids: List<Bid> = this.bids,
        boughtNow: Boolean = this.boughtNow,
        milestones: Set<Milestone> = this.milestones,
    ) = Auction(
        vehicleId, lot, schedule, startingBid, reserve, buyNow,
        bids, seedBidCount, boughtNow, milestones,
    )
}
