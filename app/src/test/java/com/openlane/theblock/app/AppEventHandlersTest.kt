package com.openlane.theblock.app

import com.openlane.theblock.app.find.domain.CatalogStatus
import com.openlane.theblock.app.track.domain.WatchOnBid
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.AdvanceAuctions
import com.openlane.theblock.core.domain.auction.AuctionEndingSoon
import com.openlane.theblock.core.domain.auction.AuctionWon
import com.openlane.theblock.core.domain.auction.Milestone
import com.openlane.theblock.core.domain.auction.PlaceBid
import com.openlane.theblock.core.domain.auction.RivalResponder
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeDomainEventBus
import com.openlane.theblock.fakes.FakeRivalBidder
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import java.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppEventHandlersTest {

    private val clock = FakeClock(T0)
    private val bus = FakeDomainEventBus()
    private val vehicles = FakeVehicleRepository()
    private val watchlists = FakeWatchlistRepository()
    private val auctions = FakeAuctionRepository(
        anAuction(
            vehicleId = VehicleA,
            milestones = setOf(Milestone.Started),
            bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))),
        ),
    )
    private val placeBid = PlaceBid(auctions, bus, clock)

    private fun TestScope.startHandlers() = AppEventHandlers(
        scope = backgroundScope,
        eventBus = bus,
        rivalResponder = RivalResponder(auctions, FakeRivalBidder(delay = Duration.ofSeconds(3)), placeBid, clock),
        watchOnBid = WatchOnBid(watchlists),
        advanceAuctions = AdvanceAuctions(auctions, bus, clock),
        vehicles = vehicles,
    ).start()

    @Test
    fun `APP-04 start refreshes the catalog`() = runTest {
        startHandlers()
        runCurrent()

        assertEquals(CatalogStatus.Ready, vehicles.status.value)
    }

    @Test
    fun `APP-05 a buyer bid auto-watches the vehicle and the rival answers after its delay`() = runTest {
        auctions.put(anAuction(vehicleId = VehicleA, milestones = setOf(Milestone.Started)))
        startHandlers()

        placeBid(VehicleA, TheBuyer, Money(20_000))
        runCurrent()

        assertTrue(VehicleA in watchlists.get(TheBuyer))
        assertEquals(TheBuyer, auctions.get(VehicleA)!!.highBidder)

        advanceTimeBy(3.seconds)
        runCurrent()

        assertEquals(BuyerId.Rival, auctions.get(VehicleA)!!.highBidder)
        assertEquals(0, watchlists.get(BuyerId.Rival).count)
    }

    @Test
    fun `APP-06 the ticker advances auctions every 30 seconds`() = runTest {
        clock.now = auctions.get(VehicleA)!!.schedule.endsAt - Duration.ofMinutes(30)
        startHandlers()
        runCurrent()

        assertEquals(listOf(AuctionEndingSoon(VehicleA)), bus.published)

        clock.now = auctions.get(VehicleA)!!.schedule.endsAt
        advanceTimeBy(30.seconds)
        runCurrent()

        assertTrue(bus.published.contains(AuctionWon(VehicleA, TheBuyer, Money(21_000))))
    }
}
