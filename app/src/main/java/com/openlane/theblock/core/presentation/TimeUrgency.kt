package com.openlane.theblock.core.presentation

import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.openlane.theblock.ui.theme.LocalExtendedColors
import com.openlane.theblock.ui.theme.OpenlaneBlue
import com.openlane.theblock.ui.theme.PillAmber
import com.openlane.theblock.ui.theme.PillBlue
import com.openlane.theblock.ui.theme.PillRed
import java.time.Duration
import java.time.Instant
import kotlin.time.toKotlinDuration
import kotlinx.coroutines.delay

enum class TimeUrgency { Normal, Soon, Closing, Final }

fun timeUrgency(remaining: Duration): TimeUrgency = when {
    remaining < FinalWithin -> TimeUrgency.Final
    remaining < SecondsCountdown -> TimeUrgency.Closing
    remaining < SoonWithin -> TimeUrgency.Soon
    else -> TimeUrgency.Normal
}

@Composable
fun TimeUrgency.textColor(normal: Color): Color = when (this) {
    TimeUrgency.Normal -> normal
    TimeUrgency.Soon -> LocalExtendedColors.current.link
    TimeUrgency.Closing -> LocalExtendedColors.current.warning
    TimeUrgency.Final -> colorScheme.error
}

val TimeUrgency.pillColor: Color
    get() = when (this) {
        TimeUrgency.Normal -> PillBlue
        TimeUrgency.Soon -> OpenlaneBlue
        TimeUrgency.Closing -> PillAmber
        TimeUrgency.Final -> PillRed
    }

// True for a few seconds after a late bid added time. Times itself, since `now` only ticks each
// minute outside the countdown.
@Composable
fun rememberRecentlyExtended(lastExtendedAt: Instant?, now: Instant): Boolean {
    val shownFor = lastExtendedAt?.let { ExtendedTagFor - Duration.between(it, now).coerceAtLeast(Duration.ZERO) }
    var recent by remember(lastExtendedAt) { mutableStateOf(shownFor != null && shownFor > Duration.ZERO) }
    LaunchedEffect(lastExtendedAt) {
        if (recent && shownFor != null) {
            delay(shownFor.toKotlinDuration())
            recent = false
        }
    }
    return recent
}

private val SoonWithin: Duration = Duration.ofHours(1)
private val FinalWithin: Duration = Duration.ofMinutes(2)
private val ExtendedTagFor: Duration = Duration.ofSeconds(10)
