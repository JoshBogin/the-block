package com.openlane.theblock.app.track.domain

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.fakes.FakeWatchlistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UnwatchVehicleTest {

    private val watchlists = FakeWatchlistRepository(Watchlist(TheBuyer, mapOf(VehicleA to T0, VehicleB to T0)))

    @Test
    fun `WATCH-13 unwatch removes only that vehicle`() = runTest {
        UnwatchVehicle(watchlists)(TheBuyer, VehicleA)

        assertEquals(setOf(VehicleB), watchlists.get(TheBuyer).vehicleIds)
    }

    @Test
    fun `WATCH-13 unwatching a vehicle that isn't watched changes nothing`() = runTest {
        UnwatchVehicle(watchlists)(TheBuyer, VehicleA)
        UnwatchVehicle(watchlists)(TheBuyer, VehicleA)

        assertEquals(setOf(VehicleB), watchlists.get(TheBuyer).vehicleIds)
    }
}
