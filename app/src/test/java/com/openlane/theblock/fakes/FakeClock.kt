package com.openlane.theblock.fakes

import com.openlane.theblock.core.domain.Clock
import java.time.Duration
import java.time.Instant

class FakeClock(var now: Instant) : Clock {
    override fun now(): Instant = now

    fun advanceBy(duration: Duration) {
        now += duration
    }
}
