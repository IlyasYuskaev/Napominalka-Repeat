<div align="center">

# Napominalka · Repeat

[![Calendar tests](https://github.com/IlyasYuskaev/Napominalka-Repeat/actions/workflows/check.yml/badge.svg)](https://github.com/IlyasYuskaev/Napominalka-Repeat/actions/workflows/check.yml)
[![Android demo](https://github.com/IlyasYuskaev/Napominalka-Repeat/actions/workflows/android.yml/badge.svg)](https://github.com/IlyasYuskaev/Napominalka-Repeat/actions/workflows/android.yml)
[![Release](https://img.shields.io/github/v/release/IlyasYuskaev/Napominalka-Repeat)](https://github.com/IlyasYuskaev/Napominalka-Repeat/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-08766b)](LICENSE)

**[Try the reminder demo](https://ilyasyuskaev.github.io/Napominalka-Repeat/app.html) · [Try the calendar](https://ilyasyuskaev.github.io/Napominalka-Repeat/) · [Android demo](demo/) · [API reference](API.md) · [Changelog](CHANGELOG.md) · [Contribute](CONTRIBUTING.md)**

**Calendar-based reminders for Kotlin/JVM**

Find the next or previous occurrence in local time, even when the clocks change.

[Quick start](#quick-start) · [Examples](#integration-examples) · [RuStore](#android-app-on-rustore) · [Rules](#rules) · [Time zones](#time-zones) · [Tests](#tests)

<img src="images/photo-reminders.png" width="32%" alt="Adding a shopping list photo and seeing it when the alarm rings"> <img src="images/all-reminders.png" width="32%" alt="Active and completed reminders"> <img src="images/bullfinches.png" width="32%" alt="Bullfinch themes for day and night">

*English adaptations of the original Napominalka RuStore gallery.*

</div>

Explore the reminder list, create a reminder and switch themes in the [browser preview](https://ilyasyuskaev.github.io/Napominalka-Repeat/app.html) or the [Android demo](demo/). Both recreate the interface independently using sample data. They do not schedule alerts. The original app remains closed source.

## Quick start

### Install with Gradle

Use JDK 21 and Kotlin 2.2.21. Version 1.1.0 is available from [Maven Central](https://central.sonatype.com/artifact/io.github.ilyasyuskaev/napominalka-repeat/1.1.0).

```kotlin
repositories {
    mavenCentral()
}
dependencies {
    implementation("io.github.ilyasyuskaev:napominalka-repeat:1.1.0")
}
```

For a source-only integration, follow the instructions below. The Android demo compiles the same Kotlin file directly.

### First reminder

Repeat is the scheduling logic from Napominalka, packaged as a standalone Kotlin file.
Copy [RepeatSchedule.kt](src/main/kotlin/RepeatSchedule.kt) into a Kotlin 2.2.21 project with `java.time` support.
Your app handles notifications, storage and the user interface.

Suppose a reminder runs at 09:00 every weekday in Berlin. At 09:01 on Friday, when is it due next?

```kotlin
import io.github.ilyasyuskaev.repeat.RepeatSchedule
import java.time.LocalDateTime
import java.time.ZoneId

fun main() {
    val zone = ZoneId.of("Europe/Berlin")
    val start = LocalDateTime.parse("2026-03-27T09:00")
    val now = start.plusMinutes(1).atZone(zone).toInstant().toEpochMilli()
    val rule = RepeatSchedule.weekdays()

    println(rule.dateAtOrAfter(start, now, zone)) // 2026-03-30T09:00
    println(rule.latestDate(start, now, zone))    // 2026-03-27T09:00
}
```

Daylight saving time starts that weekend. The next reminder still falls at 09:00 on Monday because the rule counts calendar days.

## Integration examples

[Run both examples](examples/Examples.kt) with `gradle runExamples` on JDK 21. Each function returns a UTC instant that your app can pass to its notification scheduler.

| When to call | Function | Expected result in Berlin |
| --- | --- | --- |
| After a Monday, Wednesday or Friday alarm fires | `nextAlarm` | Friday, March 27, 2026 at 09:00 leads to Monday at 09:00, even across the spring clock change. |
| When the app restarts after several missed alarms | `catchUp` | An every-third-day reminder starting March 27 returns April 2 on April 3. A second restart returns `null` after you save the handled instant. |

The search includes the supplied millisecond. Advance by one millisecond after delivery to avoid scheduling the same alarm again. Keep the original anchor when restoring a schedule.

## Android app on RuStore

[Napominalka on RuStore](https://www.rustore.ru/catalog/app/ru.ilyas.napominalka) · Public listing checked December 31, 2026

| Downloads (store range) | Average rating | Ratings |
| --- | --- | --- |
| Up to 1,000 | 5.0 / 5 | 5 |

These figures describe the Android app. RuStore reports a download range. The figures do not measure adoption of the standalone Kotlin module.

## Rules

| Factory | Schedule |
| --- | --- |
| `monthly()` | Original day, clamped to the last available date in shorter months |
| `lastDayOfMonth()` | Final calendar date of each month |
| `daily()` | Every calendar day |
| `weekdays()` | Monday through Friday, including public holidays |
| `weekly()` | The same weekday as the start date |
| `onDays(1, 3, 5)` | Monday, Wednesday and Friday. ISO weekdays run from 1 (Monday) to 7 (Sunday). |
| `every(3)` | Every third calendar day from the start date. Valid intervals range from 1 to 365 days. |

Keep the original start date as the anchor for every search. Pass the search instant in Unix milliseconds and provide an explicit time zone.

- `dateAtOrAfter` finds the first matching occurrence at or after the search instant, through year 9999.
- `latestDate` finds the last matching occurrence at or before the search instant, back to the anchor.

Both methods include an exact match and return `null` if no occurrence falls within the search range.

## Time zones

The result is a local date and time. Use `result?.atZone(zone)?.toInstant()` to obtain the instant for notification delivery.
If the local time falls in a daylight saving gap, Java shifts it forward by the length of the gap. If the clock repeats an hour, Java uses the earlier offset.

## Tests

Run the [25 checks](src/test/kotlin/Check.kt) from the repository root with JDK 21 and Gradle 8.14.3.

```sh
gradle check
```

The checks cover inclusive boundaries, weekday selection, intervals, leap days, daylight saving time and invalid inputs.

## License

The [MIT license](LICENSE) covers the scheduling module, documentation, build scripts, examples, demo, playground and tests.
The Android app, artwork and images remain proprietary. The images illustrate how the app uses reminders.
