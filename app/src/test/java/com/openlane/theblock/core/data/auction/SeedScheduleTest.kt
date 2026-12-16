package com.openlane.theblock.core.data.auction

import com.openlane.theblock.builders.T0
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedScheduleTest {

    private val count = 200
    private val schedules = (0 until count).map { AuctionSchedule.startingAt(seedStart(it, count, T0)) }

    @Test
    fun `splits lots into 10 percent ended, 45 live and 45 upcoming`() {
        assertEquals(20, schedules.count { !it.isUpcoming(T0) && !it.isLive(T0) })
        assertEquals(90, schedules.count { it.isLive(T0) })
        assertEquals(90, schedules.count { it.isUpcoming(T0) })
    }

    @Test
    fun `puts lots near the start and end thresholds`() {
        val endingWithinHour = schedules.count { it.isLive(T0) && it.timeRemaining(T0) <= Duration.ofHours(1) }
        val startingWithin30 = schedules.count {
            it.isUpcoming(T0) && Duration.between(T0, it.startsAt) <= Duration.ofMinutes(30)
        }
        assertTrue(endingWithinHour >= 30)
        assertTrue(startingWithin30 >= 30)
    }

    @Test
    fun `is the same on every run`() {
        assertEquals(seedStart(7, count, T0), seedStart(7, count, T0))
    }
}
