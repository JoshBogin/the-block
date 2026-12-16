package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuctionLifecycleTest {

    private val auction = anAuction()
    private val start = auction.schedule.startsAt
    private val end = auction.schedule.endsAt
    private val endingSoon = AdvanceAuctions.EndingSoonWithin

    @Test
    fun `LIFE-01 upcoming before start`() {
        assertEquals(AuctionStatus.Upcoming, auction.statusAt(start - Duration.ofSeconds(1)))
    }

    @Test
    fun `LIFE-01 live from start until just before end`() {
        assertEquals(AuctionStatus.Live, auction.statusAt(start))
        assertEquals(AuctionStatus.Live, auction.statusAt(end - Duration.ofSeconds(1)))
    }

    @Test
    fun `LIFE-01 ended from end`() {
        assertTrue(auction.statusAt(end) is AuctionStatus.Ended)
    }

    @Test
    fun `LIFE-02 ended with reserve met is sold to the high bidder`() {
        val sold = anAuction(reserve = Money(21_000), bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))))

        assertEquals(AuctionStatus.Ended(AuctionResult.Sold), sold.statusAt(end))
        assertEquals(TheBuyer, sold.winnerAt(end))
    }

    @Test
    fun `LIFE-02 ended with no reserve and bids is sold`() {
        val sold = anAuction(reserve = null, bids = listOf(aBid(bidder = TheBuyer, amount = Money(20_000))))

        assertEquals(AuctionStatus.Ended(AuctionResult.Sold), sold.statusAt(end))
    }

    @Test
    fun `LIFE-03 ended below reserve is reserve not met with no winner`() {
        val unsold = anAuction(reserve = Money(30_000), bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))))

        assertEquals(AuctionStatus.Ended(AuctionResult.ReserveNotMet), unsold.statusAt(end))
        assertNull(unsold.winnerAt(end))
    }

    @Test
    fun `LIFE-04 ended with no bids`() {
        assertEquals(AuctionStatus.Ended(AuctionResult.NoBids), auction.statusAt(end))
        assertNull(auction.winnerAt(end))
    }

    @Test
    fun `LIFE-05 closing raises AuctionWon for the buyer as winner`() {
        val won = anAuction(
            bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))),
            milestones = setOf(Milestone.Started, Milestone.EndingSoon),
        )

        val result = won.advance(end, endingSoon)

        assertEquals(listOf(AuctionWon(VehicleA, TheBuyer, Money(21_000))), result.events)
    }

    @Test
    fun `LIFE-05 closing raises AuctionLost for a buyer who bid and lost`() {
        val lost = anAuction(
            bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000)), aBid(bidder = OtherBuyer, amount = Money(21_250))),
            milestones = setOf(Milestone.Started, Milestone.EndingSoon),
        )

        val result = lost.advance(end, endingSoon)

        assertTrue(result.events.contains(AuctionLost(VehicleA, TheBuyer)))
        assertTrue(result.events.contains(AuctionWon(VehicleA, OtherBuyer, Money(21_250))))
    }

    @Test
    fun `LIFE-05 reserve not met raises AuctionLost for the leading buyer`() {
        val unsold = anAuction(
            reserve = Money(30_000),
            bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))),
            milestones = setOf(Milestone.Started, Milestone.EndingSoon),
        )

        val result = unsold.advance(end, endingSoon)

        assertEquals(listOf(AuctionLost(VehicleA, TheBuyer)), result.events)
    }

    @Test
    fun `LIFE-05 simulated bidders get no won or lost events`() {
        val rivalWins = anAuction(
            bids = listOf(aBid(bidder = BuyerId.SeedBidders), aBid(bidder = BuyerId.Rival, amount = Money(21_250))),
            milestones = setOf(Milestone.Started, Milestone.EndingSoon),
        )

        val result = rivalWins.advance(end, endingSoon)

        assertTrue(result.events.isEmpty())
    }

    @Test
    fun `LIFE-06 advancing twice raises closing events once`() {
        val won = anAuction(bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))))

        val first = won.advance(end, endingSoon)
        val second = first.auction.advance(end + Duration.ofMinutes(1), endingSoon)

        assertEquals(1, first.events.count { it is AuctionWon })
        assertTrue(second.events.isEmpty())
        assertTrue(first.auction.dueMilestones(end, endingSoon).isEmpty())
    }

    @Test
    fun `LIFE-07 ending soon is raised once when crossing the threshold`() {
        val live = anAuction(milestones = setOf(Milestone.Started))
        val threshold = end - endingSoon

        val before = live.advance(threshold - Duration.ofSeconds(1), endingSoon)
        val crossing = before.auction.advance(threshold, endingSoon)
        val later = crossing.auction.advance(threshold + Duration.ofMinutes(10), endingSoon)

        assertTrue(before.events.isEmpty())
        assertEquals(listOf(AuctionEndingSoon(VehicleA)), crossing.events)
        assertTrue(later.events.isEmpty())
    }

    @Test
    fun `LIFE-08 time remaining at the exact end is zero`() {
        assertEquals(Duration.ZERO, auction.schedule.timeRemaining(end))
    }

    @Test
    fun `LIFE-08 time remaining after the end is clamped to zero`() {
        assertEquals(Duration.ZERO, auction.schedule.timeRemaining(end + Duration.ofHours(1)))
    }

    @Test
    fun `LIFE-08 time remaining while live`() {
        assertEquals(Duration.ofHours(23), auction.schedule.timeRemaining(T0))
    }

    @Test
    fun `LIFE-09 schedule lasts one day from start`() {
        val startsAt = Instant.parse("2026-12-14T19:00:00Z")

        val schedule = AuctionSchedule.startingAt(startsAt)

        assertEquals(startsAt, schedule.startsAt)
        assertEquals(startsAt + Duration.ofDays(1), schedule.endsAt)
    }

    @Test
    fun `LIFE-11 AuctionStarting is raised once when crossing start`() {
        val upcoming = anAuction()

        val before = upcoming.advance(start - Duration.ofSeconds(1), endingSoon)
        val crossing = before.auction.advance(start, endingSoon)
        val later = crossing.auction.advance(start + Duration.ofMinutes(5), endingSoon)

        assertTrue(before.events.isEmpty())
        assertEquals(listOf(AuctionStarting(VehicleA)), crossing.events)
        assertTrue(later.events.isEmpty())
    }

    @Test
    fun `LIFE-11 lot that started and ended while away only reports the result`() {
        val missed = anAuction(bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))))

        val result = missed.advance(end + Duration.ofHours(1), endingSoon)

        assertTrue(result.events.none { it is AuctionStarting || it is AuctionEndingSoon })
        assertTrue(result.events.contains(AuctionWon(VehicleA, TheBuyer, Money(21_000))))
    }
}
