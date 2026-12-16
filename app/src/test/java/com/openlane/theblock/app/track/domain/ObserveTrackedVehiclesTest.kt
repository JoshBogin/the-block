package com.openlane.theblock.app.track.domain

import app.cash.turbine.test
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveTrackedVehiclesTest {

    private val watchlists = FakeWatchlistRepository(Watchlist(TheBuyer, mapOf(VehicleA to T0)))
    private val observe = ObserveTrackedVehicles(
        watchlists,
        FakeVehicleRepository(aVehicle(id = VehicleA), aVehicle(id = VehicleB)),
        FakeAuctionRepository(anAuction(vehicleId = VehicleA), anAuction(vehicleId = VehicleB)),
        FakeClock(T0),
    )

    @Test
    fun `TRACK-01 lists only watched vehicles with when they were added`() = runTest {
        observe(TheBuyer).test {
            val tracked = awaitItem().single()
            assertEquals(VehicleA, tracked.summary.vehicle.id)
            assertEquals(T0, tracked.addedAt)
        }
    }

    @Test
    fun `TRACK-02 untracking removes the vehicle`() = runTest {
        observe(TheBuyer).test {
            assertEquals(1, awaitItem().size)

            watchlists.save(Watchlist(TheBuyer))

            assertEquals(emptyList<TrackedVehicle>(), awaitItem())
        }
    }
}
