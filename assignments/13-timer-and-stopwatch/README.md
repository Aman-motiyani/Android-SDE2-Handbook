# 13. Timer and Stopwatch

## Follow this assignment

1. Start at [StopwatchScreen.kt](android/StopwatchScreen.kt), the Compose entry point.
2. Follow callbacks and state in [StopwatchViewModel.kt](android/StopwatchViewModel.kt).
3. Read [A13Timer.kt](core/A13Timer.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** StopwatchScreen start/pause/lap/reset → StopwatchViewModel → monotonic Stopwatch → display/laps flows → screen.

**Regression tests:** [test/](test/).

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 12-13.

**Implementation status:** Android demo: android/StopwatchViewModel.

**Reference Kotlin:** [A13Timer.kt](core/A13Timer.kt)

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
