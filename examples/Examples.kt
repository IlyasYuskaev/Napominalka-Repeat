import io.github.ilyasyuskaev.repeat.RepeatSchedule
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

// After delivery, schedule the next alarm without repeating the current one.
fun nextAlarm(anchor: LocalDateTime, delivered: Instant, zone: ZoneId): Instant? =
    RepeatSchedule.onDays(1, 3, 5)
        .dateAtOrAfter(anchor, delivered.toEpochMilli() + 1, zone)
        ?.atZone(zone)?.toInstant()

// On restart, show only the latest overdue occurrence. Persist the returned
// instant as lastHandled after the notification has been delivered.
fun catchUp(anchor: LocalDateTime, now: Instant, lastHandled: Instant?, zone: ZoneId): Instant? =
    RepeatSchedule.every(3).latestDate(anchor, now.toEpochMilli(), zone)
        ?.atZone(zone)?.toInstant()
        ?.takeIf { lastHandled == null || it > lastHandled }

fun main() {
    val zone = ZoneId.of("Europe/Berlin")
    val start = LocalDateTime.parse("2026-03-27T09:00")
    val friday = start.atZone(zone).toInstant()
    val next = nextAlarm(start, friday, zone)
    check(next == Instant.parse("2026-03-30T07:00:00Z"))
    println("Next alarm: $next")

    val restart = Instant.parse("2026-04-03T11:00:00Z")
    val missed = catchUp(start, restart, friday, zone)
    check(missed == Instant.parse("2026-04-02T07:00:00Z"))
    check(catchUp(start, restart, missed, zone) == null)
    check(catchUp(start, friday.minusSeconds(1), null, zone) == null)
    println("Catch-up: $missed (no duplicate on restart)")
}
