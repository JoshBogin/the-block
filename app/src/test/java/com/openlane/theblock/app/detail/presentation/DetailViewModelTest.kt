package com.openlane.theblock.app.detail.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.openlane.theblock.app.detail.domain.ObserveVehicleDetail
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.track.domain.IsWatched
import com.openlane.theblock.app.track.domain.ToggleWatch
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.BuyNow
import com.openlane.theblock.core.domain.auction.PlaceBid
import com.openlane.theblock.core.domain.auction.Rejection
import com.openlane.theblock.core.presentation.BuyerStanding
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeDomainEventBus
import com.openlane.theblock.fakes.FakeSessionRepository
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import com.openlane.theblock.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FakeClock(T0)
    private val vehicles = FakeVehicleRepository(aVehicle(id = VehicleA))
    private val auctions = FakeAuctionRepository(
        anAuction(vehicleId = VehicleA, startingBid = Money(20_000), buyNow = Money(30_000)),
    )
    private val watchlists = FakeWatchlistRepository()
    private val placeBid = PlaceBid(auctions, FakeDomainEventBus(), clock)

    private val viewModel = DetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf("vehicleId" to VehicleA.value)),
        observeVehicleDetail = ObserveVehicleDetail(vehicles, auctions),
        isWatched = IsWatched(watchlists),
        observeCurrentBuyer = ObserveCurrentBuyer(FakeSessionRepository(Buyer(TheBuyer, "Josh"))),
        toggleWatch = ToggleWatch(watchlists, vehicles, clock),
        placeBid = placeBid,
        buyNow = BuyNow(auctions, FakeDomainEventBus(), clock),
        clock = clock,
    )

    @Test
    fun `detail loads the vehicle and its auction`() = runTest {
        viewModel.detail.test {
            val detail = awaitItem() ?: awaitItem()
            assertEquals(VehicleA, detail!!.vehicle.id)
            assertEquals(Money(20_000), detail.auction.startingBid)
        }
    }

    @Test
    fun `VM-BID-01 a valid bid makes the buyer the high bidder and sets a message`() = runTest {
        viewModel.standing.test {
            assertEquals(BuyerStanding.None, awaitItem())

            viewModel.onPlaceBid(Money(20_000))

            assertEquals(BuyerStanding.Winning, awaitItem())
        }
        assertEquals(DetailMessage.BidPlaced(Money(20_000)), viewModel.message.value)

        viewModel.onMessageShown()
        assertNull(viewModel.message.value)
    }

    @Test
    fun `VM-BID-02 a bid below the minimum sets a rejection message`() = runTest {
        viewModel.onPlaceBid(Money(100))

        assertEquals(DetailMessage.Rejected(Rejection.BelowMinimum(Money(20_000))), viewModel.message.value)
    }

    @Test
    fun `VM-BID-03 a rival bid turns the standing to outbid`() = runTest {
        viewModel.standing.test {
            awaitItem()
            viewModel.onPlaceBid(Money(20_000))
            assertEquals(BuyerStanding.Winning, awaitItem())

            placeBid(VehicleA, BuyerId.Rival, Money(20_250))

            assertEquals(BuyerStanding.Outbid, awaitItem())
        }
    }

    @Test
    fun `VM-BID-05 buy now wins the car and sets a message`() = runTest {
        viewModel.standing.test {
            awaitItem()

            viewModel.onBuyNow()

            assertEquals(BuyerStanding.Won, awaitItem())
        }
        assertEquals(DetailMessage.Purchased, viewModel.message.value)
    }

    @Test
    fun `VM-TRACK-01 toggling watch on detail updates isWatched`() = runTest {
        viewModel.isWatched.test {
            assertEquals(false, awaitItem())

            viewModel.onWatchToggle()

            assertEquals(true, awaitItem())
        }
    }

    @Test
    fun `VM-TRACK-06 adding to the watchlist shows a message but removing does not`() = runTest {
        viewModel.onWatchToggle()
        assertEquals(DetailMessage.Watched, viewModel.message.value)

        viewModel.onMessageShown()
        viewModel.onWatchToggle()
        assertNull(viewModel.message.value)
    }

    @Test
    fun `a second bid while winning is rejected`() = runTest {
        viewModel.onPlaceBid(Money(20_000))
        viewModel.onPlaceBid(Money(21_000))

        assertEquals(DetailMessage.Rejected(Rejection.AlreadyHighBidder), viewModel.message.value)
    }

    @Test
    fun `a bid at buy now is rejected`() = runTest {
        viewModel.onPlaceBid(Money(30_000))

        assertEquals(DetailMessage.Rejected(Rejection.AtOrAboveBuyNow(Money(30_000))), viewModel.message.value)
    }

    @Test
    fun `buy now after the car is sold is rejected`() = runTest {
        viewModel.onBuyNow()
        viewModel.onMessageShown()

        viewModel.onBuyNow()

        assertTrue(viewModel.message.value is DetailMessage.Rejected)
    }
}
