package com.openlane.theblock.core.data.auction

import com.openlane.theblock.core.domain.auction.AuctionSchedule
import java.time.Duration
import java.time.Instant
import kotlin.random.Random

/**
 * Puts upcoming and live lots at about the same share, a few ended, and many near a threshold
 * (about to start or about to end) for testing. Feed order picks the slot, so every install matches.
 */
internal fun seedStart(index: Int, count: Int, now: Instant): Instant {
    val position = index.toDouble() / count
    val random = Random(index)
    fun minutes(from: Long, until: Long) = Duration.ofMinutes(random.nextLong(from, until))
    val length = AuctionSchedule.Length
    return when {
        position < 0.10 -> now - length - minutes(60, 24 * 60) // ended 1-24h ago
        position < 0.25 -> now - length + minutes(2, 60) // live, ends within the hour
        position < 0.35 -> now - minutes(1, 30) // live, just started
        position < 0.55 -> now - minutes(30, 23 * 60) // live, mid-auction
        position < 0.70 -> now + minutes(1, 30) // starts within 30 min
        else -> now + minutes(30, 48 * 60) // upcoming later
    }
}
