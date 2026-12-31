package io.github.ilyasyuskaev.repeat

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Calendar rule for a reminder at a fixed local time.
 *
 * Reuse the original start date as the anchor for every query. Results are local
 * dates and times. Resolve them with the same zone via [LocalDateTime.atZone].
 *
 * @property kind Rule identifier. Use the factory methods to construct a rule.
 */
@ConsistentCopyVisibility
data class RepeatSchedule private constructor(val kind: String, private val days: List<Int>) {
    private val intervalDays get() = days.single().toLong()

    /**
     * First scheduled local time on or after [anchor] whose instant is at least
     * [time] (Unix milliseconds) in [zone]. Returns null beyond year 9999.
     */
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

    /**
     * Last scheduled local time on or after [anchor] whose instant is at most
     * [time] (Unix milliseconds) in [zone]. Returns null before the first match.
     */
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
        "monthly" -> date.dayOfMonth == minOf(anchor.dayOfMonth, date.lengthOfMonth())
        "month_end" -> date.dayOfMonth == date.lengthOfMonth()
        "custom" -> date.dayOfWeek.value in days
        "interval" -> ChronoUnit.DAYS.between(anchor.toLocalDate(), date) % intervalDays == 0L
        "daily" -> true
        else -> error("Invalid rule")
    }

    companion object {
        /** Schedule every calendar day, starting with the anchor. */
        fun daily() = RepeatSchedule("daily", emptyList())

        /** Schedule Monday through Friday, including public holidays. */
        fun weekdays() = RepeatSchedule("weekdays", emptyList())

        /** Schedule the same weekday as the anchor each week. */
        fun weekly() = RepeatSchedule("weekly", emptyList())

        /**
         * Repeat on the anchor's day of the month, using the last day in shorter
         * months. An anchor of January 30 returns to March 30 after February.
         */
        fun monthly() = RepeatSchedule("monthly", emptyList())

        /** Schedule the final calendar day of every month, including the anchor month. */
        fun lastDayOfMonth() = RepeatSchedule("month_end", emptyList())

        /** Select one or more ISO weekdays, Monday = 1 through Sunday = 7. Duplicates are ignored. */
        fun onDays(vararg days: Int): RepeatSchedule {
            require(days.isNotEmpty() && days.all { it in 1..7 })
            return RepeatSchedule("custom", days.distinct().sorted())
        }

        /** Repeat every [days] calendar days (1 to 365) from the original anchor, even across DST. */
        fun every(days: Int): RepeatSchedule {
            require(days in 1..365)
            return RepeatSchedule("interval", listOf(days))
        }
    }
}
