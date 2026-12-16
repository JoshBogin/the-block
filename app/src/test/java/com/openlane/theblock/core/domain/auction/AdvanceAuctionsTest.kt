package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeDomainEventBus
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvanceAuctionsTest {

    private val afterEnd = T0 + Duration.ofDays(1)
    private val clock = FakeClock(afterEnd)
    private val bus = FakeDomainEventBus()

    @Test
    fun `LIFE-05 publishes won events and saves milestones`() = runTest {
        val repository = FakeAuctionRepository(
            anAuction(vehicleId = VehicleA, bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000)))),
        )

        AdvanceAuctions(repository, bus, clock)()

        assertEquals(listOf(AuctionWon(VehicleA, TheBuyer, Money(21_000))), bus.published)
        assertTrue(Milestone.Closed in repository.get(VehicleA)!!.milestones)
    }

    @Test
    fun `LIFE-05 auctions nobody real bid on publish nothing`() = runTest {
        val repository = FakeAuctionRepository(anAuction(vehicleId = VehicleB))

        AdvanceAuctions(repository, bus, clock)()

        assertTrue(bus.published.isEmpty())
    }

    @Test
    fun `LIFE-06 running twice publishes once`() = runTest {
        val repository = FakeAuctionRepository(
            anAuction(vehicleId = VehicleA, bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000)))),
        )
        val advance = AdvanceAuctions(repository, bus, clock)

        advance()
        clock.advanceBy(Duration.ofMinutes(1))
        advance()

        assertEquals(1, bus.published.size)
    }

    @Test
    fun `LIFE-07 ending soon uses a one hour window`() = runTest {
        val auction = anAuction(vehicleId = VehicleA, milestones = setOf(Milestone.Started))
        val repository = FakeAuctionRepository(auction)
        clock.now = auction.schedule.endsAt - Duration.ofHours(1)

        AdvanceAuctions(repository, bus, clock)()

        assertEquals(listOf(AuctionEndingSoon(VehicleA)), bus.published)
    }
}
