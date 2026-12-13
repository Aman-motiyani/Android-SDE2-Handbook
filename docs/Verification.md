# Verification and limitations

## Executed in authoring environment

`./scripts/check-core.sh` compiled all 20 Kotlin reference sources using the installed Kotlin compiler and its bundled kotlinx-coroutines library. All 20 smoke scenarios passed, one per assignment. This is not a full test suite or proof of production correctness. Gradle-based JUnit/coroutines-test sources are supplied but were not executed here.

## Not executed

No Android SDK or Gradle installation was available. The Android app, KSP/Room generation, dependency resolution, Compose compilation, Media3 playback, network requests, and device tests have not been verified. The GitHub Actions workflow is included but has not run. A Gradle wrapper is not included; use Gradle 8.9 or generate a wrapper using a trusted Gradle installation. Dependency versions are pinned as an example, not asserted to be the newest available versions.

## Build locally

Install JDK 17, Android SDK platform 35, Gradle 8.9. From the repository root run:

```sh
gradle :core:test :app:assembleDebug :app:testDebugUnitTest
```

Open the root directory in Android Studio, sync, and run the `app` configuration. Internet is needed for dependency download and live product/image demos. Verify each screen on an emulator or device. Use `gradle wrapper --gradle-version 8.9` to create the wrapper if desired.

## Acceptance gaps

See [Coverage](Coverage.md) and the end of each chapter's implementation discussion. The app is a study/demo project, not 20 fully production-ready apps. Fake transports and in-memory stores are explicitly labelled. No Android UI is implemented using XML layouts; the manifest and theme resource are XML configuration, not UI layouts.
