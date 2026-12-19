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

Start with the [assignment index](assignments/README.md). Every numbered folder contains the full study flow:

```text
assignments/
  01-api-integration-and-ui-state-management/
    README.md       Requirements, flow map, edge cases, interview Q&A
    android/        ProductsScreen.kt, ProductsViewModel.kt, ProductApi.kt
    core/           A01Products.kt
    test/           Assignment01Tests.kt
  02-search-with-debounce/
    README.md
    android/        SearchScreen.kt, SearchViewModel.kt
    core/           A02Search.kt
    test/           Assignment02Tests.kt
  ...               One folder for every assignment through 20
app/src/main/       Thin activity, launcher, dependency container, shared UI
core/src/main/      Shared Product/ListState models and error helpers
docs/               Foundations, question bank, coverage, verification
scripts/            JVM smoke scenarios covering all 20 assignments
.github/            Android and JVM build workflow
```

`MainActivity` only creates the container and launches the app. The [launcher](app/src/main/java/handbook/android/launcher/HandbookApp.kt) selects an assignment; each screen and ViewModel lives in that assignment's folder. Assignment 12 owns its nested navigation flow. Assignment 14 owns its playback service. Assignment 04 owns its Room adapter.

The `app` and `core` Gradle files register each assignment's `android/`, `core/`, and optional `test/` folders as source roots. There is still one runnable Android app and one JVM module; each assignment is a separate package, rather than a standalone Gradle project. Shared presentation helpers live in `app/.../shared`, and the transfer engine is shared by assignments 08 and 16.

## Run

Open the repository in Android Studio with JDK 17 and SDK 35. Use Gradle 8.9 (the wrapper is not bundled), sync and run `app`. From the terminal:

```sh
gradle :core:test :app:assembleDebug :app:testDebugUnitTest
```

The assignment refactor has been built with JDK 17, Android SDK 35, and Gradle 8.11.1: JVM regression tests and the debug APK build pass. The smoke runner also covers all 20 assignments. Device behavior and live integrations still require emulator/device verification; see [verification](docs/Verification.md).

## Repository

Published at [Aman-motiyani/Android-SDE2-Handbook](https://github.com/Aman-motiyani/Android-SDE2-Handbook).
