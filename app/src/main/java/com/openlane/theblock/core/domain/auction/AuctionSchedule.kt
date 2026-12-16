package com.openlane.theblock.core.domain.auction

import java.time.Duration
import java.time.Instant

data class AuctionSchedule(val startsAt: Instant, val endsAt: Instant, val lastExtendedAt: Instant? = null) {
    init {
        require(endsAt.isAfter(startsAt))
    }

    fun isUpcoming(now: Instant) = now.isBefore(startsAt)
    fun isLive(now: Instant) = !isUpcoming(now) && now.isBefore(endsAt)
    fun timeRemaining(now: Instant): Duration =
        Duration.between(now, endsAt).coerceAtLeast(Duration.ZERO)

    val isExtended: Boolean get() = lastExtendedAt != null

    fun extendedForBidAt(now: Instant): AuctionSchedule =
        if (timeRemaining(now) < ExtendWithin) copy(endsAt = endsAt.plus(ExtendBy), lastExtendedAt = now) else this

    companion object {
        val Length: Duration = Duration.ofDays(1)
        val ExtendWithin: Duration = Duration.ofMinutes(5)
        val ExtendBy: Duration = Duration.ofMinutes(1)
        fun startingAt(startsAt: Instant) = AuctionSchedule(startsAt, startsAt.plus(Length))
    }
}
