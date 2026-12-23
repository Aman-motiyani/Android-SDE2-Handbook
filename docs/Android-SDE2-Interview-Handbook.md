# Android SDE-2 Interview Handbook — India, 2026

**Review draft · December 2026 · Kotlin, Android, Jetpack Compose, Paging 3, Retrofit, Room**

This handbook consolidates the complete twelve-part interview-preparation discussion, the original preparation roadmap and its Kotlin follow-ups, and a source-code-based interview review of the product catalogue practice project. It is designed for an Android engineer moving from SDE-1 into a fresh SDE-2 role. Use the questions to practice explaining decisions out loud, not memorizing scripts. The final section uses the ten supplied Kotlin files as evidence; it deliberately separates the implementation as supplied from proposed improvements.

> **Review status:** Draft for private review. No repository has been created, updated or published. Code snippets are teaching examples, not a verified build of the supplied app. Before publishing, review personal project stories, source ownership and any identifying details. The practice project was reviewed statically from ten files; no Gradle configuration, application entry point, tests, API traffic, or runtime recordings were supplied.

## How to use this handbook

For every topic, answer in the following order:

1. **Definition:** Give a concise, accurate opening in your own words.
2. **Why:** Explain the problem the API or design decision solves.
3. **How:** Explain its execution model or responsibilities.
4. **Example:** Use a small Android or project example.
5. **Failure:** Describe cancellation, lifecycle, error, concurrency or data consistency issues.
6. **Trade-off:** Explain when you would choose a different approach.
7. **Evidence:** If you claim production experience or a performance gain, explain what you personally implemented and measured.

Questions marked **Project** are tailored to the supplied code. **Follow-up** questions are the next layer an interviewer can ask. The suggested answers intentionally acknowledge trade-offs instead of claiming that a library automatically solves every problem.

## Contents

- [Preparation roadmap](#preparation-roadmap)
- [Part 1 — Kotlin fundamentals and advanced language concepts](#part-1--kotlin-fundamentals-and-advanced-language-concepts)
- [Part 2 — Coroutines and Flow](#part-2--coroutines-and-flow)
- [Part 3 — Android internals and framework](#part-3--android-internals-and-framework)
- [Part 4 — Architecture, Clean Architecture and SOLID](#part-4--architecture-clean-architecture-and-solid)
- [Part 5 — Advanced Kotlin and concurrency scenarios](#part-5--advanced-kotlin-and-concurrency-scenarios)
- [Part 6 — Android UI, Compose, Views and rendering](#part-6--android-ui-compose-views-and-rendering)
- [Part 7 — Networking, Retrofit and error handling](#part-7--networking-retrofit-and-error-handling)
- [Part 8 — Room, databases and offline-first](#part-8--room-databases-and-offline-first)
- [Part 9 — DI, testing, debugging and code quality](#part-9--di-testing-debugging-and-code-quality)
- [Part 10 — Performance, memory, battery and startup](#part-10--performance-memory-battery-and-startup)
- [Part 11 — Mobile system design and machine coding](#part-11--mobile-system-design-and-machine-coding)
- [Part 12 — DSA, project deep dives, behavioral and mocks](#part-12--dsa-project-deep-dives-behavioral-and-mocks)
- [Part 13 — Product catalogue project: implementation review](#part-13--product-catalogue-project-implementation-review)
- [Part 14 — Project interview question bank](#part-14--project-interview-question-bank)
- [Part 15 — SDE-2 refactoring and test plan](#part-15--sde-2-refactoring-and-test-plan)
- [Part 16 — Combined revision and mock interview](#part-16--combined-revision-and-mock-interview)
- [References and verification notes](#references-and-verification-notes)

---

# Preparation roadmap

## What changes from SDE-1 to SDE-2?

An SDE-1 candidate is often expected to implement features correctly. A fresh Android SDE-2 should demonstrate feature ownership: clarify ambiguous requirements, design a maintainable architecture, handle realistic failures, reason about lifecycle and concurrency, assess performance, test risky behavior, review code and explain decisions. There is no universal interview bar; product companies, startups and larger technology companies vary in their DSA and system-design expectations.

A good answer to “design a product feed” should naturally cover UI → ViewModel → repository/use cases when useful → local/remote data sources, plus search, pagination, caching, retries, cancellation, network loss, process death, metrics, security and testing. The number of layers is not a quality metric.

## Priorities

| Priority | Area | Expected depth |
|---|---|---|
| 1 | Kotlin | Language semantics, type system, collections, generics, immutability, interop |
| 2 | Coroutines and Flow | Structured concurrency, cancellation, context, operators, pipeline design, state/event semantics |
| 3 | Android internals | Activities, Fragments, processes, saved state, lifecycle, Context, background work |
| 4 | Architecture | MVVM, UDF, data boundaries, optional domain layer, SOLID and DI |
| 5 | Mobile system design | Requirements, consistency, offline behavior, scaling, performance, failure modes |
| 6 | Networking | Retrofit/OkHttp, HTTP, authentication, pagination, retries, caching, security |
| 7 | Room/offline-first | Relational models, indices, transactions, migrations, sync and RemoteMediator |
| 8 | Performance | Startup, ANRs, jank, memory, battery and evidence-based profiling |
| 9 | Compose and View UI | State hoisting, effect lifetime, lazy lists, RecyclerView and drawing |
| 10 | DSA | Common problem-solving patterns, complexity and clean Kotlin implementation |
| 11 | Testing | Unit, integration and device tests; fakes; coroutine and Flow testing |
| 12 | DI | Manual DI, Hilt, qualifiers, graph lifetime and testability |
| 13 | Background execution | WorkManager, services, notifications, alarms, execution constraints |
| 14 | Security | Data minimization, HTTPS, auth, token lifecycle, platform storage |
| 15 | CI/CD | Gradle variants, signing, R8, tests, release gates and monitoring |

## Eight-week deep preparation plan

- **Week 1:** Kotlin fundamentals, collections, advanced language features, OOP and SOLID.
- **Week 2:** Coroutines, cancellation, exception propagation, Flow, state events, Mutex and concurrency scenarios.
- **Week 3:** Android internals, activity/fragment/process lifecycle, saved state, services, WorkManager, ANRs and leaks.
- **Week 4:** Architecture, repository strategy, dependency inversion, Hilt and state ownership.
- **Week 5:** Compose, RecyclerView, Paging 3, Retrofit, Room and local-first data.
- **Week 6:** Mobile system design: catalogue, feed, chat, offline notes, live tracking, uploads and booking.
- **Week 7:** Timed machine-coding, DSA patterns, edge cases and complexity. Build at least two complete features.
- **Week 8:** Interview simulation, project deep dives, performance profiling, debugging, test design and behavioral STAR practice.

The original discussion included overlapping Kotlin/Flow material in Parts 2 and 5, lifecycle applications in Part 3, architecture applications in Part 4 and overlapping rendering/performance in Parts 6 and 10. This edition keeps conceptual depth in Part 2, production scenarios in Part 5, rendering-specific work in Part 6 and whole-app performance in Part 10. Part 1 covers the detailed Kotlin section that was actually discussed, rather than incorrectly treating it as missing.

---

# Part 1 — Kotlin fundamentals and advanced language concepts

## 1.1 References, initialization and type safety

### K01. What is the difference between `val`, `var` and `const val`?

**Interview answer:** `val` exposes a read-only reference/property interface; it does not guarantee that the referenced object is immutable. `var` allows reassignment. `const val` is a compile-time constant of a supported type at an allowed declaration site. Prefer `val` to reduce accidental state mutation, but use immutable structures when actual state immutability matters.

```kotlin
val users = mutableListOf("Aman")
users.add("Guest") // Allowed; the reference is not reassigned
// users = mutableListOf() // Not allowed
var counter = 0
counter++
const val API_VERSION = "v1" // top-level or object/companion
```

**Follow-up:** Is a `val List<Product>` immutable? No. Kotlin's `List` interface is read-only through that reference; an underlying mutable list or mutable product can still change. Compose and StateFlow work best with observable changes and immutable snapshots.

### K02. `==` vs `===` and the equality contract

`==` is null-safe structural equality via `equals`, while `===` checks object identity. `hashCode` must be consistent with `equals` for hash-based collections. Two equal data class values may not be the same instance. Avoid mutable keys in a hash map or dynamically changing lazy-list identity.

```kotlin
data class User(val id: Int)
val a = User(1)
val b = User(1)
check(a == b)
check(a !== b)
```

**Follow-up:** How does this relate to StateFlow? StateFlow conflates equal values; mutating an existing object in place can hide meaningful changes. How does it relate to RecyclerView? Item identity and content equality are distinct.

### K03. `lazy` vs `lateinit` — practical Android examples

| Feature | `lazy` | `lateinit` |
|---|---|---|
| Initialization | Automatic on first access, cached after success | Assigned explicitly later |
| Property | Typically delegated `val` | Non-null reference `var` |
| Reassign | Not the delegated value | Yes |
| Before initialization | First access initializes | Throws `UninitializedPropertyAccessException` |
| Primitive types | Supported as lazy values | Not permitted for `lateinit` |
| Threading | Default JVM mode synchronized; other modes exist | No automatic publication/locking |

```kotlin
object ApiProvider {
    val api: ProductsAPI by lazy { createApi() }
}
class ProductViewModelTest {
    private lateinit var repository: FakeProductRepository
    @Before fun setup() { repository = FakeProductRepository() }
}
```

**Why:** An expensive Retrofit client can be deferred; a framework or test lifecycle may explicitly assign dependencies before use. Activity field injection with Hilt is a typical `lateinit` case. Activity view binding may use `onCreate` for explicit ownership. Fragment binding should usually be nullable and cleared at `onDestroyView`, not a never-reset `lazy`/`lateinit` property.

**Follow-ups:** `LazyThreadSafetyMode.PUBLICATION` allows competing initializations but publishes one value; `NONE` assumes safe access by the caller. If initialization throws, a `lazy` can retry on later access. `::property.isInitialized` is restricted to accessible lateinit backing fields. A `lazy` is not a substitute for DI, and a `lateinit` does not provide thread safety.

### K04. Kotlin null safety and why NPEs remain possible

`T` and `T?` distinguish non-null and nullable values. `?.` safely accesses, `?:` supplies a fallback, and `!!` asserts a value and can crash. Java platform types, reflection, initialization order, NPE assertions and framework interop can undermine guarantees. Model missing values honestly; defaulting every missing price to zero corrupts semantics.

```kotlin
val displayTitle = product.title ?: "Unnamed product"
val firstImage = product.images.firstOrNull()
```

**Follow-up:** Is `orEmpty()` always safe? No. It can collapse a malformed/missing body into a successfully empty result. Distinguish required from optional data at the DTO-to-domain boundary.

### K05. Smart casts, safe casts and mutability

The compiler can narrow a type after a check when it can prove the value cannot change unexpectedly. Mutable properties, open getters and captured variables may prevent smart casts. Snapshot a value in a local `val` when appropriate. `as` can throw on failure; `as?` returns null.

```kotlin
fun printLength(input: Any?) {
    if (input is String) println(input.length)
}
```

**Follow-up:** Why not check a mutable property twice? Other code, a custom getter or concurrent access may change it between reads; choose clear ownership and avoid unsafe assumptions.

### K06. Data classes and shallow `copy()`

Data classes generate equality, hash code, string representation, component functions and `copy` based primarily on primary-constructor properties. `copy()` is shallow; nested mutable references remain shared. Properties declared only in the body are not included in generated equality.

```kotlin
data class UiState(val query: String = "", val loading: Boolean = false)
val next = UiState().copy(loading = true)
```

**Follow-up:** Why use a `data class` for UI state? Value comparison, concise immutable updates and predictable state reduction. Do not put mutable `ArrayList`s inside a state model and mutate them invisibly.

### K07. Sealed class, sealed interface, enums and exhaustive `when`

Use enums for a fixed set of named values with uniform capabilities; sealed hierarchies model a closed set of alternatives that can carry different payloads or behavior. This helps the compiler verify case coverage. A sealed interface allows implementing classes to have other supertypes; sealed class can have shared constructor/state. Sealed direct subclasses have language/module/package restrictions.

```kotlin
sealed interface UiState {
    data object Loading : UiState
    data class Success(val products: List<Product>) : UiState
    data class Error(val message: String) : UiState
}
fun render(state: UiState) = when (state) {
    UiState.Loading -> showLoader()
    is UiState.Success -> showProducts(state.products)
    is UiState.Error -> showError(state.message)
}
```

**What is exhaustive?** Every possible case is covered. `else` can make the expression exhaustive, but for a closed hierarchy explicit branches can be better because adding a subtype surfaces missing cases at compile time. Nullable subjects additionally need null handling. Modern Kotlin also enforces exhaustive `when` statements for enum, sealed and Boolean subjects; older releases differed. For an arbitrary String, Int range or non-closed subject, `else` may still be necessary when using the expression.

**What is `.exhaustive`?** A custom extension property, not a Kotlin standard keyword:

```kotlin
val <T> T.exhaustive: T get() = this

// Historical pattern: use the result of when as an expression.
when (state) {
    UiState.Loading -> showLoader()
    is UiState.Success -> showProducts(state.products)
    is UiState.Error -> showError(state.message)
}.exhaustive
```

It returns the receiver unchanged and historically forced the `when` result to be checked as an expression. It normally adds no meaningful runtime behavior. It is generally unnecessary for modern closed-hierarchy `when` statements. Do not cargo-cult it into a new project. **Follow-up:** What happens if a new `Offline` subtype is added? Explicit exhaustive branches compile-fail until handled; a broad `else` may silently mask the new state.

### K08. `object`, companion object and enums

`object` creates a singleton declaration, with JVM initialization semantics. `companion object` is an object associated with a class, often used for factories and constants; it is not simply Java `static`. `@JvmStatic` can expose a static bridge to Java where appropriate. Enums have known instances and can carry shared properties/behavior.

**Follow-up:** Why not make repository an object? Test substitution, credential/account switching, dependencies and lifetime can be harder to control. A DI-scoped instance makes ownership explicit.

## 1.2 Functions, types and collections

### K09. Extension functions and static dispatch

Extensions provide member-like syntax but do not modify a class. Overload resolution uses the declared receiver type; actual member functions take precedence. Extensions are useful for mapping DTOs or UI formatting, but avoid hiding expensive work or dependencies.

```kotlin
fun ProductEntity.toDomain(): Product = Product(id = id, title = title)
```

**Follow-up:** Can an extension override virtual behavior? Not in the way a member override does. A `Product.toEntity()` extension is not polymorphic and should have a clear conversion contract.

### K10. Lambda vs higher-order function

A lambda is an anonymous function value; a higher-order function accepts or returns functions. Kotlin collections, Compose callbacks, DI factories and Flow operators use these concepts. Receiver lambdas enable DSLs such as `apply`.

```kotlin
fun <T> transform(value: T, block: (T) -> T): T = block(value)
val squared = transform(5) { it * it }
```

**Follow-up:** Why can captured lambdas allocate or retain memory? They may keep references to outer values. In long-lived listeners, ensure cleanup and avoid capturing an Activity unnecessarily.

### K11. Scope functions: `let`, `run`, `with`, `apply`, `also`

| Function | Context reference | Returns | Common use |
|---|---|---|---|
| `let` | `it` | Lambda result | Null-safe transformation, scoped operation |
| `run` | `this` | Lambda result | Compute result with receiver |
| `with` | `this` | Lambda result | Group operations on argument |
| `apply` | `this` | Receiver | Configure object |
| `also` | `it` | Receiver | Side effect/logging in a chain |

```kotlin
val intent = Intent().apply { action = Intent.ACTION_VIEW }
val length = name?.let { it.trim().length }
val repository = createRepository().also { logCreation(it) }
```

**Follow-up:** Why `apply` rather than `also` for configuration? `this` makes member access convenient; both return the receiver, but use the one that clarifies intent. Avoid deeply nested implicit receivers.

### K12. Collections: `map`, `filter`, `flatMap`, `mapNotNull`

`map` transforms elements; `filter` retains matches; `flatMap` transforms each element into a collection then flattens; `mapNotNull` transforms and discards null results. These usually allocate result collections. `distinctBy`, `sortedBy`, `partition`, and `zip` solve deduplication, ordering, splitting and positional pairing.

```kotlin
val names = products.mapNotNull { it.title?.takeIf(String::isNotBlank) }
val allTags = products.flatMap { it.tags }
val unique = products.distinctBy { it.id }
```

**Follow-up:** Should you use `distinctBy` to hide duplicate pages? It can mask a pagination bug and introduces memory/work; fix keys and consistency first. It may still be appropriate when the backend explicitly permits overlapping records.

### K13. `fold` vs `reduce`, `associateBy` vs `groupBy`

`reduce` takes the first element as the accumulator (and normally fails on an empty iterable unless using a nullable variant). `fold` takes an explicit accumulator allowing different result types. `associateBy` maps one element per key (later duplicate keys replace earlier); `groupBy` collects all values per key.

```kotlin
val total = listOf(1, 2, 3).fold(0) { acc, n -> acc + n }
val byId = products.associateBy { it.id }
val byCategory = products.groupBy { it.category }
```

**Follow-up:** What if two API products have a missing ID? `associateBy` can silently overwrite. Validate identity rather than defaulting to a common value.

### K14. `List`, `MutableList`, sequences, complexity

A sequence performs lazy intermediate operations and may avoid temporary collections, especially with `take` or expensive pipelines. A normal collection is often simpler and potentially faster for small data. A sequence is not necessarily asynchronous or thread-safe. A HashMap gives expected constant-time lookup under its normal hash assumptions; sorting is generally O(n log n); ArrayList positional reads are O(1), middle insert/remove O(n).

**Follow-up:** When would you use `Sequence` vs `Flow`? Sequence is synchronous lazy iteration; Flow is coroutine-based asynchronous streaming with cancellation and operators.

### K15. Generics and variance (`in`, `out`)

Generics give type-safe reusable code. `out` denotes covariance for a producer, allowing a producer of a subtype to be viewed as a producer of its supertype; `in` denotes contravariance for consumers, allowing a consumer of a supertype where a subtype consumer is needed. Invariant mutable containers both consume and produce T and cannot safely vary that way. Star projections provide safe unknown-type access.

```kotlin
sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>
    data object Failure : Result<Nothing>
}
interface Consumer<in T> { fun consume(value: T) }
```

**Follow-up:** Why does `Failure : Result<Nothing>` fit `Result<List<Product>>`? `Nothing` is the bottom type and covariance permits the substitution; failure carries no result value.

### K16. `inline`, `noinline`, `crossinline`, `reified`

Inlining copies function/lambda code into the call site in eligible cases, reducing function-object overhead and enabling reified generic access. It can increase bytecode size. `noinline` preserves a lambda as a value for storing/passing; `crossinline` prohibits non-local returns where a lambda may run inside another context. JVM generic type erasure ordinarily prevents `T::class` or `value is T`.

```kotlin
inline fun <reified T> matches(value: Any): Boolean = value is T
inline fun execute(action: () -> Unit, noinline callback: () -> Unit) {
    action(); saveCallback(callback)
}
```

**Follow-up:** Does reified eliminate type erasure for nested generic arguments? No; runtime checks cannot fully infer erased nested arguments like `List<String>` in all cases. Use serializers or type tokens when needed.

### K17. Delegation and property delegates

Interface delegation forwards behavior to a collaborator (`class Manager(logger: Logger) : Logger by logger`), favoring composition over inheritance. Property delegates (`by lazy`, `Delegates.observable`, Compose `by remember`, `StateFlow.collectAsStateWithLifecycle`) customize get/set behavior via delegate conventions. `observable` invokes callbacks on reassignment, not arbitrary mutations inside the referenced object.

**Follow-up:** Why is `val state by viewModel.uiState.collectAsStateWithLifecycle()` concise? It delegates access to a Compose State value; the lifecycle-aware collection and observable state determine updates, not the `by` keyword alone.

### K18. Classes, interfaces, OOP, composition and immutability

Kotlin classes/members are final by default; `open` allows inheritance, `abstract` requires implementation. Interfaces express contracts and may contain default method implementations, abstract classes can hold shared state and constructors. OOP pillars: encapsulation, abstraction, inheritance, polymorphism. Composition is often preferable to deep inheritance because collaborators can be independently replaced and tested.

**Follow-up:** When choose inheritance? A meaningful substitutable `is-a` relationship and shared invariants. Otherwise prefer a dependency. `ProductRepository` can depend on an API interface and DAO rather than extending networking classes.

### K19. Exceptions, Java interop and `try` as expression

Kotlin does not require declaration/catching of checked exceptions in its language type system. `try` is an expression; `finally` is appropriate for cleanup. Java callers may use `@Throws` contracts. Parse and model expected failures at a boundary; don't turn programmer bugs or coroutine cancellation into silent success. `Result<T>` is a convenient failure wrapper but does not automatically know business error semantics.

**Follow-up:** `runCatching` catches `Throwable`, including cancellation. In coroutine code preserve cancellation explicitly rather than blindly returning `Result.failure`.

---

# Part 2 — Coroutines and Flow

## 2.1 Execution and structured lifetime

### C01. What is a coroutine? Is it a thread?

A coroutine is a suspendable unit of work. It can execute synchronously until suspension, and resume later according to its dispatcher/context. Many coroutines can share a few threads; suspension is not identical to blocking. Concurrency means overlapping progress; parallelism means simultaneous execution. A coroutine need not run in parallel or create a new thread.

```kotlin
viewModelScope.launch {
    val products = repository.getProducts()
    render(products)
}
```

**Follow-up:** What happens when a suspend operation suspends? The compiler-generated continuation retains the needed local execution state; a properly non-blocking operation releases the thread until resumption. `suspend` itself does not promise non-blocking implementation or a background dispatcher.

### C02. `launch` vs `async` vs sequential suspend calls

`launch` returns a Job and is used for concurrent work without a returned result; `async` returns a `Deferred<T>`, whose result/failure is obtained with `await`. Sequential calls are simpler if the second depends on the first. Child failures follow structured hierarchy even before `await` in an ordinary scope.

```kotlin
suspend fun loadDashboard() = coroutineScope {
    val profile = async { getProfile() }
    val orders = async { getOrders() }
    Dashboard(profile.await(), orders.await())
}
```

**Follow-up:** What if one fails? In an ordinary structured scope sibling work is cancelled for non-cancellation failures; use supervision with explicit per-task error handling if partial success is desired. Do not create async just to call await immediately.

### C03. CoroutineScope, context, Job, Deferred and ownership

A scope supplies a CoroutineContext and a meaningful lifetime; Job tracks cancellation/completion; Deferred also returns a value. Context may contain dispatcher, Job, name and exception handler. Parent cancellation propagates down. A parent usually waits for children. Screen work belongs to `viewModelScope` or lifecycle scope, not arbitrary application-wide coroutines.

**Follow-up:** Why avoid `GlobalScope`? Unowned work can outlive screens and complicate cancellation/testing. Genuine application-wide work should have an explicitly owned application scope; persisted deferrable work should survive process restart via suitable scheduling such as WorkManager.

### C04. `withContext`, dispatchers and main-safety

`withContext` switches context for a suspending block and waits for completion; it is not fire-and-forget. `Dispatchers.Main` handles UI, `IO` is appropriate for blocking I/O, `Default` for CPU-heavy work, `Unconfined` is specialized and normally not a UI dispatcher. A Retrofit suspend API typically performs its asynchronous HTTP work without needing callers to wrap every invocation in IO; an actual blocking file read must be made main-safe at the data boundary.

```kotlin
suspend fun parseFile(file: File) = withContext(Dispatchers.IO) {
    file.readText()
}
```

**Follow-up:** Why not IO for everything? It communicates wrong workload and can hurt CPU scheduling. Choose the dispatcher based on blocking vs CPU cost, not because all suspend functions are “background.”

### C05. Cancellation: cooperative, `isActive`, `ensureActive`, `yield`, cleanup

Cancelling a Job requests cancellation. Cancellable suspend points respond; CPU loops must periodically check `isActive`/`ensureActive` or yield when appropriate. Blocking calls might not be interruptible. `finally` runs during ordinary coroutine cancellation; a suspending cleanup may require a narrowly scoped `withContext(NonCancellable)`.

```kotlin
suspend fun calculate() = withContext(Dispatchers.Default) {
    repeat(10_000) {
        ensureActive()
        computeChunk(it)
    }
}
```

**Follow-up:** Does `flatMapLatest` stop an HTTP request instantly? It cancels prior collection, but underlying work must cooperate. Retrofit coroutine support normally cancels the call. Already-committed server writes are not undone by client cancellation.

### C06. Exceptions and `coroutineScope` vs `supervisorScope`

| Concept | Behavior |
|---|---|
| `coroutineScope` | Structured children complete before return; one non-cancellation child failure normally fails scope and cancels siblings |
| `supervisorScope` | Child failures do not automatically cancel siblings; cancellation of supervisor still propagates |
| `SupervisorJob` | Parent Job with supervision behavior, useful when constructing a properly owned scope |
| `CoroutineExceptionHandler` | Last-resort handler for eligible uncaught exceptions, not general recoverable-error handling |

```kotlin
suspend fun loadIndependentWidgets() = supervisorScope {
    launch { try { loadProfile() } catch (e: IOException) { showProfileError() } }
    launch { try { loadOffers() } catch (e: IOException) { showOffersError() } }
}
```

Supervision does not swallow exceptions or convert failed tasks into values. For async, handle failure at await or use a result model. A handler is not a substitute for expected error handling in a child.

### C07. Why rethrow `CancellationException`?

Cancellation is lifecycle control, not a business failure. Broad `catch (Exception)` catches cancellation. If you return cached data or emit an error after cancellation, stale work can publish incorrect results or run unintended database writes.

```kotlin
try {
    repository.load()
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    showNetworkError()
}
```

**Follow-up:** Why is this relevant to the supplied paging project? `ProductsPagingSource.load()` catches every Exception and calls `getCachedDataOrError`; distinguish cancellation, I/O failures, HTTP errors and programming/mapping errors.

## 2.2 Streams, state and operators

### C08. What is Flow? Hot vs cold

Flow is an asynchronous stream abstraction. A flow built with `flow { ... }` is normally cold: upstream runs upon collection and separate collectors can repeat work. SharedFlow and StateFlow are hot; they have their own existence/lifetime independent of a particular collector, with configurable sharing lifetime when produced by sharing operators.

**Follow-up:** Why does defining `val flow = flow { emit(api.getProducts()) }` not start it? The producer executes when collected. Sharing avoids duplicate upstream when it is semantically safe.

### C09. StateFlow vs SharedFlow vs Channel vs LiveData

| Property | StateFlow | SharedFlow | Channel | LiveData |
|---|---|---|---|---|
| Semantics | Current observable state | Broadcast stream | Send/receive communication | Lifecycle-aware observable holder |
| Initial state | Required | Not required | Not a state holder | Optional |
| Replay | Current value | Configurable | Capacity/receive semantics | Latest value to active observer |
| Multiple consumers | Observe latest state | Multiple collectors | Competing receivers for elements | Multiple lifecycle observers |
| Typical use | UI/state | Broadcast updates | Work queue/producer-consumer | Legacy View UI/state |

StateFlow conflates equal values; a slow collector may not process every intermediate state. SharedFlow without replay can miss events with no active collector; replay may redeliver events. A Channel is not a durable queue through process loss. Choose according to delivery needs; user-important events often need durable/state-backed representation rather than one-off emissions.

**Follow-up:** Can SharedFlow replace every UI event? No. For navigation, payments or errors, decide whether the event must be acknowledged or restored, and consider UI handling and durable state. `LiveData` is still relevant in legacy Android; use Flow where its semantics and operators fit.

### C10. `stateIn`, `shareIn`, `SharingStarted`

`stateIn` shares upstream and provides a current state with an initial value. `shareIn` shares upstream with configurable replay. `Eagerly` starts immediately, `Lazily` starts on first subscriber, and `WhileSubscribed` responds to subscriber lifetime and configured timeout/replay expiration. Neither magically makes work survive the process.

```kotlin
val uiState = repository.observeProducts()
    .map { ProductsUiState(items = it) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductsUiState())
```

**Follow-up:** Why might a `stateIn(WhileSubscribed)` test see only the initial value? Upstream may not start until a collector exists. Use a background test collector if needed.

### C11. `map`, `filter`, `combine` vs `zip`

`map` changes values, `filter` retains matches. `combine` derives a value from latest values after all inputs emitted at least once and reacts to changes of either; `zip` pairs corresponding values. Use `combine` for independent query/filter/current-user state, not for positional event pairing.

```kotlin
combine(query, category) { q, c -> SearchKey(q.trim(), c) }
```

**Follow-up:** If one input has never emitted, why no result? `combine` needs latest values from each. StateFlow initial values often solve that requirement.

### C12. `flatMapLatest`, `flatMapConcat`, `flatMapMerge`

- `flatMapLatest`: replaces previous inner flow when a newer input arrives (search).
- `flatMapConcat`: runs inner flows sequentially (ordering matters).
- `flatMapMerge`: concurrently collects multiple inner flows within configured limits (independent work).

**Follow-up:** Why not merge search results? Old query responses could arrive after new results. Use latest semantics and scope cache writes/state by query and generation. Avoid cancellation of operations that must be durably completed.

### C13. `debounce`, `distinctUntilChanged`, `collectLatest`

`debounce` waits for a quiet period, `distinctUntilChanged` suppresses equivalent consecutive values, `collectLatest` cancels the previous collector action when a new value arrives. `collect` processes emissions sequentially unless other operators introduce concurrency. Normalize query before deduplication so whitespace-only changes don't trigger new requests.

```kotlin
query.map(String::trim)
    .debounce(300)
    .distinctUntilChanged()
    .flatMapLatest { repository.search(it) }
```

**Follow-up:** With debounce applied before `flatMapLatest`, an older search remains active until the debounced value emits. Decide whether the UI should label results with the executed query or cancel immediately on raw input and delay inside a new generation.

### C14. `buffer`, `conflate`, backpressure and loss

`buffer` allows stages to overlap using a channel; `conflate` permits a slow collector to skip intermediate values; `collectLatest` cancels previous action. The correct choice depends on whether every event is important. Conflation is fine for latest scroll/sensor info, unsafe for a durable order submission stream that must process each event.

### C15. `flowOn` vs `withContext`, `onEach`, `onStart`, `catch`, `retry`

`flowOn` affects upstream flow context; collection is in the collector's context. `withContext` changes a specific suspending block. `onStart` can emit loading, `onEach` adds side effects, `catch` handles upstream exceptions under Flow transparency rules, `retry` can re-collect upstream on a qualifying failure. Do not broadly catch and emit empty results for errors; retry only transient failures with bounded exponential backoff/jitter, when the operation is safe to repeat.

### C16. Lifecycle-aware collection

`repeatOnLifecycle(STARTED)` launches collection while active, cancels it below that state, and restarts as appropriate. Older `launchWhenStarted` suspension behavior can leave upstream work alive. In Compose, `collectAsStateWithLifecycle` is recommended for UI StateFlow. Do not assume every stream should be started/terminated at the same lifecycle.

```kotlin
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collect(::render)
    }
}
```

**Follow-up:** Does collecting from a Fragment's lifecycle scope protect a destroyed binding? No—the Fragment may outlive its View. Use viewLifecycleOwner for view-related work.

### C17. `callbackFlow`, Channel and resource cleanup

`callbackFlow` bridges callback APIs into a Flow with `trySend` and cleanup in `awaitClose`. Register/unregister with the correct API/thread and handle send failures when required. Channel capacity/overflow behavior must suit its semantics. A callback not unregistered can leak references and run after navigation.

### C18. Race conditions, atomic updates, Mutex vs synchronized

A race occurs when correctness depends on interleaving. `MutableStateFlow.update` atomically updates a value, but a multi-step check-then-act across a database or server still requires a suitable transaction/synchronization. Mutex suspends waiting coroutines rather than blocking a thread; JVM synchronization locks a thread and must not contain arbitrary suspension. Mutex is process-local, not a distributed lock.

```kotlin
private val mutex = Mutex()
suspend fun reserveLocal(): Boolean = mutex.withLock {
    if (remaining == 0) false else { remaining--; true }
}
```

**Follow-up:** Why does a Mutex not prevent double booking across devices? Only callers sharing that lock in the same process are coordinated. Server transaction/unique constraint/conditional update is authoritative.

### C19. Practical SDE-2 Flow design checklist

Start from source → normalize/validate → deduplicate → define concurrency/cancellation semantics → map states/errors → share if justified → collect lifecycle-aware. Separate durable state from transient actions. Clarify whether a source starts eagerly, while collected, or survives screens. Explain why your reuse boundary exists rather than saying “StateFlow is hot.”

---

# Part 3 — Android internals and framework

### A01. Explain Activity lifecycle and what belongs in each callback

`onCreate`: set up that Activity instance, content, observers, restoration. `onStart/onStop`: visibility-related resources. `onResume/onPause`: foreground/interactivity; avoid heavy work. `onDestroy`: cleanup when called, never rely on it for durable persistence; process death may happen without callbacks. A partially covering screen can pause an Activity without stopping it. Many multi-window details depend on OS behavior.

**Follow-up:** API call during rotation? If launched in Activity lifecycle scope, it can be cancelled with the instance. A screen-owned ViewModel scope can outlive configuration recreation. Decide what should survive the operation and what should not.

### A02. Configuration change vs process death

| Component/state | Rotation/configuration change | System process death and recreation |
|---|---|---|
| Activity/view instance | Recreated by default | Gone, recreated if restored |
| ViewModel | Usually retained for same logical owner | New instance |
| `remember` | Lost if composition recreated | Lost |
| `rememberSaveable`/saved state | Can restore supported values | Can restore when system supplies state |
| Room/persistent storage | Persists | Persists, subject to data lifecycle |
| In-memory singleton/coroutine | Process generally survives; individual owner scopes differ | Gone |

**Answer:** Configuration change is recreation of UI instance; process death is loss of entire in-memory process. Saved state is small restorable metadata, not a database; persist business data separately. Process death, force-stop, task removal, app logout and normal rotation are not interchangeable.

### A03. ViewModel and ViewModelStoreOwner

ViewModel is scoped to a `ViewModelStoreOwner`; lifecycle-aware state survives recreation when owner retains its store. It is cleared when the owner is permanently removed; `viewModelScope` is cancelled. It shouldn't retain an Activity/View reference. `SavedStateHandle` can preserve query/filter/navigation arguments when the system restores the owner. ViewModel itself cannot survive process death.

**Follow-up:** Can two screens share a ViewModel? Yes, with the correct navigation graph/activity owner, but sharing unrelated screen state increases coupling. A repository is a better owner for shared app data.

### A04. `Context`: activity, application and service

Context gives access to resources, system services, app environment and launching components. An Activity context includes theming/UI associations and is shorter-lived; application context normally lasts for the process. Use application context for database/provider or app-level dependency; use Activity context when UI/window behavior requires it.

**Follow-up:** Why is holding an Activity in a singleton dangerous? A long-lived object can retain a destroyed Activity and its view tree. Using application context for every UI operation is not a fix: it may not provide the required theme/window.

### A05. Fragment lifecycle and view lifecycle

Fragment instance can remain while its view is destroyed and recreated. Initialize binding in `onCreateView` or appropriate setup, observe data against `viewLifecycleOwner`, clear references in `onDestroyView`. Keep view state in appropriate ViewModel/saved state, not stale binding.

```kotlin
private var _binding: FragmentHomeBinding? = null
private val binding get() = requireNotNull(_binding)
override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
}
```

**Follow-up:** Why not use a single lazy binding? It can retain the old destroyed view; it cannot reset on ordinary view recreation.

### A06. Intents, tasks, back stack and launch modes

Explicit Intents target a known component; implicit Intents describe an action for a matching handler. Tasks contain an activity back stack. `standard` creates instance; `singleTop` reuses an existing top instance via `onNewIntent`; `singleTask`/`singleInstance` and newer task behavior alter stack/task relationships; use only when required. `FLAG_ACTIVITY_NEW_TASK`, `CLEAR_TOP`, `SINGLE_TOP` affect launch behavior. Handle deep links and auth, don't assume one fixed stack.

**Follow-up:** What happens if a deep link opens the same transaction twice? Decide whether reuse, replace or push is required; handle Intent/data in both creation and `onNewIntent` if applicable; validate inputs and authorization.

### A07. Services, bound services and foreground services

A Service is an Android component with a lifecycle, not a background thread. By default its callbacks run on the hosting process main thread. Started work and bound interaction solve different problems. Foreground services represent qualifying ongoing user-visible work with notification and platform restrictions. Meeting current foreground-service type requirements, permissions and start deadlines is necessary. Do not assume a foreground service grants unlimited execution.

**Follow-up:** For real-time voice or navigation, choose service semantics if the feature appropriately continues while UI leaves. For deferrable sync, WorkManager is more suitable. An Activity coroutine is insufficient for persistent work through process death.

### A08. WorkManager vs Service vs alarms

WorkManager schedules persistent deferrable work, constraints, unique work, chains, retries and backoff. It is not an exact-time scheduler or a guarantee that work runs instantly. Services fit qualifying continuous/interactive lifecycle work. Exact alarm APIs are for legitimate timing needs with current restrictions. Store pending operations durably so workers can recover after process loss.

**Follow-up:** If user turns off connectivity, should every API be retried by WorkManager? No; a screen search is usually transient. Offline write/outbox sync and suitable uploads may require persistent scheduling.

### A09. BroadcastReceiver, permissions and background restrictions

Receiver handles broadcasts; `onReceive` must be short, typically main-thread callback. Offload suitable longer work with appropriate lifecycle/scheduling mechanism. Understand manifest vs dynamically registered receivers, exported behavior, permissions, sender trust and platform restrictions. Runtime dangerous permissions require explicit user grant; special permissions are separate. Handle denial, rationale, fallback and revocation.

### A10. Android process lifecycle, threads and Application

Android manages process importance based on foreground, visible, service and cached components. Background does not mean immediately killed. `Application` is a process-level object, not durable storage. Keep startup init small, avoid retaining Activity. Main thread processes UI/input/layout and component callbacks. Long blocking work causes jank, ANR and unresponsiveness.

### A11. ANR, leak, OOM and debugging

ANR means a component is not responding within system deadline; often main thread blockage, lock contention, synchronous I/O, expensive initialization or service/receiver timeout. Read ANR traces, main-thread stack and locks, reproduce on representative devices, fix root cause, measure again. A memory leak is unintended reachability; OOM is allocation failure (may happen without a leak). Inspect heap and ownership; clear callbacks, bindings, listeners and scopes.

**Follow-up:** Why isn't `Dispatchers.IO` alone enough? If main thread still waits synchronously on a result, or a lock is held elsewhere, UI still stalls.

### A12. App startup, saved state and practical scenarios

Cold: new process, Application, Activity, first frame. Warm: process exists but Activity may be recreated. Hot: existing UI brought forward with less work. Keep critical startup path minimal, defer unnecessary dependencies and load data asynchronously. For a query entered before process death, persist only the query in SavedStateHandle or saved UI state, reconstruct data from repository/Room. For an offline first-launch empty cache, show initial load/error rather than assuming the dataset is genuinely empty.

---

# Part 4 — Architecture, Clean Architecture and SOLID

### AR01. What architecture do you use and why not call Retrofit from the screen?

**Interview answer:** I use a layered, unidirectional architecture: UI sends actions; ViewModel owns screen state; repository abstracts data operations and coordinates sources; optional use cases isolate reusable/complex business rules. Retrofit and Room stay in the data layer. Separation improves testability and the ability to replace sources, not simply directory count.

```mermaid
flowchart TD
  UI[Compose / View] -->|actions| VM[ViewModel]
  VM -->|state| UI
  VM --> UC[Use case if useful]
  VM --> R[Repository]
  UC --> R
  R --> N[API / remote]
  R --> L[Room / local]
```

**Follow-up:** Can a simple app have repository calling an API directly? Yes. A separate data source or use case must add a meaningful boundary, not merely forward one call.

### AR02. MVVM vs MVI and Unidirectional Data Flow (UDF)

MVVM distinguishes View, ViewModel and model/data behavior. MVI typically models UI intents as inputs, reducers/state transitions, and a rendered state. Neither label guarantees quality. UDF is the key: UI events flow upward; one owner reduces state and returns immutable state downward. The UI does not directly write repository or ViewModel internals.

**Follow-up:** Is `ProductViewModel` MVI? It uses immutable query state and action callbacks; no formal reducer/intent abstraction is required to call it UDF. It is reasonable MVVM with reactive data, not necessarily a full MVI architecture.

### AR03. What belongs in a ViewModel vs repository vs use case?

ViewModel handles screen-level state and actions, not view rendering, Activity references or HTTP parsing. Repository models data operations and source synchronization. Use cases encapsulate business operations such as eligibility rules or cross-repository logic. Avoid god ViewModels/god repositories and avoid an automatic one-line UseCase per method.

### AR04. Clean Architecture and dependency direction

Core domain rules should be independent of UI/network/framework details where the complexity warrants that separation; abstractions at meaningful boundaries permit substitution. Data implements contracts; dependencies are injected. Android's recommended domain layer is optional. DTO, Room entity and domain/UI model may be separate when shapes/validation/ownership differ; duplication for a trivial model can be overhead.

**Follow-up:** Why separate `ProductDto` from `ProductEntity`? JSON nullability, DB schema, stable identity, local query needs and UI semantics differ. A mapper becomes a place to enforce invariants and ensure cache fidelity.

### AR05. Single source of truth and offline-first

Choose one authoritative read source for the displayed data. With a true Room-backed offline-first repository, network fetches persist to Room, and UI observes Room. A separate network response stream plus local fallback can be a useful small-app approach but creates inconsistent read paths. Define freshness, query scope and conflict rules; UI should not arbitrate API vs DB.

### AR06. SOLID principles with Android examples

| Principle | Interview example | Follow-up |
|---|---|---|
| SRP — one reason to change | Separate UI state, networking and cache rules | Too many responsibilities in a PagingSource? Split when needed |
| OCP — extend via contracts | Product data provider can be remote or fake without modifying UI | Avoid abstraction with no likely variation |
| LSP — substitutable implementations | Fake/real repositories respect same error and cancellation contract | Empty result must not mean failure |
| ISP — focused interfaces | Product read repository is not an all-purpose manager with auth/analytics/upload | Design methods around actual consumers |
| DIP — depend on abstractions | VM receives repository contract, not `Retrofit.Builder()` | DI supplies implementation; DIP is design principle |

### AR07. Dependency injection vs dependency inversion

DI supplies existing dependencies to objects rather than constructing them internally. DIP says high-level policy should depend on suitable abstractions. Constructor injection makes requirements explicit; framework-created Activities may need field injection. Manual DI is perfectly reasonable for a small project. Hilt/Dagger automate graph wiring and lifetime management, and should not be added solely to make a repo look sophisticated.

### AR08. Error modeling, states and navigation

Preserve distinction between empty success, initial failure, refresh failure with content, append failure, unauthorized and cancellation. A sealed state is helpful for mutually exclusive alternatives; a data class with separate flags is better for independent operations such as refresh with old content. Keep navigation/UI concerns in UI, represent intent/state appropriately, avoid leaking raw HTTP internals or arbitrary exception text to the user.

### AR09. System-design answer template

1. Clarify functional and non-functional requirements and assumptions.
2. Identify UI, route, actions, state and lifecycle.
3. Decide domain rules, repository and data contract.
4. Choose source of truth, caching, database schema and query scope.
5. Define pagination/search/concurrency and refresh strategy.
6. Failure semantics, retries, stale data, process death and recovery.
7. Security, accessibility, logging, measurements and tests.
8. Discuss trade-offs: what is necessary, optional, and what you would not build.

### AR10. Trade-off questions

**Why not put all logic in ViewModel?** It may work for a tiny screen; extract complex, reusable operations and data access to maintain independent tests. **Why not put everything in repository?** Data coordination is one responsibility; navigation and UI are not. **Why not use singleton for all dependencies?** Lifetime and resource cost matter. **How to test architecture?** Inject collaborators, use deterministic fakes and verify externally visible state/data outcomes.

---
# Part 5 — Advanced Kotlin and concurrency scenarios

This chapter is the applied continuation of Parts 1–2. The original conversation revisited Kotlin fundamentals, so this edition reinforces important distinctions through production questions.

### V01. Ten requests get 401 simultaneously — how do you avoid a refresh storm?

Attach the latest token in an interceptor; use a central refresh coordinator that performs single-flight refresh and rechecks whether another request has already refreshed. Bound attempts, exclude refresh endpoint from recursive authentication, atomically store rotated credentials, prevent late refresh from restoring a logged-out session. Retry only safe/idempotent requests or requests supported by idempotency keys.

**Follow-up:** A Mutex around refresh without a token recheck still allows ten sequential refreshes. A synchronous OkHttp Authenticator may need coordination compatible with its calling threads; don't blindly `runBlocking` on a saturated dispatcher. Avoid deadlock if refresh uses same limited client executor. Invalidation and logout should be tied to session generation.

### V02. Dashboard requests with mixed criticality

For profile and required account permissions, failure can invalidate the whole dashboard; use `coroutineScope`. Independent recommendation and analytics operations may fail independently; use supervised children with explicit exception handling. Return a partial state if product requirements allow it rather than leaving an uncaught launch exception. A screen ViewModel owns UI work; application-scoped analytics must have an explicit lifetime.

### V03. Search results out of order

Normalize query, debounce according to UX, deduplicate, and switch with `flatMapLatest`. Attach request query/generation to result if non-cooperative callbacks can complete late. Use a new Pager per effective query. Do not show previous data as if it matched a newly typed search without a loading indicator or query label. A failed inner request must not kill all future query observation.

```kotlin
val searches = rawQuery.map { it.trim() }
    .debounce(300)
    .distinctUntilChanged()
    .flatMapLatest { q ->
        flow {
            emit(SearchResult.Loading(q))
            emit(SearchResult.Success(q, repository.search(q)))
        }.catch { e ->
            if (e is CancellationException) throw e
            emit(SearchResult.Error(q, userMessage(e)))
        }
    }
```

**Follow-up:** Why put catch inside the inner flow? A recoverable error should fail that query, not permanently terminate the outer query stream. With Paging 3, the PagingSource reports `LoadResult.Error`, not a manual list Result.

### V04. Loading-state races

If request A sets `isLoading = true`, request B starts, then A's `finally` sets `isLoading = false`, the UI may hide B's loading indicator. Emit a complete state from the active generation or update by request identity; distinguish independent operations. A shared Boolean cannot accurately represent multiple operations.

### V05. Coroutine cancellation and CPU-heavy work

`flatMapLatest` and `collectLatest` don't immediately terminate arbitrary blocking code. Use appropriate suspend APIs, cancellation checkpoints for loops, isolate non-cancellable operations, avoid stale side effects, and test that cancellation does not emit an error or mutate a cache after the new query begins. `withTimeout` cancels its child work, but can't undo a committed remote change.

### V06. Ticket booking, payment or offline writes

UI guards duplicate taps; Mutex can serialize local access, but the server/database must enforce the invariant atomically (unique constraint/transaction/conditional update). An HTTP timeout is ambiguous: the operation may already be complete. Use server-supported idempotency key and query status before retrying. Durable offline outbox entries must not disappear if process dies; avoid `conflate` or fire-and-forget Channel for consequential writes.

### V07. StateFlow mutation, atomicity and Compose

`_state.update { it.copy(...) }` is atomic for the holder, but the transformation should be side-effect-free because it may be invoked multiple times under contention. Avoid mutating nested collections or using an existing mutable DTO as a long-lived StateFlow state object. Immutable UI models clarify rendering and equality.

### V08. Advanced follow-up drill

- Why does `suspend` not automatically switch dispatcher? It enables suspension; implementation/context decide execution.
- How does `cachedIn` differ from `stateIn`? Paging caches a generation and its loaded pages within a scope; StateFlow gives latest state, not PagingData reuse semantics.
- `Flow.catch` vs `try/catch`? `catch` handles upstream flow errors; the coroutine hierarchy and collector exceptions still matter.
- `buffer` vs `conflate` vs `collectLatest`? Overlap, skip, cancel prior processing respectively; use only if semantics allow loss/cancellation.
- Can a SharedFlow guarantee delivery when UI is absent? Not without appropriate replay/ownership/durable state, and replay has redelivery implications.
- Why preserve `CancellationException`? Control flow, not a failure UI state.
- What survives rotation vs process death? Owner-retained ViewModel vs persisted state/data, respectively.
- Where should retry logic live? At the boundary that knows error classification, operation idempotence and requirements.

---

# Part 6 — Android UI, Compose, Views and rendering

### UI01. XML vs Compose — which is better?

Traditional View UI builds a view hierarchy and imperatively updates view properties; Compose describes UI from state and manages composition, layout and drawing. Both coexist using `ComposeView` / `AndroidView`. Use existing code/team constraints: no automatic rewrite or performance superiority. Test user-visible behavior in either toolkit.

### UI02. Recomposition, layout, draw and skipping

Recomposition re-executes affected composable scopes when observed inputs change. Compose may skip unaffected scopes. Composition is distinct from layout and drawing, and not every update requires all stages. Recomposition itself is normal; optimization matters if there is measured overhead. Strong skipping and compiler configuration affect skipping behavior—unstable parameter does not necessarily force every recomposition.

**Follow-up:** How do you debug frequent recomposition? Layout Inspector and traces, identify expensive work/state reads, stable keys, immutable models, move calculations outside hot paths and measure frame time. Recomposition count alone is not a performance score.

### UI03. State hoisting, remember, saved state and ViewModel

Hoist state to the lowest common owner that needs it. Child accepts value/callback. Local UI state can use `remember`; supported lightweight restorable state uses `rememberSaveable`; screen/business state belongs to ViewModel, with `SavedStateHandle` for restorable arguments; durable data belongs in storage. `remember` survives recomposition, not leaving the composition or system process death.

```kotlin
@Composable
fun ProductSearch(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(value = query, onValueChange = onQueryChange)
}
```

**Follow-up:** Should every `isExpanded` live in ViewModel? No, local interaction state often belongs to component. Query that drives repository search likely belongs in screen state.

### UI04. Side effects: `LaunchedEffect`, `DisposableEffect`, `SideEffect`, `rememberCoroutineScope`, `produceState`, `rememberUpdatedState`

`LaunchedEffect(key)` starts a composition-scoped coroutine; key change cancels/restarts; removal cancels. `DisposableEffect(key)` registers resource and disposes on key/lifecycle change. `SideEffect` runs after successful composition, not only once. `rememberCoroutineScope()` runs event-triggered work tied to composition. `produceState` bridges external/suspending source into Compose State. `rememberUpdatedState` can let a stable long-running effect see newest callback/value without restart.

```kotlin
DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event -> handleEvent(event) }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
}
```

**Follow-up:** Why not start networking in composable body? Recomposition may repeat it with no clear cancellation. Screen work typically belongs in ViewModel and reactive state changes drive it.

### UI05. `derivedStateOf`, stability and snapshots

`derivedStateOf` is useful when input changes more frequently than the derived result consumed by UI, e.g., first visible item > 0. It has overhead; unnecessary for simple cheap calculations. `@Immutable` and `@Stable` are contracts, not magic. A stable model's changes must obey observable guarantees. `data class` with mutable properties is not automatically immutable. `CompositionLocal` supplies scoped values (theme/context-like), not hidden global business dependencies.

```kotlin
val listState = rememberLazyListState()
val showTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
```

### UI06. LazyColumn vs Column and RecyclerView

Column composes all children; LazyColumn composes/layouts items as needed. Stable unique keys preserve identity through inserts/reorders; contentType enables reuse patterns for mixed structures. In RecyclerView, ViewHolders reuse row views, ListAdapter/AsyncListDiffer and DiffUtil help compute targeted updates, payloads handle changed fields. Avoid `notifyDataSetChanged` by default for every change, incorrect stable IDs and mutable item lists.

```kotlin
LazyColumn {
    items(products, key = { it.id }, contentType = { "product" }) { product ->
        ProductRow(product)
    }
}
```

**Follow-up:** What is wrong with `hashCode()` as a missing-ID key? Collisions, equality-driven instability when fields mutate, and identity not guaranteed. Validate server ID or define stable synthetic identity explicitly.

### UI07. Paging UI and load states

`collectAsLazyPagingItems()` presents a PagingData generation and exposes itemCount, indexed access (which informs prefetch), and refresh/append/prepend load states. `retry` retries failed loads; `refresh` requests a new generation. Distinguish full-screen initial loading/error when no items exist from footer append loading/error and refresh failure with existing content. An empty state should correspond to completed successful refresh and no items, not a cache miss/failure. In RemoteMediator, source and mediator states can differ; read the appropriate combined/source/mediator states for UX.

**Follow-up:** What if an offline cached list is shown but sync fails? Keep list usable and show offline/retry status; don't hide failure completely or show a blank screen.

### UI08. Android rendering, frame deadlines and jank

View measure determines size, layout positions, drawing records visual output. Compose composition/layout/draw are separate. Main/UI thread and graphics/rendering components collaborate. At 60/90/120 Hz display refresh intervals are about 16.67/11.11/8.33 ms respectively; these are not fixed per-app guaranteed CPU budgets. Jank occurs when presentation is irregular/misses deadlines. Overdraw means pixels drawn multiple times. Avoid expensive layout/drawing/bitmap processing and main-thread I/O; measure first.

### UI09. Custom View, Canvas and Paint

Canvas describes what to draw; Paint controls style. Keep drawing model separate, reuse Paint/Path objects, precompute geometry when size changes, invalidate only when needed, `postInvalidateOnAnimation` schedules a frame-aligned redraw; `requestLayout` when dimensions/layout change. `onDraw` normally participates in UI rendering and is not automatically background. Native rendering can help a measured case, not automatically every workload.

```kotlin
class DrawingView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 6f; style = Paint.Style.STROKE
    }
    private val path = Path()
    override fun onDraw(canvas: Canvas) { super.onDraw(canvas); canvas.drawPath(path, paint) }
    fun appendPoint(x: Float, y: Float) { path.lineTo(x, y); postInvalidateOnAnimation() }
}
```

This is conceptual, not a complete stroke implementation; initialize the first point, handle touch lifecycle, eraser, coordinate mapping and thread safety. Avoid allocations and I/O in onDraw.

### UI10. Image loading and cache behavior

Coil/Glide handle asynchronous image loading, request lifecycle, memory/disk cache and size-aware decode. Set meaningful accessible description or null for decorative images; provide loading/error placeholder; avoid original-resolution bitmaps and heavyweight transformations. Image cache is independent of Room data cache; storing URL is not storing pixels. A cached image is not guaranteed available offline unless the library retained it and keys are unchanged; explicit download/persistence is required for a strong offline image guarantee.

**Follow-up:** What if a row shows wrong image after reuse? Check stable list keys, obsolete request cancellation, image model identity and callbacks. If same product has a changed URL, verify cache invalidation semantics.

### UI11. UI performance and profiling

Use Android Studio Layout Inspector, CPU/Memory Profiler, System Trace/Perfetto, rendering metrics, Macrobenchmark and Baseline Profiles. First reproduce on release-like build and representative device; inspect which stage is slow, make one measured change, compare results. Baseline Profiles optimize selected paths; they don't fix O(n²) operations or blocking I/O.

---

# Part 7 — Networking, Retrofit and error handling

### N01. Retrofit vs OkHttp vs converter

Retrofit creates a typed HTTP API from interfaces/annotations (`@GET`, `@POST`, `@Path`, `@Query`, `@Body`, headers). OkHttp handles underlying calls, connection reuse, caching, timeouts and interceptors. Gson/Moshi/Kotlin Serialization converts bodies. A suspend method with return type `Response<T>` gives status/error body/headers; direct T typically throws HTTP errors and returns parsed successful body. Both can fail for transport/parsing/cancellation, and a successful response may have an absent body.

```kotlin
interface ProductsApi {
    @GET("products")
    suspend fun list(@Query("skip") skip: Int, @Query("limit") limit: Int): Response<ProductResponse>
    @GET("products/search")
    suspend fun search(@Query("q") query: String, @Query("skip") skip: Int,
                       @Query("limit") limit: Int): Response<ProductResponse>
}
```

**Follow-up:** Which endpoint is appropriate for blank query? Explicit list endpoint avoids relying on missing-q search contract. If intentionally using one endpoint, verify behavior against the backend.

### N02. HTTP method semantics and status codes

| Method | Typical semantics | Retry considerations |
|---|---|---|
| GET | Read | Generally safe/idempotent by intent |
| POST | Create/action | Not necessarily idempotent; use operation key/status where supported |
| PUT | Replace at known resource | Intended idempotence, verify backend contract |
| PATCH | Partial update | Depends on operation |
| DELETE | Delete | Intended idempotence; response may differ between attempts |

| Status | Meaning | Typical response |
|---|---|---|
| 200/201/204 | Success, created, no content | Validate expected body/contract |
| 400 | Invalid request | Fix input; don't blind retry |
| 401 | Missing/invalid authentication | Follow refresh/session policy |
| 403 | Forbidden | Authorization/access issue, not necessarily expired credentials |
| 404 | Not found | Appropriate empty/not-found; don't conflate every missing response with empty list |
| 409 | Conflict | Reconcile or surface meaningful conflict |
| 429 | Rate limited | Respect Retry-After policy |
| 5xx | Server failure | Retry eligible transient failures within bounds |

**Follow-up:** Idempotence means repeated request has same intended effect, not identical status/response. A timed-out POST may have succeeded on server; retrying blindly duplicates effects.

### N03. Application vs network interceptor and Authenticator

Application interceptors observe logical calls, inject headers, may short-circuit, log redacted request info. Network interceptors observe actual network exchanges including certain retries/redirects; they are not a universal layer for logical request handling. Authenticator handles an authentication challenge by producing a follow-up request if possible. It does not automatically solve refresh concurrency, retry loops or token rotation.

```kotlin
val authInterceptor = Interceptor { chain ->
    val token = tokenStore.currentAccessToken()
    val request = chain.request().newBuilder().apply {
        if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
    }.build()
    chain.proceed(request)
}
```

**Follow-up:** Why should token reads be safe and fast? Multiple OkHttp calls can read concurrently; avoid blocking request threads on disk or stale mutable credentials. Never log secrets in a production client.

### N04. Connections, timeouts, retries and backoff

Connection timeout limits establishing a connection; read/write timeouts limit specific I/O waiting intervals; call timeout bounds whole call when configured. Different operations need appropriate budgets. Retry only classified transient errors, respecting cancellation, server rate limit and operation idempotence. Use bounded exponential backoff `delay = min(maxDelay, base * 2^attempt)` with jitter where needed. Avoid retry storms/battery waste.

**Follow-up:** Why check connectivity before requests? It may guide UX/scheduling, not guarantee a request succeeds. Network can change between check and call; actual response is authoritative. Handling IOException is still required.

### N05. Result/error modeling and cancellation

```kotlin
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class HttpError(val code: Int) : ApiResult<Nothing>
    data object NetworkError : ApiResult<Nothing>
    data object InvalidBody : ApiResult<Nothing>
}
```

Separate expected errors from invalid body/data mapping and cancellation; don't indiscriminately catch every exception and present empty success. In PagingSource, return `LoadResult.Error(cause)` for recoverable loads; rethrow cancellation. Compose maps the error into an appropriate user action; diagnostic details stay in redacted logs.

### N06. Pagination: page number, offset, cursor and keyset

Offset/skip `skip=0,20,40` is simple, but insert/delete shifts can cause gaps/duplicates. Cursor/keyset can be more consistent when server defines stable ordering and continuation, but depends on backend contract. Track `total`/has-more/next cursor, not an assumed static dataset. Compare actual returned count with requested size. Initial `loadSize` may differ from `pageSize`. Scope pagination by normalized query/filter/order/account where relevant.

### N07. Debounce, throttle, deduplication and HTTP vs application cache

Debounce waits for input to settle; throttle caps rate; dedup groups same logical pending work. They solve different problems: debounce search, guard repeated refresh tap, coalesce identical network requests. HTTP cache obeys cache headers (such as Cache-Control/ETag where used) and transport semantics; Room application cache needs freshness/ownership/invalidation. Avoid silently serving stale sensitive data or another account's cache. Image cache is another separate system.

### N08. Authentication and Android security

HTTPS/TLS, server-side authorization, safe token storage and rotation, least privilege, redact logs, avoid embedding true secrets in APK, avoid trusting client-only validation. Inputs need server validation; certificate pinning is threat-model-specific and can cause outages during rotation if mishandled. Platform Keystore can hold cryptographic keys; encrypted storage design depends on requirements and library/platform support. Avoid manual insecure trust managers. Do not hardcode production credentials or token values in GitHub examples.

### N09. Design and test a networking layer

Inject Api/OkHttp where needed, choose typed DTOs, map domain models, make data operations main-safe and cancellation-aware, distinguish HTTP/transport/validation, expose meaningful states, test with fake interface and MockWebServer including headers, query encoding, status, malformed JSON, timeout, cancellation and repeated requests. Log sanitized correlation IDs, endpoint, timing and error category; avoid PII and tokens.

---

# Part 8 — Room, databases and offline-first

### DB01. Room vs SQLite and schema components

SQLite is database engine; Room maps Entity schema, DAO SQL and database lifecycle with compile-time verification for supported queries, transactions, migrations and observable queries. Keep one appropriately scoped database instance per file/process in ordinary use, using application context. Do not create database per API or screen. Room suspend DAO and Flow query are main-safe according to Room APIs; synchronous methods must not block UI.

```kotlin
@Entity(tableName = "products")
data class ProductRow(@PrimaryKey val id: Int, val title: String, val price: Double)
@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id")
    fun observeAll(): Flow<List<ProductRow>>
    @Query("SELECT * FROM products ORDER BY id")
    fun pagingSource(): PagingSource<Int, ProductRow>
    @Upsert suspend fun upsertAll(items: List<ProductRow>)
}
```

**Follow-up:** `suspend getCachedProducts(): List` vs `Flow<List>` vs `PagingSource`? One-time snapshot, observation, and incremental Room-backed reads; choose based on feature and list size. Query invalidation is often table-oriented; an update can rerun a query even if visible results do not change.

### DB02. Primary keys, nullability, uniqueness and indices

Prefer stable IDs representing actual server identity, never default a missing ID to 0 if it can collapse records. Choose appropriate nullability, defaults and constraints. Index frequent filtering/join/order paths; composite indexes depend on leftmost columns and SQL query pattern. Indexes consume space/writes; not every column needs one. Inspect query plans and realistic row count. `%LIKE%` substring search may not use ordinary B-tree index effectively; choose appropriate FTS or query design for scale.

### DB03. Relationships, foreign keys, transactions and ACID

Model one-to-many via parent/child tables where appropriate. Foreign keys enforce relationships; index frequent foreign-key joins when useful. Relationship mappings may issue additional queries; avoid unbounded N+1. Transactions group reads/writes into atomic units; ACID = atomicity, consistency, isolation, durability. Transaction rollback protects local state, not a remote API call combined with DB write.

```kotlin
@Transaction
suspend fun replaceAll(items: List<ProductRow>) {
    clearProducts()
    upsertAll(items)
}
```

**Follow-up:** If clear succeeds and insert fails, what happens without transaction? Cache can be empty or partial. If grouped in a correct Room transaction, operations roll back together. For multiple DAOs, `database.withTransaction { ... }` is appropriate.

### DB04. `@Insert` conflict strategies vs `@Upsert`

ABORT fails on conflict; IGNORE skips conflict; REPLACE may delete conflicting row and insert new row, affecting foreign keys/triggers. Upsert chooses insert/update according to Room-supported behavior. Do not delete/reinsert all records unnecessarily. Define whether a refresh replaces entire query result or merges changes; update remote metadata in same transaction.

### DB05. Migrations and schema versioning

Increment version and supply a valid migration path from supported older versions; preserve important data, export schemas, test with populated old databases. A nullable added column may use ALTER TABLE; non-null requires a correct default or table migration. Destructive migration is deliberate only for disposable data, not user records. Test data preservation and queries, not just no crash.

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE products ADD COLUMN thumbnail TEXT")
    }
}
```

### DB06. Offline-first vs network-first fallback

Offline-first reads local canonical data, then refreshes network and stores results; all displayed data flows through local source. Network-first fallback requests API before returning cache on failure, useful when data must be fresh but slower offline and inconsistent with a local source-of-truth design. Both are legitimate when aligned to requirements, but name them accurately. For catalogue, local cache displayed instantly improves latency and resilience. First offline launch with empty cache must say unavailable, not “no products found” unless query completed with genuine empty result.

### DB07. Cache freshness, eviction, user/query scope and offline UI

Choose freshness based on business meaning (timestamp, version, server cache policy, user action). Persist metadata if process death matters. If refresh fails preserve valid cache and expose sync error; if price/stock-sensitive, indicate staleness and revalidate before consequential action. Scope by account, normalized search, filters, ordering and schema as appropriate; evict least useful cache entries with size/time policy. Logout clears account-scoped data and cancels stale work.

### DB08. Offline writes, outbox and conflict resolution

Persist optimistic local edit and pending operation in same database transaction, process via worker/repository, mark synced on success. Use operation ID, bounded retry and idempotence; retry errors should retain state. Conflict policy depends on business: server-wins, client-wins, version/ETag conditional update, field merge, manual resolution. Client timestamp can be wrong; use server revision where needed. Room transaction cannot make server call atomic.

### DB09. Paging 3 with Room and RemoteMediator

Room DAO provides PagingSource; Pager exposes Flow of PagingData from local source. RemoteMediator fetches remote pages (REFRESH/PREPEND/APPEND), persists entities and query-specific membership/order + remote keys within transaction; database invalidation causes new source to emit cached records. RemoteMediator is not a second direct source of UI items. The UI can show local content while network runs. Handle freshness initialization, endOfPaginationReached, remote keys and sync failures.

```mermaid
flowchart LR
UI[Compose LazyPagingItems] <-->|PagingData / refresh| P[Pager]
P --> PS[Room PagingSource]
PS --> DB[(Room)]
P --> RM[RemoteMediator]
RM --> API[API]
API --> RM
RM -->|transaction: products + keys| DB
```

**Follow-up:** What if user changes search while append running? New Pager/query key, cancellation, isolated result membership and keys; stale query write must not affect new list. What if same products appear in multiple searches? Common product table plus per-query membership table/order. What if offline cache is partial? Explicitly communicate only cached subset, don't make false claims of full results.

### DB10. Room tests and inspector

In-memory DAO tests verify insert/query/sort/constraint/transaction rollback; migration tests use older schemas; repository tests verify API updates, no deletion on failed sync, cache consistency, query isolation and metadata. Database Inspector can aid runtime diagnosis without proving correctness. Test first offline launch, subsequent offline launch, overlapping pages, stale cache, search, process restart and retry.

---

# Part 9 — DI, testing, debugging and code quality

### T01. DI vs DIP, manual DI, Dagger, Hilt and constructors

DI separates creation from consumption. Constructor dependencies are visible, immutable when possible, and easily replaced with fakes. Field injection for framework-created Activity is a common exception. Dagger generates graph wiring; Hilt standardizes Android integration, components and lifecycle. For small apps, a composition-root/manual provider and ViewModel factory are acceptable. Prefer constructor injection for repository/use case/VM.

```kotlin
class ProductRepository(private val api: ProductsAPI, private val dao: ProductDao)
class ProductViewModel(private val repository: ProductRepository) : ViewModel()
```

**Follow-up:** Why inject a repository interface? When substitution matters, e.g., fake for VM tests or alternate implementations. A concrete class injection is still DI; interface is not a requirement for every helper.

### T02. Hilt annotations, scope and qualifiers

| Annotation | Purpose |
|---|---|
| `@HiltAndroidApp` | Application graph setup |
| `@AndroidEntryPoint` | Injection-enabled supported Android components |
| `@Inject` | Injectable constructor/field |
| `@Module`, `@InstallIn` | Define providers/bindings and component ownership |
| `@Provides` | Build configured object such as Retrofit/Room |
| `@Binds` | Bind interface to implementation (implementation constructible) |
| `@HiltViewModel` | Integrate ViewModel lifecycle |
| `@ApplicationContext` | Application context qualifier |
| `@Singleton`, `@ActivityScoped`, `@ActivityRetainedScoped`, `@ViewModelScoped` | Scope instance reuse to corresponding component lifetime |

A qualifier distinguishes same type with different semantics (two Retrofit clients, dispatcher qualifiers). Singleton component scope is process graph lifetime, not “forever” across process death. Do not scope a UI reference application-wide.

### T03. Unit vs integration vs instrumented/UI test

Unit verifies isolated behavior on JVM (often fast). Integration verifies collaborators (Room with genuine SQL, Retrofit with MockWebServer). UI tests verify user-visible interaction (Compose UI test / Espresso). Local vs instrumented is runtime distinction, not a guarantee of unit vs integration. Test business state, error, cancellation, persistence and critical flow; don't chase percentage without meaningful assertions.

### T04. Test doubles: fake, stub, mock, spy

Fake = simplified working implementation, stub = predetermined answer, mock = interaction verification, spy = wraps real behavior with selected observation. Prefer a small fake repository for state transitions. Verify interactions only when the interaction itself matters (e.g., canceled old query makes no further DB writes), not implementation details likely to change.

### T05. Coroutine `runTest`, scheduler, dispatcher injection and Main rule

`runTest` creates controlled test scope with virtual time; use a shared TestCoroutineScheduler. StandardTestDispatcher queues tasks; `runCurrent`, `advanceTimeBy`, `advanceUntilIdle` execute deterministically. Inject dispatchers for blocking/CPU operations when timing control matters. Replace `Dispatchers.Main` in local JVM tests for `viewModelScope`, then restore in rule finally/finished. Don't use `Thread.sleep` to test debounce. Long-lived collectors belong in background test scope or are cancelled.

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(val dispatcher: TestDispatcher = StandardTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) { Dispatchers.setMain(dispatcher) }
    override fun finished(description: Description) { Dispatchers.resetMain() }
}
```

**Follow-up:** Why might `advanceTimeBy(500)` not run exactly at boundary? Advance virtual time then run currently scheduled tasks; use scheduler-specific behavior. All test dispatchers must share the scheduler. `stateIn(WhileSubscribed)` needs an active collector when asserting upstream updates.

### T06. How test ViewModel, Flow and PagingData?

Fake inputs/outputs, assert initial/query/loaded/error states and query generation. For Flow emissions use lifecycle-independent test collection (e.g., Turbine if dependency exists or deterministic collector). Paging test helpers such as `asSnapshot` can exercise loads/scrolls from PagingData with supported paging-testing version; direct PagingSource `load` tests verify keys, errors and cancellation. Avoid asserting internal `Pager` implementation via mocks. Test actual query timing, new query replacing old, retry and rotation behavior.

### T07. Room migration, Retrofit HTTP and UI test strategy

Test DAO with in-memory Room, schema migration on old database values, transaction rollback and real SQL ordering. MockWebServer validates status, data serialization, request paths, query params, cancellation, headers and retry. UI test user types query, sees pages & errors, clicks retry, rotates, tests offline cached state and accessibility semantics. Screens should not rely on arbitrary sleep or production network. Don't claim tests have been added unless they exist and ran.

### T08. Debugging production crashes, ANRs and memory

1. Establish affected versions/device/OS and impact.
2. Inspect crash stack, relevant application frame, event/context, ANR trace or heap dump.
3. Reproduce under realistic timing/network/lifecycle conditions.
4. Determine root cause with logs/breakpoints/Perfetto/profile.
5. Fix ownership, cancellation, validation or synchronization, add regression test.
6. Verify release metrics after controlled rollout.

Crashlytics can report crash/ANR patterns if integrated; avoid logging secrets/PII. Main-thread locks and `runBlocking` may cause ANR even when actual work is on IO. Heap retention paths identify leak owners; high allocation rate alone doesn't prove leak.

### T09. Code review and engineering quality

Review in order: requirement correctness, success+failure+cancel/edge cases, state ownership, concurrency/API/DB consistency, security/accessibility, performance evidence, regression tests and maintainability. Distinguish blocker vs suggestion. Avoid abstraction-only refactors when no benefit. Handle lifecycle/scope, inspect cache contracts and add tests for difficult concurrency. Validate release builds, R8 rules for reflection/serialization if needed, and build variants/signing.

### T10. CI/CD and release interview context

Use Git review, deterministic Gradle build, unit/integration tests, lint/static analysis, signed AAB, internal testing, staged release and monitoring. Understand flavors/build types, debug vs release, R8 shrinking/obfuscation/resource shrinking, keep rules and reflection. Protect keystore/secrets in CI, never commit credentials. For an Android role with release automation, explain what is measured/automated and how rollback/release gates work.

---

# Part 10 — Performance, memory, battery and startup

### P01. How do you optimize without guessing?

Define user-observed symptom and measurement, reproduce on representative device/release-like build, isolate root cause with trace/profiler, change one relevant thing, remeasure and check correctness/compatibility. Distinguish median/p95/worst-case, device temperature/network, warm/cold conditions. Do not cite numbers without describing how measured.

### P02. Cold/warm/hot startup, TTID and TTFD

Application process creation and initialization affect cold start; existing process changes warm/hot cost. Time to initial display vs fully drawn/user-ready are different metrics. Reduce first-frame critical path, defer nonessential SDK/init, avoid blocking database migrations or parsing on main, use startup benchmarks and traces. Baseline Profiles optimize selected code paths; Macrobenchmark measures end-to-end journeys. Don't “optimize” by moving work off main if UI waits synchronously for it anyway.

### P03. Jank, rendering, list performance

Check frame deadlines and trace stages; large JSON parsing, image decode, repeated allocations, expensive layouts, unstable list keys and UI updates may contribute. Use as-needed loading, size-appropriate images, cache policies and immutable state. Compare release-like scrolling before/after. Recomposition counts and dropped frames are distinct; no blanket “Compose is faster” claim. Remove redundant UI work rather than blindly rewriting.

### P04. Heap, memory pressure, GC, bitmaps and caches

Memory leak = reachable despite no longer needed; high use can be valid; OOM = unable to allocate. GC reclaims unreachable memory and allocation pressure can hurt responsiveness. Decode images near target dimensions; bound memory cache, clear old views/listeners, use application context appropriately. Avoid `Bitmap` overloads or native resource leaks. Use heap dumps, allocation profiling and long-running sessions.

### P05. Battery, network polling and execution constraints

Repeated network polling, wake locks, high-frequency location, aggressive retries and unnecessary services waste power. Use event-driven refresh, batch operations, bounded retries, WorkManager constraints and appropriate foreground service only where product/task qualifies. Distinguish background work needed while app is gone from UI-driven search that should stop when irrelevant. Observe Android vitals and device telemetry before making claims.

### P06. Whiteboard/native rendering project story (verify personal details)

The source discussion included a smart-classroom whiteboard example referencing Skia, Frame Buffer, C++/JNI and reported latency reduction from roughly 250 ms to 27 ms. Arithmetic: `(250 - 27) / 250 ≈ 89.2%` latency reduction; `250 / 27 ≈ 9.26x` factor. These figures are from the shared prep discussion, not independently measured here. Do not include them in a public portfolio unless they are your verified achievement and you have permission to disclose.

Strong project answer template: “Responsive writing mattered. We measured [actual metric and instrument], identified [actual bottleneck], changed [my concrete implementation], then validated the result under [device/workload]. We observed [verified before/after], with [accuracy/resource/edge-case checks].”

Follow-ups: What did the original 250 ms measure? End-to-end pen-to-visible stroke or one processing stage? Which timestamps? Average or percentile? Why JNI/Skia rather than Kotlin only? JNI boundary overhead? What changes exactly? How handled 1,000 strokes, erasing, shapes, different resolutions, CPU/GPU and memory? How verified no accuracy regression? What did you personally do? Do not invent batching, GPU migration or lock-free strategies.

### P07. Performance scenarios to practice

- Cold startup slow after SDK addition: trace startup and defer nonessential init, benchmark.
- List image scroll jank: check decode size, cache, row complexity, allocations, paging and frame traces.
- Main thread waiting on a repository: inspect lock/wait, use main-safe implementation and avoid synchronous waiting.
- Memory growth after repeated navigation: heap retention, scopes, binding/listener cleanup, verify GC eligibility.
- Retry storm causes battery/data spike: rate limit, bounded backoff/jitter, cancel irrelevant work.

---

# Part 11 — Mobile system design and machine coding

## 11.1 The design interview framework

Start with requirements, users, data contracts and constraints. Define non-functional targets only if interviewer provides or agrees (offline capability, latency, paging, memory, reliability). Design API/data models, state ownership, cache strategy, consistency, concurrency, lifecycle, failure handling, UI behavior, security, observability, test plan and trade-offs. Avoid overengineering a 90-minute task.

### SD01. Design a product listing screen with search, pagination and offline reading

Clarify server search, paging contract, filters/sort/account, offline coverage and staleness. UI renders list and state. ViewModel owns query/filter, normalizes/dedups and creates new Pager per effective query. Repository creates Room-backed PagingSource with RemoteMediator when offline-first is required. Network persists products, query memberships/remote key transactionally. Cached subset appears immediately. On refresh failure keep data, append errors show footer; empty means actual no results. Handle stale generation, duplicate items, query-scoped keys, cancellation and process restoration. Test fake repository, PagingSource, DAO/migrations, HTTP and UI.

**Follow-up:** Why not manual pagination? Paging 3 handles incremental demand, generation lifecycle and load-state abstractions; manual can be simple for fixed bounded data or custom contract. Paging doesn't replace correct keys or DB design.

### SD02. Design Instagram/news feed

Infinite cursor feed with stable ordering, duplicate detection, local cache and images, pull-to-refresh, offline reads. Room as read source and RemoteMediator for network if appropriate; separate refresh vs append. Consider stale feed, removed posts, changing list order, caching policies, memory and image sizes, process death and restoring scroll anchor. For likes/comments use optimistic state only with reconciliation; server is authoritative. Don't hold the entire feed in memory.

### SD03. Design messaging/WhatsApp-style chat

Local message table keyed by stable client/server IDs, send state (pending/sent/delivered/failed), WebSocket or suitable realtime channel, pagination of history (older messages), durable outbox, reconnection with cursor/sequence, dedup/ordering, retry idempotence, push for offline notifications. UI observes local DB. Reconcile server acknowledgements; ensure new messages don't disrupt scroll unexpectedly. Avoid claiming exactly-once delivery without protocol; use at-least-once plus dedup where appropriate.

### SD04. Design live tracking/ride or delivery

Clarify update frequency, foreground/background eligibility and permission, network failure, precision/battery, privacy consent. Location provider streams latest position; use appropriate conflation for latest map updates (not durable events), lifecycle/resource management, transport reconnection, server authoritative trip state, rate limit and stale data indicator. Use WorkManager for suitable deferrable tasks, not continuous exact location tracking. Test permission denial, network loss, process death and battery/accuracy trade-offs.

### SD05. Offline-first notes

Room source of truth; local CRUD immediately, outbox records operation within same transaction, WorkManager schedules suitable sync; IDs, revisions and conflict policy. UI shows pending/errors, recover from process death, retry with idempotence. Migration preserves user-generated data. Distinguish deleted/tombstone and offline conflict. Test failure during sync and duplicate/older operations.

### SD06. File upload and video streaming

Uploads: persist operation metadata if recovery required, use appropriate worker/service according to user visibility and platform rules; resumable upload if supported, progress, cancellation, retries and server status; validate file type/size and permissions, never claim persisted success before server acknowledgment. Video: adaptive streaming, playback lifecycle, buffering, cache policy, release player/resources, network errors and accessibility; select media components rather than invent codecs.

### SD07. Payment/ticket booking architecture

Server authoritative seat/payment transaction, conditional update/unique constraint, idempotency keys, handle timeout as unknown status, prevent duplicate taps locally, present pending/confirmed/failed clearly. Use auth/Secure transport appropriate to app. Do not store sensitive financial data casually. Mutex and Room transaction only protect their local scope. Query transaction status on ambiguous failure rather than blind retry.

### SD08. Food delivery/e-commerce home

Catalogue/category/filter/list Paging; cached display, search debounce, availability/price freshness, cart business rules and server revalidation, independent API sections with supervision where allowed, loading/error states, user-scoped cache. For payment/order, explicit state and consistency. Use meaningful use cases for discounts/cart, not every read. Profile images/scroll, test invalid inventory/slow network.

## 11.2 Timed machine-coding exercises

| Exercise | Minimum vertical slice | SDE-2 extensions |
|---|---|---|
| API catalogue | Retrofit, repository, ViewModel, list, loading/empty/error, retry | Search, pagination, mapping, image loading, tests |
| Search with cancellation | Input, debounce, dedup, latest-result semantics | Normalize, empty query behavior, cancellation tests, saved state |
| Offline notes/catalogue | Room, DAO, repository, observable UI | Migration, freshness, outbox/conflict, query-scoped cache |
| Ticket booking | Selection, submit, pending/failure/status | Idempotence, server race, timeout reconciliation |
| Chat / image feed | Paginated local history or image list | Reconnection, dedup, cache, lifecycle, media performance |

Suggested 90-minute flow: 5–10 min requirements; 15–20 min data and architecture; 25–30 min working UI+state; 15–20 min requested extras and failures; remaining time tests, run, explain trade-offs. Use compact structure `data/`, optional `domain/`, `presentation/`; build working vertical slice before abstractions. Interview expectations vary; prioritize stated requirements.

---

# Part 12 — DSA, project deep dives, behavioral and mocks

## 12.1 Core DSA patterns

Learn complexity and communicate your reasoning before coding. A practical target from the original plan was roughly 30 easy, 50 medium and 10 hard problems, not a mandatory count. If the company has intensive algorithmic rounds, adjust depth accordingly. Cover arrays, strings, hash maps/sets, two pointers, sliding window, prefix sums, stacks/queues/monotonic stack, binary search boundaries, linked-list cycle/reversal, trees/heap/graphs/BFS/DFS, intervals, recursion/backtracking, topological sort, DP basics, trie/union-find where useful.

### DSA01. Frequency counting and first unique character

```kotlin
fun firstUnique(s: String): Char? {
    val counts = mutableMapOf<Char, Int>()
    for (c in s) counts[c] = (counts[c] ?: 0) + 1
    return s.firstOrNull { counts[it] == 1 }
}
```

Expected O(n) time, O(k) distinct characters. Two passes preserve order. Discuss Unicode grapheme clusters if product requires more than Kotlin Char semantics.

### DSA02. Two pointers and palindrome

```kotlin
fun isPalindrome(s: String): Boolean {
    var l = 0; var r = s.lastIndex
    while (l < r) {
        while (l < r && !s[l].isLetterOrDigit()) l++
        while (l < r && !s[r].isLetterOrDigit()) r--
        if (!s[l].equals(s[r], ignoreCase = true)) return false
        l++; r--
    }
    return true
}
```

O(n) time, O(1) auxiliary space. Ask if ignoring punctuation/case is required; Unicode normalization beyond this example may need a different text model.

### DSA03. Sliding window, longest unique substring

```kotlin
fun longestUnique(s: String): Int {
    val last = mutableMapOf<Char, Int>()
    var left = 0; var best = 0
    s.forEachIndexed { right, c ->
        left = maxOf(left, (last[c] ?: -1) + 1)
        last[c] = right
        best = maxOf(best, right - left + 1)
    }
    return best
}
```

Expected O(n), O(k). Left boundary never moves backward. Test empty, all equal and repeated character earlier than window.

### DSA04. Binary search

```kotlin
fun binarySearch(a: IntArray, target: Int): Int {
    var l = 0; var r = a.lastIndex
    while (l <= r) {
        val m = l + (r - l) / 2
        when {
            a[m] == target -> return m
            a[m] < target -> l = m + 1
            else -> r = m - 1
        }
    }
    return -1
}
```

O(log n), O(1); assumes sorted input. For first/last duplicate or insertion point, change boundary invariant. Discuss empty and target absent.

### DSA05. Additional patterns and follow-ups

- Valid parentheses/monotonic stack: O(n), stack tracks unresolved elements; test empty/mismatched.
- Merge intervals: sort then merge O(n log n); define endpoint overlap.
- Linked-list cycle: slow/fast pointers O(n) time O(1) space; test single and self-loop.
- Breadth/depth traversal: O(V+E) graph traversal; visited set prevents cycles; recursion may overflow stack.
- Top K: bounded heap O(n log k), memory O(k); compare full sorting and quickselect.
- Prefix sums: repeated range queries O(1) after O(n) build; beware overflow, use Long if needed.
- Basic dynamic programming: define state/recurrence/base cases; climb stairs or grid DP before optimization; explain time and space.

Interview routine: clarify, example, brute-force, bottleneck, improved algorithm, complexity, implement, test. Practice 45–60 min most days when schedule allows; track patterns and mistakes rather than problem total.

## 12.2 Project deep dives and behavioral

Prepare three verified stories: a technical performance improvement; a complex feature you owned (e.g., catalogue project for learning, or an actual production feature from your experience); a real bug/incident with evidence. Use **problem → constraints → architecture → personal contribution → failed options/trade-offs → measurable result → verification → learning**. Separate individual contribution from team work. The whiteboard story above is a source-chat example requiring ownership/metric confirmation. The catalogue code does not establish production usage, performance or test coverage; present it as a practice project.

For your Android background, possible discussion areas are lifecycle-safe realtime voice, transactions/documents, client profile data, coroutines and testing; select a feature you actually implemented and can explain without revealing proprietary code. Do not imply a particular sync, caching or testing mechanism unless verified.

Behavioral answers use STAR: situation, task, action, result. Prepare examples of disagreement, code review, tight deadline, failure/mistake, ownership, design choice, debugging, mentoring, ambiguity, why leaving, why SDE-2 and why company. State what changed and what you learned. Do not fabricate impact data or title progression.

**Tell me about yourself — template:** “I'm an Android developer working with Kotlin and modern Android architecture. I've delivered features involving [verified technologies/ownership], and I'm focusing on owning design, lifecycle, failure handling, testing and debugging end to end. One project I can explain deeply is [verified example]. I'm looking for an SDE-2 role where I can take greater responsibility for reliable, maintainable features.”

**Why ready for SDE-2?** “I want to move beyond implementing individual screens: I reason about state ownership, API contracts, concurrency, lifecycle, data consistency and meaningful testing, and can justify trade-offs with evidence. I'm strengthening the areas where I still need production depth.”

---
# Part 13 — Product catalogue project: implementation review

## 13.1 The four requirements and the implemented behavior

This is a catalogue practice project based on the supplied files. It uses Kotlin, Compose, StateFlow, Paging 3, Retrofit/Gson, Room and Coil. Explain the actual implementation first, then how you would take it to production.

| Requirement | What the supplied code does | SDE-2 direction |
|---|---|---|
| API integration | A lazily created Retrofit service calls DummyJSON product search with query, limit and skip. | Explicit endpoint contract, DTO validation, typed failure handling, injected service/client, contract tests. |
| Pagination | A custom network PagingSource loads offset-based pages, with a Pager per search query. | Define offset semantics, verify terminal pages and refresh/prepend behavior, handle cancellations, test variable load sizes. |
| Search | StateFlow query, 500 ms debounce, distinctUntilChanged, flatMapLatest, cachedIn(viewModelScope). | Normalize queries carefully, define clear/submit/debounce rules, preserve query across process death when required, observe search latency and cancellation. |
| Offline support | First page of the unfiltered network response is written to Room. A failed network load can return all cached rows as a terminal page. | Room as source of truth, transactional remote synchronization, query-scoped membership and remote keys, explicit staleness and retry policy. |

**Important distinction:** the fourth feature is currently a **network-first, partial-cache fallback**, not a fully local-first implementation. The application can read some previously downloaded products offline, but normal successful results come directly from Retrofit, and the database is not observed as the source of truth. That is a strong discussion point, not something to hide.

## 13.2 File-by-file reading

| File | Responsibility and interview evidence |
|---|---|
| ProductRetrofitInstance.kt | Object singleton, lazily initialized Retrofit/Gson service, base URL https://dummyjson.com/. |
| ProductsAPI.kt | Suspend GET products/search, nullable q/limit/skip parameters, Response<ProductResponse>. |
| Product.kt | Mutable Gson-mapped model with nullable fields and response pagination metadata. |
| ProductRepository.kt | Constructs Pager with pageSize 20, prefetchDistance 5, placeholders disabled; new PagingSource factory for a search. |
| ProductsPagingSource.kt | Network loads, skip limit, end-of-pagination checks, refresh/prepend keys, DB writes for first blank-query page and cached fallback. |
| ProductViewModel.kt | Read-only UI state exposed from private MutableStateFlow; debounce, distinctUntilChanged, flatMapLatest and cachedIn. Older alternative code is commented out. |
| ProductScreen.kt | Compose TextField, lifecycle-aware query collection, collectAsLazyPagingItems, LazyColumn, refresh/append state items, AsyncImage. |
| ProductDao.kt | One cached list query ordered by ID, replace-on-conflict insert and clear operation. |
| ProductDB.kt | Room database v1, application context, manual volatile singleton with missing inner check. |
| ProductEntity.kt | Room entity and mapping extensions; description mapping bug, image/rating not restored, potentially unsafe default ID. |

## 13.3 Walk through the current data flow aloud

```text
User types in TextField
       |
       v
ProductViewModel._uiState.update(query)
       |
       v
map -> debounce(500) -> distinctUntilChanged -> flatMapLatest
       |
       v
ProductRepository.searchProducts(query) -> Pager.flow
       |
       v
ProductsPagingSource.load(key, loadSize) -> ProductsAPI / Retrofit
       |                                        |
       |                                 successful result
       |                                        |
       |                     first blank-query page only -> Room
       |                                        |
       +----------------- network failure ------+
                         -> DAO cached rows, if available
       |
       v
PagingData generation -> cachedIn(viewModelScope)
       |
       v
collectAsLazyPagingItems -> LazyColumn -> ProductItem
```

When the list requests an item around the loaded edge, Paging schedules another load according to its prefetch configuration. Changing the effective query switches the collected paging generation. Room is a side cache, not the observed backing data source. The UI has access to load states but does not receive a distinct indication that a successful Page came from stale disk data.

## 13.4 Example request sequence

Assume a stable backend dataset, server honors requested limits, and the library uses its usual default initial load size (3 × pageSize; dependency versions were not supplied). With pageSize=20:

| Stage | Request | Expected items | Following offset |
|---|---|---|---|
| Initial load | skip=0, limit=60 | up to 60 | 60 if 60 were returned and more remain |
| Append | skip=60, limit=20 | up to 20 | 80 if 20 were returned and more remain |
| Last partial page, total=87 | skip=80, limit=20 | 7 | null |
| New query | skip=0, query=new text | up to loadSize | based on new query result |

These are illustrative requests, not traffic captured from the app. Initial load is not guaranteed to contain 60; the API may limit the result count, and the Paging source must use the actual count. Prefetch distance 5 concerns access near loaded boundaries; it is not a guarantee of one precisely timed API request for every fifth item.

## 13.5 Key technical findings and severity

| Priority | Finding | Consequence |
|---|---|---|
| P0 | Entity mapper uses title for description. | Stored description is wrong. |
| P0 | Entity-to-network model omits rating and stored image URL. | Offline rendering differs from online; wrong/missing data. |
| P0 | Missing IDs mapped to 0 with REPLACE. | Distinct invalid records can overwrite each other. |
| P0 | Catch-all Exception may catch CancellationException. | Obsolete loads can perform fallback; cancellation is not propagated cleanly. |
| P0 | clearProducts then insertProducts are separate operations. | Failed insert or cancellation can leave the cache empty; overlapping refreshes can race. |
| P1 | Fallback returns all cached rows at any offset with null keys. | Append can reintroduce first-page products and terminate paging; no error state indicates stale data. |
| P1 | Cache writes only first blank-query page and unscoped fallback for search. | Searching offline can show unrelated products; later pages not persisted. |
| P1 | Refresh- and previous-key calculations mix requested and returned size. | Possible gaps or overlap for variable/short loads, especially prepend. |
| P1 | HTTP failures wrapped in generic exception; null body returns early. | HTTP code, retryability and distinct failure types are lost; inconsistent fallback. |
| P1 | Manual database singleton lacks second check inside synchronized. | Competing callers can construct separate Room instances. |
| P1 | No cache age or effective query metadata. | UI cannot distinguish a fresh result from incomplete/stale cached data. |
| P2 | Nullable mutable API model reaches UI; currency unverified. | Invalid text such as currency plus null, unstable identities, DTO/UI coupling. |
| P2 | Loading states mixed into list and no explicit refresh/offline banner. | Initial failure and stale content UX could be clearer. |
| P2 | No SavedStateHandle or observed scroll policy in the provided ViewModel/screen. | Process death and query-switch behavior need defined expectations. |
| P2 | No tests, build config or release configuration supplied. | Coverage, compatibility, permissions and reproducibility cannot be verified. |

P0/P1/P2 are recommended review priorities for this learning project, not claims of a production incident. These findings are static; validate with tests rather than describing them as observed crashes.

## 13.6 Your honest 90-second project explanation

“I built a product catalogue to practice four interconnected Android features: Retrofit integration, Paging 3, Flow-based search, and Room caching. I separated the screen, ViewModel, repository, API, PagingSource and DAO. For pagination I use offset and requested load size rather than a fixed page increment. Search updates StateFlow immediately, debounces text input, switches paging generations with flatMapLatest and shares the active generation across collectors through cachedIn in the ViewModel scope. The Compose list uses Paging load states for loading and retry.

My offline behavior is currently a limited network-first fallback: I cache the initial unfiltered page and return cached rows if a network request fails. I found several improvements I'd make before production: cancellation-safe error handling, fixing the mapping bugs, atomically replacing cache data, protecting against stale generations, and then adopting a database-backed PagingSource plus RemoteMediator. I'd define stable product identity, query-specific remote keys, cache staleness, local search semantics, and write focused tests for initial loads, short pages, query cancellation, network loss and Room consistency.”

**Follow-up rule:** if asked whether RemoteMediator, Hilt, test coverage or exact performance metrics are implemented, say no/not verified as appropriate. Describe them as your planned improvement, not as finished work.

---

# Part 14 — Project interview question bank

Each question is paired with an answer you should be able to reason through and a harder follow-up. Try explaining these without looking at the answer, then implement the follow-up where practical.

## 14.1 API integration, HTTP and DTOs

### RQ01. Walk me through the network stack. Why Retrofit?

**Answer:** The interface describes HTTP requests declaratively; Retrofit generates the service implementation, delegates HTTP to OkHttp and converts JSON using Gson. Calling its suspend service returns without blocking the calling coroutine while waiting for I/O. In this code the service is constructed through a lazy singleton. Separating network calls behind an interface improves testability and avoids manual URL/JSON plumbing.

**SDE-2 follow-up:** How would you inject a fake API and verify serialization, query parameters and error behavior? Use fake interfaces for model/repository tests and a local HTTP test server for boundary tests.

### RQ02. Why is ProductRetrofitInstance an object and the api property lazy?

**Answer:** An object supplies a single Kotlin object instance; default lazy uses synchronized initialization, so the Retrofit service is created on its first successful access rather than eagerly. Reusing a shared client/service can reuse connection resources. An object is not automatically the best DI boundary: consumers are harder to configure if they reference globals directly.

**Follow-up:** How would @Singleton and constructor injection change lifetime? Inject API and database from a composition root; test with replacements, use appropriate scopes.

### RQ03. What happens if you omit lazy? Would it be initialized at app startup?

**Answer:** A property initialized directly during object initialization is created when that object initializes, not necessarily the moment the process starts. lazy delays further until property access. Neither should be used as a performance claim without profiling. Potential initialization cost is small relative to network latency and depends on setup.

**Follow-up:** Compare lazy synchronization modes and lateinit. Why not use lateinit for this API? A lateinit var can be reassigned and accessed before initialization; this is a read-only dependency.

### RQ04. Why are your API methods suspend rather than blocking calls?

**Answer:** Retrofit's coroutine integration performs its HTTP work asynchronously. Suspend permits waiting without blocking a thread and supports cancellation. A suspend modifier alone doesn't make arbitrary code nonblocking; blocking filesystem or legacy calls still need an appropriate dispatcher or async API.

**Follow-up:** If you perform expensive mapping after receiving a large response, which dispatcher should own it? Profile and use Default for significant CPU work; avoid unnecessary dispatcher switching around already-safe Retrofit/Room calls.

### RQ05. Why use Response<ProductResponse> rather than ProductResponse?

**Answer:** Response exposes HTTP metadata, status, headers and nullable body. In the direct-body variant, unsuccessful HTTP responses normally surface as exceptions via Retrofit's suspend handling. I chose Response but must handle both unsuccessful HTTP responses and missing/malformed successful bodies explicitly.

**Follow-up:** Design a sealed failure type distinguishing transport failure, HTTP status, empty body, decoding failure and application validation. Which ones should retry automatically?

### RQ06. What is wrong with the unsuccessful response branch?

**Answer:** The code evaluates throw Exception(...) inside LoadResult.Error(...), so it throws before constructing the error and then enters the surrounding catch. The generic exception loses the HTTP code, response context and typed reason. Return/throw a meaningful typed error consistently, and only use fallback under an explicit policy.

**Follow-up:** How do 401, 403, 404, 429 and 503 differ? Authentication refresh, authorization failure, endpoint/not-found contract, rate limiting and transient server failures require different behavior; avoid unconditional retries.

### RQ07. Why is the blank search query omitted?

**Answer:** query.takeIf { it.isNotBlank() } passes null for blank text. Retrofit typically omits null query parameters. The path is still products/search. The public API documents both a products list and a search endpoint; verify the behavior when q is omitted rather than assuming equivalence. Separate list and search methods if their contracts differ.

**Follow-up:** How would you cover blank, whitespace-only, unicode and special URL characters? Normalize only desired whitespace, use query encoding by Retrofit, assert requests with integration tests.

### RQ08. Why limit and skip are nullable Ints? Should they be?

**Answer:** Nullable parameters allow omitting server defaults, but the current PagingSource always supplies a concrete positive limit and nonnegative skip. Explicit required parameters for paging calls reduce invalid usage; enforce range and server limits in the boundary layer.

**Follow-up:** What if the backend silently clamps limit? Use returned count/metadata to compute progress and test under server caps. Make sure an empty result terminates rather than loops.

### RQ09. Explain DTO, domain model and entity. Why separate all three?

**Answer:** DTO represents remote transport and nullable/untrusted fields; entity represents persistence and schema; domain model represents validated data used by business/UI code. Today Product serves both network and UI, while ProductEntity stores a subset. Separate models when schemas evolve independently or validation matters, not just to increase class count.

**Follow-up:** Which fields must be mandatory? Stable ID for identity; optional price/rating/title can be handled according to product requirements. Invalid identity should be rejected or quarantined rather than replaced with zero.

### RQ10. Why use Gson? What about serialization alternatives?

**Answer:** Gson provides annotation-based JSON mapping and was simple for the practice project. Moshi or kotlinx.serialization are alternatives with different codegen, Kotlin nullability and setup characteristics. Gson's reflective mapping can bypass ordinary Kotlin construction; declared defaults/nullability do not guarantee valid server input. Verify converter and R8 behavior with tests.

**Follow-up:** How would you safely add an unknown remote field or handle type changes? Contract tests, nullable or explicitly defaulted DTO properties where justified, version-aware migration and strict validation where important.

### RQ11. How would you handle network timeout and retries?

**Answer:** The supplied code uses Retrofit defaults (no custom configuration shown); distinguish connect/read/write or call timeout requirements. A request may fail with IOException; Paging retry reattempts failed loads. For transient failures, consider bounded exponential backoff with jitter and Retry-After where applicable. Respect cancellation and avoid retrying auth or permanent errors blindly.

**Follow-up:** If the user scrolls rapidly and several requests fail, how do you avoid a request storm? Let the paging pipeline coordinate loads, bound retry policy, avoid simultaneous duplicate requests and monitor rate limits.

### RQ12. What security and networking improvements would you add?

**Answer:** The practice endpoint is HTTPS and public. Real applications should use secure transport, avoid leaking credentials or personal queries in logs, centralize redaction, configure auth appropriately, and consider caching/privacy boundaries. No tokens, secrets, authentication interceptors or permissions are shown here, so do not claim they're implemented.

**Follow-up:** Design a synchronized token refresh after concurrent 401 responses. Reuse updated credentials, permit one refresh operation, handle failure with a sign-in path, and prevent refresh loops.

## 14.2 Paging 3, offsets, error semantics and generations

### RQ13. Why Paging 3 instead of a manually maintained list?

**Answer:** Paging provides load orchestration, prefetch, cancellation integration, load states, retries, generations and Compose integration. It reduces mistakes in manual infinite scrolling. You are still responsible for backend key semantics, errors, cache consistency and stable identity.

**Follow-up:** When would a single request or manual loading be simpler? A bounded tiny list or special nonstandard scrolling behavior may not justify a paging dependency.

### RQ14. What does PagingSource<Int, Product> represent?

**Answer:** Int is the key type, here an offset; Product is the item type. load translates LoadParams into request and LoadResult.Page/Error (or Invalid where valid for the version). Refresh, Append and Prepend represent different reasons to load data. The key must mean the same thing to every load path.

**Follow-up:** Compare offset, page number and cursor keys. What changes if the API uses an opaque cursor? Keep cursor as String or a domain key and don't derive it using arithmetic.

### RQ15. What is Pager, PagingData and PagingSource factory?

**Answer:** Pager produces a Flow of PagingData generations. The factory must produce a new, valid PagingSource when needed, especially after invalidation. PagingData is not simply a List; it represents paged events for a generation, which consumers progressively present.

**Follow-up:** What happens if the factory returns one previously invalidated PagingSource? It violates the fresh-instance contract. In this project the lambda constructs ProductsPagingSource each time.

### RQ16. Why pageSize=20, prefetchDistance=5?

**Answer:** These balance request overhead, response payload, memory and perceived scrolling latency. They are a reasonable starting point, not measured optimal values. Page size is a hint, and prefetch is triggered by access near page edges rather than exact pixel distance.

**Follow-up:** How would you decide 20 vs 50? Measure time-to-content, bytes/request, request count, cache hit rate, memory and jank with realistic high-latency conditions and row complexity.

### RQ17. Is the first request actually 20 products?

**Answer:** Not necessarily. PagingConfig's typical default initialLoadSize is three times pageSize, so 20 may imply 60 initial requested items. The source correctly passes params.loadSize instead of always sending 20. The API may return fewer due to dataset or limits.

**Follow-up:** Show what happens with first 60, next 20, a final 7. Compute next offsets from actual returned counts; assert 0, 60, 80 and terminal null with the example total 87.

### RQ18. Why use skip + products.size as the next key, rather than skip + limit?

**Answer:** The current code makes forward progress according to items actually returned. For a stable offset API, a short nonterminal page may require the actual count. Advancing by requested size could skip unseen items. Verify contract: some APIs use server-provided next offset or opaque cursors instead.

**Follow-up:** What if the server returns duplicate rows or a nonadvancing next token? Detect invalid progression rather than looping endlessly; log sanitized diagnostics and validate contract.

### RQ19. Why use total and products.isEmpty() for end detection?

**Answer:** Empty means no further progress for a normal offset endpoint, while reached total allows ending without another call. The total is nullable, so empty is a defensive terminal signal. Do not assume total never changes for mutable datasets.

**Follow-up:** What if returned size is smaller than requested but total says more? Do not terminate solely for short pages unless API guarantees that; advance based on returned rows or explicit next metadata.

### RQ20. What happens when total is 0 or null?

**Answer:** With an empty product list, nextKey is null regardless of total. With null total and a nonempty list, the source advances until empty unless the API provides another terminal signal. A missing total is different from an authoritative total of zero.

**Follow-up:** What if total=0 but products are nonempty? Treat as inconsistent contract data; decide strict validation or measured fallback, not silent inference.

### RQ21. What is getRefreshKey? Why does Paging need it?

**Answer:** It gives the offset for a new generation after invalidation, typically based on an anchor near the user's current position. The supplied implementation finds the closest loaded page and estimates its starting offset from neighboring keys and item count.

**Follow-up:** Is previousKey + data.size reliable? Not universally when previous and current loads differ in length or the previous key was clamped; track real offsets or explicitly choose top-refresh.

### RQ22. Is the current prevKey = maxOf(0, skip-limit) correct?

**Answer:** It is not robust for variable load sizes. For example, a refresh at skip=10 can request 60 and set previous offset to 0; a subsequent prepend request of 20 can overlap positions 10–19. Also the current refresh key arithmetic can infer the wrong page start when clamped or short. Write tests for real intervals, not only fixed aligned pages.

**Follow-up:** How would you fix it? If product behavior permits, use append-only loads (prevKey=null) and refresh from 0, documented UX trade-off. For bidirectional paging, track exact per-page bounds and request ranges that do not overlap, or use cursor contract with server-supported backwards navigation.

### RQ23. What happens when the list changes between offset requests?

**Answer:** Offset pagination may skip or repeat items if rows are inserted/deleted/reordered before the next offset. Stable ordering with tie-breakers helps but does not guarantee snapshots. Cursor/keyset pagination or snapshot tokens address this better.

**Follow-up:** If backend is fixed and offset-only, how mitigate? Refresh on meaningful changes, deduplicate carefully by immutable ID with awareness of lost rows, and measure duplicates rather than pretending they cannot happen.

### RQ24. Why disable placeholders?

**Answer:** This gives a list containing loaded items rather than reserving unloaded positions. It simplifies the UI and avoids needing reliable total-based placeholder counts. Placeholder mode requires meaningful counts and rows able to handle null items.

**Follow-up:** When might you enable them? Extremely large positional lists where exact count/scrollbar position matters, if source supports counts and skeleton semantics.

### RQ25. What is maxSize? Should you configure it?

**Answer:** The provided config doesn't set it, so the common default is unbounded loaded page retention within a generation. Paging can drop pages when configured with a finite maxSize; tune with load/prefetch constraints. For a small catalogue, unbounded retention may be acceptable; a huge list needs measured memory behavior.

**Follow-up:** Can append-only paging reload dropped front pages? Not if prevKey is null. Consider the UX and page-dropping trade-off before selecting maxSize.

### RQ26. What happens when an API request fails during append?

**Answer:** The catch currently calls getCachedDataOrError(skip,e). The DAO fallback reads its cached first unfiltered page and returns a terminal Page even for a nonzero offset. This can append unrelated/duplicate records at the list tail and hide the real error. An append failure should normally retain current items, produce an append error state and allow retry.

**Follow-up:** How to ensure duplicate IDs do not crash LazyColumn? Enforce unique identity and query membership at the data boundary; do not just change UI keys to index to conceal corruption.

### RQ27. Why is catch(Exception) risky in a coroutine PagingSource?

**Answer:** CancellationException is an Exception. A newer query or cancelled collector may cancel obsolete work, but the code can catch it and enter fallback instead of immediately propagating cancellation. Rethrow cancellation, keep the catch narrow, and let unexpected invariant failures surface meaningfully.

**Follow-up:** Does rethrowing cancellation guarantee no stale DB writes? No. Make sync writes atomic and define generation/query ownership; even work completed before a cancellation signal can commit, and cancellation is cooperative.

### RQ28. How would you distinguish retry and refresh?

**Answer:** retry reattempts failed loads within the existing generation. refresh initiates a new refresh generation, generally recreating the source and possibly mediator refresh. It is not interchangeable; design separate UI actions.

**Follow-up:** What happens when cached fallback returned Page instead of Error? No error exists to retry, so provide explicit stale status and refresh behavior when network reconnects or user requests it.

### RQ29. How does invalidation differ from changing query?

**Answer:** Invalidation marks the current source obsolete and Pager generates a new source. Changing effective search in this project selects a different Pager flow via flatMapLatest. Both replace data generations but have different ownership and key semantics.

**Follow-up:** With Room PagingSource, what writes invalidate it? Observable table invalidation can rerun the local query; track underlying tables and avoid unnecessary cache mutations.

### RQ30. How do you test a PagingSource without scrolling the UI?

**Answer:** Inject a fake API and DAO and call load with Refresh, Append and Prepend parameter types as applicable; assert products, previous/next keys and failures. Paging's testing utilities can test snapshots and end-to-end collection where supported by the version. Separate API semantics from UI presentation.

**Follow-up:** Provide five regressions: initial loadSize 60; short page with total still higher; exact end; empty page; cancellation propagates. Include invalid negative keys and mapper errors under the contract policy.

## 14.3 Search, StateFlow, ViewModel and coroutines

### RQ31. Why MutableStateFlow privately and StateFlow publicly?

**Answer:** The ViewModel owns mutations and exposes read-only state. StateFlow keeps a latest value and conflates equal values, appropriate for current query state. A UI action invokes onSearchQueryChanged rather than mutating state externally.

**Follow-up:** Is the emitted object immutable? ProductUiState has a val query String and copy-based changes. A read-only Flow alone does not prevent mutation of mutable objects stored inside it.

### RQ32. Why use update instead of state.value = state.value.copy(...)?

**Answer:** update is an atomic read-modify-write operation useful when concurrent updates may race. The transform can be evaluated more than once, so keep it free of side effects. With one main-thread writer, direct assignment may work, but update preserves safer state update semantics.

**Follow-up:** If you perform API calls or analytics inside update, what happens? You risk multiple side effects if the transform is retried. Move external work outside the transform.

### RQ33. Why map the query before debounce?

**Answer:** Only query changes should drive search; unrelated UI state should not reset the debounce or produce another request. map isolates the field. The supplied order is map, debounce, distinctUntilChanged; if unrelated state changes become frequent they may still reset debounce before distinct, so consider normalize+distinct before debounce.

**Follow-up:** If uiState later adds a loading Boolean, when would this cause a delayed search? A new state with the same query could reach debounce and restart its timer.

### RQ34. Why debounce(500)? Why not call API for every character?

**Answer:** Debounce waits for an input pause, lowering request churn and reducing intermediate results. 500 ms is a UX decision, not inherently best. It introduces perceived latency, including the initial blank query if processed through the same chain.

**Follow-up:** Would a user pressing Search on the keyboard expect an immediate request? Add an explicit submit event or a clear/submit-aware scheduling policy; test for duplicates instead of layering independent flows blindly.

### RQ35. What is distinctUntilChanged after debounce doing?

**Answer:** It suppresses consecutive identical effective query emissions, preventing duplicate Pager creation after debounce. StateFlow already conflates equal whole-state values, but map can produce equal query values from distinct states. Consider applying normalization and distinct before debounce as well as defining post-debounce equivalence.

**Follow-up:** When are ' shoe ' and 'shoe' equivalent? Only normalize according to the API/product contract; trim usually makes sense, case folding may change meaning in some backends/languages.

### RQ36. Why flatMapLatest instead of flatMapConcat or flatMapMerge?

**Answer:** Each effective query yields a Flow<PagingData<Product>>. Latest switches to the newest inner flow and cancels prior collection. Concat waits for old flow completion, which is poor for interactive search; merge can interleave generations and show stale results. map would yield nested flow rather than flatten it.

**Follow-up:** If the user types a new character while debounce is still waiting, when does cancellation occur? In the current pipeline only when the new debounced effective query is emitted; until then the old generation can remain active.

### RQ37. What does it mean to cancel a Retrofit request? Can old results reach UI?

**Answer:** Retrofit coroutine support integrates cancellation of the waiting request. flatMapLatest cancels old inner collection when switched; Paging and cachedIn manage generation lifecycle. Cancellation is cooperative, so neither arbitrary work nor previously committed DB writes are undone automatically. Respect cancellation on every layer.

**Follow-up:** Simulate a slow query 'phone' and fast query 'case'. Confirm only the latest accepted generation renders, then test an obsolete response attempting a cache write.

### RQ38. What is cachedIn(viewModelScope), and why last?

**Answer:** It shares/caches paging generation events in a scope so collectors such as a recreated screen can use the active PagingData safely. Putting it after flatMapLatest scopes the resulting stream rather than independently caching every search indefinitely. It is not permanent disk caching or a database.

**Follow-up:** What if removed? New collection can recreate work/generations depending on the pipeline; reuse of emitted PagingData is constrained. Test rotation and multiple collectors.

### RQ39. Why not stateIn or shareIn for PagingData?

**Answer:** cachedIn is Paging-aware and shares its paging events/generation. StateFlow/shareIn alone cache emitted objects, not necessarily the inner page events or safe presentation semantics. StateFlow works well for ordinary query/UI state; use cachedIn for paging as intended.

**Follow-up:** The commented alternative code mentions stateIn. Why avoid collecting a newly built shared flow without a clear ownership model? Multiple generations, unnecessary live jobs and unclear value consumption can result.

### RQ40. Is the query preserved on rotation and process death?

**Answer:** Under the same ViewModelStoreOwner and key, rotation normally retains the ViewModel in the process. Process death loses its in-memory MutableStateFlow unless restored. SavedStateHandle can persist small query/filter values; use Room for durable catalogue data.

**Follow-up:** Should you save the entire PagingData? No; restore query and relevant small UI state and reconstruct generations from repository/cache.

### RQ41. How would you implement immediate clear and debounced nonempty search?

**Answer:** One option is dynamic debounce duration: zero for blank, 500 for normal values after suitable normalization. Another is flatMapLatest over a flow that delays nonempty query emission, which cancels old work as soon as new raw normalized input is observed. Define whether existing results remain visible while the user types.

**Follow-up:** Compare the user experience, cancellation time and request count; verify coroutine operator opt-in requirements for the exact dependency version.

### RQ42. How would you represent search UI states?

**Answer:** Keep raw text separate from effective query when UX needs it; use Paging loadState for refresh/append; add source-specific stale/offline information if implemented. Empty search results are not the same as failure or still waiting for debounce. Avoid manually duplicating Paging's load flags.

**Follow-up:** How would you show "No results for shoe" while ensuring an old generation is not mislabeled with new text? Associate effective query/generation with presentation, show transition state deliberately.

## 14.4 Room, caching, offline-first and data consistency

### RQ43. Explain exactly how your offline functionality works.

**Answer:** The first successful unfiltered network load (skip zero and blank query) clears and inserts Room entities. A caught exception later invokes getCachedDataOrError, which fetches cached products ordered by ID, maps them back and returns a terminal Page if nonempty. There is no local observed source or persistent pagination for subsequent pages.

**Follow-up:** Would you call this offline-first? No: it is network-first with a limited fallback. Explain that distinction confidently.

### RQ44. What is the single source of truth, and what is it in this implementation?

**Answer:** A source of truth is the authoritative representation that readers observe. Currently online UI reads network pages directly and offline UI reads a separate DB snapshot, so there is not one consistent observable data source. A local-first catalogue can have Room as the read source, with network sync writing it.

**Follow-up:** Does "Room is single source of truth" mean no server? No; the server remains authoritative for server-side facts, while Room is the presentation/read source on device.

### RQ45. Why is writing only the first page a limitation?

**Answer:** Later pages and search results are not persisted. Reopening offline can show only initial cached products, and cache count may be less than server total. A cache limited to the first page may be intentional for budget but must be accurately represented to UI and interviewer.

**Follow-up:** How should you implement a bounded offline policy? Decide documented maximum pages/bytes or retention time and preserve metadata that makes partial coverage visible.

### RQ46. What happens if the user searches offline?

**Answer:** The exception fallback does not query-filter the cache, so it may return the entire first unfiltered page even when the search text asks for a different product. This violates expected search semantics. Returning local filtered matches with a clear "cached results only" indicator is safer; alternatively explicitly report unavailable offline search.

**Follow-up:** Can local search exactly mimic server relevance? Only if equivalent data, indexing and ranking are present. A partial local cache cannot prove that a server-wide result set is empty.

### RQ47. Why use Room instead of SharedPreferences/DataStore?

**Answer:** Catalogues contain many structured rows, primary keys, filtering, sorting, indexing and transactions. Room provides SQL-backed typed access and supports observed queries/paging. Preferences or DataStore suit smaller key/value or typed settings, not relational list pagination.

**Follow-up:** Where would you store a selected sort setting? DataStore or SavedStateHandle depending on expected lifetime; product rows stay in the database.

### RQ48. Why is the current DAO query ordered by ID?

**Answer:** It provides deterministic local order, but that order need not equal the server's ordering, especially search relevance or price sorting. If backend order matters, persist query-specific position/membership or derive a clearly documented local sort.

**Follow-up:** Could SQL ORDER BY price be enough for all searches? No; results may be scoped and ranked externally. Use a tie-breaker to ensure stable local order.

### RQ49. Why do you use OnConflictStrategy.REPLACE? What risks exist?

**Answer:** The inserted row with an existing primary key replaces the old row. SQLite replacement can behave as delete/insert, affecting related data or triggers; Room version may support Upsert for update-or-insert behavior. Understand identity and relationships before choosing.

**Follow-up:** If several DTOs have null ID and map to zero, what happens? They conflict and can overwrite one another. Validate identity before persistence instead of inventing ID zero.

### RQ50. What bug do you see in Product.toEntity()?

**Answer:** The description column is assigned from title rather than description. Additionally missing fields are replaced with empty strings or zero, blending missing data with legitimate values. A mapper should preserve meaningful nulls and validate mandatory identity.

**Follow-up:** Write a round-trip test with title="Bag", description="Leather travel bag", nonzero rating and image URL. Assert values persist and reappear correctly; account for intentionally omitted fields.

### RQ51. What bug do you see in ProductEntity.toProduct()?

**Answer:** It reconstructs ID, title, price and description but does not restore rating or the stored image URL to images. On cached rows, the UI tries images.getOrNull(0), so it cannot recover that URL through the mapper. Even if mapping is fixed, a URL is not equivalent to a cached image bitmap.

**Follow-up:** Should ProductEntity store a list of URLs? If only the thumbnail is needed, use an explicit thumbnail URL; if detail images are needed, store a related table or a justified converter with schema considerations.

### RQ52. Why are clearProducts and insertProducts risky as separate suspend calls?

**Answer:** They create a window in which cache is empty. Insertion failure or cancellation can leave the earlier valid cache lost; other readers or concurrent refreshes can observe/modify partial state. Validate and map before a single atomic database transaction.

**Follow-up:** Is a Mutex enough? Mutex can coordinate coroutine callers in one process but doesn't supply database rollback or atomic visibility. Use a DB transaction; synchronization may additionally address generation order.

### RQ53. How would you implement a transactional replace?

**Answer:** In the existing small cache design, use an appropriate Room @Transaction DAO method or database.withTransaction around clear and insert; construct validated entities outside the transaction. If writing query-scoped membership/keys, update those in the same transaction instead of clearing all products.

**Follow-up:** What happens if an API request runs inside the transaction? Long I/O holds transaction resources and increases contention; fetch first, then commit locally.

### RQ54. Can two search generations race on the database?

**Answer:** Yes in principle: multiple PagingSources can execute concurrently. Here blank-query refreshes share one cache; a slower response could overwrite a newer result depending on timing. Cancellation reduces obsolete work but does not itself guarantee ordering. A transaction prevents partial writes, not stale last-writer-wins.

**Follow-up:** How would you prevent stale commits? Define query-scoped identity, serialize refresh ownership, compare generation/revision metadata where supported and test overlapping writes.

### RQ55. What is Room RemoteMediator and why use it?

**Answer:** RemoteMediator is an integration point between Paging and a remote source plus a database. The Pager's PagingSource reads Room; the mediator fetches remote pages when conditions require and writes them into Room. Room invalidation makes the UI read newly stored data instead of mixing two result streams.

**Follow-up:** Why isn't replacing your network PagingSource with RemoteMediator alone enough? Need persistent keys/membership, transaction, initialization/freshness policy, pagination semantics and tests. Offline behavior is a design, not a library flag.

### RQ56. Which tables would you use for offline search and pagination?

**Answer:** A product table keyed by validated product ID; a query-result membership table for normalized query/filter/sort and ordered product IDs; a remote-key table scoped to query identity with next offset/cursor and completeness/freshness metadata. Add indices for access patterns. For a simple single unfiltered feed, fewer tables may suffice.

**Follow-up:** Why not clear the product table whenever the query changes? Other query results or detail screens may reference the same products; replace membership of that query, preserve shared data and clean unused rows by a defined policy.

### RQ57. What are remote keys, and should they be per query or per item?

**Answer:** Remote keys store the remote paging position independent of local row counts. Query-scoped next offset is often enough for append-only queries; bidirectional or item-anchored paging may require per-item previous/next keys or other metadata, depending on API. Never mix keys between queries.

**Follow-up:** If local rows are deduplicated, why not use count from DB as skip? Count can differ from server offset due to duplicates, invalid records or deletions. Persist the remote progress from the response separately.

### RQ58. How do you decide if cached data is fresh?

**Answer:** Define a TTL or more meaningful server revision/invalidation policy using query-specific timestamps and completeness state. RemoteMediator.initialize can use a freshness policy to choose whether to launch refresh, if appropriate. Offline always permits stale data when product requirements prioritize reading.

**Follow-up:** What if the system clock changes? Timestamps persisted across processes need a policy for implausible wall-clock values; monotonic time helps within a process but cannot alone express durable age across reboot.

### RQ59. What should happen when offline with an empty cache?

**Answer:** Show a clear unavailable/error state with retry, not a misleading "no products found." If cache has matches, show cached products and stale/incomplete status. Do not require connectivity just to open a screen if local content exists.

**Follow-up:** Distinguish genuine empty remote result, cached zero matches, loading, network error and stale present. Which state can the original code actually express?

### RQ60. What is wrong with the current DatabaseProvider singleton?

**Answer:** It checks INSTANCE outside synchronized, then constructs directly inside. Two threads can both see null before acquiring the lock and sequentially create different Room instances. Volatile provides visibility and ordering but does not make check-and-create atomic. Recheck inside the synchronized section, or use an injected singleton.

**Follow-up:** Why use applicationContext? To avoid retaining an Activity; context ownership and thread-safe construction are separate concerns, both need attention.

### RQ61. What happens if you change the entity in a released app?

**Answer:** The supplied database is schema version 1 and exportSchema=false. Production schema changes normally need version updates, exported schema history and migration coverage. Destructive reset is not acceptable if important user data would be lost; disposable cache still needs an intentional policy.

**Follow-up:** How would you migrate image:String to nullable thumbnailUrl while preserving cached rows? Plan SQL/schema transformation, migration tests and fallback behavior; don't edit entity alone and assume existing databases work.

### RQ62. How would you implement local search safely?

**Answer:** Use parameter-bound SQL predicates with explicit wildcard semantics (escape literal % and _ when intended), appropriate collation and stable ordering; consider FTS for larger text datasets. If server is searched too, communicate local partial coverage. Room DAO PagingSource can paginate query results directly.

**Follow-up:** Why not filter the visible LazyColumn items in memory? Only loaded items are available, pagination/remote totals diverge, and you may incorrectly claim no matches.

## 14.5 Jetpack Compose, screen state and lifecycle

### RQ63. Why collectAsStateWithLifecycle for UI state?

**Answer:** It collects a Flow/StateFlow according to Android lifecycle while exposing Compose state; this avoids active collection when the UI isn't at the configured active lifecycle state. It does not automatically stop every ViewModel-scope operation. The supplied screen uses it for query.

**Follow-up:** How does it differ from collectAsState? The latter is Compose-oriented and tied to composition; lifecycle-aware collection additionally uses Android lifecycle state.

### RQ64. Why collectAsLazyPagingItems for paged products?

**Answer:** It adapts PagingData events into LazyPagingItems, including itemCount, indexed access and loadState/retry/refresh support. Treating Pager output as a normal list would lose the incremental presentation contract.

**Follow-up:** Difference between indexed access and peek? Access can report item demand and trigger loads; peek reads currently presented item without notifying access. Use indexed access for normal binding.

### RQ65. Why LazyColumn instead of Column with verticalScroll?

**Answer:** LazyColumn composes/measures items near the viewport rather than eagerly composing a potentially large collection. It works naturally with pagination. Expensive row work can still cause jank; laziness isn't a universal performance guarantee.

**Follow-up:** When would Column be simpler? A small fixed form or handful of static items. Measure before optimizing.

### RQ66. What is itemKey and why are stable IDs important?

**Answer:** Keys associate item identity with composition state as indices change. The code uses ID or hashCode fallback. Mutable DTO hash codes can change; collisions are possible, and duplicated IDs from cache merging are problematic. Enforce explicit unique stable product identity, don't use a mutable-object hash.

**Follow-up:** What if two products with the same ID appear in search and normal listing? Separate list generations have independent identity contexts; duplicate IDs within one presented list are the issue. Query membership should enforce uniqueness.

### RQ67. What is contentType in lazy lists?

**Answer:** Content type helps reuse compositions among compatible heterogeneous rows. A mostly homogeneous product list may not need extra types, but separate product, spinner and retry content types can be considered when beneficial. Keys solve identity, contentType solves reuse compatibility.

**Follow-up:** Would adding contentType automatically fix scrolling jank? No. Profile composition, image decoding, layout and frame timing to find actual cost.

### RQ68. Why is ProductScreen currently creating the ViewModel using a factory?

**Answer:** ProductViewModel needs ProductRepository; the ViewModel factory supplies it, while viewModel uses the current ViewModelStoreOwner/key. Creating a factory during recomposition doesn't necessarily create a new ViewModel each time. Changing repository arguments also doesn't automatically replace a retained ViewModel.

**Follow-up:** Why prefer Hilt or a root-provided factory for larger apps? Explicit dependency ownership and scopes, reproducible construction, easier fake injection and fewer composition-level wiring details.

### RQ69. Is your screen stateless?

**Answer:** ProductItem is largely a data-driven row; ProductScreen resolves the ViewModel and collects flows, so it is a stateful route. Split ProductRoute from ProductContent with state/actions to improve previews, UI tests and reuse. LazyPagingItems itself may require special test setup or an abstraction.

**Follow-up:** Would passing only a callback improve testability? It reduces coupling; still define observable state and how product list/loading/error are injected for tests.

### RQ70. How do you handle initial refresh loading?

**Answer:** The current LazyColumn adds load-state items, so a loading spinner can appear as a list element. Better distinguish full-screen initial loading when there are no items, a nonblocking refresh indication when content remains, and append loading at the tail.

**Follow-up:** When would a skeleton be useful? If content structure is predictable and it improves perceived responsiveness, but don't fake actual progress; keep accessible status and avoid layout jumps.

### RQ71. How do you display refresh and append errors differently?

**Answer:** With no content, refresh error needs a meaningful screen-level message and retry. With existing content, maintain scrolling and show nonblocking snackbar/banner or inline status. Append error belongs near the list tail with retry. The supplied screen primarily offers retry actions; no typed failure label is observed.

**Follow-up:** When a mediator fails but local items exist, should those disappear? Usually keep data and show synchronization error/staleness. Consider source and mediator load states separately.

### RQ72. How do you know there are no search results?

**Answer:** The current code observes empty itemCount with refresh NotLoading. That can be useful but must relate to the presented query/generation and remote completeness. An offline cache returning an empty local match is not proof of remote emptiness. Avoid flashing an empty state while query debounce is pending.

**Follow-up:** Build UI tests for initial loading, empty success, error, content with append loading, and cached incomplete results.

### RQ73. How does Coil handle image loading? Are images available offline?

**Answer:** AsyncImage uses a loader to fetch/decode images, with caching depending on configured loader/cache and response policy. It is given the first image URL when available. Current reverse mapper drops that URL. Even after fixing it, offline bitmap availability is not guaranteed simply because Room holds a URL.

**Follow-up:** How would you support offline thumbnails intentionally? Define prefetch/cache budget and eligibility, persist correct URL, use an appropriately configured image loader, handle misses and ensure no uncontrolled storage growth.

### RQ74. What's wrong with the price rendering?

**Answer:** The UI interpolates a rupee symbol with the nullable API price and may display null. The currency isn't confirmed from the supplied contract, so it must not be assumed. Format with known currency and locale; show price unavailable if missing. Don't map unknown price to zero.

**Follow-up:** For actual transactional monetary amounts, why prefer minor units or decimal logic instead of binary floating point? Avoid rounding ambiguity; display amounts according to currency precision.

### RQ75. How would you handle scroll state on search and rotation?

**Answer:** Define expected UX: preserve position for the same query after rotation, usually reset to top for a substantially new query. Use a remembered/saved LazyListState and trigger scroll on effective query change, not every recomposition. With refresh anchored near current position, decide how to avoid unexpected jumps.

**Follow-up:** What if the query changes during a list animation? Model cancellation and ensure the scroll effect key reflects generation/effective query.

### RQ76. What accessibility improvements would you add?

**Answer:** Give search field a meaningful label, retry buttons understandable semantics, loading announcements without repeated noise, sufficient tap targets, scalable text and meaningful images. If the image duplicates an adjacent product title and conveys no extra information, it can be decorative; otherwise describe its useful content.

**Follow-up:** Test font scaling, screen readers, RTL, missing images, very long titles, and small screens. What would a user hear when append fails?

## 14.6 Architecture, testing, performance and production readiness

### RQ77. Which architecture is implemented? Is it MVVM or Clean Architecture?

**Answer:** There is a Compose view, ViewModel owning query state, repository creating Pager, API and DAO. That is a practical MVVM/UDF-style separation. A strict Clean Architecture domain layer and use cases are not shown, and Product DTO flows into UI. Don't call it complete Clean Architecture solely because the classes are separated.

**Follow-up:** Would you add a use case for search? Only when it orchestrates reusable or meaningful domain logic, not just to wrap one repository call for ceremony.

### RQ78. Does this repository need an interface?

**Answer:** A concrete repository with injected API/DAO is already partially testable; an interface can make ViewModel testing, alternative implementations, and dependency direction clearer. Avoid adding one solely because every class "must" have it. If tests require faking search behavior, a CatalogueRepository contract is useful.

**Follow-up:** Distinguish domain repository contract from Retrofit service. Do not leak transport Response into ViewModel.

### RQ79. Which SOLID principles are visible and what needs improvement?

**Answer:** Separation between API, DAO, ViewModel and screen reflects single responsibility. Repository depends on abstractions API/DAO, but a concrete construction root and mutable shared model reduce clean boundaries. PagingSource handles HTTP, mapping, cache writes, fallback and keys, suggesting responsibilities can be split as complexity increases.

**Follow-up:** How to apply open/closed without overengineering? Encapsulate paging-key strategy or cache policy only when alternatives justify it, keep small designs readable.

### RQ80. How would you inject dependencies with Hilt?

**Answer:** Provide singleton Room database, DAO, Retrofit/OkHttp service in application component as appropriate; constructor-inject a repository and @HiltViewModel using the repository contract. Supply dispatchers only where needed, not indiscriminately. Tests replace modules or use plain fakes depending on scope.

**Follow-up:** Should every repository be Singleton? No; consider state, ownership and resource lifetime. Stateless repositories may be instantiated cheaply while shared database/client are commonly longer-lived.

### RQ81. What unit tests will you write first?

**Answer:** Mapper identity and round-trip, PaginationSource initial/append/end/short response, cancellation propagation and error/fallback policy. Next query flow debounce/latest tests using controlled virtual time. These address concrete high-severity issues.

**Follow-up:** Why test mapper with null IDs rather than expecting zero? The behavior should reject/quarantine invalid identity, preserving legitimate records and preventing accidental collision.

### RQ82. How do you write ViewModel tests for debounce and latest?

**Answer:** Use runTest with test dispatchers and an appropriate Main replacement where ViewModel scope needs it. Collect the flow with test fakes, advance virtual time and assert accepted effective queries. Control the initial emission and use advanceTimeBy/runCurrent as required. Validate old generation cancellation explicitly.

**Follow-up:** Explain why real Thread.sleep is poor. Flaky timing, unnecessary runtime and nondeterministic scheduling; virtual time makes exact policy tests possible.

### RQ83. How would you test the DAO and migrations?

**Answer:** Use an in-memory Room database for DAO behavior and transaction consistency, running in a suitable Android test environment; use on-disk DB and migration test helpers for migration and reopen behavior. Verify conflicts, ordering, query scope, rollback and properties restored from entity.

**Follow-up:** Why isn't a fake DAO sufficient for transaction behavior? A fake may not reproduce SQLite constraints, invalidation, locking or migration semantics.

### RQ84. How would you write network integration tests?

**Answer:** A mock HTTP server can serve predictable bodies/errors and record paths/query params. Test absent q, encoded queries, skip/limit, HTTP 429, 500, timeout/disconnect, malformed JSON and null/missing required data. Keep tests deterministic; use real DummyJSON only as optional external smoke coverage.

**Follow-up:** If server returns 200 with invalid identity, who handles it? Validate DTO at the boundary, apply an explicit reject/page policy and avoid persisting fabricated IDs.

### RQ85. How do you test true offline-first?

**Answer:** Seed Room without network, render content promptly, reconnect and trigger mediator refresh, assert network rows and remote keys commit atomically, then go offline again and observe persisted pages. Test query changes, separate memberships, empty cache, stale cache, cache expiration and rollback.

**Follow-up:** How can you demonstrate the current app is not fully offline-first without opinion? Run a loaded second-page then offline/persisted-reopen scenario and a specific offline query; inspect stored rows and observed UI source.

### RQ86. How would you measure performance?

**Answer:** Track time from first screen presentation to useful content, network latency/failures, cache hit and stale rates, frame timing/jank, memory and discarded work due to rapid input. Compare cold and warm starts, low-end device, slow network, long lists and image-heavy rows.

**Follow-up:** Can you claim 500 ms debounce improves latency by 500 ms? No; it trades delay for fewer requests. Measure query-to-result latency and requests per interaction; do not fabricate improvements.

### RQ87. How would you debug duplicate products?

**Answer:** Identify query/generation, load type, offset, requested/returned size, total and product identity, without logging sensitive data. Reproduce append failure and variable key scenarios; inspect DAO and mapping. Distinguish server duplicates, offset drift, cache mixing, and UI key issues.

**Follow-up:** Why is distinctBy(id) at UI insufficient? It may hide data loss and disrupt pagination semantics. Fix identity/keys/cache at the source.

### RQ88. How would you debug search showing older results?

**Answer:** Inspect raw text, normalized effective query, debounce timing, inner flow switches, generation IDs and cancellation. Simulate slow old/fast new requests. Check for UI generation labeling and asynchronous shared mutations. Ensure cache data is query-scoped; flatMapLatest alone cannot repair unrelated cached rows.

**Follow-up:** If typing "sh" and changing to "shoe" shows old data for 500 ms, is it always a bug? It can be an intentional debounce policy; user expectation and visual labeling decide.

### RQ89. What would you do for production observability and privacy?

**Answer:** Log structured, redacted failure category/load type, timing and correlation ID; aggregate cache age and query cancellation counts without leaking raw personal queries or response contents. Capture crashes and ANRs with appropriate consent/privacy controls and debug/release separation.

**Follow-up:** Should every network error be reported as a crash? No; expected failure belongs in operational metrics, unexpected invariant failures in error reporting with useful context.

### RQ90. If you had one day to improve this project, where would you start?

**Answer:** Fix corrupt mappings and missing identifier policy, cancellation handling, append failure/fallback semantics, and atomic cache replacement. Fix database singleton race. Add regression tests for those. These protect correctness first; a full RemoteMediator migration can be the next phase instead of hurriedly changing everything.

**Follow-up:** If interviewer asks for production offline-first before shipment, scope database source/remote keys, success and failure acceptance tests, migration and rollout. Explain trade-offs and delivery plan.

### RQ91. What about background sync, connectivity status and retry?

**Answer:** A catalogue can refresh while it is being presented, with explicit user refresh and freshness rules. For persistent eligible background sync, WorkManager may make sense with network constraints, but there is no such requirement or implementation shown. Connectivity signal is a hint, not proof an API request will succeed.

**Follow-up:** Would you automatically retry every PagingSource when connectivity changes? Coordinate a deliberate refresh policy, avoid storms and preserve existing content; don't start independent unbounded work.

### RQ92. Which parts are overengineered or underengineered?

**Answer:** This prototype's lightweight repository and manual DI can be good choices for learning. A use case per method, unnecessary global events or a complex dependency graph may add little. Data identity, cache consistency, failure semantics and testability are genuinely underdeveloped. Focus complexity where correctness requires it.

**Follow-up:** Explain what you would deliberately not build for version 1: multi-account encryption, elaborate background networking or custom cursor abstractions if the public read-only catalogue has no such requirements.

### RQ93. How would you make the app build and review reproducibly on GitHub?

**Answer:** Include a complete runnable Gradle project with pinned dependency versions/wrapper, documented minimum SDK and build steps, required internet permission and configuration, small architecture diagram, realistic screenshots if captured, test commands and CI. Do not commit credentials, signing keys, personal paths or proprietary employer code. The ten source files alone do not prove the app builds.

**Follow-up:** What CI checks would you require? Compile/debug/unit tests, lint, selected instrumented tests if feasible, dependency/version review and reproducible README. Use evidence from actual runs.

### RQ94. How would you discuss technical debt with an interviewer?

**Answer:** State why the simple implementation was chosen, acknowledge constraints, identify evidence-backed risks, rank them and propose testable changes. For this project: "I chose a simple cache to learn the data path; the cost is incomplete and inconsistent offline coverage. I'd first fix correctness and then migrate to Room source of truth."

**Follow-up:** Name one compromise you would retain. Manual DI for a small project could be acceptable if composition root owns it and tests easily inject fakes.

### RQ95. Design an end-to-end solution if the interviewer gives you the same four tasks again.

**Answer:** Clarify server pagination, ordering, search semantics, currency and cache policy. Build injected service + DTO validation, Room schema and query-scoped PagingSource, RemoteMediator with transactional remote keys/memberships, ViewModel search flow with normalized effective query and SavedStateHandle if required, and Compose state UX. Build a vertical slice and test offline empty/cache/append/query cancellation.

**Follow-up:** If time is only 60 minutes, what would you cut? Implement core API, paging, search and minimal honest cache; write highest-value tests, document limitations, and prioritize the complete user journey over extra layers.

---

# Part 15 — SDE-2 refactoring and test plan

The following is a proposal, not a patch applied to your project. Dependency versions, imports, complete model definitions, app wiring and instrumentation were not supplied. Treat snippets as review material to adapt and compile in your actual project. They describe two stages: a safer network-first implementation, then a proper database-backed offline-first implementation. Do not combine pieces of both without deciding responsibilities.

## 15.1 Fix the current design before changing its architecture

| Order | Improvement | Acceptance criterion |
|---|---|---|
| 1 | Validate identity, fix description/rating/image mapping. | Valid rows round-trip; missing IDs don't overwrite valid products; prices aren't fabricated. |
| 2 | Rethrow CancellationException; classify genuine errors. | Cancelling request does not produce fallback pages. HTTP error status and transport failures are distinguishable. |
| 3 | Make initial cache replacement atomic. | Simulated insertion failure leaves previous cache intact. |
| 4 | Restrict fallback to refresh of appropriate query, never arbitrary append. | Existing products stay when append fails, no duplicated first page. Offline search is honest. |
| 5 | Specify forward-only refresh/reset or tested bidirectional paging. | Variable load sizes and end conditions produce no overlapping intervals. |
| 6 | Fix DB initialization and clean dependency ownership. | Concurrent calls reuse one database reference. |
| 7 | Add error, stale and retry UX. | Cached content clearly identified; empty results distinct from unavailable. |
| 8 | Add focused regression tests. | Every correctness issue above has a reproducible failing-then-passing case. |
| 9 | Migrate to Room-backed PagingSource/RemoteMediator. | Consistent local read path and transactional query/pagination metadata. |
| 10 | Polish performance/accessibility and documentation. | Measured baseline, recorded limitations and reproducible build. |

### Improvement A — stable identity and safe mapping

For an incremental fix in the existing model, correct the description and preserve stored rating/image. Avoid crashing without an error policy or inserting invalid IDs. Rather than reuse mutable transport DTOs, consider a domain model:

```kotlin
data class CatalogueProduct(
    val id: Int,
    val title: String?,
    val description: String?,
    val price: Double?,
    val rating: Double?,
    val thumbnailUrl: String?
)

fun Product.toDomain(): CatalogueProduct? {
    val validId = id ?: return null // caller must explicitly handle rejected rows
    return CatalogueProduct(
        id = validId,
        title = title,
        description = description,
        price = price,
        rating = rating,
        thumbnailUrl = images.firstOrNull()?.takeIf { it.isNotBlank() }
            ?: thumbnail?.takeIf { it.isNotBlank() }
    )
}
```

Null ID is a boundary validation failure. The rejection policy should be explicit (reject a malformed page or report/drop row under an agreed policy). **If dropping invalid rows, compute next offset from the actual remote count, not the filtered local count.** Prices shown are catalogue display values; for monetary calculations use contract-defined precision and currency.

In the existing schema, the smallest fixes for reverse mapping are to carry rating and reconstruct images when image is nonblank, and use the actual description when mapping into Room; schema currently uses non-null fields, so full preservation of nullability requires a deliberate schema/model change.

### Improvement B — fix thread-safe manual database initialization

```kotlin
@Volatile
private var instance: ProductDatabase? = null

fun getDatabase(context: Context): ProductDatabase =
    instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            ProductDatabase::class.java,
            "product_database"
        ).build().also { instance = it }
    }
```

This belongs inside the provider object. Double checking inside the monitor prevents sequential duplicate creation by callers that both saw null. Hilt can also own the singleton lifecycle and avoid manual double-checked locking.

### Improvement C — atomic cache replacement for the simple design

```kotlin
// In the DAO interface, adapt to your Room version.
@Transaction
suspend fun replaceFirstPage(items: List<ProductEntity>) {
    clearProducts()
    insertProducts(items)
}
```

Call only after validating/mapping the response, and only for the appropriate first unfiltered result. If DAO default-method support or project setup makes this pattern unsuitable, call the two methods from database.withTransaction instead. Do not clear before mapping or execute network operations in the transaction. This fixes partial writes; query freshness/concurrent ordering still needs explicit ownership. Existing schema/order limitations remain.

### Improvement D — simplify forward paging and cancellation

For the **network-only** part of a deliberately append-only feed, a clear initial/append key strategy can be:

```kotlin
// Illustrative core logic inside a PagingSource.
override suspend fun load(
    params: LoadParams<Int>
): LoadResult<Int, CatalogueProduct> {
    val offset = params.key ?: 0
    return try {
        val response = api.getProducts(
            search = query.takeIf { it.isNotBlank() },
            limit = params.loadSize,
            skip = offset
        )
        if (!response.isSuccessful) {
            return LoadResult.Error(HttpException(response))
        }
        val body = response.body()
            ?: return LoadResult.Error(IllegalStateException("Empty body"))
        val raw = body.products
        val valid = raw.map { product ->
            product.toDomain()
                ?: return LoadResult.Error(IllegalArgumentException("Invalid identity"))
        }
        val nextOffset = offset + raw.size
        val done = raw.isEmpty() || body.total?.let { nextOffset >= it } == true
        LoadResult.Page(
            data = valid,
            prevKey = null,
            nextKey = if (done) null else nextOffset
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        LoadResult.Error(e)
    }
    // Add the specific converter/validation errors supported by your stack.
}

override fun getRefreshKey(
    state: PagingState<Int, CatalogueProduct>
): Int? = null
```

This teaching snippet intentionally excludes the cache implementation. It removes the error-as-success append behavior and resets refresh to top, so it is **not** an anchored bidirectional solution. Validate nonnegative offsets, server limits, integer overflow boundaries for extreme data and response ordering as appropriate. The method signature/types are proposed, not the original method. A paging load can report a non-HTTP transport/parsing error using a suitable typed handler; do not catch cancellation or use a broad catch that silently treats bugs as offline.

If you retain the transitional fallback: allow only a first, unfiltered refresh to read the corresponding transactional cache; define separate status to indicate stale, partial data and allow explicit refresh. Do not return a successful cached first page for append. When no suitable cached rows exist, return LoadResult.Error. When stale local search is implemented, ensure it is query-filtered and not confused with the remote result set. Prefer the next architecture rather than extending a complex manual fallback forever.

### Improvement E — search normalization and clear policy

```kotlin
// After defining your requested UX; dynamic debounce APIs may
// require the appropriate opt-in for the project's coroutine version.
val effectiveQuery = uiState
    .map { it.query.trim() }
    .distinctUntilChanged()
    .debounce { if (it.isEmpty()) 0L else 500L }
    .distinctUntilChanged()

val products = effectiveQuery
    .flatMapLatest { repository.searchProducts(it) }
    .cachedIn(viewModelScope)
```

This example avoids delaying blank initial/clear through the normal 500 ms rule. It still switches old search after a debounced value is emitted. For immediate cancellation on every new input, move the delay inside a latest-switching flow (and define whether previous rendered content persists). For process restoration, expose raw text via SavedStateHandle or populate state from it and save changes. In either case, handle raw/effective query transition intentionally.

## 15.2 The target architecture: Room source of truth

```mermaid
flowchart TD
    U[Compose route + content] --> V[ProductViewModel]
    V --> R[CatalogueRepository]
    R --> P[Pager per QueryKey]
    P --> L[Room PagingSource]
    P --> M[RemoteMediator]
    M --> A[Retrofit API]
    A --> M
    M --> T[Validate + database transaction]
    T --> D[(Room: products, membership, remote keys)]
    D --> L
    L --> P
    P --> V
    V --> U
```

**Read invariant:** UI presents persisted query results from a Room PagingSource, not pages supplied directly by Retrofit. **Write invariant:** accepted remote results and their paging metadata are committed together. **Ownership invariant:** remote search A must not replace search B's membership. **Completeness invariant:** local count is not server offset; persisted remote progress drives remote request.

### Proposed schema

| Table | Suggested fields | Why |
|---|---|---|
| products | productId PK, title, description, price, rating, thumbnailUrl, optional timestamp | One canonical row per product ID. |
| query_membership | queryKey + productId composite PK, sortPosition (indexed by queryKey and position), product FK as appropriate | Track each query's returned membership and order. |
| query_remote_keys | queryKey PK, nextOffset/cursor, endReached, fetchedAt, optionally remote revision | Pagination progress, cached age and remote completeness per query. |

QueryKey must encode the parameters that change result identity: normalized query, filters, sort, and account/tenant only if data is scoped. Include schema migrations appropriate to any change from the supplied version 1; do not assume existing rows can populate every new query correctly.

Conceptual local query:

```sql
SELECT p.* FROM products AS p
JOIN query_membership AS m ON m.productId = p.productId
WHERE m.queryKey = :queryKey
ORDER BY m.sortPosition, p.productId
```

Expose a DAO method returning PagingSource<Int, ProductEntity> from the joined query. Make sure SQL schema, column types/PK, indices and query are consistent when implementing. For local full-text search disconnected from remote membership, use a distinct UX mode with a clearly local coverage policy.

### RemoteMediator pseudocode (append-only)

```text
initialize():
  if cached query exists and freshness policy permits:
    SKIP_INITIAL_REFRESH
  else:
    LAUNCH_INITIAL_REFRESH

load(loadType, state):
  PREPEND -> Success(end=true) under top-only design
  REFRESH -> offset = 0
  APPEND  -> read keys scoped to query
             if end reached -> Success(end=true)
             if missing key -> handle invariant / controlled refresh; don't guess

  fetch server with query and requested load size, outside transaction
  classify HTTP / I/O / decoding failures
  validate response; calculate next offset using server progress
  determine terminal page from documented API contract
  create product rows and ordered membership rows
  database.withTransaction {
    if refresh, replace *only this query's* membership and remote keys
    upsert validated product rows
    insert/update query membership and valid sort positions
    persist remote key, end-reached, freshness and revision if applicable
  }
  return Success(end) after successful commit
  on coroutine cancellation -> rethrow
  on defined recoverable failure -> MediatorResult.Error(error)
```

This sketch assumes query-scoped top-refresh and append, not arbitrary anchored refresh. Production code must validate key transitions, distinguish missing keys from known end-of-list, handle conflicting writes/revisions, and handle server ordering/duplicates. If products from different queries have conflicting versions, define how canonical product rows choose freshness (e.g., server revision or a consistency policy) separately from membership. If a failed refresh occurs, do not clear existing data before a good response. Define cache eviction and orphan product cleanup.

### Repository shape

```kotlin
// Proposed shape, with new DAO and mediator definitions.
interface CatalogueRepository {
    fun searchProducts(query: String): Flow<PagingData<CatalogueProduct>>
}

// Implementation concept:
// Pager(
//   config = PagingConfig(pageSize = 20, prefetchDistance = 5,
//                         enablePlaceholders = false),
//   remoteMediator = CatalogueMediator(api, db, queryKey),
//   pagingSourceFactory = { dao.pagingSource(queryKey) }
// ).flow.map { pagingData -> pagingData.map { it.toDomainModel() } }
```

Map persistence to domain only after ensuring entities satisfy domain invariants. Observe a query-specific metadata Flow (freshness, incomplete cache, sync status) if it affects UX; do not invent a single Boolean that duplicates Paging source/mediator states and drifts.

### The UI state's policy matrix

| What is available? | What failed or is pending? | What should user see? |
|---|---|---|
| No rows | Initial refresh pending | Loading/skeleton with accessible label. |
| No rows | Network/source failure | Error message and retry, not "no results." |
| No rows | Successful complete remote query | No results for effective query. |
| No local matches | Offline with only partial cache | Offline/limited-results message, not global no-results claim. |
| Some rows | Refresh fails or cache stale | Keep content, show stale/offline/update failed and accessible refresh. |
| Some rows | Append pending | Inline bottom progress. |
| Some rows | Append error | Existing rows plus retry footer. |
| Some rows | Fresh remote sync successful | Normal content. |
| Raw query differs from effective query | Debounce in progress | Preserve old data if intended, label as old/loading or reset explicitly. |

## 15.3 Test plan at SDE-2 depth

Tests should prove invariants, not just demonstrate framework calls. Baseline tests for the existing code should fail where you identified bugs; update the implementation and rerun. All tests below are proposed, not executed.

| ID | Layer | Scenario and expected outcome |
|---|---|---|
| M01 | Mapper | title and description differ; mapped description must match description, not title. |
| M02 | Mapper | Store and restore rating and first thumbnail URL; assert intended fields round-trip. |
| M03 | Mapper | Two null-ID inputs cannot become one product ID 0. |
| M04 | Mapper | Missing price isn't shown as zero or currency-null; unknown fields remain truthful. |
| M05 | Mapper | Empty images/blank URL yields intentional no-image state. |
| P01 | PagingSource | Initial Refresh key=null loadSize=60, 60 rows total=87 -> nextKey=60. |
| P02 | PagingSource | Append key=60 limit=20, 20 rows -> nextKey=80. |
| P03 | PagingSource | Append 80 returns seven of total=87 -> nextKey=null. |
| P04 | PagingSource | Empty successful page -> no next key; no infinite loop. |
| P05 | PagingSource | Server returns 10 despite requested 20 and more available -> next based on remote contract. |
| P06 | PagingSource | Nullable total does not crash; progression and terminal empty correct. |
| P07 | PagingSource | Chosen top-refresh prevKey, refresh key are null; if bidirectional, test interval boundaries instead. |
| P08 | PagingSource | HTTP 429/500/401 errors preserve status; no unrelated fallback. |
| P09 | PagingSource | Throw IOException on append -> retain existing rows, failed append state, no cache duplicates. |
| P10 | PagingSource | Throw CancellationException -> propagated; no fallback invocation. |
| P11 | PagingSource | Successful null/malformed body handled as defined failure; no cache deletion. |
| P12 | PagingSource | Invalid remote identity triggers documented policy; offset uses actual remote progress. |
| Q01 | ViewModel / Flow | Initial blank query loads according to chosen immediate/debounce rule. |
| Q02 | ViewModel / Flow | Typing a, ab, abc within 500 ms triggers final query only with virtual time. |
| Q03 | ViewModel / Flow | Same effective query doesn't spawn duplicate generation. |
| Q04 | ViewModel / Flow | Clear search triggers immediate blank generation if chosen. |
| Q05 | ViewModel / Flow | New emitted query cancels old inner flow; late result doesn't render as current. |
| Q06 | ViewModel / Flow | Query survives saved-state restoration when feature implemented. |
| D01 | Room | Transaction insert failure rolls back deletion; prior snapshot remains. |
| D02 | Room | Concurrent initialization returns one database reference. |
| D03 | Room | Same validated ID upsert works; two query memberships can reference one product. |
| D04 | Room | Refresh query A does not erase B. |
| D05 | Room | Source sorted by membership position and deterministic tie-breaker. |
| D06 | Room | Reopening on disk reads cached pages and metadata. |
| D07 | Room | Migration preserves required data and validates schema. |
| R01 | RemoteMediator | Cold empty cache + successful REFRESH populates DB. |
| R02 | RemoteMediator | Offline warm cache remains visible; refresh error is observable. |
| R03 | RemoteMediator | Append key persists and uses correct remote progress even if local count differs. |
| R04 | RemoteMediator | Terminal response updates end correctly; no repeated unnecessary API calls. |
| R05 | RemoteMediator | Failed refresh/append doesn't corrupt rows or remote keys. |
| R06 | RemoteMediator | Stale concurrent response can't incorrectly replace newer query membership. |
| R07 | RemoteMediator | Cache freshness triggers selected initialize policy; stale available data preserved. |
| U01 | Compose UI | Initial loading then successful content, valid price/image semantics. |
| U02 | Compose UI | Initial failure and retry; no false empty-results message. |
| U03 | Compose UI | Append error keeps products visible, footer retry reloads. |
| U04 | Compose UI | Search raw/effective transition does not mislabel older data. |
| U05 | Compose UI | Offline banner / freshness indication with cached rows. |
| U06 | Compose UI | Large font, TalkBack labels, missing thumbnail, long title and stable keys. |
| E01 | End-to-end | First load -> scroll several pages -> kill/reopen offline -> persisted scope accurately shown. |
| E02 | End-to-end | Slow first query -> quick second -> offline -> reconnect + refresh, no cross-query contamination. |
| E03 | API contract | Local HTTP server verifies q omitted/encoded, skip/limit, response parsing, HTTP errors. |
| E04 | Performance | Record cold/warm time-to-content, frame timings, network count and memory on defined device. |

### Example test skeletons

```kotlin
// Teaching example for the new pure mapper.
@Test
fun invalidIdIsRejected() {
    val product = Product(id = null, title = "Unknown")
    assertNull(product.toDomain())
}

@Test
fun mapperKeepsDescriptionAndRating() {
    val dto = Product(id = 42, title = "Bag",
        description = "Leather travel bag", rating = 4.5)
    val mapped = requireNotNull(dto.toDomain())
    assertEquals("Leather travel bag", mapped.description)
    assertEquals(4.5, mapped.rating)
}
```

```kotlin
// Isolated debounce policy test (not yet a ViewModel integration test).
@Test
fun debounceOnlyEmitsFinalTypingBurst() = runTest {
    val input = MutableStateFlow("")
    val seen = mutableListOf<String>()
    val job = backgroundScope.launch {
        input.debounce(500).distinctUntilChanged().collect { seen.add(it) }
    }
    runCurrent()
    input.value = "a"
    advanceTimeBy(100)
    input.value = "ab"
    advanceTimeBy(100)
    input.value = "abc"
    advanceTimeBy(499)
    runCurrent()
    assertTrue(seen.isEmpty())
    advanceTimeBy(1)
    runCurrent()
    assertEquals(listOf("abc"), seen)
    job.cancel()
}
```

This uses virtual time and assumes coroutine test APIs/operator opt-ins are available in the selected versions. For an actual ViewModel test, inject fake repository, Main test dispatcher or suitable scope, collect the paging pipeline and observe query/flow lifetime. A separate fake can signal when it has been cancelled. Unit tests alone do not prove Compose rendering or actual SQLite transaction semantics.

## 15.4 How to demonstrate the four tasks during an interview

1. Open app with network, observe an initial load with truthful loading state.
2. Scroll past the initial load; record request offsets and page counts without leaking data.
3. Type multiple characters rapidly; explain debounce, effective query and cancellation.
4. Try no-results search and a deliberately failed network request; distinguish behavior.
5. Show offline launch after cache has been populated. For current design, be transparent about first-page coverage and search limits.
6. Show mapper tests and key/cancellation tests after implementing them.
7. Walk through the diagram and describe the Room-backed proposed architecture.
8. Present a short before/after table with only changes actually implemented; do not claim target improvements shipped.

## 15.5 Before GitHub publication

- [ ] Review this handbook fully; verify technical statements reflect the code versions you actually use.
- [ ] Decide whether this study guide is public or private; publication only after user approval.
- [ ] Add the complete personal practice project, if desired, separately from this handbook; verify rights to every file.
- [ ] Check for credentials, tokens, work-related identifiers and proprietary company assets; don't publish them.
- [ ] Confirm ownership and metric attribution for personal stories; omit unverifiable details.
- [ ] Verify dependency versions, source imports and Gradle wrapper, actual build, test results and SDK requirements.
- [ ] Document current limitations versus implemented enhancements in README.
- [ ] Add architecture diagram, how to run/tests, license if appropriate and optional screenshots from the actual app.
- [ ] Audit references and update links when publishing; do not present copied external material as original.
- [ ] Commit with clear messages after review; no GitHub upload has been performed as part of this draft.

---

# Part 16 — Combined revision and mock interview

## 16.1 Seven-day high-intensity revision plan

This is a revision sprint following the original broad 8-week preparation, not a substitute for practicing concepts.

| Day | Revise | Hands-on + verbal exercise |
|---|---|---|
| 1 | Kotlin + OOP/SOLID | Explain val/var, lazy/lateinit, delegation, generics, inline/reified, equality, collections and when exhaustive; solve two array/hash questions. |
| 2 | Coroutines + Flow | Trace structured concurrency, cancellation, dispatchers, exception handling, hot/cold flows, latest/debounce; reproduce a cancellable search pipeline. |
| 3 | Android internals + architecture | Lifecycle/configuration/process death, ViewModel and saved state, Context, DI, state/effects, services/WorkManager; draw app data flow. |
| 4 | Networking + Paging | Explain all API and key semantics; write initial/append/short-page/cancellation tests; discuss retry and offset drift. |
| 5 | Room + offline | Fix mapper; design transaction and local-source-of-truth model; walk through remote keys, query scoping and migration. |
| 6 | Compose + performance + testing | Discuss loadState, keys, effects, recomposition, image caching, ANRs and jank; implement testable UI states and profile. |
| 7 | Systems + mocks + behavioral | Run mock rounds below; solve DSA live, present honest project story and define next actions. |

## 16.2 Mock round one — Kotlin and Android fundamentals (45 minutes)

| Time | Questions |
|---|---|
| 5 min | Introduce yourself; describe the product project and actual outcomes. |
| 10 min | val vs var vs immutable; lazy vs lateinit; sealed classes and exhaustive when; data class shallow copy; inline/reified. |
| 10 min | CoroutineScope, Job vs SupervisorJob, suspend vs blocking, async exception behavior, cancellation and dispatcher choices. |
| 10 min | Activity/process lifecycle, ViewModel and SavedStateHandle, lifecycle-aware Flow, Compose effects and remembered state. |
| 10 min | Implement a solution to first unique character or sliding window; explain complexity and edge cases. |

## 16.3 Mock round two — code review of the supplied app (60 minutes)

Ask and answer without code for first 5 minutes, then inspect supplied code.

1. Why use Retrofit? Walk through API → UI.
2. What is the initial request's loadSize? What happens after a short page?
3. Fix getRefreshKey/prevKey or choose explicit top-refresh; explain trade-off.
4. Why debounce, distinctUntilChanged and flatMapLatest in that order?
5. What happens after process death? Why cachedIn rather than stateIn?
6. Identify what happens when an old search is cancelled.
7. Explain what current cache actually persists; is it offline-first?
8. Spot entity mapper description and reverse image/rating bugs. Why ID 0 is risky.
9. Find the cache atomicity issue and the database singleton race.
10. Diagnose append error falling back to a first-page snapshot.
11. Explain stable keyed lazy items and what UI should do on refresh/append failure.
12. Propose highest-priority fixes first, then database-backed design.
13. Write three regression tests and one integration test aloud.
14. Explain what you would not ship and what you would cut under a deadline.

**Strong answer rubric:** correct identification, causal explanation, original code evidence, a specific safer alternative, test that fails before and passes after repair, and adoption trade-off. If unsure, say what you would inspect or test.

## 16.4 Mock round three — mobile system design (60 minutes)

Prompt: “Design a product catalogue with 100,000 products, search, infinite scroll and usable offline behavior.” The number is an interview scenario assumption, not the size of DummyJSON or of your project.

- First 5–10 min: clarify freshness, cache limits, ordering, search scope, image/data budget, device constraints and first-use offline behavior.
- Next 10 min: draw read/write paths, UDF, remote/local boundaries and define source of truth.
- Next 15 min: design network keys, pagination consistency, query-specific membership, transactional writes and eviction.
- Next 10 min: search debounce/cancellation, lifecycle/restoration, incremental UI/load states.
- Next 10 min: failures, privacy, monitoring and testing strategy.
- Last 5 min: trade-offs, migration from your actual prototype and incremental delivery.

Follow-up twists: backend only supports offset; response has duplicates; user types and clears while request in-flight; server reaches rate limit; connection is lost during local update; user has 1 GB free; image CDN fails; app killed after refresh; different sort order; older response writes late. Explain behavior, not buzzwords.

## 16.5 Mock round four — behavioral/ownership and DSA (45 minutes)

- Prepare a verified incident where you diagnosed cause and added prevention.
- Describe an architectural decision you changed after evidence/code review.
- Discuss a project where requirements were ambiguous and how you clarified success.
- Explain a performance story with measurement methodology; if you have not measured, describe the profiling plan instead.
- Solve one medium array/map/window or tree problem; test empty, duplicate, overflow (where relevant) and boundary inputs.
- Ask interviewer about team expectations, Android architecture/test maturity, release ownership and leveling.

## 16.6 Self-assessment scorecard

Score each area privately from 0 to 3: **0** cannot explain, **1** definition only, **2** explains how and a trade-off, **3** explains failure modes, test and applied example. Aim for 3 in your four project areas and core Kotlin/coroutines/architecture, not memorized definitions across everything.

| Topic | Score (0–3) | Evidence / next action |
|---|---|---|
| Kotlin type system and language | | |
| Generics, DSL/inline, initialization | | |
| Coroutine structured concurrency & cancel | | |
| Flow state, search, lifecycle | | |
| Android lifecycle and internals | | |
| MVVM/UDF/Clean/SOLID/Hilt | | |
| Compose rendering, state and effects | | |
| Networking & errors | | |
| Paging keys and refresh/prepend | | |
| Room transactions and identity | | |
| RemoteMediator, offline consistency | | |
| Testing and debugging | | |
| Performance and mobile design | | |
| DSA and problem explanation | | |
| Behavioral and verified project stories | | |

## 16.7 Rapid-fire checklist before the interview

Can you explain these aloud, without saying “because that's best practice”?

- Why viewModelScope and not GlobalScope? Why a suspend function may still block?
- Why StateFlow rather than SharedFlow for query? Why Flow rather than callback for dependent searches?
- Why cachedIn? Why debounce then distinct and not always the reverse? When does cancellation actually happen?
- Why a new PagingSource per generation? Why page load size is a hint? Why offsets drift?
- Why refresh differs from retry? Why a catch-all breaks cancellation? Why a cached Page can hide error?
- Why Room transactions and immutable identity? Why source-of-truth is different from cache fallback?
- Why per-query membership and remote keys? Why not clear the entire table after every search?
- Why Compose lifecycle-aware collection, stable keys and separate append/refresh UX?
- Why unique injected dependencies and scope? Why double-checked locking needs an inner check?
- Why actual tests and measured evidence matter more than saying “robust,” “optimized” or “production-ready”?

---

# References and verification notes

## Sources

Primary documentation and source material for further study and verification (version-specific API behavior should be checked against actual Gradle versions):

- Kotlin language: https://kotlinlang.org/docs/home.html
- Kotlin properties, including lazy and lateinit: https://kotlinlang.org/docs/properties.html and https://kotlinlang.org/docs/delegated-properties.html
- Kotlin control flow and when: https://kotlinlang.org/docs/control-flow.html
- Kotlin coroutine cancellation: https://kotlinlang.org/docs/cancellation-and-timeouts.html
- Kotlin coroutines Flow: https://kotlinlang.org/docs/flow.html
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Android lifecycle: https://developer.android.com/topic/libraries/architecture/lifecycle
- Android ViewModel saved state: https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-savedstate
- Android Paging paged data: https://developer.android.com/topic/libraries/architecture/paging/v3-paged-data
- PagingSource API reference: https://developer.android.com/reference/androidx/paging/PagingSource
- PagingConfig API reference: https://developer.android.com/reference/kotlin/androidx/paging/PagingConfig
- Paging network + database: https://developer.android.com/topic/libraries/architecture/paging/v3-network-db
- Android offline-first architecture: https://developer.android.com/topic/architecture/data-layer/offline-first
- Paging load states: https://developer.android.com/topic/libraries/architecture/paging/load-state
- Android Room: https://developer.android.com/training/data-storage/room
- Room migrations: https://developer.android.com/training/data-storage/room/migrating-db-versions
- Testing Kotlin coroutines on Android: https://developer.android.com/kotlin/coroutines/test
- Android Compose state: https://developer.android.com/develop/ui/compose/state
- Android Compose side effects: https://developer.android.com/develop/ui/compose/side-effects
- Android performance: https://developer.android.com/topic/performance
- Android Hilt: https://developer.android.com/training/dependency-injection/hilt-android
- Retrofit: https://square.github.io/retrofit/
- DummyJSON product endpoints: https://dummyjson.com/docs/products

User-provided materials: complete shared SDE-2 study discussion (all twelve parts and follow-up exchanges); ten Kotlin source files listed in Part 13. The private shared chat URL is intentionally not reproduced in this review artifact, so it will not be published accidentally. The handbook consolidates repeated subjects and paraphrases the original study conversation; it is not a literal transcript. All new project answers and refactoring suggestions are derived from static inspection of those files and general Android engineering concepts.

## Verification boundaries

- All ten files were read, including comments; commented code was distinguished from active implementation.
- The app was not compiled, installed, run or network-tested. No actual performance/coverage numbers, dependency versions, API key behavior beyond the source and documented endpoint patterns, or runtime logs were asserted.
- Code samples are interview explanations/proposals, not tested patches; package imports, experimental annotations and dependency versions may need changes.
- Some broader concepts are intentionally summarized with examples, question prompts and cross-references to avoid repeating overlapping source chapters. Review any personal story before public reuse.
- The original whiteboard performance example's ownership and measurement details are unverified; use only if it is your personal experience and you have evidence. Likewise, do not add employer project details or personal identifiers to a public repository without permission.
- This is a private draft for review. No files were uploaded to GitHub.

