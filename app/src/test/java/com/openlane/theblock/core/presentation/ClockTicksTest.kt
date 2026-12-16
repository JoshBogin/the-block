package com.openlane.theblock.core.presentation

import com.openlane.theblock.builders.T0
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class ClockTicksTest {

    private val now = T0.plusMillis(20_250)

    @Test
    fun `TICK-01 ticks on the next whole minute with no deadline close`() {
        assertEquals(39_750, millisToNextTick(now, listOf(T0 + Duration.ofHours(2))))
    }

    @Test
    fun `TICK-02 ticks every second within 5 minutes of a deadline`() {
        assertEquals(750, millisToNextTick(now, listOf(T0 + Duration.ofMinutes(4))))
    }

    @Test
    fun `TICK-03 wakes when a deadline enters the countdown`() {
        val deadline = T0 + Duration.ofMinutes(5).plusSeconds(30)

        assertEquals(9_750, millisToNextTick(now, listOf(deadline)))
    }

    @Test
    fun `TICK-04 keeps ticking each second just past a deadline, then goes back to minutes`() {
        assertEquals(750, millisToNextTick(now, listOf(now - Duration.ofMillis(500))))
        assertEquals(39_750, millisToNextTick(now, listOf(now - Duration.ofSeconds(2))))
    }
}
