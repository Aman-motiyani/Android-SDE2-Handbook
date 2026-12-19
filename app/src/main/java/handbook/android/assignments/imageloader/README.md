# Custom Image Loader

## What this assignment is

An image-loading pipeline built from encoded bytes, a memory cache, disk storage, and HTTP transport.

## What we solved

The loader shares in-flight work for identical URLs and caches encoded bytes. The Android adapter enforces HTTPS and a download size limit, cancels HTTP requests with coroutines, and samples bitmap decoding to avoid unnecessarily large images. Disk eviction remains an exercise.

## Start here and follow the flow

Start at [ImageLoaderScreen.kt](ui/ImageLoaderScreen.kt). Follow its callbacks into [ImageLoaderViewModel.kt](viewmodel/ImageLoaderViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** ImageLoaderScreen URL → ImageLoaderViewModel.bitmap → ImageBytesLoader → memory cache / ImageDisk / HTTP → decoded bitmap → screen.

| File | Responsibility |
| --- | --- |
| [ImageBytesLoader.kt](data/ImageBytesLoader.kt) | Feature repository, transport or persistence adapter |
| [ImageDisk.kt](data/ImageDisk.kt) | Feature repository, transport or persistence adapter |
| [ImageLoaderScreen.kt](ui/ImageLoaderScreen.kt) | Compose screen and UI callbacks |
| [ImageLoaderViewModel.kt](viewmodel/ImageLoaderViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Enter an HTTPS image URL and choose Load twice. Both views request the same URL; follow the shared work and cache path. Try Cancel and an invalid URL.

## Testing and current limits

The existing regression tests are in [ImageCacheTests.kt](../../../../../../test/java/handbook/android/assignments/imageloader/ImageCacheTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 6-7.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ImageBytesLoader.kt](data/ImageBytesLoader.kt)

**Compose demo:** [ImageLoaderScreen.kt](ui/ImageLoaderScreen.kt). See the coverage report for remaining integrations.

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
