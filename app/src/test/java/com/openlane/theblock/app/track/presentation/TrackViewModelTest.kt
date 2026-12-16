package com.openlane.theblock.app.track.presentation

import app.cash.turbine.test
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.track.domain.ObserveTrackedVehicles
import com.openlane.theblock.app.track.domain.TrackedVehicle
import com.openlane.theblock.app.track.domain.UnwatchVehicle
import com.openlane.theblock.app.track.domain.Watchlist
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeSessionRepository
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import com.openlane.theblock.rules.MainDispatcherRule
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TrackViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val mazda = VehicleId("mazda")
    private val ram = VehicleId("ram")
    private val explorer = VehicleId("explorer")

    private val clock = FakeClock(T0)
    private val vehicles = FakeVehicleRepository(
        aVehicle(id = mazda, make = "Mazda", model = "CX-5"),
        aVehicle(id = ram, make = "Ram", model = "1500"),
        aVehicle(id = explorer, make = "Ford", model = "Explorer"),
    )
    private val watchlists = FakeWatchlistRepository(
        Watchlist(
            TheBuyer,
            mapOf(
                mazda to T0 - Duration.ofHours(3),
                ram to T0 - Duration.ofHours(1),
                explorer to T0 - Duration.ofHours(2),
            ),
        ),
    )
    private val auctions = FakeAuctionRepository(
        live(mazda, endsIn = Duration.ofHours(2), startingBid = 21_000),
        live(ram, endsIn = Duration.ofHours(8), startingBid = 34_000),
        anAuction(
            vehicleId = explorer,
            schedule = AuctionSchedule(T0 - Duration.ofHours(25), T0 - Duration.ofHours(1)),
            bids = listOf(aBid(amount = Money(33_500))),
        ),
    )

    private val viewModel = TrackViewModel(
        observeTrackedVehicles = ObserveTrackedVehicles(watchlists, vehicles, auctions, clock),
        observeCurrentBuyer = ObserveCurrentBuyer(FakeSessionRepository(Buyer(TheBuyer, "Josh"))),
        unwatchVehicle = UnwatchVehicle(watchlists),
        clock = clock,
    )

    @Test
    fun `VM-TRACK-02 available tab lists open lots, most recently added first`() = runTest {
        viewModel.vehicles.test {
            assertEquals(listOf(ram, mazda), (awaitItem() ?: awaitItem())!!.ids())
        }
    }

    @Test
    fun `VM-TRACK-03 sold tab lists ended lots and counts both tabs`() = runTest {
        viewModel.onTabSelect(TrackTab.Sold)

        viewModel.vehicles.test {
            assertEquals(listOf(explorer), (awaitItem() ?: awaitItem())!!.ids())
        }
        viewModel.counts.test {
            var counts = awaitItem()
            if (counts == TrackCounts()) counts = awaitItem()
            assertEquals(TrackCounts(available = 2, sold = 1), counts)
        }
    }

    @Test
    fun `VM-TRACK-04 sort and search narrow the list`() = runTest {
        viewModel.vehicles.test {
            assertEquals(listOf(ram, mazda), (awaitItem() ?: awaitItem())!!.ids())

            viewModel.onSortSelect(TrackSort.PriceLowToHigh)
            assertEquals(listOf(mazda, ram), awaitItem()!!.ids())

            viewModel.onQueryChange("ram")
            assertEquals(listOf(ram), awaitItem()!!.ids())
        }
    }

    @Test
    fun `VM-TRACK-05 untracking removes the car`() = runTest {
        viewModel.vehicles.test {
            assertEquals(listOf(ram, mazda), (awaitItem() ?: awaitItem())!!.ids())

            viewModel.onUntrack(ram)

            assertEquals(listOf(mazda), awaitItem()!!.ids())
        }
    }

    @Test
    fun `untracking twice keeps the car removed`() = runTest {
        viewModel.vehicles.test {
            assertEquals(listOf(ram, mazda), (awaitItem() ?: awaitItem())!!.ids())

            viewModel.onUntrack(ram)
            viewModel.onUntrack(ram)

            assertEquals(listOf(mazda), awaitItem()!!.ids())
            expectNoEvents()
        }
    }

    private fun List<TrackedVehicle>.ids() = map { it.summary.vehicle.id }

    private fun live(id: VehicleId, endsIn: Duration, startingBid: Long) = anAuction(
        vehicleId = id,
        schedule = AuctionSchedule(T0 + endsIn - AuctionSchedule.Length, T0 + endsIn),
        startingBid = Money(startingBid),
    )
}
