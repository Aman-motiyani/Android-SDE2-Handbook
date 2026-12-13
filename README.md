# Android SDE-2 Machine Coding Handbook

A single study repository for the 20 assignments in the supplied syllabus: Kotlin, Jetpack Compose, MVVM-style state, Coroutines, Flow, Room, Retrofit, and Android platform patterns. This is the first comprehensive study edition, with explicit gaps in production integrations.

## Start studying

- [Common foundations](docs/Foundations.md)
- [Full handbook: all 20 chapters](HANDBOOK.md)
- [Chapter index](docs/Chapter-Index.md)
- [200 interview questions and answers](docs/Interview-Question-Bank.md)
- [Implementation coverage and gaps](docs/Coverage.md)
- [Build and verification status](docs/Verification.md)

Each chapter contains the problem, architecture, code references, implementation explanation, edge cases, testing guidance, advanced scenarios, 10 interview questions with answers, and revision notes. All 20 demos are reachable from a single Compose launcher. The source uses one Android app and one JVM core module rather than duplicating Gradle setup 20 times. Several demos deliberately use in-memory or simulated adapters; see coverage before treating them as finished solutions.

## Repository layout

```text
app/         Android Compose demos and platform adapters
core/        Kotlin reference implementations and JVM tests
chapters/    One study chapter per assignment
docs/       Foundations, interview question bank, coverage, verification
scripts/     Offline Kotlin smoke checks
.github/     CI workflow for Android and JVM build checks
HANDBOOK.md  Combined reading edition
```

## Run

Open the repository in Android Studio with JDK 17 and SDK 35. Use Gradle 8.9 (the wrapper is not bundled), sync and run `app`. From the terminal:

```sh
gradle :core:test :app:assembleDebug :app:testDebugUnitTest
```

The authoring environment ran `./scripts/check-core.sh`: 20/20 JVM smoke scenarios passed. The Android build and device behavior have not been verified. The CI workflow is configured to build on GitHub but has not run yet.

## Hosting

This is a local Git repository. No remote account has been selected and no code has been uploaded. After creating an empty repository on the chosen GitHub account, add its URL and push:

```sh
git remote add origin https://github.com/YOUR_ACCOUNT/Android-SDE2-Handbook.git
git push -u origin main
```
