# 05. Custom Image Loader

## Follow this assignment

1. Start at [ImageLoaderScreen.kt](android/ImageLoaderScreen.kt), the Compose entry point.
2. Follow callbacks and state in [ImageLoaderViewModel.kt](android/ImageLoaderViewModel.kt).
3. Read [A05ImageLoader.kt](core/A05ImageLoader.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** ImageLoaderScreen URL → ImageLoaderViewModel.bitmap → ImageBytesLoader → memory cache / ImageDisk / HTTP → decoded bitmap → screen.

**Regression tests:** [test/](test/).

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 6-7.

**Implementation status:** Compose URL loading with HTTP, byte LRU, disk adapter and sampled Bitmap decoding; disk budget and Bitmap LRU pending.

**Reference Kotlin:** [A05ImageLoader.kt](core/A05ImageLoader.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Download URL, decode to Bitmap, memory LRU, disk cache, simultaneous requests, in-flight sharing, cancellation, placeholder/error and memory safety. No Coil or Glide internally.

## Architecture and data flow

ImageRequest key -> memory ByteLru -> DiskImages -> network fetch -> shared Deferred -> decoder -> Compose image. Scope belongs to loader, not an individual view. Each waiter retains a flight reference.

## Implementation explanation

ByteLru uses synchronized access-ordered LinkedHashMap and counts bytes. A Mutex protects flights; LAZY async is inserted before start. Concurrent callers await one Deferred. Finally decrements consumers under NonCancellable cleanup and cancels last flight. Production loader should use SupervisorJob plus IO dispatcher. Current code caches encoded bytes, not Bitmaps.

## Edge cases and testing plan

Two same-key requests -> one fetch; cancel one -> other completes; cancel both -> fetch cancelled. Evict least recently used by bytes. Failed request not permanently cached. Disk write interrupted -> temp file removed. Malformed image and huge image decoding must fail safely.

## SDE-2 extensions and remaining work

Implement Android BitmapFactory bounds decode and inSampleSize, memory accounting by allocationByteCount, max response size, disk size budget and atomic rename with SHA-256 keys. Include target dimensions/transforms/auth namespace in key. Use LaunchedEffect(key) or produceState for Compose cancellation. The demo adds HTTP/disk/Bitmap/Compose adapters, but a Bitmap LRU, target-size-aware keys and disk eviction are still missing.

## Interview questions and answers

### 1. Why LRU rather than an unbounded map?

A byte budget caps memory pressure; access ordering retains recently useful content.

### 2. Why size by bytes, not item count?

Image allocations vary substantially, so count-based limits do not predict memory use.

### 3. How do in-flight requests differ from cache entries?

In-flight stores unfinished shared work; cache stores completed values. Both reduce duplicate network traffic.

### 4. Why not create Deferred inside first caller's scope?

Cancelling that caller would cancel the shared task and other consumers. Use a loader-owned supervised scope.

### 5. Why NonCancellable for cleanup?

A cancelled waiter must still decrement references and release bookkeeping. Keep this cleanup small and bounded.

### 6. What makes a good image cache key?

Canonical URL plus requested dimensions, transformation and account/authorization namespace when relevant.

### 7. How do you prevent OOM while decoding?

Read image bounds, downsample to target size, limit input bytes and concurrent decode, budget decoded allocations.

### 8. What is atomic disk caching?

Write to a temp file, close it, then atomically move within the same filesystem; readers should never see incomplete content.

### 9. How do you avoid displaying old image in reused list row?

Key composition or request by URL and target size; cancel old consumer and verify identity before publishing result.

### 10. What do Coil and Glide add?

Robust lifecycle handling, caching policies, bitmap transformations, decoding, pooling/size management and integration. Custom sample demonstrates only selected mechanisms.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
