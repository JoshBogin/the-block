package com.openlane.theblock.app.track.domain

import app.cash.turbine.test
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveWatchlistTest {

    private val watchlists = FakeWatchlistRepository()
    private val toggle = ToggleWatch(watchlists, FakeVehicleRepository(aVehicle(id = VehicleA), aVehicle(id = VehicleB)), FakeClock(T0))

    @Test
    fun `WATCH-04 count follows each toggle`() = runTest {
        ObserveWatchlist(watchlists)(TheBuyer).test {
            assertEquals(0, awaitItem().count)
            toggle(TheBuyer, VehicleA)
            assertEquals(1, awaitItem().count)
            toggle(TheBuyer, VehicleB)
            assertEquals(2, awaitItem().count)
            toggle(TheBuyer, VehicleA)
            assertEquals(1, awaitItem().count)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `WATCH-05 IsWatched emits true for watched and false for others`() = runTest {
        toggle(TheBuyer, VehicleA)
        val isWatched = IsWatched(watchlists)

        isWatched(TheBuyer, VehicleA).test {
            assertEquals(true, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        isWatched(TheBuyer, VehicleB).test {
            assertEquals(false, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
