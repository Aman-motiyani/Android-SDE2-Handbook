# File Upload Manager

## What this assignment is

A document-selection flow that schedules transfers and displays their progress and state.

## What we solved

UploadScreen has its own ViewModel and uses the shared transfer scheduler from downloadmanager. The document picker produces a URI, but the transport is simulated and does not stream document bytes. UploadRequest/Progress are reference models for a real transport.

## Start here and follow the flow

Start at [UploadScreen.kt](ui/UploadScreen.kt). Follow its callbacks into [UploadViewModel.kt](viewmodel/UploadViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** UploadScreen document URI/queue/pause/cancel → UploadViewModel → TransferManager (assignment 08) → simulated progress → shared TransferContent.

| File | Responsibility |
| --- | --- |
| [UploadRepository.kt](data/UploadRepository.kt) | Feature repository, transport or persistence adapter |
| [UploadModels.kt](domain/UploadModels.kt) | Feature models, contracts and business rules |
| [UploadScreen.kt](ui/UploadScreen.kt) | Compose screen and UI callbacks |
| [UploadViewModel.kt](viewmodel/UploadViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Select a document or queue three tasks. Pause/cancel/restart them and inspect the progress state. No document data is sent by this demo.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 15.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [UploadModels.kt](domain/UploadModels.kt)

**Compose demo:** [UploadScreen.kt](ui/UploadScreen.kt). See the coverage report for remaining integrations.

## Problem statement and acceptance criteria

Pick files with document picker, multipart upload, progress, multiple jobs, cancel/retry, pending/completed list, persistence and large file support.

## Architecture and data flow

OpenDocument -> UploadRequest with content URI and stable ID -> UploadTransport -> shared TransferManager -> durable UploadEntity -> Compose. Retrofit multipart/OkHttp streaming RequestBody.

## Implementation explanation

UploadRequest holds URI rather than filesystem path. Progress returns nullable fraction for unknown total. UploadTransport defines streaming contract; the shared downloadmanager transfer scheduler limits concurrency and manages state. Implement RequestBody that opens ContentResolver stream, writes bounded chunks to sink and reports throttled bytes; bridge cancellable OkHttp call.

## Edge cases and testing plan

Unknown content length, revoked URI grant, provider stream exception, oversized file, duplicate task, HTTP 413, partial upload and lost ack. Test fake transport and concurrency; MockWebServer for multipart contract.

## SDE-2 extensions and remaining work

ACTION_OPEN_DOCUMENT with takePersistableUriPermission if provider supports it; otherwise copy to app-private storage if justified. Store task ID/URI/state and upload session, retry transient failures only, use server-provided resumable offsets if supported. Missing: actual picker, Retrofit multipart implementation, background persistence and upload UI.

## Interview questions and answers

### 1. Why content URI instead of path?

Storage Access Framework may expose virtual/cloud content without filesystem path. Access through ContentResolver.

### 2. How keep URI access after process death?

Take persistable read permission when offered via ACTION_OPEN_DOCUMENT; otherwise persist a controlled local copy when allowed.

### 3. Why streaming RequestBody?

It avoids loading entire file into heap; write bounded chunks to Okio sink.

### 4. How calculate upload progress?

Count bytes written and divide by known total; count is not necessarily server-confirmed persisted bytes.

### 5. How handle unknown total?

Indeterminate UI and byte count; avoid percentage until valid length known.

### 6. How does cancellation reach network?

Cancel coroutine and ensure Retrofit/OkHttp Call.cancel() propagates; close source and sink resources.

### 7. Can multipart upload resume automatically?

Not generally. Resume requires explicit server protocol/session with acknowledged offsets or multipart chunk support.

### 8. What if retry duplicates server object?

Use stable idempotency key or upload session and server acknowledgement lookup.

### 9. Which errors should not auto-retry?

Invalid/auth failures without remediation, unsupported types, payload too large and revoked access; retry only transient errors per policy.

### 10. How test concurrency and progress?

Fake delayed transport, track active count, assert monotonic progress and terminal states; use MockWebServer for wire details.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
