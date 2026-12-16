package com.openlane.theblock.core.presentation

import com.openlane.theblock.core.domain.Money
import java.text.NumberFormat
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val moneyFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale.CANADA).apply {
    maximumFractionDigits = 0
}
private val numberFormat: NumberFormat = NumberFormat.getIntegerInstance(Locale.CANADA)

fun Money.format(): String = moneyFormat.format(dollars)

private val shortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.CANADA)

fun Instant.shortDate(zone: ZoneId = ZoneId.systemDefault()): String = shortDateFormat.format(atZone(zone))

fun formatKm(km: Int): String = "${numberFormat.format(km)} km"

fun Duration.compact(): String {
    if (this < SecondsCountdown) {
        val total = seconds.coerceAtLeast(0)
        return "%d:%02d".format(total / 60, total % 60)
    }
    val total = toMinutes().coerceAtLeast(0)
    val days = total / (24 * 60)
    val hours = (total / 60) % 24
    val minutes = total % 60
    return when {
        days > 0 -> if (hours > 0) "${days}d ${hours}h" else "${days}d"
        hours > 0 -> if (minutes > 0) "${hours}h ${"%02d".format(minutes)}m" else "${hours}h"
        else -> "${minutes.coerceAtLeast(1)}m"
    }
}
