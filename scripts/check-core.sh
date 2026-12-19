#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
# Legacy entry point: Paging 3 dependencies are now resolved by Gradle.
"${GRADLE_BIN:-gradle}" :app:testDebugUnitTest --tests handbook.android.SmokeTests
