import io.github.ilyasyuskaev.repeat.RepeatSchedule
import java.time.LocalDateTime
import java.time.ZoneId

class ScheduleTest {
    @org.junit.Test fun calendarChecks() = verifyCalendar()
}

fun verifyCalendar() {
    val zone = ZoneId.of("Europe/Berlin")
    fun dt(day: String) = LocalDateTime.parse(day + "T09:00")
    fun ms(day: String) = dt(day).atZone(zone).toInstant().toEpochMilli()
    val friday = dt("2026-03-27")
    val rule = RepeatSchedule.weekdays()
    check(rule.dateAtOrAfter(friday, ms("2026-03-27"), zone) == friday)
    check(rule.dateAtOrAfter(friday, ms("2026-03-27") + 1, zone) == dt("2026-03-30"))
    check(rule.latestDate(friday, ms("2026-03-29"), zone) == friday)
    check(rule.latestDate(friday, ms("2026-03-27") - 1, zone) == null)
    check(RepeatSchedule.daily().dateAtOrAfter(dt("2024-02-28"), ms("2024-02-28")+1, zone) == dt("2024-02-29"))
    check(RepeatSchedule.weekly().dateAtOrAfter(friday, ms("2026-03-29"), zone) == dt("2026-04-03"))
    check(RepeatSchedule.onDays(1, 3, 3).dateAtOrAfter(friday, ms("2026-03-31"), zone) == dt("2026-04-01"))
    check(RepeatSchedule.every(3).dateAtOrAfter(friday, ms("2026-03-28"), zone) == dt("2026-03-30"))
    check(RepeatSchedule.every(3).latestDate(friday, ms("2026-04-01"), zone) == dt("2026-03-30"))
    check(runCatching { RepeatSchedule.onDays() }.isFailure)
    check(runCatching { RepeatSchedule.onDays(8) }.isFailure)
    check(runCatching { RepeatSchedule.every(0) }.isFailure)
    check(runCatching { RepeatSchedule.every(366) }.isFailure)

    val monthly = RepeatSchedule.monthly()
    val january = dt("2026-01-30")
    check(monthly.dateAtOrAfter(january, ms("2026-01-30") + 1, zone) == dt("2026-02-28"))
    check(monthly.dateAtOrAfter(january, ms("2026-02-28") + 1, zone) == dt("2026-03-30"))
    check(monthly.latestDate(january, ms("2026-03-30") - 1, zone) == dt("2026-02-28"))
    check(monthly.latestDate(january, ms("2026-02-28"), zone) == dt("2026-02-28"))
    check(monthly.dateAtOrAfter(dt("2024-01-31"), ms("2024-02-01"), zone) == dt("2024-02-29"))
    check(monthly.dateAtOrAfter(dt("2026-12-31"), ms("2027-01-01"), zone) == dt("2027-01-31"))

    val end = RepeatSchedule.lastDayOfMonth()
    check(end.latestDate(january, ms("2026-01-31") - 1, zone) == null)
    check(end.dateAtOrAfter(january, ms("2025-12-31"), zone) == dt("2026-01-31"))
    check(end.dateAtOrAfter(january, ms("2026-02-28") + 1, zone) == dt("2026-03-31"))
    check(end.latestDate(january, ms("2026-05-01"), zone) == dt("2026-04-30"))
    check(end.dateAtOrAfter(dt("2024-02-29"), ms("2024-02-29"), zone) == dt("2024-02-29"))
    check(end.dateAtOrAfter(january, ms("9999-12-31") + 1, zone) == null)
    println("25 checks passed")
}
