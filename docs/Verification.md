# Verification and limitations

## Assignment refactor verification

The refactor was verified with JDK 17, Android SDK platform 35, Kotlin 2.0.21, and installed Gradle 8.11.1:

```sh
gradle --no-daemon :core:test :app:assembleDebug :app:testDebugUnitTest
```

All 10 existing JVM regression tests are retained in named packages under `core/src/test/kotlin/handbook/assignments/`. The Android debug build includes Compose compilation, KSP/Room generation, resource processing, manifest processing, and APK packaging. There are no Android unit test sources, so `:app:testDebugUnitTest` reports `NO-SOURCE`.

The standalone JVM smoke runner exercises all 20 assignments. Relative documentation links and the 20 launcher routes were also checked after moving files. Both modules use their standard source roots; custom source-root registration is removed.

## Not verified on a device

Media3 playback, live HTTP calls, permission handling, background lifecycle behavior, and UI interactions have not been exercised on an emulator or device during this refactor. The examples retain their original in-memory and simulated integrations; this change organizes the study flows rather than completing those integrations.

A Gradle wrapper is not bundled. CI retains the original workflow with Gradle 8.9; local verification used the available Gradle 8.11.1. Dependency versions are unchanged.

## Build locally

Install JDK 17, Android SDK platform 35, Gradle 8.9. From the repository root run:

```sh
gradle :core:test :app:assembleDebug :app:testDebugUnitTest
```

Open the root directory in Android Studio, sync, and run the `app` configuration. Internet is needed for dependency download and live product/image demos. Verify each screen on an emulator or device. Use `gradle wrapper --gradle-version 8.9` to create the wrapper if desired.

## Acceptance gaps

See [Coverage](Coverage.md) and the end of each chapter's implementation discussion. The app is a study/demo project, not 20 fully production-ready apps. Fake transports and in-memory stores are explicitly labelled. No Android UI is implemented using XML layouts; the manifest and theme resource are XML configuration, not UI layouts.
