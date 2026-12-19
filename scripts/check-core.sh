#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
KOTLIN_BIN="$(command -v kotlinc)"
KOTLIN_HOME="$(cd "$(dirname "$KOTLIN_BIN")/.." && pwd)"
COROUTINES="${COROUTINES_JAR:-$KOTLIN_HOME/lib/kotlinx-coroutines-core-jvm.jar}"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
SOURCES=()
while IFS= read -r -d '' file; do SOURCES+=("$file"); done < <(find core/src/main/kotlin assignments -name '*.kt' ! -path '*/android/*' ! -path '*/test/*' -print0)
kotlinc "${SOURCES[@]}" scripts/Smoke.kt -cp "$COROUTINES" -d "$OUT/core.jar"
kotlin -cp "$OUT/core.jar:$COROUTINES" SmokeKt
