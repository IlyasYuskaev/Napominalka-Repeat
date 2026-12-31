# Contributing

Start with [the calendar playground](https://ilyasyuskaev.github.io/Napominalka-Repeat/) and the [API contract](API.md). Use synthetic examples. Keep personal reminders, signing keys, build output and screenshots containing account details out of reports and commits.

## Report a scheduling issue

Include the factory call, original local anchor, IANA time zone, search instant in UTC, expected result and actual result. Say whether you searched forward or backward. For ambiguous times, include the UTC offset you expected.

## Submit a change

1. Fork the repository and create a branch from main.
2. Add a regression check in [Check.kt](src/test/kotlin/Check.kt). Cover both search directions and an exact boundary. Keep checks deterministic.
3. Run `gradle clean check` with JDK 21 and Gradle 8.14.3. For demo changes, follow the [Android guide](demo/README.md).
4. Update the API guide, demo and playground when a rule changes. Open a pull request explaining the calendar behavior and the checks you ran.

Please use English for code, documentation and issues. Contributions to the library, examples and demo are covered by the MIT license. The app gallery remains proprietary.
