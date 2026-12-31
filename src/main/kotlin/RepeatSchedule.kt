package io.github.ilyasyuskaev.repeat

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Calendar schedule interpreted in the supplied time zone. */
@ConsistentCopyVisibility
data class RepeatSchedule private constructor(val kind: String, private val days: List<Int>) {
    private val intervalDays get() = days.single().toLong()

    fun dateAtOrAfter(anchor: LocalDateTime, time: Long, zone: ZoneId): LocalDateTime? {
        val threshold = Instant.ofEpochMilli(time).atZone(zone).toLocalDate()
        var date = maxOf(anchor.toLocalDate(), threshold)
        while (date.year <= 9999) {
            val candidate = date.atTime(anchor.toLocalTime())
            if (allows(date, anchor) && candidate.atZone(zone).toInstant().toEpochMilli() >= time) return candidate
            date = date.plusDays(1)
        }
        return null
    }

    fun latestDate(anchor: LocalDateTime, time: Long, zone: ZoneId): LocalDateTime? {
        var date = Instant.ofEpochMilli(time).atZone(zone).toLocalDate()
        while (date >= anchor.toLocalDate()) {
            val candidate = date.atTime(anchor.toLocalTime())
            if (allows(date, anchor) && candidate.atZone(zone).toInstant().toEpochMilli() <= time) return candidate
            date = date.minusDays(1)
        }
        return null
    }

    private fun allows(date: LocalDate, anchor: LocalDateTime): Boolean = when (kind) {
        "weekdays" -> date.dayOfWeek.value <= 5
        "weekly" -> date.dayOfWeek == anchor.dayOfWeek
        "custom" -> date.dayOfWeek.value in days
        "interval" -> ChronoUnit.DAYS.between(anchor.toLocalDate(), date) % intervalDays == 0L
        "daily" -> true
        else -> error("Invalid rule")
    }

    companion object {
        fun daily() = RepeatSchedule("daily", emptyList())
        fun weekdays() = RepeatSchedule("weekdays", emptyList())
        fun weekly() = RepeatSchedule("weekly", emptyList())

        /** ISO weekdays, Monday = 1 through Sunday = 7. */
        fun onDays(vararg days: Int): RepeatSchedule {
            require(days.isNotEmpty() && days.all { it in 1..7 })
            return RepeatSchedule("custom", days.distinct().sorted())
        }

        /** Count calendar dates from the original anchor, even across DST. */
        fun every(days: Int): RepeatSchedule {
            require(days in 1..365)
            return RepeatSchedule("interval", listOf(days))
        }
    }
}
