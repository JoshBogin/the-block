package com.openlane.theblock.core.presentation

import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

fun Clock.minuteTicks(): Flow<Instant> = ticks(flowOf(emptyList()))

// Ticks on each whole minute so "time left" labels stay in step with the wall clock, and on each
// whole second while any deadline is within the seconds countdown (and for a second after it, so the
// label reaches 0:00 and the lot turns over promptly).
@OptIn(ExperimentalCoroutinesApi::class)
fun Clock.ticks(deadlines: Flow<List<Instant>>): Flow<Instant> = deadlines
    .distinctUntilChanged()
    .flatMapLatest { ends ->
        flow {
            while (true) {
                val current = now()
                emit(current)
                delay(millisToNextTick(current, ends))
            }
        }
    }

internal fun millisToNextTick(now: Instant, deadlines: List<Instant>): Long {
    val millis = now.toEpochMilli()
    val toSecond = 1_000 - millis % 1_000
    val toMinute = 60_000 - millis % 60_000
    val countingDown = deadlines.any { !it.isBefore(now.minusSeconds(1)) && Duration.between(now, it) <= SecondsCountdown }
    if (countingDown) return toSecond
    val nextCountdown = deadlines.map { it - SecondsCountdown }.filter { it.isAfter(now) }.minOrNull()
        ?: return toMinute
    return minOf(toMinute, Duration.between(now, nextCountdown).toMillis())
}

val SecondsCountdown: Duration = AuctionSchedule.ExtendWithin
