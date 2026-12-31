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

## Maintainer release checklist

Use a clean checkout of the reviewed commit. Run `gradle clean check publish` to create a local Maven repository under `build/stage`. GitHub Pages serves the public Maven directory after the main branch checks pass.

For Maven Central, verify ownership of `io.github.ilyasyuskaev` in the [Central Portal](https://central.sonatype.com/). Use a local GnuPG signing key with its public key published to a supported keyserver. Run `gradle clean check centralBundle -PcentralSigning=true`. Verify the detached signatures and upload the ZIP in `build/central` through the portal. Review validation results before publishing. Never commit a private key, token or password.
