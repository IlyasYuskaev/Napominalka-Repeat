# Changelog

## 1.1.0

- `monthly()` preserves the original day. January 31 lands on February 28 or 29, then March 31.
- `lastDayOfMonth()` always chooses the final date. A February 28 anchor leads to March 31 even in a non-leap year.
- Try all seven rules in the [calendar playground](https://ilyasyuskaev.github.io/Napominalka-Repeat/) or build [Repeat Lab for Android](demo/).
- Added API documentation, Maven packaging and 12 calendar checks. Existing factory calls are unchanged.

## [1.0.0](https://github.com/IlyasYuskaev/Napominalka-Repeat/releases/tag/v1.0.0) · 2026-12-31

- First standalone Kotlin/JVM release with five recurrence rules, two example integrations and 13 checks.
