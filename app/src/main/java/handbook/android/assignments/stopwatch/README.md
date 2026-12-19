# Timer and Stopwatch

## What this assignment is

A stopwatch with start, pause, reset, and lap recording.

## What we solved

Elapsed time is derived from a monotonic clock instead of counting UI ticks. The ViewModel refreshes display state periodically; pausing excludes the paused interval from elapsed time.

## Start here and follow the flow

Start at [StopwatchScreen.kt](ui/StopwatchScreen.kt). Follow its callbacks into [StopwatchViewModel.kt](viewmodel/StopwatchViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** StopwatchScreen start/pause/lap/reset → StopwatchViewModel → monotonic Stopwatch → display/laps flows → screen.

| File | Responsibility |
| --- | --- |
| [Stopwatch.kt](domain/Stopwatch.kt) | Feature models, contracts and business rules |
| [StopwatchScreen.kt](ui/StopwatchScreen.kt) | Compose screen and UI callbacks |
| [StopwatchViewModel.kt](viewmodel/StopwatchViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Start, record a lap, pause, wait, and start again. Confirm the paused interval is not added. Reset and inspect both elapsed time and lap state.

## Testing and current limits

The existing regression tests are in [StopwatchTests.kt](../../../../../../test/java/handbook/android/assignments/stopwatch/StopwatchTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 12-13.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [Stopwatch.kt](domain/Stopwatch.kt)

## Problem statement and acceptance criteria

Start/pause/resume/reset, laps, elapsed time across rotation and background, avoid drift, countdown notification.

## Architecture and data flow

Stopwatch holds accumulated duration and start timestamp from MonotonicClock; ViewModel tick projects elapsed StateFlow; Android clock SystemClock.elapsedRealtime.

## Implementation explanation

start records timestamp only when not running; elapsed derives accumulated + now - start; pause freezes duration; reset clears laps. All operations synchronize short critical sections. remaining clamps at zero. UI ticks every 100ms but time does not depend on number of ticks.

## Edge cases and testing plan

Fake clock jumps forward, repeated start, pause while not running, multiple laps, reset while running, duration expires in background. Test wall-clock adjustment has no effect. Verified fake-clock scenarios; UI device behavior untested.

## SDE-2 extensions and remaining work

Persist start elapsed timestamp, accumulated duration and boot identity for process recreation; handle reboot explicitly. Use AlarmManager only if exact user-facing reminder is justified and permitted; otherwise appropriate inexact schedule. Missing: actual countdown UI/completion notification and process restoration.

## Interview questions and answers

### 1. Why not increment counter every second?

Scheduling delays accumulate drift, especially when device sleeps. Derive elapsed time from timestamps.

### 2. Why elapsedRealtime over currentTimeMillis?

Elapsed realtime is monotonic within a boot and includes deep sleep; wall-clock time can change due to user or network adjustment.

### 3. Does elapsedRealtime survive reboot?

It resets at boot. Persist boot identity or adopt explicit wall-clock deadline semantics for recovery.

### 4. What happens on pause?

Compute and store accumulated elapsed time, clear running start, and keep duration unchanged until resume.

### 5. Why use fake clock?

Deterministic tests advance time instantly without sleeping or relying on real scheduling.

### 6. Can ViewModel keep running after screen pop?

Not once its owner is destroyed; viewModelScope is cancelled. Background-required behavior needs longer-lived ownership or OS scheduling.

### 7. Is delay precise enough for countdown?

Not as the time source; it is fine as a display refresh trigger. Compute remaining from deadline.

### 8. When use AlarmManager?

User-facing alarm/reminder requiring scheduling independent of active UI; exact alarms have permission and policy restrictions.

### 9. Is WorkManager suitable for exact stopwatch ticks?

No. Its execution is deferrable and OS-scheduled; it cannot guarantee precise interval timing.

### 10. What belongs in SavedStateHandle?

Small timer state such as start, accumulated and running flag; use durable storage for important deadlines/history.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
