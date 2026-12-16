package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeDomainEventBus
import com.openlane.theblock.fakes.FakeRivalBidder
import java.time.Duration
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RivalResponderTest {

    private val clock = FakeClock(T0)
    private val bus = FakeDomainEventBus()
    private val buyerBid = aBid(bidder = TheBuyer, amount = Money(21_000))
    private val repository = FakeAuctionRepository(anAuction(bids = listOf(buyerBid)))
    private val rival = FakeRivalBidder(delay = Duration.ofSeconds(3))
    private val responder = RivalResponder(repository, rival, PlaceBid(repository, bus, clock), clock)

    @Test
    fun `OUT-01 rival outbids the buyer through PlaceBid`() = runTest {
        responder.onBidPlaced(BidPlaced(VehicleA, buyerBid))

        val auction = repository.get(VehicleA)!!
        assertEquals(BuyerId.Rival, auction.highBidder)
        assertEquals(Money(21_250), auction.currentBid)
        assertEquals(listOf(Outbid(VehicleA, TheBuyer, auction.bids.last().id)), bus.published.filterIsInstance<Outbid>())
    }

    @Test
    fun `OUT-04 rival ignores bids from simulated bidders`() = runTest {
        responder.onBidPlaced(BidPlaced(VehicleA, aBid(bidder = BuyerId.Rival)))

        assertEquals(TheBuyer, repository.get(VehicleA)!!.highBidder)
        assertTrue(bus.published.isEmpty())
    }

    @Test
    fun `OUT-02 rival does nothing when the bidder declines`() = runTest {
        rival.willBid = false

        responder.onBidPlaced(BidPlaced(VehicleA, buyerBid))

        assertEquals(TheBuyer, repository.get(VehicleA)!!.highBidder)
    }

    @Test
    fun `OUT-06 rival waits for its delay before bidding`() = runTest {
        launch { responder.onBidPlaced(BidPlaced(VehicleA, buyerBid)) }

        advanceTimeBy(2_999)
        runCurrent()
        assertEquals(TheBuyer, repository.get(VehicleA)!!.highBidder)

        advanceTimeBy(2)
        runCurrent()
        assertEquals(BuyerId.Rival, repository.get(VehicleA)!!.highBidder)
    }

    @Test
    fun `OUT-07 buyer re-bids after being outbid and the rival responds again`() = runTest {
        val placeBid = PlaceBid(repository, bus, clock)
        responder.onBidPlaced(BidPlaced(VehicleA, buyerBid))

        val rebid = placeBid(VehicleA, TheBuyer, Money(21_500))
        assertTrue(rebid is AuctionOutcome.Accepted)
        assertEquals(TheBuyer, repository.get(VehicleA)!!.highBidder)

        responder.onBidPlaced(bus.published.filterIsInstance<BidPlaced>().last())

        assertEquals(BuyerId.Rival, repository.get(VehicleA)!!.highBidder)
        assertEquals(Money(21_750), repository.get(VehicleA)!!.currentBid)
        assertEquals(2, bus.published.count { it is Outbid })
    }
}
