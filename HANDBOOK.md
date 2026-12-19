# Android SDE-2 Machine Coding Handbook

- [01. API Integration and UI State Management](assignments/01-api-integration-and-ui-state-management/README.md)
- [02. Search with Debounce](assignments/02-search-with-debounce/README.md)
- [03. Pagination and Infinite Scrolling](assignments/03-pagination-and-infinite-scrolling/README.md)
- [04. Offline-First Application](assignments/04-offline-first-application/README.md)
- [05. Custom Image Loader](assignments/05-custom-image-loader/README.md)
- [06. Concurrent Ticket Booking](assignments/06-concurrent-ticket-booking/README.md)
- [07. Chat Application](assignments/07-chat-application/README.md)
- [08. Download Manager](assignments/08-download-manager/README.md)
- [09. Shopping Cart and Wishlist](assignments/09-shopping-cart-and-wishlist/README.md)
- [10. Notes Application](assignments/10-notes-application/README.md)
- [11. Event Logger and Analytics SDK](assignments/11-event-logger-and-analytics-sdk/README.md)
- [12. Multi-Screen Application and Navigation](assignments/12-multi-screen-application-and-navigation/README.md)
- [13. Timer and Stopwatch](assignments/13-timer-and-stopwatch/README.md)
- [14. Music Player](assignments/14-music-player/README.md)
- [15. Location Tracking](assignments/15-location-tracking/README.md)
- [16. File Upload Manager](assignments/16-file-upload-manager/README.md)
- [17. Custom Canvas and Drawing Component](assignments/17-custom-canvas-and-drawing-component/README.md)
- [18. Multi-Source API Aggregator](assignments/18-multi-source-api-aggregator/README.md)
- [19. Notification System](assignments/19-notification-system/README.md)
- [20. Real-Time Dashboard](assignments/20-real-time-dashboard/README.md)

# Common foundations

Use this chapter before reading the assignment solutions. The code is deliberately small enough to explain in a 60–90 minute machine-coding round. Prefer a working core over speculative layers.

## Architecture and Compose

- **UI:** immutable state in a ViewModel, events from the Composable, effects only for lifecycle-bound work. Collect StateFlow with `collectAsStateWithLifecycle()`. Avoid networking inside composition. Stable keys preserve row identity; they do not alone prevent recomposition. `remember` survives recomposition; `rememberSaveable` survives supported saved-state recreation. A ViewModel survives configuration changes, not arbitrary process death. Persist durable business state to Room; restore small navigation and input parameters with SavedStateHandle.
- **Repository:** hides remote/local data sources and owns consistency. Use a domain use case only for genuine orchestration or business rules. DTO, entity and domain models serve different contracts; mapping prevents persistence/network schema from leaking into UI.
- **Dependency injection:** constructor injection and explicit factories are sufficient for small exercises. Hilt is useful when scopes and dependency graphs grow. Never create repositories on every recomposition.

```kotlin
class ScreenVM(private val repository: Repository) : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()
    fun refresh() = viewModelScope.launch {
        // Update loading state, call a main-safe repository, handle errors.
    }
}
// Illustrative fragment; Repository and UiState are feature-specific.
```

## Coroutines and Flow

- A suspend function can suspend without blocking the thread; it is not automatically dispatched to a background thread. Make blocking I/O main-safe with `withContext(Dispatchers.IO)` and use Default for substantial CPU work. Retrofit suspend calls already use asynchronous network execution.
- A coroutine scope owns children. `coroutineScope` fails siblings on an unhandled child failure; `supervisorScope` isolates child failures but each failure still needs handling. `async` returns Deferred; use `await` to observe its result. Launch independent work before awaiting it. Never catch and swallow `CancellationException`.
- Cold Flow starts per collector. StateFlow is hot, always has a value, and conflates equal state. SharedFlow is a hot broadcast with configurable replay and buffering; it is not a durable event queue. `stateIn` and `shareIn` make sharing explicit; `WhileSubscribed` balances UI lifecycle and connection cost.
- `combine` uses latest values after every input has emitted; `zip` pairs one-to-one; `merge` interleaves values. `flatMapLatest` cancels the previous inner stream. Debounce before switching delays cancellation until the next stable query; debounce inside the switched flow cancels immediately. `buffer` allows producer/consumer overlap; `conflate` skips intermediate values. Do not drop transactional events indiscriminately.
- Mutex protects multi-step shared invariants across suspensions. Atomic primitives are appropriate for single-variable atomic changes, not arbitrary business transactions. Semaphore bounds simultaneous work. Never hold an unrelated global lock during network I/O. A client Mutex cannot protect server inventory across devices.

## Networking and persistence

Use timeouts, classify retryable failures, and use bounded backoff with jitter. A retry after an ambiguous write can duplicate side effects: use an idempotency key and server deduplication. Keep old content on refresh errors when it remains useful. Pagination needs separate append state and a generation or cancellation rule to discard stale responses. In offline-first apps, Room is the displayed source of truth, and remote refresh writes into a transaction. Synchronization needs a conflict policy; last-write-wins by local wall-clock time is not generally safe.

## Background work and system APIs

WorkManager is for durable, deferrable work; it is not an exact alarm scheduler or universal way to run indefinitely. Foreground services require appropriate service types, permissions, notification and valid launch conditions. Media3 MediaSessionService owns playback; UI connects through a MediaController. AlarmManager is for genuinely time-based alarms, subject to exact-alarm restrictions; reboot recovery requires persisted schedules. Track location only with permissions and explicit user intent; stop callbacks when no longer needed. Use content URI streams and retain URI grants only when necessary; never assume a filesystem path.

## Testing

Inject fakes, clocks and dispatchers. For coroutine virtual-time tests use `runTest`, `StandardTestDispatcher`, `runCurrent`, `advanceTimeBy` and `advanceUntilIdle` as appropriate. For never-ending flows cancel collectors or use backgroundScope. Test success, empty, error, stale responses, duplicate triggers, cancellation and retry. Test business invariants (inventory never negative, cart totals correct) instead of merely checking calls. Test Room migrations, Retrofit contracts, service lifecycle and Compose semantics separately; JVM unit tests cannot verify those Android integrations.

## Official documentation for revision

- [Android architecture](https://developer.android.com/topic/architecture)
- [Compose state](https://developer.android.com/develop/ui/compose/state)
- [Kotlin coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Room](https://developer.android.com/training/data-storage/room)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Media3](https://developer.android.com/media/media3)


---

# 01. API Integration and UI State Management

## Follow this assignment

1. Start at [ProductsScreen.kt](assignments/01-api-integration-and-ui-state-management/android/ProductsScreen.kt), the Compose entry point.
2. Follow callbacks and state in [ProductsViewModel.kt](assignments/01-api-integration-and-ui-state-management/android/ProductsViewModel.kt).
3. Read [A01Products.kt](assignments/01-api-integration-and-ui-state-management/core/A01Products.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** ProductApi → ProductSource → ProductRepository → ProductStore.state → ProductsViewModel → ProductsScreen.

**Regression tests:** [test/](assignments/01-api-integration-and-ui-state-management/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 3.

**Implementation status:** Android demo: android/ProductsViewModel.

**Reference Kotlin:** [A01Products.kt](assignments/01-api-integration-and-ui-state-management/core/A01Products.kt)

## Problem statement and acceptance criteria

Fetch https://fakestoreapi.com/products and show image, title, price, category. Loading, success, empty, error, retry, pull-to-refresh, duplicate request prevention and configuration change preservation are essential.

## Architecture and data flow

ProductApi -> ProductSource -> ProductRepository.products() -> ProductStore.state -> ProductsViewModel -> lifecycle-aware Compose. ProductDTO maps decimal price to minor units. No use case until business logic warrants one.

## Implementation explanation

ProductRepository emits Loading then Success or Error. attempt() rethrows CancellationException. ProductStore.tryLock drops overlapping refreshes; a finally block releases the gate. Success replaces data; error retains old items. ProductsViewModel owns refresh in viewModelScope. Coil loads thumbnails, LazyColumn keys use product ID.

## Edge cases and testing plan

Simulate HTTP 500 after a success; assert old list remains. Delay network and trigger two refreshes; expect one call. Return an empty array. Cancel while loading; expect gate released. Rotate device; expect ViewModel retained. Test invalid DTOs and timeout as separate failure paths.

## SDE-2 extensions and remaining work

Distinguish first load from refresh; map HTTP/network/parse failures into typed errors; consider offline cache for process death. A true retry policy should use bounded exponential backoff and only transient errors. Missing: live API integration and Android compilation not verified here.

## Interview questions and answers

### 1. Why expose Flow<Resource<List<Product>>> instead of a suspend list?

The flow exposes loading and completion as a stream. A suspend result is simpler for a one-shot call if the ViewModel owns loading; neither is intrinsically more correct.

### 2. What happens if a cold Flow is collected twice?

Its body runs twice, potentially causing two API calls. Use one collection or shareIn/stateIn when sharing is intended.

### 3. Why not clear products during refresh?

Keeping the last successful data prevents a blank UI and preserves useful content if a refresh fails.

### 4. Where should IO dispatching occur?

The data source should be main-safe. Retrofit suspend calls perform network work asynchronously; blocking file reads need an IO dispatcher.

### 5. How does Mutex.tryLock help?

It performs an atomic acquisition; callers that fail to acquire return immediately rather than queueing duplicate refreshes.

### 6. Why rethrow CancellationException?

Cancellation is control flow for structured concurrency. Converting it to an ordinary error may continue cancelled work or show false failures.

### 7. What survives device rotation?

The ViewModel and its state normally survive configuration changes. Process death does not preserve arbitrary in-memory state.

### 8. Why use stable LazyColumn keys?

Keys identify rows across inserts, reorders and deletions, helping Compose associate remembered state with the correct item.

### 9. When is a UseCase justified?

For meaningful reusable business rules or multi-repository orchestration, not a pass-through function that adds no behavior.

### 10. How would you test without internet?

Inject ProductSource fakes returning data, empty data, delayed data or errors. Assert StateFlow and call counts; use MockWebServer separately for HTTP contract tests.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 02. Search with Debounce

## Follow this assignment

1. Start at [SearchScreen.kt](assignments/02-search-with-debounce/android/SearchScreen.kt), the Compose entry point.
2. Follow callbacks and state in [SearchViewModel.kt](assignments/02-search-with-debounce/android/SearchViewModel.kt).
3. Read [A02Search.kt](assignments/02-search-with-debounce/core/A02Search.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** SearchScreen.query → SavedStateHandle → searchStates (debounce/cancel) → SearchViewModel.state → ProductsList.

**Regression tests:** [test/](assignments/02-search-with-debounce/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Remote contract:** [ProductSource from assignment 01](assignments/01-api-integration-and-ui-state-management/core/A01Products.kt), provided by the application container.

**Syllabus:** Google Keep Document.pdf, pp. 3-4.

**Implementation status:** Android demo: android/SearchViewModel.

**Reference Kotlin:** [A02Search.kt](assignments/02-search-with-debounce/core/A02Search.kt)

## Problem statement and acceptance criteria

Search via API after 400 ms inactivity, cancel previous requests, avoid blank queries, clear search, loading/results/empty/error and restore query.

## Architecture and data flow

SavedStateHandle query -> normalized Flow -> distinctUntilChanged -> flatMapLatest { immediate loading; delay(400); search } -> stateIn -> screen. Search source is injected.

## Implementation explanation

Each distinct query creates an inner flow. flatMapLatest cancels the prior query immediately, including its debounce timer; blank queries emit empty state. buffer(0) avoids queued obsolete emissions. Screen also compares query before rendering results. FakeStore has no actual search endpoint; the sample downloads then filters locally as a demo adapter.

## Edge cases and testing plan

A arrives, starts API; B arrives before A completes. Verify A is cancelled immediately and only B completes. Clear while loading; no new API. Type same trimmed text twice; expect one request. Simulate failure and rotation. Test with runTest, advanceTimeBy and runCurrent.

## SDE-2 extensions and remaining work

Source must cooperate with cancellation. To protect callback APIs use request tokens and dispose callbacks. Save recent searches with Room or DataStore, define max count and privacy. Add retry trigger with query + retry generation. Missing: persisted history and true remote search backend.

## Interview questions and answers

### 1. Why put delay inside flatMapLatest instead of debounce before it?

debounce before flatMapLatest delays cancellation of the old in-flight search until the new query stabilizes. Inner delay cancels old work immediately while still debouncing calls.

### 2. What does distinctUntilChanged do here?

It removes adjacent equal normalized queries, preventing repeated search of identical text.

### 3. Is debounce the same as throttle?

No. Debounce waits for a quiet period; throttle limits event frequency while activity continues.

### 4. How does flatMapLatest differ from flatMapMerge?

Latest cancels previous inner collection; merge runs multiple inner streams concurrently and can return stale results if used for search.

### 5. Why use stateIn?

It shares a single upstream subscription, retains the latest state and gives the UI a synchronous initial value.

### 6. Does StateFlow keep all intermediate queries?

No. It conflates values and may skip intermediate states for slow collectors, which is appropriate for current search text.

### 7. Why SavedStateHandle instead of remember?

It restores a small query across eligible process recreation and remains in the ViewModel during rotation. remember is scoped to composition.

### 8. What if HTTP cancellation is not cooperative?

Reject obsolete responses by generation/request ID before updating state. Cancellation alone cannot make non-cooperative code stop.

### 9. How would history work?

Insert only accepted searches into a bounded persistent history, deduplicate by normalized query and order by last-used timestamp.

### 10. How do you test the 400 ms boundary?

Advance virtual time by 399 ms and check no request; advance one more millisecond, run scheduled work, then assert a call.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 03. Pagination and Infinite Scrolling

## Follow this assignment

1. Start at [PaginationScreen.kt](assignments/03-pagination-and-infinite-scrolling/android/PaginationScreen.kt), the Compose entry point.
2. Follow callbacks and state in [PaginationViewModel.kt](assignments/03-pagination-and-infinite-scrolling/android/PaginationViewModel.kt).
3. Read [A03Pagination.kt](assignments/03-pagination-and-infinite-scrolling/core/A03Pagination.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** PaginationScreen scroll/refresh → PaginationViewModel → Pager.load → PageState → pagination content.

**Regression tests:** [test/](assignments/03-pagination-and-infinite-scrolling/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 4-5.

**Implementation status:** Android demo: android/PaginationViewModel and PaginationScreen.

**Reference Kotlin:** [A03Pagination.kt](assignments/03-pagination-and-infinite-scrolling/core/A03Pagination.kt)

## Problem statement and acceptance criteria

Load first page, next near bottom, distinguish loading modes, retry same page, deduplicate product IDs, stop at final page, refresh safely. Manual pagination before Paging 3.

## Architecture and data flow

LazyListState threshold -> PaginationViewModel -> Pager -> mock page source. PageState tracks items, next page, busy, end and error. Generation identifies refresh epoch.

## Implementation explanation

Under a small synchronized lock, reserve a page and mark busy; perform IO outside the lock. Apply response only if generation still matches. next increments only after success. Refresh increments generation and clears prior state. A completed flag prevents an old finally block from clearing a newly-started retry. Compose watches nearEnd and state, avoiding automatic retries after error.

## Edge cases and testing plan

Trigger concurrent load at the same index; one request. Refresh while page is in flight; stale page must be dropped. Duplicate IDs across pages appear once. Empty feed and final page stop. Failed page retries same number. Mock API in host has five pages; no real paginated endpoint.

## SDE-2 extensions and remaining work

Cancel obsolete network jobs to reduce wasted work; cursor pagination avoids page drift on changing datasets. Preserve old data during refresh if required. Paging 3 provides LoadState, PagingSource invalidation and RemoteMediator for Room. Missing: real HTTP API, process restoration, Paging 3 variant implementation.

## Interview questions and answers

### 1. Why not check isLoading without synchronization?

Two threads can both observe false and launch requests. Reserve page and set busy atomically.

### 2. Why is the lock not held during API call?

Refresh must be able to invalidate in-flight work and state updates should not block on slow IO.

### 3. How do you reject stale results?

Capture generation at reservation and compare before commit. Refresh advances generation even if old cancellation fails.

### 4. Should next page increment when request starts?

No; increment on successful commit. Failure needs the same page number for retry.

### 5. Initial loading versus append loading?

Initial loading has no rows; append retains rows and displays a footer. Their error presentations should also differ.

### 6. Why deduplicate by product ID?

Page boundaries can overlap and duplicate items may break stable keys. IDs represent identity more reliably than display fields.

### 7. What if a page contains no new rows?

Respect server next cursor or total-pages contract; advance the page on successful response and guard repeated cursors to avoid infinite loops.

### 8. What causes endless auto-retry in Compose?

An effect keyed on loading state can re-run after failure while threshold remains true. Gate on error and expose explicit retry.

### 9. When prefer cursor pagination?

Frequently changing datasets, where offsets may skip or repeat records after inserts; cursor must be stable and server-defined.

### 10. How does Paging 3 help?

It manages refresh/append/prepend, invalidation, load states, retries and page lifecycle. RemoteMediator coordinates remote fetches with a local database.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 04. Offline-First Application

## Follow this assignment

1. Start at [OfflineScreen.kt](assignments/04-offline-first-application/android/OfflineScreen.kt), the Compose entry point.
2. Follow callbacks and state in [OfflineViewModel.kt](assignments/04-offline-first-application/android/OfflineViewModel.kt).
3. Read [A04Offline.kt](assignments/04-offline-first-application/core/A04Offline.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** OfflineScreen → OfflineViewModel → OfflineRepository → ProductSource + RoomProductCache → observed products → OfflineScreen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Remote contract:** [ProductSource from assignment 01](assignments/01-api-integration-and-ui-state-management/core/A01Products.kt), provided by the application container.

**Syllabus:** Google Keep Document.pdf, pp. 5-6.

**Implementation status:** Android demo: android/RoomProductCache and android/OfflineViewModel.

**Reference Kotlin:** [A04Offline.kt](assignments/04-offline-first-application/core/A04Offline.kt)

## Problem statement and acceptance criteria

Fetch API data, persist in Room, display cache immediately and work offline, observe Room Flow, refresh without losing previous rows, indicate errors.

## Architecture and data flow

Retrofit -> DTO mapping -> OfflineRepository.refresh -> Room transaction -> DAO Flow -> ViewModel StateFlow -> Compose. DB is sole source of product rows; refresh status is separate.

## Implementation explanation

ProductEntity has a stable primary key; DAO exposes observable query. replace() clears/inserts in one transaction so observers do not see a transient partial snapshot. Repository serializes refresh with Mutex to avoid stale overwrites in this process. Network errors do not touch DB. Android host uses singleton dependencies.

## Edge cases and testing plan

Start with cached products and failed API; cache remains. Force insert failure; transaction should roll back. Trigger two refreshes; verify ordering. Cold start offline with empty DB shows error/empty. Test real DAO with in-memory Room on device; use fake cache for repository.

## SDE-2 extensions and remaining work

Add last successful sync time and connectivity signals (network reachability is not proof of API success), freshness TTL, WorkManager sync, conditional writes with server versions. For locally editable rows use merge policies rather than replace-all. Missing: explicit connectivity monitor and timestamp, DB migration testing, background synchronization.

## Interview questions and answers

### 1. What is single source of truth?

A chosen authoritative observable store supplies displayed product data. Network refresh updates it instead of publishing a second competing list.

### 2. Why do clear and insert in a transaction?

Atomicity prevents partial snapshots and preserves existing rows if a write fails.

### 3. Why not return network products directly to UI?

It creates a second source that can diverge from Room and breaks offline consistency.

### 4. Does Room Flow run queries on the main thread?

Room handles asynchronous observable queries; avoid additional heavy mapping on main where data is large.

### 5. What happens if remote refresh fails?

Existing DB rows remain. Report stale/refresh error separately and let users continue browsing.

### 6. How prevent older network response overwriting newer?

Serialize writers, use request generations or versioned conditional DB transactions. Multi-process/server races require durable versioning.

### 7. Is destructive replace safe for editable data?

No. It can discard local unsynced changes; use per-row versions, tombstones and conflict resolution.

### 8. What is network-bound resource?

An orchestration pattern reading local observable data and refreshing it based on freshness or policy, with network status alongside data.

### 9. When would WorkManager be useful?

Deferrable persistent synchronization constrained on connectivity; not immediate interactive refresh or exact-time execution.

### 10. What is the best repository test?

Verify cached stream stays unchanged on failure and updates after successful transaction, using deterministic fake sources plus actual DAO integration tests.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 05. Custom Image Loader

## Follow this assignment

1. Start at [ImageLoaderScreen.kt](assignments/05-custom-image-loader/android/ImageLoaderScreen.kt), the Compose entry point.
2. Follow callbacks and state in [ImageLoaderViewModel.kt](assignments/05-custom-image-loader/android/ImageLoaderViewModel.kt).
3. Read [A05ImageLoader.kt](assignments/05-custom-image-loader/core/A05ImageLoader.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** ImageLoaderScreen URL → ImageLoaderViewModel.bitmap → ImageBytesLoader → memory cache / ImageDisk / HTTP → decoded bitmap → screen.

**Regression tests:** [test/](assignments/05-custom-image-loader/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 6-7.

**Implementation status:** Compose URL loading with HTTP, byte LRU, disk adapter and sampled Bitmap decoding; disk budget and Bitmap LRU pending.

**Reference Kotlin:** [A05ImageLoader.kt](assignments/05-custom-image-loader/core/A05ImageLoader.kt)

**Compose demo:** [android/](assignments/05-custom-image-loader/android). See the coverage report for missing production integrations.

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

---

# 06. Concurrent Ticket Booking

## Follow this assignment

1. Start at [BookingScreen.kt](assignments/06-concurrent-ticket-booking/android/BookingScreen.kt), the Compose entry point.
2. Follow callbacks and state in [BookingViewModel.kt](assignments/06-concurrent-ticket-booking/android/BookingViewModel.kt).
3. Read [A06Booking.kt](assignments/06-concurrent-ticket-booking/core/A06Booking.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** BookingScreen.book → BookingViewModel → concurrent BookingService.book calls → inventory snapshot → screen.

**Regression tests:** [test/](assignments/06-concurrent-ticket-booking/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 7.

**Implementation status:** Android demo: android/BookingViewModel; JVM stress scenario verified.

**Reference Kotlin:** [A06Booking.kt](assignments/06-concurrent-ticket-booking/core/A06Booking.kt)

## Problem statement and acceptance criteria

Maintain limited inventory, concurrent users, atomic validation and commit, cancellation and booking history; no overbooking.

## Architecture and data flow

BookingService owns inventory and booking ID map. Mutex serializes book() and snapshot(). BookingResult is sealed, with invalid, sold out, conflict and confirmed outcomes.

## Implementation explanation

Under mutex validate ID/count; return prior confirmation for matching repeated ID; reject ID with different count. Check available then decrement and store booking before releasing. No suspension point between decrement and record. Caller may cancel after commit, so query by id for outcome.

## Edge cases and testing plan

100 concurrent attempts for 20 seats -> exactly 20 success. Test count zero, negative count, duplicate ID and conflicting payload. Test cancellation while waiting on Mutex and after commit. Reconcile confirmed totals with original inventory.

## SDE-2 extensions and remaining work

In a real backend use a DB transaction with conditional update or row lock, unique booking ID, reservation TTL and payment idempotency; never trust client inventory. Missing: durable backend, distributed coordination, cancellation of already confirmed reservations (distinct from cancelling an attempt).

## Interview questions and answers

### 1. What is a race condition in naive booking?

Two requests read the same remaining count before either decrements, both pass validation and oversell.

### 2. Why Mutex rather than synchronized?

Mutex suspends waiting coroutines without blocking a thread; synchronized is valid for short non-suspending JVM critical sections.

### 3. Could AtomicInteger alone solve this?

A CAS loop can maintain inventory, but inventory plus booking history and ID deduplication require a multi-field atomic invariant.

### 4. Is a Mutex reentrant?

No. Calling code that reacquires the same Mutex before release can deadlock.

### 5. What is idempotency?

Retrying the same logical operation with the same ID returns its existing outcome instead of reserving inventory twice.

### 6. What if cancellation arrives after commit?

A successful booking may exist although the caller did not receive a response. Lookup by operation ID resolves ambiguity.

### 7. Why not use GlobalScope for booking?

It ignores lifecycle and ownership. Scope operations to an explicit service or request, and persist authoritative results if needed.

### 8. Why is local locking insufficient for distributed clients?

Different devices/processes have different locks. Server-side storage must enforce global inventory invariants.

### 9. How would a database enforce availability?

Conditional update with remaining >= requested in one transaction; commit booking record and inventory together and check affected row count.

### 10. What is a useful stress test invariant?

Sum of confirmed quantities plus remaining equals initial inventory; remaining never negative and duplicate IDs never consume extra capacity.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 07. Chat Application

## Follow this assignment

1. Start at [ChatScreen.kt](assignments/07-chat-application/android/ChatScreen.kt), the Compose entry point.
2. Follow callbacks and state in [ChatViewModel.kt](assignments/07-chat-application/android/ChatViewModel.kt).
3. Read [A07Chat.kt](assignments/07-chat-application/core/A07Chat.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** ChatScreen send/retry/receive → ChatViewModel → ChatRepository → DemoMessages + fake transport → message flow → screen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 8.

**Implementation status:** Compose chat with fake transport and memory store; Room, WebSocket, paging and durable queue pending.

**Reference Kotlin:** [A07Chat.kt](assignments/07-chat-application/core/A07Chat.kt)

**Compose demo:** [android/](assignments/07-chat-application/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Display, send, receive, retry messages, delivery states, old-message pagination, Room persistence, latest at bottom, reconnection.

## Architecture and data flow

Compose -> ChatViewModel -> ChatRepository -> MessageStore (Room contract) + WebSocket transport. clientId generated locally, serverId returned on ack. Room is intended UI source.

## Implementation explanation

send() inserts optimistic SENDING before transport. Mutex protects sending IDs and local status updates, not network IO. A duplicate in-flight request is skipped. Success sets SENT with serverId, failure sets FAILED; incoming echo marks SENT so later local failure cannot downgrade it. messages sorted by timestamp then clientId.

## Edge cases and testing plan

Send before server ack, receive echo then error, same ID twice, out-of-order messages, disconnect during send, duplicate incoming. Persist pending message before send and recover SENDING on restart. Test fake store with controllable ack.

## SDE-2 extensions and remaining work

Durable outbox, server sequence ordering and cursor pagination, reconnection with jitter and heartbeat, offline delivery via WorkManager when appropriate. Cancellation leaves SENDING for recovery; add reconciliation. Incoming duplicate server events require server/client ID uniqueness and upsert policy. Missing: actual DAO, socket, UI, older history and reconnection loop.

## Interview questions and answers

### 1. What is optimistic UI?

Insert a local pending message immediately rather than waiting for server; update delivery state after acknowledgement.

### 2. Why distinguish client ID and server ID?

Client ID enables retries and echo reconciliation before a server ID exists; server ID identifies the authoritative stored message.

### 3. What if server ack is lost?

Retry with same client ID; server must deduplicate and return existing acknowledgement.

### 4. Can you order messages by device time alone?

Not reliably across devices due to clock skew. Use server sequence/time plus deterministic tie-breaker.

### 5. How to paginate older messages?

Request before oldest server cursor; insert/upsert in DB and preserve scroll anchor rather than jumping to bottom.

### 6. How to reconnect safely?

Use bounded exponential backoff with jitter, connection generation, heartbeat and resume cursor for missed events.

### 7. How should WebSocket lifecycle be owned?

An explicit session/application scope if background continuity needed, or screen scope if not; close listener and socket on cancellation.

### 8. What is a durable outbox?

Pending sends stored locally before network transmission and drained later; acknowledgement transitions them atomically.

### 9. How to avoid duplicate messages?

Unique client/server IDs, idempotent send contract, upsert incoming echoes and reconcile message identity.

### 10. Why separate transport state from message state?

Connection disconnected does not imply every message failed; each message has independent delivery status and retry semantics.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 08. Download Manager

## Follow this assignment

1. Start at [DownloadScreen.kt](assignments/08-download-manager/android/DownloadScreen.kt), the Compose entry point.
2. Follow callbacks and state in [DownloadViewModel.kt](assignments/08-download-manager/android/DownloadViewModel.kt).
3. Read [A08Transfers.kt](assignments/08-download-manager/core/A08Transfers.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** DownloadScreen queue/pause/cancel → DownloadViewModel → TransferManager → simulated progress → shared TransferContent.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Shared pieces:** the [transfer engine](assignments/08-download-manager/core/A08Transfers.kt) and [transfer renderer](app/src/main/java/handbook/android/shared/TransferContent.kt). Each assignment owns its screen and ViewModel.

**Syllabus:** Google Keep Document.pdf, pp. 8-9.

**Implementation status:** Compose simulated transfer scheduler; HTTP file adapter, durable workers and byte-range resume pending.

**Reference Kotlin:** [A08Transfers.kt](assignments/08-download-manager/core/A08Transfers.kt)

**Compose demo:** [android/](assignments/08-download-manager/android). See the coverage report for missing production integrations.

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

---

# 09. Shopping Cart and Wishlist

## Follow this assignment

1. Start at [CartScreen.kt](assignments/09-shopping-cart-and-wishlist/android/CartScreen.kt), the Compose entry point.
2. Follow callbacks and state in [CartViewModel.kt](assignments/09-shopping-cart-and-wishlist/android/CartViewModel.kt).
3. Read [A09Cart.kt](assignments/09-shopping-cart-and-wishlist/core/A09Cart.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** CartScreen quantity/wishlist/coupon → CartViewModel → CartStore → CartState → screen.

**Regression tests:** [test/](assignments/09-shopping-cart-and-wishlist/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 9-10.

**Implementation status:** Compose cart/wishlist/coupon; in-memory persistence; Room and server sync pending.

**Reference Kotlin:** [A09Cart.kt](assignments/09-shopping-cart-and-wishlist/core/A09Cart.kt)

**Compose demo:** [android/](assignments/09-shopping-cart-and-wishlist/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Add/remove, quantity limits, subtotal/coupon/final price, persistent cart and wishlist. Business rules not in Composable.

## Architecture and data flow

Product model -> CartStore -> CartPersistence -> immutable CartState -> UI. Map keyed by product ID; totals derived from current items, not separately mutable state.

## Implementation explanation

Store serializes transformations with Mutex. Quantity clamped 0..99; zero removes product. Integer minor units avoid floating-point price error. Math.addExact/multiplyExact detect overflow. SAVE10 is a deterministic mock coupon. Persist before publishing state. Wishlist toggles by ID.

## Edge cases and testing plan

Negative and extreme delta, zero removal, invalid coupon, overflow, concurrent increments, persistence failure. Assert finalPrice equals subtotal less discount, restore same snapshot after restart.

## SDE-2 extensions and remaining work

Room transaction for line items/coupon/wishlist, flow-backed authoritative DB, server pricing/tax/stock, coupon eligibility and expiry. Persisted state must be read at startup; cancellation after durable commit can leave in-memory state stale, solved by observing DB. Missing: actual Room persistence, UI, server sync and real coupon rules.

## Interview questions and answers

### 1. Why store price in minor units?

Integer arithmetic avoids binary floating-point rounding errors; define currency and rounding explicitly.

### 2. Why derive total instead of store it?

Derived total cannot silently diverge from item quantities when an update is missed.

### 3. What does immutable UI state mean?

Replace snapshots rather than mutate existing collections in place, making updates observable and predictable.

### 4. How prevent lost concurrent increments?

Serialize read-modify-write under Mutex or use an atomic database update/transaction.

### 5. Should coupon discount come from client?

Client can preview; server is authoritative for checkout and validates eligibility, time and discount policy.

### 6. What happens at quantity zero?

Remove item from cart rather than store an invalid zero-quantity line.

### 7. How handle stock changes?

Validate with server at checkout and surface adjustments; local optimistic quantity is not reservation.

### 8. Why use a Room transaction?

Ensure item/coupon changes persist atomically and observers see a consistent total calculation input.

### 9. What if persistence fails?

Do not publish committed UI state; surface error and allow retry. Durable state should be authoritative.

### 10. How reconcile multiple devices?

Use server versions and merge/replace policy; handle conflict and idempotent updates rather than trusting last local state.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 10. Notes Application

## Follow this assignment

1. Start at [NotesScreen.kt](assignments/10-notes-application/android/NotesScreen.kt), the Compose entry point.
2. Follow callbacks and state in [NotesViewModel.kt](assignments/10-notes-application/android/NotesViewModel.kt).
3. Read [A10Notes.kt](assignments/10-notes-application/core/A10Notes.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** NotesScreen search/save/delete/undo → NotesViewModel → NotesRepository → DemoNotes → notes flow → screen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 10-11.

**Implementation status:** Compose notes CRUD/search/sort/undo; in-memory store, Room and process restoration pending.

**Reference Kotlin:** [A10Notes.kt](assignments/10-notes-application/core/A10Notes.kt)

**Compose demo:** [android/](assignments/10-notes-application/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

CRUD notes, local persistence, reactive search and sorting, empty states, deletion confirmation and undo.

## Architecture and data flow

NotesScreen/NoteEditor -> NoteViewModel -> NotesRepository -> NotesStore (Room contract). Query and sort preferences combine with observable notes.

## Implementation explanation

NotesRepository.search combines notes, 300ms-debounced normalized query and sort mode. Filter title/body case-insensitively; sort creation or modified date with ID tie-breaker. save rejects fully blank notes. delete returns snapshot for undo; insertIfAbsent prevents undo overwriting a recreated note.

## Edge cases and testing plan

Empty query, whitespace note, rapid typing, same timestamps, search after note changes, delete then undo while note with same ID exists. Test DAO insert conflict and transactional undo. Small data in-memory filtering only; large lists should use SQL/FTS.

## SDE-2 extensions and remaining work

Room DAO Flow with parameterized query, flatMapLatest on query, FTS index for large datasets, editor draft via SavedStateHandle or persistent draft. Define last-write/merge policy for simultaneous edit. Missing: concrete DAO/UI, undo Snackbar timer and process-restored editor.

## Interview questions and answers

### 1. Why Flow from Room for notes?

Observable query re-emits after relevant table changes, keeping list and search in sync without manual refresh.

### 2. When should filtering move to SQL?

Large datasets, paging or indexing needs; avoid reading all rows and filtering repeatedly on main.

### 3. Why combine query and sort with data?

Any of the three changing should recompute the visible list from current inputs.

### 4. How avoid SQL injection?

Use bound DAO query parameters; never interpolate raw user input into SQL.

### 5. Why debounce local search?

It avoids expensive filtering/query churn during rapid typing; small datasets may not need debounce.

### 6. What should a note ID be?

Stable unique ID created once, independent of title or list position.

### 7. How implement undo safely?

Capture deleted snapshot and reinsert only if absent, or use a soft-delete tombstone with a transaction.

### 8. Does ViewModel persist editor draft across process death?

Not by itself. SavedStateHandle for small drafts or a durable store for larger/important content.

### 9. How handle conflicting edits?

Compare versions or modified timestamps; choose explicit conflict resolution rather than silent accidental overwrite.

### 10. Why separate editor and list ViewModels?

Their lifecycle and state responsibilities differ. Shared repository synchronizes persistent data without UI state coupling.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 11. Event Logger and Analytics SDK

## Follow this assignment

1. Start at [AnalyticsScreen.kt](assignments/11-event-logger-and-analytics-sdk/android/AnalyticsScreen.kt), the Compose entry point.
2. Follow callbacks and state in [AnalyticsViewModel.kt](assignments/11-event-logger-and-analytics-sdk/android/AnalyticsViewModel.kt).
3. Read [A11Analytics.kt](assignments/11-event-logger-and-analytics-sdk/core/A11Analytics.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** AnalyticsScreen log/flush → AnalyticsViewModel → AnalyticsClient → DemoEvents + simulated acknowledgement → pending/status → screen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 11-12.

**Implementation status:** Compose SDK demo with fake acknowledgements and memory queue; Room and WorkManager pending.

**Reference Kotlin:** [A11Analytics.kt](assignments/11-event-logger-and-analytics-sdk/core/A11Analytics.kt)

**Compose demo:** [android/](assignments/11-event-logger-and-analytics-sdk/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Public logEvent API, queue and batch events, persist, retry, configurable batch size/interval, process recovery and duplicate prevention.

## Architecture and data flow

AnalyticsClient -> EventQueue (Room) -> uploader -> server acknowledgement -> delete acknowledged rows. Unique event IDs; WorkManager triggers flush. Dependency injection keeps SDK independent of app UI.

## Implementation explanation

logEvent validates event and copies properties. flush is mutex-serialized, takes oldest batch, uploads, intersects ack IDs with sent IDs, deletes only acknowledged events. A failed upload leaves queue untouched. Batch size is configurable; scheduling is intentionally external.

## Edge cases and testing plan

Partial ack, no ack, server accepted but response lost, process death after upload and before delete, two flushes, queue capacity. Fake queue and uploader verify only confirmed IDs removed. Limit payload size and avoid collecting secrets/PII.

## SDE-2 extensions and remaining work

Room durable queue and transactional claim/lease for multiple workers, unique WorkManager job with connectivity/backoff, configurable interval and queue bounds, explicit consent. Missing: actual persistence, scheduler, network adapter, SDK packaging and delivery telemetry.

## Interview questions and answers

### 1. What delivery guarantee can this SDK offer?

At-least-once when durable queue and eventual retries exist; duplicates are possible if acknowledgement is lost. Server deduplication provides logical idempotency.

### 2. Why batch events?

Fewer network requests and radio wakeups, lower overhead, at the cost of delayed delivery.

### 3. Why persist before upload?

Memory is lost on process death; durable insertion protects events already accepted by the SDK.

### 4. When delete an event?

Only after explicit server acknowledgement, not merely after sending a request.

### 5. How handle HTTP 429?

Respect Retry-After and bounded exponential backoff with jitter; avoid tight retry loops.

### 6. How avoid multiple workers sending same batch?

Unique work plus DB claim/lease transaction; local Mutex alone does not protect across processes.

### 7. What if queue grows unbounded?

Cap size/age, define drop priority and report dropped events; avoid disk exhaustion.

### 8. What should public SDK API expose?

A minimal typed event interface, configuration and lifecycle/flush contract; hide persistence and networking implementations.

### 9. Why not promise exactly-once delivery?

Network failure creates ambiguity after server acceptance; deduplication and durable IDs are necessary across both sides.

### 10. How test batching?

Seed more than batch size, mock partial ack and errors, assert selected IDs, retained rows and retry behavior.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 12. Multi-Screen Application and Navigation

## Follow this assignment

1. Start at [NavigationScreen.kt](assignments/12-multi-screen-application-and-navigation/android/NavigationScreen.kt), the Compose entry point.
2. Follow callbacks and state in [NavigationViewModel.kt](assignments/12-multi-screen-application-and-navigation/android/NavigationViewModel.kt).
3. Read [A12Navigation.kt](assignments/12-multi-screen-application-and-navigation/core/A12Navigation.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** NavigationScreen → ShoppingGraph (products → details → cart / wishlist) → NavigationViewModel → CartStore → shared state across destinations.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Cart logic:** this assignment owns its ViewModel and shopping graph and reuses [the cart domain from assignment 09](assignments/09-shopping-cart-and-wishlist/core/A09Cart.kt).

**Syllabus:** Google Keep Document.pdf, pp. 12.

**Implementation status:** Compose nested shopping graph, ID arguments and shared cart; deep links and durable restoration pending.

**Reference Kotlin:** [A12Navigation.kt](assignments/12-multi-screen-application-and-navigation/core/A12Navigation.kt)

**Compose demo:** [android/](assignments/12-multi-screen-application-and-navigation/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Product list/details/search/wishlist/cart, navigate by IDs, shared state, back stack, deep links and no needless re-fetch.

## Architecture and data flow

Navigation Compose graph -> screen ViewModels scoped to entries -> shared cart repository -> Room. SavedStateHandle carries route IDs; route types define valid destinations. Product details reads by ID.

## Implementation explanation

Destination sealed interface enumerates routes. Details validates positive ID; parseProductId handles invalid input. HandbookApp demonstrates NavHost with per-entry ViewModels, but is not the requested shopping navigation graph. In a full solution register typed or validated product/{id} and external deep link, then render details from repository.

## Edge cases and testing plan

Invalid and missing IDs, duplicate navigation, rotate details, navigate back to prior list, process restore, deep link to absent product, shared cart across screens. Use TestNavHostController for UI tests.

## SDE-2 extensions and remaining work

Scope cart repository to application or feature graph; preserve selected tab/search in SavedStateHandle; cache list by freshness; launchSingleTop only when duplicates are undesirable. Validate external deep links and authorization. Missing: actual five-screen graph, deep-link registration and navigation tests.

## Interview questions and answers

### 1. Why pass IDs instead of whole objects?

Small stable arguments avoid stale or oversized objects and enable repository reload after recreation.

### 2. What is a NavBackStackEntry?

A destination instance with lifecycle, SavedStateRegistry and ViewModelStore; it determines ViewModel scope.

### 3. Screen versus graph-scoped ViewModel?

Screen scope isolates state per entry; graph scope shares temporary state across destinations in that feature.

### 4. Where should cart state live?

Shared repository backed by durable storage; multiple screen ViewModels observe it rather than owning competing copies.

### 5. What does SavedStateHandle restore?

Small serializable saved state across eligible process recreation, not arbitrary dependencies or persistent business data.

### 6. Why might navigating back re-fetch?

Recreating ViewModel or restarting cold Flow may trigger fetch; retain screen state and use repository cache/freshness policy.

### 7. How do you handle malformed deep links?

Validate path/arguments, authorization and existence; display error or safe destination instead of crashing.

### 8. When use launchSingleTop?

When navigating to a destination already at top should not create another copy, such as top-level tabs.

### 9. How preserve tab back stacks?

Save/restore state with popUpTo options for top-level navigation; keep each graph's back-stack semantics explicit.

### 10. How test navigation without real backend?

Inject fake repositories and TestNavHostController, click screen actions, assert current destination and arguments.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 13. Timer and Stopwatch

## Follow this assignment

1. Start at [StopwatchScreen.kt](assignments/13-timer-and-stopwatch/android/StopwatchScreen.kt), the Compose entry point.
2. Follow callbacks and state in [StopwatchViewModel.kt](assignments/13-timer-and-stopwatch/android/StopwatchViewModel.kt).
3. Read [A13Timer.kt](assignments/13-timer-and-stopwatch/core/A13Timer.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** StopwatchScreen start/pause/lap/reset → StopwatchViewModel → monotonic Stopwatch → display/laps flows → screen.

**Regression tests:** [test/](assignments/13-timer-and-stopwatch/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 12-13.

**Implementation status:** Android demo: android/StopwatchViewModel.

**Reference Kotlin:** [A13Timer.kt](assignments/13-timer-and-stopwatch/core/A13Timer.kt)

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

---

# 14. Music Player

## Follow this assignment

1. Start at [MusicScreen.kt](assignments/14-music-player/android/MusicScreen.kt), the Compose entry point.
2. Follow `MusicScreen` into [PlaybackService.kt](assignments/14-music-player/android/PlaybackService.kt), the Media3 service.
3. Read [A14Player.kt](assignments/14-music-player/core/A14Player.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** MusicScreen document picker → MediaController → PlaybackService → ExoPlayer / MediaSession → position and playback state → screen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 13-14.

**Implementation status:** Compose document picker and MediaController plus MediaSessionService; device verification and durable URI grants pending.

**Reference Kotlin:** [A14Player.kt](assignments/14-music-player/core/A14Player.kt)

**Compose demo:** [android/](assignments/14-music-player/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Songs, play/pause/next/previous/seek, progress, background playback, media notification, audio focus and headset disconnect.

## Architecture and data flow

ExoPlayer owned by MediaSessionService -> MediaSession -> MediaController in repository -> ViewModel -> Compose. Core playerState projects controller values.

## Implementation explanation

PlaybackService creates ExoPlayer and MediaSession once, enables audio focus and becoming-noisy handling, returns session to controller, releases resources on destroy. Core clamps position and maps unknown duration to null. UI should connect asynchronously, observe Player.Listener and poll position while playing; release controller when owner ends.

## Edge cases and testing plan

Unknown duration, seeking past end, rapid next/pause, incoming call/audio focus loss, headset removal, screen rotation and notification interaction. Use a fake player/controller for state transitions; actual audio requires device/instrumentation.

## SDE-2 extensions and remaining work

Playlist IDs and media metadata; MediaController.Builder(...).buildAsync() with safe cancellation and releaseFuture; notification/media controls via session; persist media item and resume position; service lifecycle restrictions. Missing: actual song picker/playlist, controller/UI, playback restoration and device validation.

## Interview questions and answers

### 1. Why service owns player?

Playback lifetime may exceed UI lifetime; service is independent of individual Activities and can provide background media controls.

### 2. What is MediaSession?

It exposes player state and commands to controllers, including system media controls, and coordinates metadata and playback interactions.

### 3. Why use MediaController in UI?

It communicates with service-owned session without creating a second independent player.

### 4. What is audio focus?

OS coordination of competing audio apps; player should pause, duck or resume according to focus and user intent.

### 5. What is becoming-noisy handling?

Pause or adapt when output route changes unexpectedly, e.g. headphones disconnect, to avoid sudden speaker playback.

### 6. How keep progress accurate?

Observe player events and sample controller.currentPosition while needed, rather than incrementing arbitrary counters.

### 7. How handle unknown duration?

Expose nullable duration; avoid division by zero and disable inappropriate seeking until known.

### 8. What should happen when UI rotates?

Controller may reconnect; service playback remains uninterrupted, and UI reads current session state.

### 9. Which resources must be released?

Player, MediaSession, controller/future, listeners and progress jobs by their respective owners.

### 10. Does a foreground service allow any background start?

No. OS restrictions still apply; user-initiated playback and correctly declared media service type are important.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 15. Location Tracking

## Follow this assignment

1. Start at [LocationScreen.kt](assignments/15-location-tracking/android/LocationScreen.kt), the Compose entry point.
2. Follow callbacks and state in [LocationViewModel.kt](assignments/15-location-tracking/android/LocationViewModel.kt).
3. Read [A15Location.kt](assignments/15-location-tracking/core/A15Location.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** LocationScreen toggle → LocationViewModel → simulated coordinates → filteredLocations → history flow → screen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 14-15.

**Implementation status:** Compose simulated coordinates/history; real permission, fused provider and service pending.

**Reference Kotlin:** [A15Location.kt](assignments/15-location-tracking/core/A15Location.kt)

**Compose demo:** [android/](assignments/15-location-tracking/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Request permissions, current coordinates, live updates, start/stop, history, local persistence, handle denied/revoked permission and permitted background tracking.

## Architecture and data flow

FusedLocationProviderClient callback -> callbackFlow -> filteredLocations -> repository -> Room/history -> ViewModel -> Compose. Foreground service for explicit background tracking if permitted.

## Implementation explanation

Core accepts coordinates in valid ranges and accuracy threshold, deduplicates adjacent elapsed timestamps. Platform adapter should check permission, register LocationCallback, trySend results and call removeLocationUpdates in awaitClose. Use elapsedRealtimeNanos converted to ms for freshness; treat approximate location as separate mode rather than hard failure.

## Edge cases and testing plan

Denied permission, approximate only, revocation while active, provider disabled, stale or inaccurate fix, cancellation and callback unregister, background restrictions. Test fake location flow and track history insert ordering.

## SDE-2 extensions and remaining work

Adapt intervals/distance to battery needs; explicit stop and ongoing notification; persist selected points, avoid unnecessary precise location collection, handle service kill with user consent. Missing: real FusedLocationProviderClient, permission UI, foreground service and persistence.

## Interview questions and answers

### 1. Coarse versus fine permission?

Coarse grants approximate location; fine enables more precise location when user allows. Design useful degraded mode.

### 2. Why use callbackFlow?

It bridges listener callbacks into cancellable Flow with thread-safe trySend and awaitClose cleanup.

### 3. Why awaitClose?

Keeps callback flow active and unregisters listener when collector is cancelled, preventing leaks and unnecessary battery usage.

### 4. How choose update intervals?

Based on UX, motion and battery; high accuracy and frequent updates increase energy use.

### 5. Can you rely on lastLocation?

It may be null or stale. Check elapsed timestamp and accuracy; request fresh location if necessary.

### 6. Why use monotonic location timestamp?

It supports age calculation within a boot unaffected by wall-clock adjustments.

### 7. What if permission is revoked during tracking?

Stop updates, handle SecurityException, reflect permission state and prompt only when user initiates relevant action.

### 8. Can you start a location service from background anytime?

No. Foreground service start and while-in-use permission restrictions apply; verify current platform rules for chosen target SDK.

### 9. What should you persist?

Only necessary user-authorized history with timestamps/accuracy and explicit retention policy.

### 10. How test location without moving?

Inject deterministic Flow of synthetic points and permission state; test filtering, lifecycle and data persistence separately.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 16. File Upload Manager

## Follow this assignment

1. Start at [UploadScreen.kt](assignments/16-file-upload-manager/android/UploadScreen.kt), the Compose entry point.
2. Follow callbacks and state in [UploadViewModel.kt](assignments/16-file-upload-manager/android/UploadViewModel.kt).
3. Read [A16Upload.kt](assignments/16-file-upload-manager/core/A16Upload.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** UploadScreen document URI/queue/pause/cancel → UploadViewModel → TransferManager (assignment 08) → simulated progress → shared TransferContent.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Shared pieces:** the [transfer engine](assignments/08-download-manager/core/A08Transfers.kt) and [transfer renderer](app/src/main/java/handbook/android/shared/TransferContent.kt). Each assignment owns its screen and ViewModel.

**Syllabus:** Google Keep Document.pdf, pp. 15.

**Implementation status:** Compose document picker and simulated scheduler; actual multipart streaming, URI grants and persistence pending.

**Reference Kotlin:** [A16Upload.kt](assignments/16-file-upload-manager/core/A16Upload.kt)

**Compose demo:** [android/](assignments/16-file-upload-manager/android). See the coverage report for missing production integrations.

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

---

# 17. Custom Canvas and Drawing Component

## Follow this assignment

1. Start at [DrawingScreen.kt](assignments/17-custom-canvas-and-drawing-component/android/DrawingScreen.kt), the Compose entry point.
2. Follow callbacks and state in [DrawingViewModel.kt](assignments/17-custom-canvas-and-drawing-component/android/DrawingViewModel.kt).
3. Read [A17Drawing.kt](assignments/17-custom-canvas-and-drawing-component/core/A17Drawing.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** DrawingScreen drag gesture → DrawingViewModel → Drawing.add/undo/redo/clear → drawing flow → Canvas.

**Regression tests:** [test/](assignments/17-custom-canvas-and-drawing-component/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 15-16.

**Implementation status:** Android demo: android/DrawingViewModel and Canvas gesture sample.

**Reference Kotlin:** [A17Drawing.kt](assignments/17-custom-canvas-and-drawing-component/core/A17Drawing.kt)

## Problem statement and acceptance criteria

Freehand strokes, brush size/color, erase, clear, undo/redo, gestures, rotation state and export image.

## Architecture and data flow

Pointer input -> transient stroke points -> committed immutable Stroke -> Drawing history -> Compose Canvas. ViewModel owns committed drawing; active pointer stroke stays local.

## Implementation explanation

Drawing.add copies points and records previous strokes; erase removes selected index; clear commits empty list; undo and redo move snapshots; new edit clears redo. History capped at 50 snapshots. Demo uses detectDragGestures, draws line segments, and commits at drag end. Current demo fixed black width, no image export.

## Edge cases and testing plan

Undo after clear, redo after undo, new edit clears redo, cancellation during gesture, single point, resize/orientation, long stroke memory use. Test model independent of rendering. Draw at normalized coordinates or transform document coordinates after resize in full implementation.

## SDE-2 extensions and remaining work

Brush palette and width selector; stroke hit testing for eraser; use Path or incremental drawing for large input; snapshot or rasterize to Bitmap off main where safe, save via MediaStore/document picker. Missing: brush controls, erase UI, export, process persistence, scalable rendering and single-tap dots.

## Interview questions and answers

### 1. Why separate active and committed strokes?

Pointer updates are frequent; keep transient state local and commit one undo operation at gesture end.

### 2. How implement undo/redo?

Maintain past and future stacks (or command log). Undo moves current to future; redo reverses; new action clears future.

### 3. Why bound undo history?

Long drawings consume memory; bound commands/snapshots and consider structural sharing or checkpoints.

### 4. What is pointerInput used for?

Coroutine-based gesture handling; keys control restart when dependencies change and cancellation follows composition.

### 5. How support eraser?

Stroke hit testing removes selected strokes, or pixel erase uses compositing; choose semantics consistent with undo and export.

### 6. Why document coordinates rather than screen pixels?

A stable coordinate system allows rendering on different sizes and densities after rotation.

### 7. How avoid excessive recomposition?

Confine fast pointer state to draw layer and avoid rebuilding unrelated UI; simplify/sample points and cache paths.

### 8. How export drawing?

Render document strokes into bounded Bitmap at chosen resolution and save through appropriate storage API, handling IO errors.

### 9. Why not store Bitmap in SavedStateHandle?

Large state can exceed Bundle transaction limits. Persist document/file and store only ID or path.

### 10. What tests are most valuable?

Deterministic undo/redo/clear/erase invariants, history bounds and coordinate mapping; UI tests for gesture and export behavior.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 18. Multi-Source API Aggregator

## Follow this assignment

1. Start at [AggregationScreen.kt](assignments/18-multi-source-api-aggregator/android/AggregationScreen.kt), the Compose entry point.
2. Follow callbacks and state in [AggregationViewModel.kt](assignments/18-multi-source-api-aggregator/android/AggregationViewModel.kt).
3. Read [A18Aggregator.kt](assignments/18-multi-source-api-aggregator/core/A18Aggregator.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** AggregationScreen refresh → AggregationViewModel → dashboard independent mock sources → per-section results → screen.

**Regression tests:** [test/](assignments/18-multi-source-api-aggregator/test).

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 16-17.

**Implementation status:** Android demo: android/AggregationViewModel; mock independent sources.

**Reference Kotlin:** [A18Aggregator.kt](assignments/18-multi-source-api-aggregator/core/A18Aggregator.kt)

## Problem statement and acceptance criteria

Fetch weather/news/rates concurrently, independent loading/errors, individual retry, refresh all, partial failure and cancellation.

## Architecture and data flow

Map of named suspend sources -> channelFlow launches one child each -> independent Section updates -> ViewModel map -> dashboard UI.

## Implementation explanation

Each child emits Loading, invokes source with timeout, maps success/error and sends final state. Timeout is handled locally only when outer context still active; cancellation rethrows. All children owned by channelFlow; errors converted within child to avoid siblings failing. ViewModel cancels previous refresh and starts new collection. Demo uses mocked sections.

## Edge cases and testing plan

One source fails, others finish; slow source times out, outer cancellation stops all; refresh during active load, individual retry does not clear other sections. Test elapsed virtual time equals slowest concurrent call rather than sum.

## SDE-2 extensions and remaining work

Maintain per-section job or generation for independent retry; preserve stale data during refresh; use Semaphore for bounded parallelism if sources many; typed source models not strings. Missing: actual APIs, per-section retry UI and stale-data display.

## Interview questions and answers

### 1. coroutineScope versus supervisorScope?

coroutineScope cancels siblings on unhandled child failure; supervisorScope isolates sibling failures, but exceptions still need explicit handling.

### 2. Why not await all before rendering?

A slow or failed section blocks faster data. Emit each independent result as soon as ready.

### 3. async versus launch?

async produces Deferred result; launch returns Job for side-effect work. Both should be structured children.

### 4. Does awaitAll preserve partial success?

It fails promptly when a deferred fails. Wrap outcomes individually or emit results independently for partial-failure UX.

### 5. How handle timeout without swallowing cancellation?

Catch local TimeoutCancellationException, verify outer context still active, rethrow ordinary CancellationException.

### 6. Why use channelFlow?

It permits multiple concurrent child producers to send safely into a Flow, unlike arbitrary concurrent emit on flow builder.

### 7. How refresh one section only?

Track a per-section job/generation and update only that map entry, leaving other content and requests unchanged.

### 8. How limit parallelism?

Semaphore.withPermit or a bounded dispatcher for blocking IO; choose limit based on service/network capacity.

### 9. Why map errors per section?

Independent data sources have independent outcomes; one overall Error would discard valid content.

### 10. How prove requests run concurrently?

Use runTest with fake sources and controlled delays; assert each starts before first finishes and total virtual time approximates maximum delay.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 19. Notification System

## Follow this assignment

1. Start at [RemindersScreen.kt](assignments/19-notification-system/android/RemindersScreen.kt), the Compose entry point.
2. Follow callbacks and state in [RemindersViewModel.kt](assignments/19-notification-system/android/RemindersViewModel.kt).
3. Read [A19Reminders.kt](assignments/19-notification-system/core/A19Reminders.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** RemindersScreen save/edit/delete → RemindersViewModel → ReminderRepository → in-memory store and scheduler → rows/fired flows → screen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 17-18.

**Implementation status:** Compose in-app reminder scheduler; OS alarms/notifications, persistence and reboot recovery pending.

**Reference Kotlin:** [A19Reminders.kt](assignments/19-notification-system/core/A19Reminders.kt)

**Compose demo:** [android/](assignments/19-notification-system/android). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Create/edit/delete reminders, schedule notifications, action buttons, permission and channels, persistence, reboot reschedule.

## Architecture and data flow

ReminderViewModel -> ReminderRepository -> Room store (authority) -> ReminderScheduler (AlarmManager or WorkManager) -> BroadcastReceiver -> NotificationManager.

## Implementation explanation

save validates ID/title, persists then cancels old system schedule and schedules enabled reminder. delete removes DB then cancels pending alarm. reconcile schedules enabled future entries. Scheduler must use stable PendingIntent identity and receiver must re-read DB to guard against races or stale alarms.

## Edge cases and testing plan

Edit same ID, disable, delete before firing, notification permission denied, exact alarm access unavailable, reboot, clock/timezone changes, duplicate receive. Fake scheduler asserts cancel/schedule calls; test receiver on device.

## SDE-2 extensions and remaining work

Use immutable PendingIntent with stable request code or unique data URI, notification channels on API 26+, POST_NOTIFICATIONS permission on API 33+, BOOT_COMPLETED receiver where applicable, exact scheduling only with eligibility/access. Missing: concrete Room/AlarmManager/notification code, receiver, reboot and UI.

## Interview questions and answers

### 1. AlarmManager versus WorkManager?

AlarmManager for time-based user events; WorkManager for deferrable persistent work. Exact alarm use requires appropriate access and justification.

### 2. What is a notification channel?

User-controllable category required on Android 8+; notification importance and sound settings are associated with channel.

### 3. What does POST_NOTIFICATIONS control?

Android 13+ runtime permission to post most notifications; denied permission requires graceful behavior and contextual request.

### 4. How identify a PendingIntent?

Matching depends on operation, request code and Intent filter identity; extras alone do not distinguish otherwise identical intents.

### 5. Why FLAG_IMMUTABLE?

Prevent other senders from modifying intent fields when mutability is unnecessary, reducing risk.

### 6. Why re-read DB on alarm delivery?

An old scheduled event may arrive after edit/delete; verify current enabled flag and matching schedule version before showing.

### 7. How survive reboot?

Persist reminder definitions and reconcile/reschedule using appropriate boot receiver; alarms generally do not survive reboot.

### 8. How avoid duplicate notifications?

Stable notification ID, idempotent processing and persisted delivery marker/version when needed.

### 9. Wall clock or elapsed time?

Wall clock for calendar reminders; elapsed time for relative durations. Handle timezone/clock changes explicitly.

### 10. What should happen if exact access is denied?

Explain limitation when exactness is core, offer inexact fallback where acceptable and don't bypass OS restrictions.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.

---

# 20. Real-Time Dashboard

## Follow this assignment

1. Start at [RealtimeScreen.kt](assignments/20-real-time-dashboard/android/RealtimeScreen.kt), the Compose entry point.
2. Follow callbacks and state in [RealtimeViewModel.kt](assignments/20-real-time-dashboard/android/RealtimeViewModel.kt).
3. Read [A20Realtime.kt](assignments/20-real-time-dashboard/core/A20Realtime.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** RealtimeScreen pause/resume → RealtimeViewModel → mock metric streams → liveMetrics → metrics flow → screen.

**Smoke coverage:** [the shared JVM smoke runner](scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 18-19.

**Implementation status:** Compose dashboard with mock Flow streams and pause/resume; WebSocket reconnection and load testing pending.

**Reference Kotlin:** [A20Realtime.kt](assignments/20-real-time-dashboard/core/A20Realtime.kt)

**Compose demo:** [android/](assignments/20-real-time-dashboard/android). See the coverage report for missing production integrations.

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
