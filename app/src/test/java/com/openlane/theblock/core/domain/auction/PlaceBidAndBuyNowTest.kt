package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeDomainEventBus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceBidAndBuyNowTest {

    private val clock = FakeClock(T0)
    private val bus = FakeDomainEventBus()
    private val repository = FakeAuctionRepository(anAuction(vehicleId = VehicleA, startingBid = Money(20_000), buyNow = Money(30_000)))
    private val placeBid = PlaceBid(repository, bus, clock)
    private val buyNow = BuyNow(repository, bus, clock)

    @Test
    fun `UC-01 an accepted bid is saved and its events are published`() = runTest {
        val outcome = placeBid(VehicleA, TheBuyer, Money(20_000))

        assertTrue(outcome is AuctionOutcome.Accepted)
        assertEquals(TheBuyer, repository.get(VehicleA)!!.highBidder)
        assertEquals((outcome as AuctionOutcome.Accepted).events, bus.published)
        assertEquals(T0, bus.published.filterIsInstance<BidPlaced>().single().bid.placedAt)
    }

    @Test
    fun `UC-02 a rejected bid publishes nothing`() = runTest {
        val outcome = placeBid(VehicleA, TheBuyer, Money(1))

        assertEquals(AuctionOutcome.Rejected(Rejection.BelowMinimum(Money(20_000))), outcome)
        assertTrue(bus.published.isEmpty())
    }

    @Test
    fun `UC-03 bidding on an unknown vehicle is not found`() = runTest {
        val outcome = placeBid(VehicleId("missing"), TheBuyer, Money(20_000))

        assertEquals(AuctionOutcome.Rejected(Rejection.NotFound), outcome)
        assertTrue(bus.published.isEmpty())
    }

    @Test
    fun `UC-04 buy now saves the sale and publishes AuctionWon`() = runTest {
        val outcome = buyNow(VehicleA, TheBuyer)

        assertTrue(outcome is AuctionOutcome.Accepted)
        assertTrue(repository.get(VehicleA)!!.boughtNow)
        assertEquals(listOf(AuctionWon(VehicleA, TheBuyer, Money(30_000))), bus.published)
    }

    @Test
    fun `UC-05 buy now after the end publishes nothing`() = runTest {
        clock.now = repository.get(VehicleA)!!.schedule.endsAt

        val outcome = buyNow(VehicleA, TheBuyer)

        assertEquals(AuctionOutcome.Rejected(Rejection.NotLive), outcome)
        assertTrue(bus.published.isEmpty())
    }
}
