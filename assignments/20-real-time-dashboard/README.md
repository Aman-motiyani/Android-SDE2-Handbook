# 20. Real-Time Dashboard

## Follow this assignment

1. Start at [RealtimeScreen.kt](android/RealtimeScreen.kt), the Compose entry point.
2. Follow callbacks and state in [RealtimeViewModel.kt](android/RealtimeViewModel.kt).
3. Read [A20Realtime.kt](core/A20Realtime.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** RealtimeScreen pause/resume → RealtimeViewModel → mock metric streams → liveMetrics → metrics flow → screen.

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 18-19.

**Implementation status:** Compose dashboard with mock Flow streams and pause/resume; WebSocket reconnection and load testing pending.

**Reference Kotlin:** [A20Realtime.kt](core/A20Realtime.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Multiple live data sources, combine streams, update relevant sections, pause/resume, connection errors/reconnect, last updated time and performance.

## Architecture and data flow

Independent Flow/WebSocket sources -> merge -> runningFold map keyed by metric -> StateFlow -> lifecycle-aware UI sections. Paused Flow switches collection off/on via flatMapLatest.

## Implementation explanation

merge emits individual updates as they arrive; runningFold retains latest by name and ignores older timestamps; distinctUntilChanged avoids equivalent maps. Pause cancels active collection while keeping last map. Reconnect must be implemented per source with a bounded retry policy; sample sources assumed cold or shared with clear ownership.

## Edge cases and testing plan

Rapid emissions, out-of-order updates, duplicate metric, one source disconnects, pause cancels collectors, resume restarts, slow collector. Test fake flows and virtual time. Use server sequence instead of wall clock when clocks differ.

## SDE-2 extensions and remaining work

Per-source connection state and retryWhen with jitter, buffer/conflate/sample based on loss tolerance, stateIn WhileSubscribed, one shared socket when appropriate, collect smaller state slices to avoid excessive recomposition. Missing: actual source reconnect/error model, dashboard UI, process recovery and measured performance.

## Interview questions and answers

### 1. merge versus combine?

merge interleaves independent events; combine emits transformed latest values after every upstream has emitted at least once. Use merge for keyed incremental updates.

### 2. zip versus combine?

zip pairs corresponding emissions and waits for counterpart; combine uses latest values and reacts to either source after initialization.

### 3. StateFlow versus SharedFlow?

StateFlow always has a current value and conflates equality; SharedFlow is configurable broadcast with replay/buffer and no required initial state.

### 4. What is backpressure?

Producer outpaces consumer; choose suspension, bounded buffer, conflation or dropping based on data loss tolerance.

### 5. When is conflate safe?

For latest-value metrics where intermediate updates are irrelevant, not for financial events or deltas that must all be processed.

### 6. What does flatMapLatest do for pause?

Cancels previous inner subscription when pause changes and starts a new one when resumed.

### 7. How avoid opening multiple sockets?

Share connection Flow in explicit owner scope using shareIn/stateIn with suitable sharing policy and cleanup.

### 8. How handle out-of-order metrics?

Compare server sequence or validated timestamps per metric; ignore older events and reconcile gaps if required.

### 9. How reduce Compose work?

Use stable models and keys, collect per-section slices, throttle display updates and avoid heavy transformations on main.

### 10. How reconnect one failed stream without killing dashboard?

Convert connection status to data, retry locally with backoff and cancellation, and let healthy streams continue independently.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
