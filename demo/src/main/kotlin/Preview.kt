package io.github.ilyasyuskaev.repeat.demo

import io.github.ilyasyuskaev.repeat.RepeatSchedule
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

internal val rules = linkedMapOf(
    "Weekdays" to RepeatSchedule.weekdays(),
    "Every day" to RepeatSchedule.daily(),
    "Mon / Wed / Fri" to RepeatSchedule.onDays(1, 3, 5),
    "Every 3 days" to RepeatSchedule.every(3),
    "Weekly" to RepeatSchedule.weekly(),
    "Monthly" to RepeatSchedule.monthly(),
    "Last day of month" to RepeatSchedule.lastDayOfMonth()
)

internal fun occurrences(anchor: LocalDateTime, zone: ZoneId, rule: RepeatSchedule): List<ZonedDateTime> {
    var cursor = anchor.atZone(zone).toInstant().toEpochMilli()
    return buildList {
        repeat(5) {
            val next = rule.dateAtOrAfter(anchor, cursor, zone)?.atZone(zone) ?: return@buildList
            add(next)
            cursor = next.toInstant().toEpochMilli() + 1
        }
    }
}
