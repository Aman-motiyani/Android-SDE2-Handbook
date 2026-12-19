# Android SDE-2 Machine Coding Handbook

A single study repository for the 20 assignments in the supplied syllabus: Kotlin, Jetpack Compose, MVVM-style state, Coroutines, Flow, Room, Retrofit, and Android platform patterns. This is the first comprehensive study edition, with explicit gaps in production integrations.

## Start studying

- [Common foundations](docs/Foundations.md)
- [Full handbook: all 20 chapters](HANDBOOK.md)
- [Chapter index](docs/Chapter-Index.md)
- [200 interview questions and answers](docs/Interview-Question-Bank.md)
- [Implementation coverage and gaps](docs/Coverage.md)
- [Build and verification status](docs/Verification.md)

Each chapter contains the problem, architecture, code references, implementation explanation, edge cases, testing guidance, advanced scenarios, 10 interview questions with answers, and revision notes. All 20 demos are reachable from a single Compose launcher. The source uses one Android app with self-contained feature folders. Several demos deliberately use in-memory or simulated adapters; see coverage before treating them as finished solutions.

## Repository layout

Start with the [named assignment guide](docs/Assignments.md). Android code uses normal Android Studio source folders. Each feature contains its own detailed README:

```text
app/src/main/java/handbook/android/
  MainActivity.kt
  launcher/HandbookApp.kt
  di/ApplicationContainer.kt
  shared/
  assignments/
    ticketbooking/
      README.md
      ui/BookingScreen.kt
      viewmodel/BookingViewModel.kt
      domain/BookingService.kt
    chat/
      README.md
      ui/ChatScreen.kt
      viewmodel/ChatViewModel.kt
      data/ChatRepository.kt
      data/DemoMessages.kt
      domain/ChatModels.kt
    musicplayer/
      README.md
      ui/MusicScreen.kt
      playback/PlaybackService.kt
    ...
app/src/test/java/handbook/android/assignments/
  ticketbooking/BookingServiceTests.kt
docs/Assignments.md
```

Each named feature guide explains what the assignment is, what the implementation solves, the role of each source file, the screen-to-state flow, how to try it, edge cases, tests, remaining work, and ten interview questions with answers. Repositories, adapters, models and business rules live inside their owning assignment under `data/` and `domain/`, alongside its UI and ViewModel. Only code used by multiple assignments lives in [shared](app/src/main/java/handbook/android/shared/README.md). The regression tests live under the standard app unit-test source root. Gradle uses its standard source roots; there are no custom assignment source directories.

The launcher lists the assignments by name. `MainActivity` creates the shared container and launches the app. Feature packages own their screens and ViewModels (or the playback service), with shared UI helpers outside the assignments.

## Run

Open the repository in Android Studio with JDK 17 and SDK 35. Use Gradle 8.9 (the wrapper is not bundled), sync and run `app`. From the terminal:

```sh
gradle :app:assembleDebug :app:testDebugUnitTest
```

The assignment refactor has been built with JDK 17, Android SDK 35, and Gradle 8.11.1: JVM regression tests and the debug APK build pass. The smoke runner also covers all 20 assignments. Device behavior and live integrations still require emulator/device verification; see [verification](docs/Verification.md).

## Repository

Published at [Aman-motiyani/Android-SDE2-Handbook](https://github.com/Aman-motiyani/Android-SDE2-Handbook).
