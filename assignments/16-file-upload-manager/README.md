# 16. File Upload Manager

## Follow this assignment

1. Start at [UploadScreen.kt](android/UploadScreen.kt), the Compose entry point.
2. Follow callbacks and state in [UploadViewModel.kt](android/UploadViewModel.kt).
3. Read [A16Upload.kt](core/A16Upload.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** UploadScreen document URI/queue/pause/cancel → UploadViewModel → TransferManager (assignment 08) → simulated progress → shared TransferContent.

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Shared pieces:** the [transfer engine](../08-download-manager/core/A08Transfers.kt) and [transfer renderer](../../app/src/main/java/handbook/android/shared/TransferContent.kt). Each assignment owns its screen and ViewModel.

**Syllabus:** Google Keep Document.pdf, pp. 15.

**Implementation status:** Compose document picker and simulated scheduler; actual multipart streaming, URI grants and persistence pending.

**Reference Kotlin:** [A16Upload.kt](core/A16Upload.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Pick files with document picker, multipart upload, progress, multiple jobs, cancel/retry, pending/completed list, persistence and large file support.

## Architecture and data flow

OpenDocument -> UploadRequest with content URI and stable ID -> UploadTransport -> shared TransferManager -> durable UploadEntity -> Compose. Retrofit multipart/OkHttp streaming RequestBody.

## Implementation explanation

UploadRequest holds URI rather than filesystem path. Progress returns nullable fraction for unknown total. UploadTransport defines streaming contract; A08 scheduler limits concurrency and manages state. Implement RequestBody that opens ContentResolver stream, writes bounded chunks to sink and reports throttled bytes; bridge cancellable OkHttp call.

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
