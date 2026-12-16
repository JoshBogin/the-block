package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

data class RivalMove(val amount: Money, val delay: Duration)

interface RivalBidder {
    fun respondTo(auction: Auction, now: Instant): RivalMove?
}

@Singleton
class RandomRivalBidder(private val random: Random) : RivalBidder {
    @Inject constructor() : this(Random.Default)

    private val ceilings = ConcurrentHashMap<VehicleId, Money>()

    override fun respondTo(auction: Auction, now: Instant): RivalMove? {
        val leader = auction.highBidder ?: return null
        if (leader.isSimulated) return null

        // only bid until ceiling, buy now, or end of auction is reached
        val amount = auction.minimumNextBid
        val ceiling = ceilings.getOrPut(auction.vehicleId) { randomCeiling(auction) }
        val buyNow = auction.buyNow
        if (amount > ceiling || (buyNow != null && amount >= buyNow)) return null

        // trigger rival bids every 3-10 seconds
        val delay = Duration.ofSeconds(random.nextLong(3, 11))
        if (!now.plus(delay).isBefore(auction.schedule.endsAt)) return null
        return RivalMove(amount, delay)
    }

    private fun randomCeiling(auction: Auction): Money {
        // Determine a random ceiling between 5% and 40% of the current bid
        // on top of the current bid
        val base = auction.currentBid ?: auction.startingBid
        val percent = random.nextInt(5, 41)
        return Money(base.dollars + base.dollars * percent / 100)
    }
}
