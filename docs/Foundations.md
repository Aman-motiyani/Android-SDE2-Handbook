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
