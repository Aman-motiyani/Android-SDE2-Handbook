# Download Manager

## What this assignment is

A queue of transfers with bounded concurrency and visible progress and lifecycle state.

## What we solved

TransferManager limits active work, updates progress, and supports pause/cancel/restart state transitions. The demo runs deterministic simulated transfers and does not write downloaded files.

## Start here and follow the flow

Start at [DownloadScreen.kt](ui/DownloadScreen.kt). Follow its callbacks into [DownloadViewModel.kt](viewmodel/DownloadViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** DownloadScreen queue/pause/cancel → DownloadViewModel → TransferManager → simulated progress → shared TransferContent.

| File | Responsibility |
| --- | --- |
| [DownloadRepository.kt](data/DownloadRepository.kt) | Feature repository, transport or persistence adapter |
| [DownloadScreen.kt](ui/DownloadScreen.kt) | Compose screen and UI callbacks |
| [DownloadViewModel.kt](viewmodel/DownloadViewModel.kt) | Feature state and scoped UI actions |
| [TransferManager.kt](../../shared/transfers/TransferManager.kt) | Common engine reused by assignments; feature repository owns its instance |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Queue three tasks, observe that only two run concurrently, pause or cancel one, then restart it. Inspect each state transition and progress update.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 8-9.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [TransferManager.kt](../../shared/transfers/TransferManager.kt)

**Compose demo:** [DownloadScreen.kt](ui/DownloadScreen.kt). See the coverage report for remaining integrations.

## Problem statement and acceptance criteria

Multiple files, progress, concurrency limit, pause/resume/cancel/retry, persistence, recover after process recreation and handle storage/network errors.

## Architecture and data flow

DownloadViewModel -> TransferManager -> transfer function -> partial file and HTTP. Durable DownloadEntity contains ID, URL, file, bytes, ETag, status; UI observes database in full version.

## Implementation explanation

Manager reserves each ID and launches LAZY Job. Semaphore limits running transfers, waiting items remain queued. Progress reported per ID. Completion callback removes matching job; pause/cancel sets state and cancels. Restart same ID only after old job completes. Current state is memory-only.

## Edge cases and testing plan

N transfers with limit 2 -> max 2 active. Cancel queued transfer -> no network start. Resume after interruption with Range; if 200 instead of 206, discard partial and restart. Verify Content-Range and ETag; detect insufficient storage and cleanup cancelled file.

## SDE-2 extensions and remaining work

WorkManager unique work for deferrable durable transfers; user-initiated long transfers may require platform-appropriate foreground mechanism. Implement OkHttp response use/close, cancellation bridge to Call.cancel(), chunk streaming, atomic final rename, persistent metadata and throttled progress. Missing: actual file IO/HTTP adapter, restart persistence, resume UI.

## Interview questions and answers

### 1. Why use Semaphore instead of Mutex?

Semaphore permits N concurrent tasks; Mutex only one. withPermit releases automatically on failure/cancellation.

### 2. What is the distinction between pause and cancel?

Pause preserves resumable partial data; cancel normally removes temporary data and marks operation terminal.

### 3. What if the server ignores Range?

HTTP 200 returns full content; do not append it to partial bytes. Restart from zero.

### 4. Why use ETag and If-Range?

They ensure the partial data corresponds to the same remote representation; changed content should force restart.

### 5. Why not read entire file into a ByteArray?

Large files may exhaust heap. Stream fixed-size chunks directly to disk.

### 6. How do you report unknown content length?

Indeterminate progress with bytes transferred; no fabricated percentage.

### 7. WorkManager versus foreground service?

WorkManager for deferrable persistent work; a foreground service or user-initiated job may suit immediate user-visible long transfers, subject to Android restrictions.

### 8. How can process death be recovered?

Persist task identity, path, validated bytes and status; re-enqueue eligible work and reconcile partial files on restart.

### 9. How do you avoid duplicate downloads?

Reserve task IDs atomically and use unique persistent work keyed by stable resource identity.

### 10. How should progress updates be throttled?

Emit on meaningful byte/time intervals, keeping exact internal count; frequent per-chunk UI writes may overload rendering/database.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
