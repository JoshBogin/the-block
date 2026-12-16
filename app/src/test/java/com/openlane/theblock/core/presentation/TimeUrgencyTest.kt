package com.openlane.theblock.core.presentation

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUrgencyTest {

    @Test
    fun `TICK-05 urgency steps at 1 hour, 5 minutes and 2 minutes`() {
        assertEquals(TimeUrgency.Normal, timeUrgency(Duration.ofHours(1)))
        assertEquals(TimeUrgency.Soon, timeUrgency(Duration.ofMinutes(59)))
        assertEquals(TimeUrgency.Soon, timeUrgency(Duration.ofMinutes(5)))
        assertEquals(TimeUrgency.Closing, timeUrgency(Duration.ofSeconds(299)))
        assertEquals(TimeUrgency.Closing, timeUrgency(Duration.ofMinutes(2)))
        assertEquals(TimeUrgency.Final, timeUrgency(Duration.ofSeconds(119)))
    }
}
