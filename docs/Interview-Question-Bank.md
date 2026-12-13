# Android SDE-2 Interview Question Bank

200 assignment-specific questions with answers.

## 01. API Integration and UI State Management

**1. Why expose Flow<Resource<List<Product>>> instead of a suspend list?**

The flow exposes loading and completion as a stream. A suspend result is simpler for a one-shot call if the ViewModel owns loading; neither is intrinsically more correct.

**2. What happens if a cold Flow is collected twice?**

Its body runs twice, potentially causing two API calls. Use one collection or shareIn/stateIn when sharing is intended.

**3. Why not clear products during refresh?**

Keeping the last successful data prevents a blank UI and preserves useful content if a refresh fails.

**4. Where should IO dispatching occur?**

The data source should be main-safe. Retrofit suspend calls perform network work asynchronously; blocking file reads need an IO dispatcher.

**5. How does Mutex.tryLock help?**

It performs an atomic acquisition; callers that fail to acquire return immediately rather than queueing duplicate refreshes.

**6. Why rethrow CancellationException?**

Cancellation is control flow for structured concurrency. Converting it to an ordinary error may continue cancelled work or show false failures.

**7. What survives device rotation?**

The ViewModel and its state normally survive configuration changes. Process death does not preserve arbitrary in-memory state.

**8. Why use stable LazyColumn keys?**

Keys identify rows across inserts, reorders and deletions, helping Compose associate remembered state with the correct item.

**9. When is a UseCase justified?**

For meaningful reusable business rules or multi-repository orchestration, not a pass-through function that adds no behavior.

**10. How would you test without internet?**

Inject ProductSource fakes returning data, empty data, delayed data or errors. Assert StateFlow and call counts; use MockWebServer separately for HTTP contract tests.

---

## 02. Search with Debounce

**1. Why put delay inside flatMapLatest instead of debounce before it?**

debounce before flatMapLatest delays cancellation of the old in-flight search until the new query stabilizes. Inner delay cancels old work immediately while still debouncing calls.

**2. What does distinctUntilChanged do here?**

It removes adjacent equal normalized queries, preventing repeated search of identical text.

**3. Is debounce the same as throttle?**

No. Debounce waits for a quiet period; throttle limits event frequency while activity continues.

**4. How does flatMapLatest differ from flatMapMerge?**

Latest cancels previous inner collection; merge runs multiple inner streams concurrently and can return stale results if used for search.

**5. Why use stateIn?**

It shares a single upstream subscription, retains the latest state and gives the UI a synchronous initial value.

**6. Does StateFlow keep all intermediate queries?**

No. It conflates values and may skip intermediate states for slow collectors, which is appropriate for current search text.

**7. Why SavedStateHandle instead of remember?**

It restores a small query across eligible process recreation and remains in the ViewModel during rotation. remember is scoped to composition.

**8. What if HTTP cancellation is not cooperative?**

Reject obsolete responses by generation/request ID before updating state. Cancellation alone cannot make non-cooperative code stop.

**9. How would history work?**

Insert only accepted searches into a bounded persistent history, deduplicate by normalized query and order by last-used timestamp.

**10. How do you test the 400 ms boundary?**

Advance virtual time by 399 ms and check no request; advance one more millisecond, run scheduled work, then assert a call.

---

## 03. Pagination and Infinite Scrolling

**1. Why not check isLoading without synchronization?**

Two threads can both observe false and launch requests. Reserve page and set busy atomically.

**2. Why is the lock not held during API call?**

Refresh must be able to invalidate in-flight work and state updates should not block on slow IO.

**3. How do you reject stale results?**

Capture generation at reservation and compare before commit. Refresh advances generation even if old cancellation fails.

**4. Should next page increment when request starts?**

No; increment on successful commit. Failure needs the same page number for retry.

**5. Initial loading versus append loading?**

Initial loading has no rows; append retains rows and displays a footer. Their error presentations should also differ.

**6. Why deduplicate by product ID?**

Page boundaries can overlap and duplicate items may break stable keys. IDs represent identity more reliably than display fields.

**7. What if a page contains no new rows?**

Respect server next cursor or total-pages contract; advance the page on successful response and guard repeated cursors to avoid infinite loops.

**8. What causes endless auto-retry in Compose?**

An effect keyed on loading state can re-run after failure while threshold remains true. Gate on error and expose explicit retry.

**9. When prefer cursor pagination?**

Frequently changing datasets, where offsets may skip or repeat records after inserts; cursor must be stable and server-defined.

**10. How does Paging 3 help?**

It manages refresh/append/prepend, invalidation, load states, retries and page lifecycle. RemoteMediator coordinates remote fetches with a local database.

---

## 04. Offline-First Application

**1. What is single source of truth?**

A chosen authoritative observable store supplies displayed product data. Network refresh updates it instead of publishing a second competing list.

**2. Why do clear and insert in a transaction?**

Atomicity prevents partial snapshots and preserves existing rows if a write fails.

**3. Why not return network products directly to UI?**

It creates a second source that can diverge from Room and breaks offline consistency.

**4. Does Room Flow run queries on the main thread?**

Room handles asynchronous observable queries; avoid additional heavy mapping on main where data is large.

**5. What happens if remote refresh fails?**

Existing DB rows remain. Report stale/refresh error separately and let users continue browsing.

**6. How prevent older network response overwriting newer?**

Serialize writers, use request generations or versioned conditional DB transactions. Multi-process/server races require durable versioning.

**7. Is destructive replace safe for editable data?**

No. It can discard local unsynced changes; use per-row versions, tombstones and conflict resolution.

**8. What is network-bound resource?**

An orchestration pattern reading local observable data and refreshing it based on freshness or policy, with network status alongside data.

**9. When would WorkManager be useful?**

Deferrable persistent synchronization constrained on connectivity; not immediate interactive refresh or exact-time execution.

**10. What is the best repository test?**

Verify cached stream stays unchanged on failure and updates after successful transaction, using deterministic fake sources plus actual DAO integration tests.

---

## 05. Custom Image Loader

**1. Why LRU rather than an unbounded map?**

A byte budget caps memory pressure; access ordering retains recently useful content.

**2. Why size by bytes, not item count?**

Image allocations vary substantially, so count-based limits do not predict memory use.

**3. How do in-flight requests differ from cache entries?**

In-flight stores unfinished shared work; cache stores completed values. Both reduce duplicate network traffic.

**4. Why not create Deferred inside first caller's scope?**

Cancelling that caller would cancel the shared task and other consumers. Use a loader-owned supervised scope.

**5. Why NonCancellable for cleanup?**

A cancelled waiter must still decrement references and release bookkeeping. Keep this cleanup small and bounded.

**6. What makes a good image cache key?**

Canonical URL plus requested dimensions, transformation and account/authorization namespace when relevant.

**7. How do you prevent OOM while decoding?**

Read image bounds, downsample to target size, limit input bytes and concurrent decode, budget decoded allocations.

**8. What is atomic disk caching?**

Write to a temp file, close it, then atomically move within the same filesystem; readers should never see incomplete content.

**9. How do you avoid displaying old image in reused list row?**

Key composition or request by URL and target size; cancel old consumer and verify identity before publishing result.

**10. What do Coil and Glide add?**

Robust lifecycle handling, caching policies, bitmap transformations, decoding, pooling/size management and integration. Custom sample demonstrates only selected mechanisms.

---

## 06. Concurrent Ticket Booking

**1. What is a race condition in naive booking?**

Two requests read the same remaining count before either decrements, both pass validation and oversell.

**2. Why Mutex rather than synchronized?**

Mutex suspends waiting coroutines without blocking a thread; synchronized is valid for short non-suspending JVM critical sections.

**3. Could AtomicInteger alone solve this?**

A CAS loop can maintain inventory, but inventory plus booking history and ID deduplication require a multi-field atomic invariant.

**4. Is a Mutex reentrant?**

No. Calling code that reacquires the same Mutex before release can deadlock.

**5. What is idempotency?**

Retrying the same logical operation with the same ID returns its existing outcome instead of reserving inventory twice.

**6. What if cancellation arrives after commit?**

A successful booking may exist although the caller did not receive a response. Lookup by operation ID resolves ambiguity.

**7. Why not use GlobalScope for booking?**

It ignores lifecycle and ownership. Scope operations to an explicit service or request, and persist authoritative results if needed.

**8. Why is local locking insufficient for distributed clients?**

Different devices/processes have different locks. Server-side storage must enforce global inventory invariants.

**9. How would a database enforce availability?**

Conditional update with remaining >= requested in one transaction; commit booking record and inventory together and check affected row count.

**10. What is a useful stress test invariant?**

Sum of confirmed quantities plus remaining equals initial inventory; remaining never negative and duplicate IDs never consume extra capacity.

---

## 07. Chat Application

**1. What is optimistic UI?**

Insert a local pending message immediately rather than waiting for server; update delivery state after acknowledgement.

**2. Why distinguish client ID and server ID?**

Client ID enables retries and echo reconciliation before a server ID exists; server ID identifies the authoritative stored message.

**3. What if server ack is lost?**

Retry with same client ID; server must deduplicate and return existing acknowledgement.

**4. Can you order messages by device time alone?**

Not reliably across devices due to clock skew. Use server sequence/time plus deterministic tie-breaker.

**5. How to paginate older messages?**

Request before oldest server cursor; insert/upsert in DB and preserve scroll anchor rather than jumping to bottom.

**6. How to reconnect safely?**

Use bounded exponential backoff with jitter, connection generation, heartbeat and resume cursor for missed events.

**7. How should WebSocket lifecycle be owned?**

An explicit session/application scope if background continuity needed, or screen scope if not; close listener and socket on cancellation.

**8. What is a durable outbox?**

Pending sends stored locally before network transmission and drained later; acknowledgement transitions them atomically.

**9. How to avoid duplicate messages?**

Unique client/server IDs, idempotent send contract, upsert incoming echoes and reconcile message identity.

**10. Why separate transport state from message state?**

Connection disconnected does not imply every message failed; each message has independent delivery status and retry semantics.

---

## 08. Download Manager

**1. Why use Semaphore instead of Mutex?**

Semaphore permits N concurrent tasks; Mutex only one. withPermit releases automatically on failure/cancellation.

**2. What is the distinction between pause and cancel?**

Pause preserves resumable partial data; cancel normally removes temporary data and marks operation terminal.

**3. What if the server ignores Range?**

HTTP 200 returns full content; do not append it to partial bytes. Restart from zero.

**4. Why use ETag and If-Range?**

They ensure the partial data corresponds to the same remote representation; changed content should force restart.

**5. Why not read entire file into a ByteArray?**

Large files may exhaust heap. Stream fixed-size chunks directly to disk.

**6. How do you report unknown content length?**

Indeterminate progress with bytes transferred; no fabricated percentage.

**7. WorkManager versus foreground service?**

WorkManager for deferrable persistent work; a foreground service or user-initiated job may suit immediate user-visible long transfers, subject to Android restrictions.

**8. How can process death be recovered?**

Persist task identity, path, validated bytes and status; re-enqueue eligible work and reconcile partial files on restart.

**9. How do you avoid duplicate downloads?**

Reserve task IDs atomically and use unique persistent work keyed by stable resource identity.

**10. How should progress updates be throttled?**

Emit on meaningful byte/time intervals, keeping exact internal count; frequent per-chunk UI writes may overload rendering/database.

---

## 09. Shopping Cart and Wishlist

**1. Why store price in minor units?**

Integer arithmetic avoids binary floating-point rounding errors; define currency and rounding explicitly.

**2. Why derive total instead of store it?**

Derived total cannot silently diverge from item quantities when an update is missed.

**3. What does immutable UI state mean?**

Replace snapshots rather than mutate existing collections in place, making updates observable and predictable.

**4. How prevent lost concurrent increments?**

Serialize read-modify-write under Mutex or use an atomic database update/transaction.

**5. Should coupon discount come from client?**

Client can preview; server is authoritative for checkout and validates eligibility, time and discount policy.

**6. What happens at quantity zero?**

Remove item from cart rather than store an invalid zero-quantity line.

**7. How handle stock changes?**

Validate with server at checkout and surface adjustments; local optimistic quantity is not reservation.

**8. Why use a Room transaction?**

Ensure item/coupon changes persist atomically and observers see a consistent total calculation input.

**9. What if persistence fails?**

Do not publish committed UI state; surface error and allow retry. Durable state should be authoritative.

**10. How reconcile multiple devices?**

Use server versions and merge/replace policy; handle conflict and idempotent updates rather than trusting last local state.

---

## 10. Notes Application

**1. Why Flow from Room for notes?**

Observable query re-emits after relevant table changes, keeping list and search in sync without manual refresh.

**2. When should filtering move to SQL?**

Large datasets, paging or indexing needs; avoid reading all rows and filtering repeatedly on main.

**3. Why combine query and sort with data?**

Any of the three changing should recompute the visible list from current inputs.

**4. How avoid SQL injection?**

Use bound DAO query parameters; never interpolate raw user input into SQL.

**5. Why debounce local search?**

It avoids expensive filtering/query churn during rapid typing; small datasets may not need debounce.

**6. What should a note ID be?**

Stable unique ID created once, independent of title or list position.

**7. How implement undo safely?**

Capture deleted snapshot and reinsert only if absent, or use a soft-delete tombstone with a transaction.

**8. Does ViewModel persist editor draft across process death?**

Not by itself. SavedStateHandle for small drafts or a durable store for larger/important content.

**9. How handle conflicting edits?**

Compare versions or modified timestamps; choose explicit conflict resolution rather than silent accidental overwrite.

**10. Why separate editor and list ViewModels?**

Their lifecycle and state responsibilities differ. Shared repository synchronizes persistent data without UI state coupling.

---

## 11. Event Logger and Analytics SDK

**1. What delivery guarantee can this SDK offer?**

At-least-once when durable queue and eventual retries exist; duplicates are possible if acknowledgement is lost. Server deduplication provides logical idempotency.

**2. Why batch events?**

Fewer network requests and radio wakeups, lower overhead, at the cost of delayed delivery.

**3. Why persist before upload?**

Memory is lost on process death; durable insertion protects events already accepted by the SDK.

**4. When delete an event?**

Only after explicit server acknowledgement, not merely after sending a request.

**5. How handle HTTP 429?**

Respect Retry-After and bounded exponential backoff with jitter; avoid tight retry loops.

**6. How avoid multiple workers sending same batch?**

Unique work plus DB claim/lease transaction; local Mutex alone does not protect across processes.

**7. What if queue grows unbounded?**

Cap size/age, define drop priority and report dropped events; avoid disk exhaustion.

**8. What should public SDK API expose?**

A minimal typed event interface, configuration and lifecycle/flush contract; hide persistence and networking implementations.

**9. Why not promise exactly-once delivery?**

Network failure creates ambiguity after server acceptance; deduplication and durable IDs are necessary across both sides.

**10. How test batching?**

Seed more than batch size, mock partial ack and errors, assert selected IDs, retained rows and retry behavior.

---

## 12. Multi-Screen Application and Navigation

**1. Why pass IDs instead of whole objects?**

Small stable arguments avoid stale or oversized objects and enable repository reload after recreation.

**2. What is a NavBackStackEntry?**

A destination instance with lifecycle, SavedStateRegistry and ViewModelStore; it determines ViewModel scope.

**3. Screen versus graph-scoped ViewModel?**

Screen scope isolates state per entry; graph scope shares temporary state across destinations in that feature.

**4. Where should cart state live?**

Shared repository backed by durable storage; multiple screen ViewModels observe it rather than owning competing copies.

**5. What does SavedStateHandle restore?**

Small serializable saved state across eligible process recreation, not arbitrary dependencies or persistent business data.

**6. Why might navigating back re-fetch?**

Recreating ViewModel or restarting cold Flow may trigger fetch; retain screen state and use repository cache/freshness policy.

**7. How do you handle malformed deep links?**

Validate path/arguments, authorization and existence; display error or safe destination instead of crashing.

**8. When use launchSingleTop?**

When navigating to a destination already at top should not create another copy, such as top-level tabs.

**9. How preserve tab back stacks?**

Save/restore state with popUpTo options for top-level navigation; keep each graph's back-stack semantics explicit.

**10. How test navigation without real backend?**

Inject fake repositories and TestNavHostController, click screen actions, assert current destination and arguments.

---

## 13. Timer and Stopwatch

**1. Why not increment counter every second?**

Scheduling delays accumulate drift, especially when device sleeps. Derive elapsed time from timestamps.

**2. Why elapsedRealtime over currentTimeMillis?**

Elapsed realtime is monotonic within a boot and includes deep sleep; wall-clock time can change due to user or network adjustment.

**3. Does elapsedRealtime survive reboot?**

It resets at boot. Persist boot identity or adopt explicit wall-clock deadline semantics for recovery.

**4. What happens on pause?**

Compute and store accumulated elapsed time, clear running start, and keep duration unchanged until resume.

**5. Why use fake clock?**

Deterministic tests advance time instantly without sleeping or relying on real scheduling.

**6. Can ViewModel keep running after screen pop?**

Not once its owner is destroyed; viewModelScope is cancelled. Background-required behavior needs longer-lived ownership or OS scheduling.

**7. Is delay precise enough for countdown?**

Not as the time source; it is fine as a display refresh trigger. Compute remaining from deadline.

**8. When use AlarmManager?**

User-facing alarm/reminder requiring scheduling independent of active UI; exact alarms have permission and policy restrictions.

**9. Is WorkManager suitable for exact stopwatch ticks?**

No. Its execution is deferrable and OS-scheduled; it cannot guarantee precise interval timing.

**10. What belongs in SavedStateHandle?**

Small timer state such as start, accumulated and running flag; use durable storage for important deadlines/history.

---

## 14. Music Player

**1. Why service owns player?**

Playback lifetime may exceed UI lifetime; service is independent of individual Activities and can provide background media controls.

**2. What is MediaSession?**

It exposes player state and commands to controllers, including system media controls, and coordinates metadata and playback interactions.

**3. Why use MediaController in UI?**

It communicates with service-owned session without creating a second independent player.

**4. What is audio focus?**

OS coordination of competing audio apps; player should pause, duck or resume according to focus and user intent.

**5. What is becoming-noisy handling?**

Pause or adapt when output route changes unexpectedly, e.g. headphones disconnect, to avoid sudden speaker playback.

**6. How keep progress accurate?**

Observe player events and sample controller.currentPosition while needed, rather than incrementing arbitrary counters.

**7. How handle unknown duration?**

Expose nullable duration; avoid division by zero and disable inappropriate seeking until known.

**8. What should happen when UI rotates?**

Controller may reconnect; service playback remains uninterrupted, and UI reads current session state.

**9. Which resources must be released?**

Player, MediaSession, controller/future, listeners and progress jobs by their respective owners.

**10. Does a foreground service allow any background start?**

No. OS restrictions still apply; user-initiated playback and correctly declared media service type are important.

---

## 15. Location Tracking

**1. Coarse versus fine permission?**

Coarse grants approximate location; fine enables more precise location when user allows. Design useful degraded mode.

**2. Why use callbackFlow?**

It bridges listener callbacks into cancellable Flow with thread-safe trySend and awaitClose cleanup.

**3. Why awaitClose?**

Keeps callback flow active and unregisters listener when collector is cancelled, preventing leaks and unnecessary battery usage.

**4. How choose update intervals?**

Based on UX, motion and battery; high accuracy and frequent updates increase energy use.

**5. Can you rely on lastLocation?**

It may be null or stale. Check elapsed timestamp and accuracy; request fresh location if necessary.

**6. Why use monotonic location timestamp?**

It supports age calculation within a boot unaffected by wall-clock adjustments.

**7. What if permission is revoked during tracking?**

Stop updates, handle SecurityException, reflect permission state and prompt only when user initiates relevant action.

**8. Can you start a location service from background anytime?**

No. Foreground service start and while-in-use permission restrictions apply; verify current platform rules for chosen target SDK.

**9. What should you persist?**

Only necessary user-authorized history with timestamps/accuracy and explicit retention policy.

**10. How test location without moving?**

Inject deterministic Flow of synthetic points and permission state; test filtering, lifecycle and data persistence separately.

---

## 16. File Upload Manager

**1. Why content URI instead of path?**

Storage Access Framework may expose virtual/cloud content without filesystem path. Access through ContentResolver.

**2. How keep URI access after process death?**

Take persistable read permission when offered via ACTION_OPEN_DOCUMENT; otherwise persist a controlled local copy when allowed.

**3. Why streaming RequestBody?**

It avoids loading entire file into heap; write bounded chunks to Okio sink.

**4. How calculate upload progress?**

Count bytes written and divide by known total; count is not necessarily server-confirmed persisted bytes.

**5. How handle unknown total?**

Indeterminate UI and byte count; avoid percentage until valid length known.

**6. How does cancellation reach network?**

Cancel coroutine and ensure Retrofit/OkHttp Call.cancel() propagates; close source and sink resources.

**7. Can multipart upload resume automatically?**

Not generally. Resume requires explicit server protocol/session with acknowledged offsets or multipart chunk support.

**8. What if retry duplicates server object?**

Use stable idempotency key or upload session and server acknowledgement lookup.

**9. Which errors should not auto-retry?**

Invalid/auth failures without remediation, unsupported types, payload too large and revoked access; retry only transient errors per policy.

**10. How test concurrency and progress?**

Fake delayed transport, track active count, assert monotonic progress and terminal states; use MockWebServer for wire details.

---

## 17. Custom Canvas and Drawing Component

**1. Why separate active and committed strokes?**

Pointer updates are frequent; keep transient state local and commit one undo operation at gesture end.

**2. How implement undo/redo?**

Maintain past and future stacks (or command log). Undo moves current to future; redo reverses; new action clears future.

**3. Why bound undo history?**

Long drawings consume memory; bound commands/snapshots and consider structural sharing or checkpoints.

**4. What is pointerInput used for?**

Coroutine-based gesture handling; keys control restart when dependencies change and cancellation follows composition.

**5. How support eraser?**

Stroke hit testing removes selected strokes, or pixel erase uses compositing; choose semantics consistent with undo and export.

**6. Why document coordinates rather than screen pixels?**

A stable coordinate system allows rendering on different sizes and densities after rotation.

**7. How avoid excessive recomposition?**

Confine fast pointer state to draw layer and avoid rebuilding unrelated UI; simplify/sample points and cache paths.

**8. How export drawing?**

Render document strokes into bounded Bitmap at chosen resolution and save through appropriate storage API, handling IO errors.

**9. Why not store Bitmap in SavedStateHandle?**

Large state can exceed Bundle transaction limits. Persist document/file and store only ID or path.

**10. What tests are most valuable?**

Deterministic undo/redo/clear/erase invariants, history bounds and coordinate mapping; UI tests for gesture and export behavior.

---

## 18. Multi-Source API Aggregator

**1. coroutineScope versus supervisorScope?**

coroutineScope cancels siblings on unhandled child failure; supervisorScope isolates sibling failures, but exceptions still need explicit handling.

**2. Why not await all before rendering?**

A slow or failed section blocks faster data. Emit each independent result as soon as ready.

**3. async versus launch?**

async produces Deferred result; launch returns Job for side-effect work. Both should be structured children.

**4. Does awaitAll preserve partial success?**

It fails promptly when a deferred fails. Wrap outcomes individually or emit results independently for partial-failure UX.

**5. How handle timeout without swallowing cancellation?**

Catch local TimeoutCancellationException, verify outer context still active, rethrow ordinary CancellationException.

**6. Why use channelFlow?**

It permits multiple concurrent child producers to send safely into a Flow, unlike arbitrary concurrent emit on flow builder.

**7. How refresh one section only?**

Track a per-section job/generation and update only that map entry, leaving other content and requests unchanged.

**8. How limit parallelism?**

Semaphore.withPermit or a bounded dispatcher for blocking IO; choose limit based on service/network capacity.

**9. Why map errors per section?**

Independent data sources have independent outcomes; one overall Error would discard valid content.

**10. How prove requests run concurrently?**

Use runTest with fake sources and controlled delays; assert each starts before first finishes and total virtual time approximates maximum delay.

---

## 19. Notification System

**1. AlarmManager versus WorkManager?**

AlarmManager for time-based user events; WorkManager for deferrable persistent work. Exact alarm use requires appropriate access and justification.

**2. What is a notification channel?**

User-controllable category required on Android 8+; notification importance and sound settings are associated with channel.

**3. What does POST_NOTIFICATIONS control?**

Android 13+ runtime permission to post most notifications; denied permission requires graceful behavior and contextual request.

**4. How identify a PendingIntent?**

Matching depends on operation, request code and Intent filter identity; extras alone do not distinguish otherwise identical intents.

**5. Why FLAG_IMMUTABLE?**

Prevent other senders from modifying intent fields when mutability is unnecessary, reducing risk.

**6. Why re-read DB on alarm delivery?**

An old scheduled event may arrive after edit/delete; verify current enabled flag and matching schedule version before showing.

**7. How survive reboot?**

Persist reminder definitions and reconcile/reschedule using appropriate boot receiver; alarms generally do not survive reboot.

**8. How avoid duplicate notifications?**

Stable notification ID, idempotent processing and persisted delivery marker/version when needed.

**9. Wall clock or elapsed time?**

Wall clock for calendar reminders; elapsed time for relative durations. Handle timezone/clock changes explicitly.

**10. What should happen if exact access is denied?**

Explain limitation when exactness is core, offer inexact fallback where acceptable and don't bypass OS restrictions.

---

## 20. Real-Time Dashboard

**1. merge versus combine?**

merge interleaves independent events; combine emits transformed latest values after every upstream has emitted at least once. Use merge for keyed incremental updates.

**2. zip versus combine?**

zip pairs corresponding emissions and waits for counterpart; combine uses latest values and reacts to either source after initialization.

**3. StateFlow versus SharedFlow?**

StateFlow always has a current value and conflates equality; SharedFlow is configurable broadcast with replay/buffer and no required initial state.

**4. What is backpressure?**

Producer outpaces consumer; choose suspension, bounded buffer, conflation or dropping based on data loss tolerance.

**5. When is conflate safe?**

For latest-value metrics where intermediate updates are irrelevant, not for financial events or deltas that must all be processed.

**6. What does flatMapLatest do for pause?**

Cancels previous inner subscription when pause changes and starts a new one when resumed.

**7. How avoid opening multiple sockets?**

Share connection Flow in explicit owner scope using shareIn/stateIn with suitable sharing policy and cleanup.

**8. How handle out-of-order metrics?**

Compare server sequence or validated timestamps per metric; ignore older events and reconcile gaps if required.

**9. How reduce Compose work?**

Use stable models and keys, collect per-section slices, throttle display updates and avoid heavy transformations on main.

**10. How reconnect one failed stream without killing dashboard?**

Convert connection status to data, retry locally with backoff and cancellation, and let healthy streams continue independently.
