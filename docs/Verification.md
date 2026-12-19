# Verification and limitations

## Assignment refactor verification

The refactor was verified with JDK 17, Android SDK platform 35, Kotlin 2.0.21, and installed Gradle 8.11.1:

```sh
gradle --no-daemon :app:assembleDebug :app:testDebugUnitTest
```

The existing JVM regression coverage is retained and pagination coverage expanded in named packages under `app/src/test/java/handbook/android/assignments/`. The Android debug build includes Compose compilation, KSP/Room generation, resource processing, manifest processing, and APK packaging. `:app:testDebugUnitTest` runs the preserved regression tests after the move.

The JVM smoke test suite exercises all 20 assignments. Relative documentation links and the 20 launcher routes were also checked after moving files. The all-assignment smoke runner now lives under the standard app unit-test root so Gradle resolves Paging dependencies. The app uses standard source roots. All feature implementations are colocated with their screens; the separate core module has been removed.

## Paging 3 verification

The debug APK build and all 22 JVM tests pass, including 12 pagination tests and one smoke test containing 20 assignment scenarios. Pagination tests cover offset boundaries, retry, cancellation, source replacement, failed refresh retaining rows, bounded page retention and backward loading. The feed remains a generated demo; no live paginated API or on-device gesture testing is claimed.

## Not verified on a device

Media3 playback, live HTTP calls, permission handling, background lifecycle behavior, and UI interactions have not been exercised on an emulator or device during this refactor. The examples retain their original in-memory and simulated integrations; this change organizes the study flows rather than completing those integrations.

A Gradle wrapper is not bundled. CI retains the build-and-test workflow with Gradle 8.9; local verification used the available Gradle 8.11.1. Paging runtime, Compose integration and testing use version 3.3.6, compatible with the existing toolchain.

## Build locally

Install JDK 17, Android SDK platform 35, Gradle 8.9. From the repository root run:

```sh
gradle :app:assembleDebug :app:testDebugUnitTest
```

Open the root directory in Android Studio, sync, and run the `app` configuration. Internet is needed for dependency download and live product/image demos. Verify each screen on an emulator or device. Use `gradle wrapper --gradle-version 8.9` to create the wrapper if desired.

## Acceptance gaps

See [Coverage](Coverage.md) and the end of each chapter's implementation discussion. The app is a study/demo project, not 20 fully production-ready apps. Fake transports and in-memory stores are explicitly labelled. No Android UI is implemented using XML layouts; the manifest and theme resource are XML configuration, not UI layouts.
