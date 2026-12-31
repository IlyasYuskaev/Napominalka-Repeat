# RepeatSchedule API

[Source](src/main/kotlin/RepeatSchedule.kt) · [Runnable examples](examples/Examples.kt) · [Tests](src/test/kotlin/Check.kt)

Use `io.github.ilyasyuskaev.repeat.RepeatSchedule` to calculate local reminder times. The caller stores the schedule, chooses a time zone and delivers notifications.

## Choose a rule

| Kotlin factory | Occurrences |
| --- | --- |
| `RepeatSchedule.daily()` | Every day from the start date |
| `RepeatSchedule.weekdays()` | Monday through Friday, including holidays |
| `RepeatSchedule.weekly()` | The weekday of the start date |
| `RepeatSchedule.onDays(2, 4)` | Tuesday and Thursday. Supply one or more ISO weekdays from 1 (Monday) to 7 (Sunday). Duplicates are ignored. |
| `RepeatSchedule.every(3)` | Every third calendar day, counting the start date as day zero. Accepts 1 through 365. |
| `RepeatSchedule.monthly()` | The original day number, clamped to the last available date in short months |
| `RepeatSchedule.lastDayOfMonth()` | The final date of each month, starting in the anchor month |

Invalid weekday lists and out-of-range intervals throw `IllegalArgumentException`. The read-only `kind` property identifies the rule family. Persist the factory arguments as well as the anchor and zone to reconstruct the schedule.

## Find an occurrence

Both methods take an `anchor: LocalDateTime`, a search instant `time: Long` in Unix milliseconds and a `zone: ZoneId`. They return `LocalDateTime?`. Use the original anchor on each call. Its date sets the earliest possible occurrence and its time sets the local reminder time.

- `dateAtOrAfter(anchor, time, zone)` searches forward, including the exact instant. It returns `null` if no occurrence is found through year 9999.
- `latestDate(anchor, time, zone)` searches backward, including the exact instant. It returns `null` before the first occurrence.

To advance beyond a delivered reminder, search from one millisecond after its instant. Convert the result using `result?.atZone(zone)?.toInstant()`. Java shifts a local time in a daylight saving gap forward by the gap length and chooses the earlier offset during an overlap.

## Monthly billing example

A bill due on the 30th falls on February 28 in 2026. Its March due date depends on which rule you choose.

```kotlin
import io.github.ilyasyuskaev.repeat.RepeatSchedule
import java.time.LocalDateTime
import java.time.ZoneId

fun main() {
    val zone = ZoneId.of("Europe/Berlin")
    val anchor = LocalDateTime.parse("2026-01-30T09:00")
    val march = LocalDateTime.parse("2026-03-01T00:00")
        .atZone(zone).toInstant().toEpochMilli()

    println(RepeatSchedule.monthly().dateAtOrAfter(anchor, march, zone))
    // 2026-03-30T09:00
    println(RepeatSchedule.lastDayOfMonth().dateAtOrAfter(anchor, march, zone))
    // 2026-03-31T09:00
}
```

A February occurrence is a result of the January rule. Replacing the anchor with February 28 would move future monthly reminders to the 28th.
