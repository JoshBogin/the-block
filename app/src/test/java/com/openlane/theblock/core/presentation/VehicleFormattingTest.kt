package com.openlane.theblock.core.presentation

import com.openlane.theblock.core.domain.Money
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class VehicleFormattingTest {

    @Test
    fun `money has a dollar sign, separators and no cents`() {
        assertEquals("$21,000", Money(21_000).format())
    }

    @Test
    fun `km uses separators`() {
        assertEquals("126,793 km", formatKm(126_793))
    }

    @Test
    fun `durations show the two largest units`() {
        assertEquals("1d 4h", Duration.ofHours(28).compact())
        assertEquals("2d", Duration.ofDays(2).compact())
        assertEquals("5h 02m", Duration.ofMinutes(302).compact())
        assertEquals("19h", Duration.ofHours(19).compact())
        assertEquals("45m", Duration.ofMinutes(45).compact())
    }

    @Test
    fun `durations under 5 minutes count down in seconds`() {
        assertEquals("5m", Duration.ofMinutes(5).compact())
        assertEquals("4:59", Duration.ofSeconds(299).compact())
        assertEquals("0:20", Duration.ofSeconds(20).compact())
        assertEquals("0:00", Duration.ofSeconds(-5).compact())
    }

    @Test
    fun `short dates use the given zone`() {
        val instant = Instant.parse("2026-12-12T03:00:00Z")

        assertEquals("Dec 12", instant.shortDate(ZoneId.of("UTC")))
        assertEquals("Dec 11", instant.shortDate(ZoneId.of("America/Toronto")))
    }
}
