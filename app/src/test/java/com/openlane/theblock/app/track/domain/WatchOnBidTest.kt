package com.openlane.theblock.app.track.domain

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.AdvanceAuctions
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.core.domain.auction.BidPlaced
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeDomainEventBus
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import java.time.Duration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchOnBidTest {

    private val watchlists = FakeWatchlistRepository()
    private val watchOnBid = WatchOnBid(watchlists)

    @Test
    fun `WATCH-09 bidding watches the vehicle`() = runTest {
        watchOnBid.onBidPlaced(BidPlaced(VehicleA, aBid(bidder = TheBuyer)))

        assertEquals(setOf(VehicleA), watchlists.get(TheBuyer).vehicleIds)
    }

    @Test
    fun `WATCH-11 bidding on a watched vehicle keeps one entry`() = runTest {
        watchlists.save(Watchlist(TheBuyer, mapOf(VehicleA to T0)))

        watchOnBid.onBidPlaced(BidPlaced(VehicleA, aBid(bidder = TheBuyer)))

        assertEquals(1, watchlists.get(TheBuyer).count)
    }

    @Test
    fun `WATCH-09 simulated bidders get no watchlist`() = runTest {
        watchOnBid.onBidPlaced(BidPlaced(VehicleA, aBid(bidder = BuyerId.Rival)))

        assertEquals(0, watchlists.get(BuyerId.Rival).count)
    }

    @Test
    fun `WATCH-10 ended lot stays watched`() = runTest {
        watchlists.save(Watchlist(TheBuyer, mapOf(VehicleA to T0)))
        val later = FakeClock(T0 + Duration.ofDays(2))
        val auctions = FakeAuctionRepository(
            anAuction(vehicleId = VehicleA, bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000)))),
        )

        AdvanceAuctions(auctions, FakeDomainEventBus(), later)()

        val tracked = ObserveTrackedVehicles(watchlists, FakeVehicleRepository(aVehicle(id = VehicleA)), auctions, later)(TheBuyer).first()
        assertTrue(tracked.single().summary.status is AuctionStatus.Ended)
    }
}
