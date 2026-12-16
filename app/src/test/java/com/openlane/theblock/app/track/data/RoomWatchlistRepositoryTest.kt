package com.openlane.theblock.app.track.data

import app.cash.turbine.test
import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.testing.inMemoryDatabase
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomWatchlistRepositoryTest {

    private val database = inMemoryDatabase()
    private val repository = RoomWatchlistRepository(database.watchlistDao())

    @After
    fun tearDown() = database.close()

    @Test
    fun `WATCH-06 a watched vehicle is still watched by a new repository on the same database`() = runTest {
        repository.add(TheBuyer, VehicleA, T0)

        val reopened = RoomWatchlistRepository(database.watchlistDao())

        assertEquals(mapOf(VehicleA to T0), reopened.get(TheBuyer).addedAt)
    }

    @Test
    fun `WATCH-07 watchlists are stored per buyer`() = runTest {
        repository.add(TheBuyer, VehicleA, T0)

        assertTrue(repository.get(OtherBuyer).vehicleIds.isEmpty())
    }

    @Test
    fun `WATCH-03 adding twice keeps the first entry and its time`() = runTest {
        repository.add(TheBuyer, VehicleA, T0)
        repository.add(TheBuyer, VehicleA, T0 + Duration.ofHours(1))

        assertEquals(mapOf(VehicleA to T0), repository.get(TheBuyer).addedAt)
    }

    @Test
    fun `WATCH-02 remove deletes only that vehicle`() = runTest {
        repository.add(TheBuyer, VehicleA, T0)
        repository.add(TheBuyer, VehicleB, T0)

        repository.remove(TheBuyer, VehicleA)

        assertEquals(setOf(VehicleB), repository.get(TheBuyer).vehicleIds)
    }

    @Test
    fun `WATCH-04 observe emits the count as vehicles are added and removed`() = runTest {
        repository.observe(TheBuyer).test {
            assertEquals(0, awaitItem().count)
            repository.add(TheBuyer, VehicleA, T0)
            assertEquals(1, awaitItem().count)
            repository.remove(TheBuyer, VehicleA)
            assertEquals(0, awaitItem().count)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
