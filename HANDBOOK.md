# Android SDE-2 Machine Coding Handbook

- [Event Logger and Analytics SDK](app/src/main/java/handbook/android/assignments/analyticssdk/README.md)
- [Multi-Source API Aggregator](app/src/main/java/handbook/android/assignments/apiaggregator/README.md)
- [API Integration and UI State Management](app/src/main/java/handbook/android/assignments/apiintegration/README.md)
- [Chat Application](app/src/main/java/handbook/android/assignments/chat/README.md)
- [Search with Debounce](app/src/main/java/handbook/android/assignments/debouncedsearch/README.md)
- [Download Manager](app/src/main/java/handbook/android/assignments/downloadmanager/README.md)
- [Custom Drawing Canvas](app/src/main/java/handbook/android/assignments/drawingcanvas/README.md)
- [Custom Image Loader](app/src/main/java/handbook/android/assignments/imageloader/README.md)
- [Pagination and Infinite Scrolling](app/src/main/java/handbook/android/assignments/infinitepagination/README.md)
- [Location Tracking](app/src/main/java/handbook/android/assignments/locationtracking/README.md)
- [Music Player](app/src/main/java/handbook/android/assignments/musicplayer/README.md)
- [Notes Application](app/src/main/java/handbook/android/assignments/notes/README.md)
- [Notification and Reminder System](app/src/main/java/handbook/android/assignments/notifications/README.md)
- [Offline-First Product Catalog](app/src/main/java/handbook/android/assignments/offlinecatalog/README.md)
- [Real-Time Dashboard](app/src/main/java/handbook/android/assignments/realtimedashboard/README.md)
- [Shopping Cart and Wishlist](app/src/main/java/handbook/android/assignments/shoppingcart/README.md)
- [Multi-Screen Shopping Navigation](app/src/main/java/handbook/android/assignments/shoppingnavigation/README.md)
- [Timer and Stopwatch](app/src/main/java/handbook/android/assignments/stopwatch/README.md)
- [Concurrent Ticket Booking](app/src/main/java/handbook/android/assignments/ticketbooking/README.md)
- [File Upload Manager](app/src/main/java/handbook/android/assignments/uploadmanager/README.md)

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

# Event Logger and Analytics SDK

## What this assignment is

An analytics client that queues events and uploads them in batches.

## What we solved

AnalyticsClient reads a bounded batch and removes only events that the server explicitly acknowledges. Unacknowledged events remain queued for a later flush. The current queue and acknowledgement transport are simulated.

## Start here and follow the flow

Start at [AnalyticsScreen.kt](app/src/main/java/handbook/android/assignments/analyticssdk/ui/AnalyticsScreen.kt). Follow its callbacks into [AnalyticsViewModel.kt](app/src/main/java/handbook/android/assignments/analyticssdk/viewmodel/AnalyticsViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** AnalyticsScreen log/flush → AnalyticsViewModel → AnalyticsClient → DemoEvents + simulated acknowledgement → pending/status → screen.

| File | Responsibility |
| --- | --- |
| [AnalyticsClient.kt](app/src/main/java/handbook/android/assignments/analyticssdk/data/AnalyticsClient.kt) | Feature repository, transport or persistence adapter |
| [DemoEvents.kt](app/src/main/java/handbook/android/assignments/analyticssdk/data/DemoEvents.kt) | Feature repository, transport or persistence adapter |
| [AnalyticsModels.kt](app/src/main/java/handbook/android/assignments/analyticssdk/domain/AnalyticsModels.kt) | Feature models, contracts and business rules |
| [AnalyticsScreen.kt](app/src/main/java/handbook/android/assignments/analyticssdk/ui/AnalyticsScreen.kt) | Compose screen and UI callbacks |
| [AnalyticsViewModel.kt](app/src/main/java/handbook/android/assignments/analyticssdk/viewmodel/AnalyticsViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Log several events and choose Flush batch of 3. Observe pending count and the acknowledgement status; inspect how the queue handles partial acknowledgements in the smoke scenario.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 11-12.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [AnalyticsClient.kt](app/src/main/java/handbook/android/assignments/analyticssdk/data/AnalyticsClient.kt)

**Compose demo:** [AnalyticsScreen.kt](app/src/main/java/handbook/android/assignments/analyticssdk/ui/AnalyticsScreen.kt). See the coverage report for remaining integrations.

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

# Multi-Source API Aggregator

## What this assignment is

A dashboard that loads independent sections without forcing every section to succeed or complete together.

## What we solved

The dashboard flow emits per-source loading/data/error results and contains individual failures. The ViewModel refreshes independent mock sources and retains their section states.

## Start here and follow the flow

Start at [AggregationScreen.kt](app/src/main/java/handbook/android/assignments/apiaggregator/ui/AggregationScreen.kt). Follow its callbacks into [AggregationViewModel.kt](app/src/main/java/handbook/android/assignments/apiaggregator/viewmodel/AggregationViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** AggregationScreen refresh → AggregationViewModel → dashboard independent mock sources → per-section results → screen.

| File | Responsibility |
| --- | --- |
| [DashboardAggregator.kt](app/src/main/java/handbook/android/assignments/apiaggregator/domain/DashboardAggregator.kt) | Feature models, contracts and business rules |
| [AggregationScreen.kt](app/src/main/java/handbook/android/assignments/apiaggregator/ui/AggregationScreen.kt) | Compose screen and UI callbacks |
| [AggregationViewModel.kt](app/src/main/java/handbook/android/assignments/apiaggregator/viewmodel/AggregationViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Refresh all sections. Weather succeeds, News simulates a failure, and Rates completes later. Observe partial results arriving independently.

## Testing and current limits

The existing regression tests are in [DashboardAggregatorTests.kt](app/src/test/java/handbook/android/assignments/apiaggregator/DashboardAggregatorTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 16-17.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [DashboardAggregator.kt](app/src/main/java/handbook/android/assignments/apiaggregator/domain/DashboardAggregator.kt)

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

# API Integration and UI State Management

## What this assignment is

A product-list screen backed by an HTTP API. The exercise is about representing loading, content, empty results, and failures as explicit UI state.

## What we solved

The Retrofit adapter maps remote prices into minor currency units. ProductStore retains existing data on refresh failures and prevents duplicate concurrent refreshes.

## Start here and follow the flow

Start at [ProductsScreen.kt](app/src/main/java/handbook/android/assignments/apiintegration/ui/ProductsScreen.kt). Follow its callbacks into [ProductsViewModel.kt](app/src/main/java/handbook/android/assignments/apiintegration/viewmodel/ProductsViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** ProductApi → ProductSource → ProductRepository → ProductStore.state → ProductsViewModel → ProductsScreen.

| File | Responsibility |
| --- | --- |
| [ProductApi.kt](app/src/main/java/handbook/android/assignments/apiintegration/data/ProductApi.kt) | Feature repository, transport or persistence adapter |
| [ProductRepository.kt](app/src/main/java/handbook/android/assignments/apiintegration/data/ProductRepository.kt) | Feature API repository |
| [Resource.kt](app/src/main/java/handbook/android/assignments/apiintegration/domain/Resource.kt) | API loading, success and error model |
| [ProductStore.kt](app/src/main/java/handbook/android/assignments/apiintegration/domain/ProductStore.kt) | Feature refresh rules and state |
| [ProductsScreen.kt](app/src/main/java/handbook/android/assignments/apiintegration/ui/ProductsScreen.kt) | Compose screen and UI callbacks |
| [ProductsViewModel.kt](app/src/main/java/handbook/android/assignments/apiintegration/viewmodel/ProductsViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Open the screen, pull to refresh, and observe the loading indicator and product rows. With networking unavailable, inspect the error and retry path.

## Testing and current limits

The existing regression tests are in [ProductStoreTests.kt](app/src/test/java/handbook/android/assignments/apiintegration/ProductStoreTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 3.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ProductStore.kt](app/src/main/java/handbook/android/assignments/apiintegration/domain/ProductStore.kt)

## Problem statement and acceptance criteria

Fetch https://fakestoreapi.com/products and show image, title, price, category. Loading, success, empty, error, retry, pull-to-refresh, duplicate request prevention and configuration change preservation are essential.

## Architecture and data flow

ProductApi -> ProductSource -> ProductRepository.products() -> ProductStore.state -> ProductsViewModel -> lifecycle-aware Compose. ProductDTO maps decimal price to minor units. No use case until business logic warrants one.

## Implementation explanation

ProductRepository emits Loading then Success or Error. attempt() rethrows CancellationException. ProductStore.tryLock drops overlapping refreshes; a finally block releases the gate. Success replaces data; error retains old items. ProductsViewModel owns refresh in viewModelScope. Coil loads thumbnails, LazyColumn keys use product ID.

## Edge cases and testing plan

Simulate HTTP 500 after a success; assert old list remains. Delay network and trigger two refreshes; expect one call. Return an empty array. Cancel while loading; expect gate released. Rotate device; expect ViewModel retained. Test invalid DTOs and timeout as separate failure paths.

## SDE-2 extensions and remaining work

Distinguish first load from refresh; map HTTP/network/parse failures into typed errors; consider offline cache for process death. A true retry policy should use bounded exponential backoff and only transient errors. Live API behavior still needs device verification; Android compilation is covered by the build checks.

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

# Chat Application

## What this assignment is

A message conversation with outgoing messages, delivery state, incoming messages, and retry after failure.

## What we solved

Messages have stable client IDs so retry and acknowledgement do not create duplicate logical messages. ChatRepository updates delivery state and reconciles incoming server acknowledgements. The current transport and message store are simulated/in memory.

## Start here and follow the flow

Start at [ChatScreen.kt](app/src/main/java/handbook/android/assignments/chat/ui/ChatScreen.kt). Follow its callbacks into [ChatViewModel.kt](app/src/main/java/handbook/android/assignments/chat/viewmodel/ChatViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** ChatScreen send/retry/receive → ChatViewModel → ChatRepository → DemoMessages + fake transport → message flow → screen.

| File | Responsibility |
| --- | --- |
| [ChatRepository.kt](app/src/main/java/handbook/android/assignments/chat/data/ChatRepository.kt) | Feature repository, transport or persistence adapter |
| [DemoMessages.kt](app/src/main/java/handbook/android/assignments/chat/data/DemoMessages.kt) | Feature repository, transport or persistence adapter |
| [ChatModels.kt](app/src/main/java/handbook/android/assignments/chat/domain/ChatModels.kt) | Feature models, contracts and business rules |
| [ChatScreen.kt](app/src/main/java/handbook/android/assignments/chat/ui/ChatScreen.kt) | Compose screen and UI callbacks |
| [ChatViewModel.kt](app/src/main/java/handbook/android/assignments/chat/viewmodel/ChatViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Send a normal message, then send a message beginning with ! to trigger the simulated failure. Inspect its delivery state, retry it, and simulate an incoming message.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 8.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ChatRepository.kt](app/src/main/java/handbook/android/assignments/chat/data/ChatRepository.kt)

**Compose demo:** [ChatScreen.kt](app/src/main/java/handbook/android/assignments/chat/ui/ChatScreen.kt). See the coverage report for remaining integrations.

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

# Search with Debounce

## What this assignment is

A search screen that reacts to text input without starting unnecessary requests for every keystroke.

## What we solved

SavedStateHandle retains the query. The search pipeline trims input, waits for a short debounce, and cancels the previous search as soon as a newer query arrives. The FakeStore adapter filters a fetched product list because that API has no search endpoint.

## Start here and follow the flow

Start at [SearchScreen.kt](app/src/main/java/handbook/android/assignments/debouncedsearch/ui/SearchScreen.kt). Follow its callbacks into [SearchViewModel.kt](app/src/main/java/handbook/android/assignments/debouncedsearch/viewmodel/SearchViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** SearchScreen.query → SavedStateHandle → searchStates (debounce/cancel) → SearchViewModel.state → ProductsList.

| File | Responsibility |
| --- | --- |
| [SearchPipeline.kt](app/src/main/java/handbook/android/assignments/debouncedsearch/domain/SearchPipeline.kt) | Feature models, contracts and business rules |
| [SearchScreen.kt](app/src/main/java/handbook/android/assignments/debouncedsearch/ui/SearchScreen.kt) | Compose screen and UI callbacks |
| [SearchViewModel.kt](app/src/main/java/handbook/android/assignments/debouncedsearch/viewmodel/SearchViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Type several characters quickly, change the query while a search is running, then clear it. Trace query changes through the search pipeline into the result list.

## Testing and current limits

The existing regression tests are in [SearchPipelineTests.kt](app/src/test/java/handbook/android/assignments/debouncedsearch/SearchPipelineTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 3-4.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [SearchPipeline.kt](app/src/main/java/handbook/android/assignments/debouncedsearch/domain/SearchPipeline.kt)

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

# Download Manager

## What this assignment is

A queue of transfers with bounded concurrency and visible progress and lifecycle state.

## What we solved

TransferManager limits active work, updates progress, and supports pause/cancel/restart state transitions. The demo runs deterministic simulated transfers and does not write downloaded files.

## Start here and follow the flow

Start at [DownloadScreen.kt](app/src/main/java/handbook/android/assignments/downloadmanager/ui/DownloadScreen.kt). Follow its callbacks into [DownloadViewModel.kt](app/src/main/java/handbook/android/assignments/downloadmanager/viewmodel/DownloadViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** DownloadScreen queue/pause/cancel → DownloadViewModel → TransferManager → simulated progress → shared TransferContent.

| File | Responsibility |
| --- | --- |
| [DownloadRepository.kt](app/src/main/java/handbook/android/assignments/downloadmanager/data/DownloadRepository.kt) | Feature repository, transport or persistence adapter |
| [DownloadScreen.kt](app/src/main/java/handbook/android/assignments/downloadmanager/ui/DownloadScreen.kt) | Compose screen and UI callbacks |
| [DownloadViewModel.kt](app/src/main/java/handbook/android/assignments/downloadmanager/viewmodel/DownloadViewModel.kt) | Feature state and scoped UI actions |
| [TransferManager.kt](app/src/main/java/handbook/android/shared/transfers/TransferManager.kt) | Common engine reused by assignments; feature repository owns its instance |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Queue three tasks, observe that only two run concurrently, pause or cancel one, then restart it. Inspect each state transition and progress update.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 8-9.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [TransferManager.kt](app/src/main/java/handbook/android/shared/transfers/TransferManager.kt)

**Compose demo:** [DownloadScreen.kt](app/src/main/java/handbook/android/assignments/downloadmanager/ui/DownloadScreen.kt). See the coverage report for remaining integrations.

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

# Custom Drawing Canvas

## What this assignment is

A touch drawing surface with committed strokes, an active gesture, undo, redo, and clear.

## What we solved

The screen records points from drag gestures and draws the current gesture separately from committed drawing state. Drawing keeps undo/redo history; a new edit after undo clears the redo branch.

## Start here and follow the flow

Start at [DrawingScreen.kt](app/src/main/java/handbook/android/assignments/drawingcanvas/ui/DrawingScreen.kt). Follow its callbacks into [DrawingViewModel.kt](app/src/main/java/handbook/android/assignments/drawingcanvas/viewmodel/DrawingViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** DrawingScreen drag gesture → DrawingViewModel → Drawing.add/undo/redo/clear → drawing flow → Canvas.

| File | Responsibility |
| --- | --- |
| [Drawing.kt](app/src/main/java/handbook/android/assignments/drawingcanvas/domain/Drawing.kt) | Feature models, contracts and business rules |
| [DrawingScreen.kt](app/src/main/java/handbook/android/assignments/drawingcanvas/ui/DrawingScreen.kt) | Compose screen and UI callbacks |
| [DrawingViewModel.kt](app/src/main/java/handbook/android/assignments/drawingcanvas/viewmodel/DrawingViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Draw multiple strokes, undo and redo them, clear the canvas, then undo the clear. Undo a stroke and draw a different one to inspect the redo-history rule.

## Testing and current limits

The existing regression tests are in [DrawingTests.kt](app/src/test/java/handbook/android/assignments/drawingcanvas/DrawingTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 15-16.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [Drawing.kt](app/src/main/java/handbook/android/assignments/drawingcanvas/domain/Drawing.kt)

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

# Custom Image Loader

## What this assignment is

An image-loading pipeline built from encoded bytes, a memory cache, disk storage, and HTTP transport.

## What we solved

The loader shares in-flight work for identical URLs and caches encoded bytes. The Android adapter enforces HTTPS and a download size limit, cancels HTTP requests with coroutines, and samples bitmap decoding to avoid unnecessarily large images. Disk eviction remains an exercise.

## Start here and follow the flow

Start at [ImageLoaderScreen.kt](app/src/main/java/handbook/android/assignments/imageloader/ui/ImageLoaderScreen.kt). Follow its callbacks into [ImageLoaderViewModel.kt](app/src/main/java/handbook/android/assignments/imageloader/viewmodel/ImageLoaderViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** ImageLoaderScreen URL → ImageLoaderViewModel.bitmap → ImageBytesLoader → memory cache / ImageDisk / HTTP → decoded bitmap → screen.

| File | Responsibility |
| --- | --- |
| [ImageBytesLoader.kt](app/src/main/java/handbook/android/assignments/imageloader/data/ImageBytesLoader.kt) | Feature repository, transport or persistence adapter |
| [ImageDisk.kt](app/src/main/java/handbook/android/assignments/imageloader/data/ImageDisk.kt) | Feature repository, transport or persistence adapter |
| [ImageLoaderScreen.kt](app/src/main/java/handbook/android/assignments/imageloader/ui/ImageLoaderScreen.kt) | Compose screen and UI callbacks |
| [ImageLoaderViewModel.kt](app/src/main/java/handbook/android/assignments/imageloader/viewmodel/ImageLoaderViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Enter an HTTPS image URL and choose Load twice. Both views request the same URL; follow the shared work and cache path. Try Cancel and an invalid URL.

## Testing and current limits

The existing regression tests are in [ImageCacheTests.kt](app/src/test/java/handbook/android/assignments/imageloader/ImageCacheTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 6-7.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ImageBytesLoader.kt](app/src/main/java/handbook/android/assignments/imageloader/data/ImageBytesLoader.kt)

**Compose demo:** [ImageLoaderScreen.kt](app/src/main/java/handbook/android/assignments/imageloader/ui/ImageLoaderScreen.kt). See the coverage report for remaining integrations.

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

# Pagination and Infinite Scrolling

## What this assignment is

A Jetpack Compose feed backed by AndroidX Paging 3. It loads more data as items are accessed, supports pull-to-refresh, and distinguishes initial, refresh, append and prepend load states.

## What we solved

The feature uses an injected repository and a fresh PagingSource per generation. Paging coordinates requests, caches the stream in the ViewModel scope, retries failed loads, and replaces obsolete generations. Existing rows remain visible while a refresh loads or fails. A bounded page window avoids retaining an indefinitely growing feed.

The included adapter is a **deterministic demo**, not a live HTTP integration: 150 uniquely identified products with simulated latency. UI error states are exercised through injected failing sources in JVM tests.

## Start here and follow the flow

**Runtime flow:** ApplicationContainer → PaginationRepository → Pager.flow → PaginationViewModel.cachedIn → collectAsLazyPagingItems → item access → ProductPagingSource → ProductPageSource.

| File | Responsibility |
| --- | --- |
| [ProductPageSource.kt](app/src/main/java/handbook/android/assignments/infinitepagination/domain/ProductPageSource.kt) | Product page and injectable offset/limit contract |
| [DemoProductPageSource.kt](app/src/main/java/handbook/android/assignments/infinitepagination/data/DemoProductPageSource.kt) | Generated demo adapter, separate from the ViewModel |
| [ProductPagingSource.kt](app/src/main/java/handbook/android/assignments/infinitepagination/data/ProductPagingSource.kt) | Load parameters, offsets, refresh keys and recoverable IO/HTTP errors |
| [PaginationRepository.kt](app/src/main/java/handbook/android/assignments/infinitepagination/data/PaginationRepository.kt) | Paging configuration and fresh source factory |
| [PaginationViewModel.kt](app/src/main/java/handbook/android/assignments/infinitepagination/viewmodel/PaginationViewModel.kt) | Constructor injection and ViewModel-scoped Paging cache |
| [PaginationScreen.kt](app/src/main/java/handbook/android/assignments/infinitepagination/ui/PaginationScreen.kt) | Stable keys, load-state presentation, retry and refresh |

All feature code stays here; reused models remain in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Open Pagination, scroll through the feed and pull to refresh. Loading more shows a footer; refreshing a populated feed uses the pull indicator while keeping rows. Scroll back after loading far ahead to reload dropped pages. Initial failures show a retry action; append/prepend errors keep existing rows and retry the failed load. A refresh failure reports that previous products are still shown.

## Testing and current limits

[Pagination tests](app/src/test/java/handbook/android/assignments/infinitepagination/PagerTests.kt) exercise load sizes, page boundaries, empty/final results, retry, cancellation, anchor refresh keys and Paging flow snapshots. [SmokeTests](app/src/test/java/handbook/android/SmokeTests.kt) retains one scenario for each of the twenty assignments. Tests use controlled sources, not live HTTP. Compose gestures and scroll restoration still need device verification.

**Syllabus:** Google Keep Document.pdf, pp. 4-5.

**Implementation status:** Paging 3 study implementation with an injectable generated data adapter.

**Reference Kotlin:** [ProductPagingSource.kt](app/src/main/java/handbook/android/assignments/infinitepagination/data/ProductPagingSource.kt)

## Problem statement and acceptance criteria

Load the first page, prefetch near the end, distinguish loading modes, retry the same failed request, stop at the last page, keep stable item keys, and refresh safely. The syllabus's manual pagination exercise is discussed in the interview answers; the running implementation uses Paging 3.

## Architecture and data flow

The repository constructs Pager with pageSize 20, initialLoadSize 40, prefetchDistance 5, placeholders disabled and maxSize 120. maxSize bounds retained pages on a best-effort basis, not an exact byte memory limit. A new ProductPagingSource is created on invalidation. The ViewModel uses cachedIn(viewModelScope); it does not construct data adapters or track a parallel next-page counter.

## Implementation explanation

The source honors loadSize. Append/refresh keys are start offsets; prepend keys are exclusive end offsets, so returning to earlier pages cannot overlap a larger initial page. getRefreshKey starts from the page nearest the current anchor. Successful loads supply previous/next keys; an empty page always ends forward pagination. IO and HTTP failures become LoadResult.Error; cancellation is rethrown and programming errors are not disguised as network errors.

Compose uses collectAsLazyPagingItems and stable product IDs. Reading products[index] informs Paging's prefetch logic. Separate refresh, append and prepend LoadState values drive progress and errors. retry() retries a failed load in the current generation; refresh() requests a new generation. The screen does not manually clear the list or launch threshold effects.

## Edge cases and testing plan

Cover larger initial loads followed by append/prepend, final partial pages, empty responses with stale totals, retries without advancing the offset, cancellation, refresh anchor keys after page dropping, and refresh replacing data. Snapshot tests exercise the actual Paging flow. No global deduplication set is kept: the source contract requires stable unique IDs across a snapshot, and a real changing dataset should use server cursors/snapshot tokens or database identity constraints.

## SDE-2 extensions and remaining work

Replace DemoProductPageSource with a real API adapter and define its paging consistency contract. Add Room plus RemoteMediator only if offline paging is required; cachedIn is not disk persistence or process restoration. Persist filters with SavedStateHandle if added. Paging is pinned to 3.3.6 to fit the existing Kotlin 2.0 / compileSdk 35 toolchain; newer releases should be assessed with a coordinated toolchain update.

## Official references

- [Paging load states](https://developer.android.com/topic/libraries/architecture/paging/load-state)
- [Testing Paging](https://developer.android.com/topic/libraries/architecture/paging/test)
- [Paging releases](https://developer.android.com/jetpack/androidx/releases/paging)

## Interview questions and answers

### 1. Why not check isLoading without synchronization?

In manual pagination, reserve a page and set loading atomically. Here Paging 3 coordinates loads; the screen does not maintain its own loading guard.

### 2. Why is the lock not held during API call?

A manual lock should protect state only. Our PagingSource performs suspend IO without a custom lock; Paging manages load coordination and invalidation.

### 3. How do you reject stale results?

Manual loaders can compare request generations. This implementation delegates refresh generations and source invalidation to Paging 3; CancellationException is rethrown so cooperative transport cancellation works.

### 4. Should next page increment when request starts?

No. Our PagingSource returns the next offset only with a successful LoadResult.Page. LoadResult.Error preserves the failed request for retry().

### 5. Initial loading versus append loading?

Initial loading has no rows; append retains rows and displays a footer. Their error presentations should also differ.

### 6. Why deduplicate by product ID?

Page boundaries can overlap and duplicate items may break stable keys. Our demo uses a stable snapshot with globally unique IDs. Paging 3 does not automatically deduplicate different pages: a changing real backend needs stable cursor/snapshot semantics or a Room table keyed by product ID.

### 7. What if a page contains no new rows?

An empty response returns nextKey = null, even if the reported total is stale. With a real cursor API, respect and validate the server cursor contract to avoid repeated-key loops.

### 8. What causes endless auto-retry in Compose?

A manual near-end effect can re-run after every error. Here item access supplies Paging prefetch hints; load errors show an explicit retry button, with no custom auto-retry effect.

### 9. When prefer cursor pagination?

Frequently changing datasets, where offsets may skip or repeat records after inserts; cursor must be stable and server-defined.

### 10. How does Paging 3 help?

It manages refresh/append/prepend, invalidation, load states, retries and page lifecycle. RemoteMediator coordinates remote fetches with a local database.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.


---

# Location Tracking

## What this assignment is

A stream of location points filtered into a useful recent history.

## What we solved

The core filters duplicate or inaccurate points. The ViewModel toggles collection and bounds the visible history. The current Android demo generates simulated coordinates; it does not request or collect device location.

## Start here and follow the flow

Start at [LocationScreen.kt](app/src/main/java/handbook/android/assignments/locationtracking/ui/LocationScreen.kt). Follow its callbacks into [LocationViewModel.kt](app/src/main/java/handbook/android/assignments/locationtracking/viewmodel/LocationViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** LocationScreen toggle → LocationViewModel → simulated coordinates → filteredLocations → history flow → screen.

| File | Responsibility |
| --- | --- |
| [LocationFilter.kt](app/src/main/java/handbook/android/assignments/locationtracking/domain/LocationFilter.kt) | Feature models, contracts and business rules |
| [LocationScreen.kt](app/src/main/java/handbook/android/assignments/locationtracking/ui/LocationScreen.kt) | Compose screen and UI callbacks |
| [LocationViewModel.kt](app/src/main/java/handbook/android/assignments/locationtracking/viewmodel/LocationViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Start tracking to generate points, inspect the history, and stop tracking. Read the core filter and smoke scenario for duplicate and accuracy behavior.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 14-15.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [LocationFilter.kt](app/src/main/java/handbook/android/assignments/locationtracking/domain/LocationFilter.kt)

**Compose demo:** [LocationScreen.kt](app/src/main/java/handbook/android/assignments/locationtracking/ui/LocationScreen.kt). See the coverage report for remaining integrations.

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

# Music Player

## What this assignment is

A local audio player whose player and media session belong to a service rather than to a single composable.

## What we solved

MusicScreen connects through MediaController to PlaybackService. The service owns ExoPlayer and MediaSession; the screen releases its controller when disposed. The core contains a separate reference player-state model; this Android screen currently reads controller state directly.

## Start here and follow the flow

Start at [MusicScreen.kt](app/src/main/java/handbook/android/assignments/musicplayer/ui/MusicScreen.kt). Follow the MediaController connection into [PlaybackService.kt](app/src/main/java/handbook/android/assignments/musicplayer/playback/PlaybackService.kt).

**Runtime flow:** MusicScreen document picker → MediaController → PlaybackService → ExoPlayer / MediaSession → position and playback state → screen.

| File | Responsibility |
| --- | --- |
| [PlayerState.kt](app/src/main/java/handbook/android/assignments/musicplayer/domain/PlayerState.kt) | Feature models, contracts and business rules |
| [PlaybackService.kt](app/src/main/java/handbook/android/assignments/musicplayer/playback/PlaybackService.kt) | Feature playback service |
| [MusicScreen.kt](app/src/main/java/handbook/android/assignments/musicplayer/ui/MusicScreen.kt) | Compose screen and UI callbacks |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Select local audio documents, play/pause, seek, and move between tracks. This flow needs emulator/device testing with actual audio files; URI permissions are not persisted across process death.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 13-14.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [PlayerState.kt](app/src/main/java/handbook/android/assignments/musicplayer/domain/PlayerState.kt)

**Compose demo:** [MusicScreen.kt](app/src/main/java/handbook/android/assignments/musicplayer/ui/MusicScreen.kt). See the coverage report for remaining integrations.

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

# Notes Application

## What this assignment is

A notes collection with editing, search, sorting, deletion, and undo.

## What we solved

NotesRepository provides reactive filtering and sorting. Undo uses insert-if-absent behavior so restoring a deleted note does not overwrite a newer note with the same ID. The demo store is in memory.

## Start here and follow the flow

Start at [NotesScreen.kt](app/src/main/java/handbook/android/assignments/notes/ui/NotesScreen.kt). Follow its callbacks into [NotesViewModel.kt](app/src/main/java/handbook/android/assignments/notes/viewmodel/NotesViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** NotesScreen search/save/delete/undo → NotesViewModel → NotesRepository → DemoNotes → notes flow → screen.

| File | Responsibility |
| --- | --- |
| [DemoNotes.kt](app/src/main/java/handbook/android/assignments/notes/data/DemoNotes.kt) | Feature repository, transport or persistence adapter |
| [NotesRepository.kt](app/src/main/java/handbook/android/assignments/notes/data/NotesRepository.kt) | Feature repository, transport or persistence adapter |
| [NotesModels.kt](app/src/main/java/handbook/android/assignments/notes/domain/NotesModels.kt) | Feature models, contracts and business rules |
| [NotesScreen.kt](app/src/main/java/handbook/android/assignments/notes/ui/NotesScreen.kt) | Compose screen and UI callbacks |
| [NotesViewModel.kt](app/src/main/java/handbook/android/assignments/notes/viewmodel/NotesViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Create a note, edit it, search by text, change the sort setting, then delete and undo. Trace the notes flow after each action.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 10-11.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [NotesRepository.kt](app/src/main/java/handbook/android/assignments/notes/data/NotesRepository.kt)

**Compose demo:** [NotesScreen.kt](app/src/main/java/handbook/android/assignments/notes/ui/NotesScreen.kt). See the coverage report for remaining integrations.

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

# Notification and Reminder System

## What this assignment is

A reminder-management flow with create, edit, delete, and scheduled delivery behavior.

## What we solved

ReminderRepository coordinates storage and a scheduler. The Android demo implements those adapters in memory and emits in-app fired events after ten seconds. It does not schedule OS alarms or post system notifications.

## Start here and follow the flow

Start at [RemindersScreen.kt](app/src/main/java/handbook/android/assignments/notifications/ui/RemindersScreen.kt). Follow its callbacks into [RemindersViewModel.kt](app/src/main/java/handbook/android/assignments/notifications/viewmodel/RemindersViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** RemindersScreen save/edit/delete → RemindersViewModel → ReminderRepository → in-memory store and scheduler → rows/fired flows → screen.

| File | Responsibility |
| --- | --- |
| [ReminderRepository.kt](app/src/main/java/handbook/android/assignments/notifications/data/ReminderRepository.kt) | Feature repository, transport or persistence adapter |
| [ReminderModels.kt](app/src/main/java/handbook/android/assignments/notifications/domain/ReminderModels.kt) | Feature models, contracts and business rules |
| [RemindersScreen.kt](app/src/main/java/handbook/android/assignments/notifications/ui/RemindersScreen.kt) | Compose screen and UI callbacks |
| [RemindersViewModel.kt](app/src/main/java/handbook/android/assignments/notifications/viewmodel/RemindersViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Enter a reminder and schedule it. Wait ten seconds for an in-app Fired entry; edit or delete a reminder and follow scheduler cancellation/rescheduling.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 17-18.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ReminderRepository.kt](app/src/main/java/handbook/android/assignments/notifications/data/ReminderRepository.kt)

**Compose demo:** [RemindersScreen.kt](app/src/main/java/handbook/android/assignments/notifications/ui/RemindersScreen.kt). See the coverage report for remaining integrations.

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

# Offline-First Product Catalog

## What this assignment is

A product catalog that reads from local storage and refreshes that storage from a remote API.

## What we solved

Room is the source of the observed product list. OfflineRepository fetches new data and replaces the cache transactionally; a failed network refresh leaves cached products available.

## Start here and follow the flow

Start at [OfflineScreen.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/ui/OfflineScreen.kt). Follow its callbacks into [OfflineViewModel.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/viewmodel/OfflineViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** OfflineScreen → OfflineViewModel → OfflineRepository → ProductSource + RoomProductCache → observed products → OfflineScreen.

| File | Responsibility |
| --- | --- |
| [OfflineRepository.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/data/OfflineRepository.kt) | Feature repository, transport or persistence adapter |
| [RoomProductCache.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/data/RoomProductCache.kt) | Feature repository, transport or persistence adapter |
| [ProductCache.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/domain/ProductCache.kt) | Feature models, contracts and business rules |
| [OfflineScreen.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/ui/OfflineScreen.kt) | Compose screen and UI callbacks |
| [OfflineViewModel.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/viewmodel/OfflineViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Load products with networking available. Reopen the screen offline after data has been cached and inspect the cached rows and refresh status.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 5-6.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [OfflineRepository.kt](app/src/main/java/handbook/android/assignments/offlinecatalog/data/OfflineRepository.kt)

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

# Real-Time Dashboard

## What this assignment is

A dashboard combining several changing metric streams with pause and resume.

## What we solved

The core merges source streams into the newest value per metric and rejects stale updates. The ViewModel owns independently timed mock streams and exposes lifecycle-aware UI state.

## Start here and follow the flow

Start at [RealtimeScreen.kt](app/src/main/java/handbook/android/assignments/realtimedashboard/ui/RealtimeScreen.kt). Follow its callbacks into [RealtimeViewModel.kt](app/src/main/java/handbook/android/assignments/realtimedashboard/viewmodel/RealtimeViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** RealtimeScreen pause/resume → RealtimeViewModel → mock metric streams → liveMetrics → metrics flow → screen.

| File | Responsibility |
| --- | --- |
| [MetricStreams.kt](app/src/main/java/handbook/android/assignments/realtimedashboard/domain/MetricStreams.kt) | Feature models, contracts and business rules |
| [RealtimeScreen.kt](app/src/main/java/handbook/android/assignments/realtimedashboard/ui/RealtimeScreen.kt) | Compose screen and UI callbacks |
| [RealtimeViewModel.kt](app/src/main/java/handbook/android/assignments/realtimedashboard/viewmodel/RealtimeViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Observe CPU, Memory, and Requests changing independently. Pause and resume the dashboard, then inspect stale-update handling in the core smoke scenario.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 18-19.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [MetricStreams.kt](app/src/main/java/handbook/android/assignments/realtimedashboard/domain/MetricStreams.kt)

**Compose demo:** [RealtimeScreen.kt](app/src/main/java/handbook/android/assignments/realtimedashboard/ui/RealtimeScreen.kt). See the coverage report for remaining integrations.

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


---

# Shopping Cart and Wishlist

## What this assignment is

A shopping cart supporting quantity changes, a wishlist, totals, and a discount coupon.

## What we solved

CartStore serializes updates so concurrent changes do not overwrite each other. CartState derives subtotal, discount, and final price using integer minor currency units. The Android demo uses an in-memory persistence adapter.

## Start here and follow the flow

Start at [CartScreen.kt](app/src/main/java/handbook/android/assignments/shoppingcart/ui/CartScreen.kt). Follow its callbacks into [CartViewModel.kt](app/src/main/java/handbook/android/assignments/shoppingcart/viewmodel/CartViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** CartScreen quantity/wishlist/coupon → CartViewModel → CartStore → CartState → screen.

| File | Responsibility |
| --- | --- |
| [CartRepository.kt](app/src/main/java/handbook/android/assignments/shoppingcart/data/CartRepository.kt) | Feature repository, transport or persistence adapter |
| [CartScreen.kt](app/src/main/java/handbook/android/assignments/shoppingcart/ui/CartScreen.kt) | Compose screen and UI callbacks |
| [CartViewModel.kt](app/src/main/java/handbook/android/assignments/shoppingcart/viewmodel/CartViewModel.kt) | Feature state and scoped UI actions |
| [CartStore.kt](app/src/main/java/handbook/android/shared/shopping/CartStore.kt) | Common engine reused by assignments; feature repository owns its instance |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Increase and decrease product quantities, toggle wishlist membership, and enable SAVE10. Follow each action to the recalculated totals.

## Testing and current limits

The existing regression tests are in [CartStoreTests.kt](app/src/test/java/handbook/android/assignments/shoppingcart/CartStoreTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 9-10.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [CartStore.kt](app/src/main/java/handbook/android/shared/shopping/CartStore.kt)

**Compose demo:** [CartScreen.kt](app/src/main/java/handbook/android/assignments/shoppingcart/ui/CartScreen.kt). See the coverage report for remaining integrations.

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

# Multi-Screen Shopping Navigation

## What this assignment is

A nested shopping flow with product search, product details, cart, and wishlist destinations.

## What we solved

A feature-owned ViewModel keeps shared shopping state across the nested destinations. Navigation passes product IDs rather than full mutable product objects and handles a missing product. Cart domain logic is reused from shoppingcart.

## Start here and follow the flow

Start at [NavigationScreen.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/ui/NavigationScreen.kt). Follow its callbacks into [NavigationViewModel.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/viewmodel/NavigationViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** NavigationScreen → ShoppingGraph (products → details → cart / wishlist) → NavigationViewModel → CartStore → shared state across destinations.

| File | Responsibility |
| --- | --- |
| [NavigationRepository.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/data/NavigationRepository.kt) | Feature repository, transport or persistence adapter |
| [ShoppingDestination.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/domain/ShoppingDestination.kt) | Feature models, contracts and business rules |
| [NavigationScreen.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/ui/NavigationScreen.kt) | Compose screen and UI callbacks |
| [NavigationViewModel.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/viewmodel/NavigationViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Open product details, add a product to the cart, open Cart, then Wishlist. Return to the product flow and verify the same feature-scoped shopping state is still displayed.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 12.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ShoppingDestination.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/domain/ShoppingDestination.kt)

**Compose demo:** [NavigationScreen.kt](app/src/main/java/handbook/android/assignments/shoppingnavigation/ui/NavigationScreen.kt). See the coverage report for remaining integrations.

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

# Timer and Stopwatch

## What this assignment is

A stopwatch with start, pause, reset, and lap recording.

## What we solved

Elapsed time is derived from a monotonic clock instead of counting UI ticks. The ViewModel refreshes display state periodically; pausing excludes the paused interval from elapsed time.

## Start here and follow the flow

Start at [StopwatchScreen.kt](app/src/main/java/handbook/android/assignments/stopwatch/ui/StopwatchScreen.kt). Follow its callbacks into [StopwatchViewModel.kt](app/src/main/java/handbook/android/assignments/stopwatch/viewmodel/StopwatchViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** StopwatchScreen start/pause/lap/reset → StopwatchViewModel → monotonic Stopwatch → display/laps flows → screen.

| File | Responsibility |
| --- | --- |
| [Stopwatch.kt](app/src/main/java/handbook/android/assignments/stopwatch/domain/Stopwatch.kt) | Feature models, contracts and business rules |
| [StopwatchScreen.kt](app/src/main/java/handbook/android/assignments/stopwatch/ui/StopwatchScreen.kt) | Compose screen and UI callbacks |
| [StopwatchViewModel.kt](app/src/main/java/handbook/android/assignments/stopwatch/viewmodel/StopwatchViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Start, record a lap, pause, wait, and start again. Confirm the paused interval is not added. Reset and inspect both elapsed time and lap state.

## Testing and current limits

The existing regression tests are in [StopwatchTests.kt](app/src/test/java/handbook/android/assignments/stopwatch/StopwatchTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 12-13.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [Stopwatch.kt](app/src/main/java/handbook/android/assignments/stopwatch/domain/Stopwatch.kt)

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

# Concurrent Ticket Booking

## What this assignment is

A limited-seat booking system where several requests may arrive at the same time. The central invariant is that confirmed bookings must never exceed the available seats.

## What we solved

BookingService protects validation, inventory updates, and booking history with one Mutex. Repeating the same booking ID and quantity returns the prior confirmation; reusing an ID with a different quantity is rejected.

## Start here and follow the flow

Start at [BookingScreen.kt](app/src/main/java/handbook/android/assignments/ticketbooking/ui/BookingScreen.kt). Follow its callbacks into [BookingViewModel.kt](app/src/main/java/handbook/android/assignments/ticketbooking/viewmodel/BookingViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** BookingScreen.book → BookingViewModel → concurrent BookingService.book calls → inventory snapshot → screen.

| File | Responsibility |
| --- | --- |
| [BookingService.kt](app/src/main/java/handbook/android/assignments/ticketbooking/domain/BookingService.kt) | Feature models, contracts and business rules |
| [BookingScreen.kt](app/src/main/java/handbook/android/assignments/ticketbooking/ui/BookingScreen.kt) | Compose screen and UI callbacks |
| [BookingViewModel.kt](app/src/main/java/handbook/android/assignments/ticketbooking/viewmodel/BookingViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Tap Launch 20 concurrent booking attempts. The demo starts with 10 seats, so expect 10 confirmed bookings and zero remaining seats. Repeating the action must not make inventory negative.

## Testing and current limits

The existing regression tests are in [BookingServiceTests.kt](app/src/test/java/handbook/android/assignments/ticketbooking/BookingServiceTests.kt). The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 7.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [BookingService.kt](app/src/main/java/handbook/android/assignments/ticketbooking/domain/BookingService.kt)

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

# File Upload Manager

## What this assignment is

A document-selection flow that schedules transfers and displays their progress and state.

## What we solved

UploadScreen has its own ViewModel and uses the shared transfer scheduler from downloadmanager. The document picker produces a URI, but the transport is simulated and does not stream document bytes. UploadRequest/Progress are reference models for a real transport.

## Start here and follow the flow

Start at [UploadScreen.kt](app/src/main/java/handbook/android/assignments/uploadmanager/ui/UploadScreen.kt). Follow its callbacks into [UploadViewModel.kt](app/src/main/java/handbook/android/assignments/uploadmanager/viewmodel/UploadViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** UploadScreen document URI/queue/pause/cancel → UploadViewModel → TransferManager (assignment 08) → simulated progress → shared TransferContent.

| File | Responsibility |
| --- | --- |
| [UploadRepository.kt](app/src/main/java/handbook/android/assignments/uploadmanager/data/UploadRepository.kt) | Feature repository, transport or persistence adapter |
| [UploadModels.kt](app/src/main/java/handbook/android/assignments/uploadmanager/domain/UploadModels.kt) | Feature models, contracts and business rules |
| [UploadScreen.kt](app/src/main/java/handbook/android/assignments/uploadmanager/ui/UploadScreen.kt) | Compose screen and UI callbacks |
| [UploadViewModel.kt](app/src/main/java/handbook/android/assignments/uploadmanager/viewmodel/UploadViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](app/src/main/java/handbook/android/shared/README.md).

## Try the example

Select a document or queue three tasks. Pause/cancel/restart them and inspect the progress state. No document data is sent by this demo.

## Testing and current limits

The [all-assignment smoke test](app/src/test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 15.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [UploadModels.kt](app/src/main/java/handbook/android/assignments/uploadmanager/domain/UploadModels.kt)

**Compose demo:** [UploadScreen.kt](app/src/main/java/handbook/android/assignments/uploadmanager/ui/UploadScreen.kt). See the coverage report for remaining integrations.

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
