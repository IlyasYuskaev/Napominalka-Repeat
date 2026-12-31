# Repeat Lab

An offline Android playground for [Napominalka Repeat](../README.md). Pick a start date, wall-clock time, recurrence and time zone to preview five occurrences with their UTC offsets. The first date includes an exact match. The preview can start in the past.

## Run from a checkout

Install JDK 21, Gradle 8.14.3, Android SDK Platform 36 and the Android SDK build tools. Set `ANDROID_HOME` to your SDK directory. From the repository root:

```sh
gradle -p demo assembleDebug
gradle -p demo installDebug
```

The second command requires an Android 8.0 (API 26) or newer emulator or a device authorized for debugging. Launch **Repeat Lab** from the app drawer. The APK is under `demo/build/outputs/apk/debug/`.

## Try these cases

| Start | Rule | Zone | What to look for |
| --- | --- | --- | --- |
| March 27, 2026 at 09:00 | Weekdays | Europe/Berlin | Monday stays at 09:00. The offset moves from GMT+01:00 to GMT+02:00. |
| January 31, 2028 at 08:15 | Monthly | UTC | February 29 is followed by March 31. |
| January 15, 2027 at 12:00 | Last day of month | UTC | January 31 comes first, then February 28. |

Switching zones preserves the local start time. Rotate the screen to check that the selection survives recreation. The demo requests no permissions and does not deliver notifications.

## How it works

The standalone Gradle project includes the [public Kotlin source](../src/main/kotlin/) from the same checkout. [Preview.kt](src/main/kotlin/Preview.kt) keeps the original anchor and moves the inclusive search cursor one millisecond past each result. [MainActivity.kt](src/main/kotlin/MainActivity.kt) renders the results with standard Android views. No private application files are required.
