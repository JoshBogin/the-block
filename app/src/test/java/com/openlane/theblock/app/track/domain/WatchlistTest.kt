package com.openlane.theblock.app.track.domain

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchlistTest {

    private val empty = Watchlist(TheBuyer)

    @Test
    fun `WATCH-01 toggle adds a vehicle`() {
        val watchlist = empty.toggle(VehicleA, T0)

        assertEquals(setOf(VehicleA), watchlist.vehicleIds)
        assertEquals(1, watchlist.count)
    }

    @Test
    fun `WATCH-02 toggle removes a watched vehicle`() {
        val watchlist = empty.toggle(VehicleA, T0).toggle(VehicleA, T0)

        assertTrue(watchlist.vehicleIds.isEmpty())
        assertEquals(0, watchlist.count)
    }

    @Test
    fun `WATCH-03 adding twice keeps one entry`() {
        val watchlist = empty.add(VehicleA, T0).add(VehicleA, T0)

        assertEquals(1, watchlist.count)
    }

    @Test
    fun `WATCH-05 contains reports watched vehicles only`() {
        val watchlist = empty.add(VehicleA, T0)

        assertTrue(VehicleA in watchlist)
        assertFalse(VehicleB in watchlist)
    }

    @Test
    fun `WATCH-12 records when a vehicle was first added`() {
        val later = T0.plusSeconds(60)
        val watchlist = empty.add(VehicleA, T0).add(VehicleA, later).add(VehicleB, later)

        assertEquals(mapOf(VehicleA to T0, VehicleB to later), watchlist.addedAt)
    }
}
