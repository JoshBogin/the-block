package com.openlane.theblock.app.track.domain

import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToggleWatchTest {

    private val watchlists = FakeWatchlistRepository()
    private val toggle = ToggleWatch(watchlists, FakeVehicleRepository(aVehicle(id = VehicleA)), FakeClock(T0))

    @Test
    fun `WATCH-01 toggle saves the vehicle to the buyer's watchlist`() = runTest {
        assertTrue(toggle(TheBuyer, VehicleA))

        assertEquals(setOf(VehicleA), watchlists.get(TheBuyer).vehicleIds)
    }

    @Test
    fun `WATCH-02 toggling again removes it`() = runTest {
        toggle(TheBuyer, VehicleA)
        toggle(TheBuyer, VehicleA)

        assertEquals(0, watchlists.get(TheBuyer).count)
    }

    @Test
    fun `WATCH-07 watchlists are per buyer`() = runTest {
        toggle(TheBuyer, VehicleA)

        assertEquals(0, watchlists.get(OtherBuyer).count)
    }

    @Test
    fun `WATCH-08 unknown vehicle is ignored`() = runTest {
        assertFalse(toggle(TheBuyer, VehicleId("not-in-inventory")))

        assertEquals(0, watchlists.get(TheBuyer).count)
    }
}
