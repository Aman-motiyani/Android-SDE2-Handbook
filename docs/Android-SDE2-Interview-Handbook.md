# Android SDE-2 Interview Handbook — India, 2026

**Interview preparation · December 2026 · Kotlin, Android, Jetpack Compose, Paging 3, Retrofit, Room**

This handbook consolidates the complete twelve-part interview-preparation discussion, the original preparation roadmap and its Kotlin follow-ups, and a source-code-based interview review of the product catalogue practice project. It is designed for an Android engineer moving from SDE-1 into a fresh SDE-2 role. Use the questions to practice explaining decisions out loud, not memorizing scripts. The final section uses the ten supplied Kotlin files as evidence; it deliberately separates the implementation as supplied from proposed improvements.

> **Review status:** Ready for private review. Code snippets are teaching examples, not a verified build of the supplied app. Before publishing, review personal project stories, source ownership and any identifying details. The practice project was reviewed statically from ten files; no Gradle configuration, application entry point, tests, API traffic, or runtime recordings were supplied.

## Study approach

Each core question in Chapters 1–12 includes a direct conceptual explanation: definition, purpose, internal working or execution model, practical example, trade-offs and an answer to an additional interview question. Read the complete explanation as a descriptive exam answer; practice condensing it into a concise verbal response. The chapter's deep-study section develops related mechanisms, failure scenarios, diagrams and exercises further. Chapters 13–16 apply this knowledge to the supplied practice project, interview questions and further preparation.

**Reading strategy:** For each concept, trace the runtime behavior, predict a failure, explain the trade-off and write a small test. Platform internals and library/compiler behavior may vary by actual versions; code blocks use illustrative types or placeholders where a full project would be needed, and are not a verified app build.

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

### Deep-study jump links

- [Chapter 1 — from Kotlin source to runtime behavior](#13-deep-study--from-kotlin-source-to-runtime-behavior)
- [Chapter 2 — coroutine execution, structured ownership and Flow semantics](#23-deep-study--coroutine-execution-structured-ownership-and-flow-semantics)
- [Chapter 3 — Android platform execution, lifecycles and process constraints](#31-deep-study--android-platform-execution-lifecycles-and-process-constraints)
- [Chapter 4 — architecture driven by requirements and invariants](#41-deep-study--architecture-driven-by-requirements-and-invariants)
- [Chapter 5 — solve concurrency scenarios, don't memorize operators](#51-deep-study--solve-concurrency-scenarios-dont-memorize-operators)
- [Chapter 6 — Compose runtime, View system and rendering mechanics](#61-deep-study--compose-runtime-view-system-and-rendering-mechanics)
- [Chapter 7 — trace one request and handle every failure boundary](#71-deep-study--trace-one-request-and-handle-every-failure-boundary)
- [Chapter 8 — SQLite, Room, Paging 3 and synchronization invariants](#81-deep-study--sqlite-room-paging-3-and-synchronization-invariants)
- [Chapter 9 — DI graph mechanics, meaningful tests and release ownership](#91-deep-study--di-graph-mechanics-meaningful-tests-and-release-ownership)
- [Chapter 10 — diagnose performance using measurements rather than guesses](#101-deep-study--diagnose-performance-using-measurements-rather-than-guesses)
- [Chapter 11 — complete mobile system-design walkthroughs](#113-deep-study--complete-mobile-system-design-walkthroughs)
- [Chapter 12 — algorithm patterns, interview execution and engineering stories](#123-deep-study--algorithm-patterns-interview-execution-and-engineering-stories)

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

The original discussion included overlapping Kotlin/Flow material in Parts 2 and 5, lifecycle applications in Part 3, architecture applications in Part 4 and overlapping rendering/performance in Parts 6 and 10. This handbook keeps conceptual depth in Part 2, production scenarios in Part 5, rendering-specific work in Part 6 and whole-app performance in Part 10. Part 1 covers the detailed Kotlin section that was actually discussed, rather than incorrectly treating it as missing.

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

**Concept and purpose.** A variable is a named way to refer to data. Kotlin distinguishes whether the variable itself can change and whether the object it refers to can change. A read-only property is preferable when an object's dependency or value should remain fixed; it makes code easier to reason about and reduces accidental reassignment. A mutable property is appropriate for a genuine change of state. Neither choice automatically provides thread safety.

The compiler prevents assignment to an initialized local val, but the object can still expose mutating methods. A class val can also have a computed getter, so successive reads need not return the same value. A const val must meet stricter compile-time requirements, usually a top-level or object/companion property of primitive or String type with a constant initializer. The compiler can inline it into callers. In an Android application, a Retrofit API reference is normally a val, search query changes belong in controlled observable state, and a fixed endpoint path may be a const val. A user ID is not necessarily constant across sessions.

**Why not use var everywhere?** Unnecessary mutation obscures who owns changes; prefer read-only exposure and explicit update methods. Use immutable snapshots, not just read-only references, for UI state.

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

**Concept and purpose.** Equality answers whether two values represent the same logical content; identity answers whether two references point to the exact same object. They are different because objects can be independently created yet represent the same data. On Kotlin/JVM, structural equality invokes equals with null-safe semantics. Referential equality compares object identity. Some primitive/boxed values have JVM representation nuances; never use identity as general numeric or String content comparison.

The equals/hashCode contract matters because HashMap and HashSet use hashes to locate candidates and then equality to distinguish keys. Equal instances must have equal hashes; an equal hash does not prove equality. If an object's fields used in hashCode change after insertion, the collection may look in the wrong bucket. For UI lists, two Product objects can have same ID but different title/price. Stable ID establishes item identity; structural content comparison identifies changed rendering. StateFlow suppresses equal values, so immutable state copies ensure meaningful changes are visible.

**Interview check:** Can two different products have the same hashCode? Yes, collisions are allowed; that is why hashCode alone is not reliable item identity.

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

**Concept and purpose.** Deferred initialization avoids constructing a dependency before it is needed, while explicit late assignment helps when its value is provided by a framework or setup lifecycle. lazy and lateinit solve those different problems. lazy is a delegated read-only value normally initialized and cached on first read. lateinit declares a non-null mutable reference and promises that some code will assign it before any access.

For lazy, the delegate holds an uninitialized state and invokes the initializer when getValue is requested. Subsequent reads return the stored value after successful initialization. On JVM, the default synchronization makes first access safe across threads; PUBLICATION can run competing initializers while publishing one, whereas NONE assumes caller-managed access. lateinit generally represents absent initialization internally and checks on access, not an automatic lazy computation. It cannot be used for primitive or nullable types. A Retrofit service can be lazy to avoid creating it until needed; a test repository can be lateinit because setup explicitly assigns it. Fragment binding must follow view lifecycle, so lazy bound to Fragment lifetime may keep old view after rotation/navigation.

**Interview check:** If lazy initialization fails, is failure cached forever? Not normally; later read may retry. This matters if initializer has side effects.

**Follow-ups:** `LazyThreadSafetyMode.PUBLICATION` allows competing initializations but publishes one value; `NONE` assumes safe access by the caller. If initialization throws, a `lazy` can retry on later access. `::property.isInitialized` is restricted to accessible lateinit backing fields. A `lazy` is not a substitute for DI, and a `lateinit` does not provide thread safety.

### K04. Kotlin null safety and why NPEs remain possible

`T` and `T?` distinguish non-null and nullable values. `?.` safely accesses, `?:` supplies a fallback, and `!!` asserts a value and can crash. Java platform types, reflection, initialization order, NPE assertions and framework interop can undermine guarantees. Model missing values honestly; defaulting every missing price to zero corrupts semantics.

```kotlin
val displayTitle = product.title ?: "Unnamed product"
val firstImage = product.images.firstOrNull()
```

**Concept and purpose.** Nullability distinguishes a known value from an absent value at the type-system level. Kotlin normally disallows assigning null to non-null String or passing String? to a function expecting String without checking it. This reduces runtime NullPointerExceptions compared with unrestricted nullable references, but it doesn't validate untrusted JSON, Java platform types or reflective writes.

Safe call evaluates member only when receiver isn't null. Elvis computes fallback when left is null, including an early return or throw. A not-null assertion asks compiler to accept a runtime check and throws if null; it should be reserved for a truly established invariant. Android APIs and DTOs frequently have optional fields. Product title can have placeholder text for display; price null must not silently become a real zero price, and null product ID cannot create a stable cache key. Separate raw input from validated model. Parse or reject missing required values at boundary rather than scattering !! through Compose.

**Interview check:** What does nullable type communicate to a caller? The caller must decide whether absence is legitimate, error, or fallback; the type alone doesn't choose business semantics.

**Follow-up:** Is `orEmpty()` always safe? No. It can collapse a malformed/missing body into a successfully empty result. Distinguish required from optional data at the DTO-to-domain boundary.

### K05. Smart casts, safe casts and mutability

The compiler can narrow a type after a check when it can prove the value cannot change unexpectedly. Mutable properties, open getters and captured variables may prevent smart casts. Snapshot a value in a local `val` when appropriate. `as` can throw on failure; `as?` returns null.

```kotlin
fun printLength(input: Any?) {
    if (input is String) println(input.length)
}
```

**Concept and purpose.** A smart cast is the compiler's ability to refine a value's type after a check without requiring manual unsafe conversion. It is based on control-flow analysis and requires the value to be stable enough for the compiler to prove the check remains valid. For an input Any?, an is String condition narrows it to non-null String in the matching branch.

A mutable property may change between null/type check and access, especially if another thread, custom getter or overridable property can supply a different value. The compiler rejects certain smart casts rather than assume safety. Use a local immutable snapshot: val selected = state.selectedProduct; if (selected != null) use selected. This establishes one observed reference; it does not make its contents immutable. as is a runtime cast that may throw, while as? yields null if incompatible. On Android, verifying a navigation argument or optional selection before rendering is better than forcing casts to an incorrect type.

**Interview check:** Why can if (obj.field != null) still fail to smart cast? The field may not be stable between reads; capture it or redesign the state holder.

**Follow-up:** Why not check a mutable property twice? Other code, a custom getter or concurrent access may change it between reads; choose clear ownership and avoid unsafe assumptions.

### K06. Data classes and shallow `copy()`

Data classes generate equality, hash code, string representation, component functions and `copy` based primarily on primary-constructor properties. `copy()` is shallow; nested mutable references remain shared. Properties declared only in the body are not included in generated equality.

```kotlin
data class UiState(val query: String = "", val loading: Boolean = false)
val next = UiState().copy(loading = true)
```

**Concept and purpose.** A data class is a value-oriented type intended to represent information, such as an API DTO, product, or UI snapshot. The compiler generates common operations from primary-constructor properties so developers don't manually implement repetitive equals, hashCode, toString, componentN and copy logic. This improves readable comparison and testing, but the generated semantics reflect exactly those properties.

copy constructs a new top-level object using original property values unless explicitly changed. It does not recursively clone nested list, map or object references. If a mutable product list is shared across two copies, adding an item changes both apparent snapshots. This undermines StateFlow equality and RecyclerView diffing because old and new values may already have been mutated. Model UI state with immutable fields and replace collections using new snapshots. Properties declared only in body are excluded from generated equality/hash/copy, so putting important state there can create surprising comparison behavior.

**Interview check:** Is data class automatically immutable? No. It may contain var or shared mutable collections; immutability depends on design and ownership.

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

**Concept and purpose.** A sealed hierarchy represents a limited, known family of alternatives. It is useful when values have different data: Loading has none, Success holds products, Error holds a reason. An enum represents a fixed set of instances of one type, useful for sort choices or simple statuses. A sealed interface enables different implementations and multiple interfaces; sealed class can define shared constructor or implementation. Compiler restrictions on direct subclasses close the family sufficiently for exhaustiveness checking.

A when chooses a branch for a value. When all possibilities are covered, it is exhaustive; for a closed type explicit cases are valuable because adding a new alternative exposes missing handling at compile time. A broad else can suppress that protection. The historical custom exhaustive extension forced the when into expression position on older compilers, returning receiver unchanged. It isn't special runtime functionality and modern Kotlin handles exhaustiveness for closed enums/sealed/Boolean when statements. Check the actual compiler version. Use a sealed state for load/failure/success if mutually exclusive; when content and refresh error coexist, use a composite state instead.

**Interview check:** Should every API status map directly to an enum? Only if unknown external values are handled intentionally; server may add values.

### K08. `object`, companion object and enums

`object` creates a singleton declaration, with JVM initialization semantics. `companion object` is an object associated with a class, often used for factories and constants; it is not simply Java `static`. `@JvmStatic` can expose a static bridge to Java where appropriate. Enums have known instances and can carry shared properties/behavior.

**Concept and purpose.** Kotlin object declaration creates a singleton instance for an object within its runtime/class-loader context. It is useful for stateless helpers or a small shared provider. A companion object is associated with a class and is used for constants, factories, or class-related operations without constructing a regular instance. It still is an object; Java-facing static access can be generated with interoperability annotations. An enum contains a predetermined set of named instances with common type and optional properties.

On JVM object initialization is normally done once when class initialization occurs; this is not equivalent to all application objects being eagerly created at startup. A lazy property inside a singleton can defer an expensive dependency further. A singleton holds referenced state for a potentially long lifetime, so storing Activity or user-specific state without clearing can leak or mix sessions. ProductRetrofitInstance demonstrates convenient shared API; constructor injection from a composition root gives more configurable dependencies and test substitution in larger apps.

**Interview check:** Does a Kotlin object guarantee one object across two Android processes? No, each process has separate runtime memory; do not use singleton as distributed lock or persistence.

**Follow-up:** Why not make repository an object? Test substitution, credential/account switching, dependencies and lifetime can be harder to control. A DI-scoped instance makes ownership explicit.

## 1.2 Functions, types and collections

### K09. Extension functions and static dispatch

Extensions provide member-like syntax but do not modify a class. Overload resolution uses the declared receiver type; actual member functions take precedence. Extensions are useful for mapping DTOs or UI formatting, but avoid hiding expensive work or dependencies.

```kotlin
fun ProductEntity.toDomain(): Product = Product(id = id, title = title)
```

**Concept and purpose.** Extension functions add convenient call syntax to an existing type without changing its declaration or inheriting from it. They solve the common problem of applying a reusable operation to library/API types that you cannot modify, such as mapping a Product DTO to a Room entity, formatting a string or converting a response.

The apparent receiver is passed to a regular function under compiler lowering; dispatch depends on compile-time receiver type, not actual runtime subclass. They cannot directly access a receiver's private members or add stored instance fields. An applicable real member wins over extension, and an extension may be overloaded or shadowed depending imports/scope. This makes extensions ideal for pure, visible conversions rather than secret state or hidden network I/O. If behavior truly needs subclass polymorphism, use an interface or override member; if conversion needs injected services, a mapper collaborator may be clearer.

**Interview check:** If a Dog value is stored in variable typed Animal, which Animal/Dog extension is chosen? Animal extension based on static type; a virtual member uses runtime override.

**Follow-up:** Can an extension override virtual behavior? Not in the way a member override does. A `Product.toEntity()` extension is not polymorphic and should have a clear conversion contract.

### K10. Lambda vs higher-order function

A lambda is an anonymous function value; a higher-order function accepts or returns functions. Kotlin collections, Compose callbacks, DI factories and Flow operators use these concepts. Receiver lambdas enable DSLs such as `apply`.

```kotlin
fun <T> transform(value: T, block: (T) -> T): T = block(value)
val squared = transform(5) { it * it }
```

**Concept and purpose.** A function is a reusable unit of behavior; a lambda is a function value written without a conventional named declaration. A higher-order function accepts another function or returns a function. This lets callers supply behavior while the host controls iteration, scheduling or workflow. In Compose, an onClick lambda lets row UI notify owner without importing ViewModel. Collection operators use lambdas to pass predicates or transformations.

Function types describe parameter and return types. Receiver lambdas provide this for convenient configuration DSLs. A lambda capturing local data retains access to that data; lifetime can extend beyond original call if stored. A long-lived listener capturing Activity/View can therefore leak it. Passing a lambda does not create a coroutine or background task; behavior runs according to invocation context. Inline can reduce some allocations and support nonlocal returns but may grow code size. Keep callbacks small, explicit, and release registered listeners.

**Interview check:** Why pass onSearchChanged rather than entire ViewModel to SearchField? It exposes only required action, reduces coupling and makes previews/tests easier.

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

**Concept and purpose.** Scope functions execute a block with an object in a convenient lexical scope, avoiding repeated variable names. The important distinction is how receiver appears (this or it) and what the entire expression returns (object or block result); all five do not create new object lifetime, threads or coroutine scopes.

let is useful for nullable transformation and returns computed result; run and with use receiver this and return result, with is ordinary function taking target as argument; apply configures and returns receiver, also performs observation or side action and returns receiver. For example build a Retrofit Builder with apply; derive a display label from optional title with let; trace creation with also. Choose by intended meaning, not by blindly chaining. Nested scope functions can obscure which this/it is referred and which value is returned; explicit named variables often clearer. Scope functions don't automatically synchronize calls or catch exceptions.

**Interview check:** Can also create a new result value? Its block may compute anything but expression returns original receiver, not that result.

**Follow-up:** Why `apply` rather than `also` for configuration? `this` makes member access convenient; both return the receiver, but use the one that clarifies intent. Avoid deeply nested implicit receivers.

### K12. Collections: `map`, `filter`, `flatMap`, `mapNotNull`

`map` transforms elements; `filter` retains matches; `flatMap` transforms each element into a collection then flattens; `mapNotNull` transforms and discards null results. These usually allocate result collections. `distinctBy`, `sortedBy`, `partition`, and `zip` solve deduplication, ordering, splitting and positional pairing.

```kotlin
val names = products.mapNotNull { it.title?.takeIf(String::isNotBlank) }
val allTags = products.flatMap { it.tags }
val unique = products.distinctBy { it.id }
```

**Concept and purpose.** Collection operators express transformations at a higher level than mutable iteration. map produces one transformed item per input, filter preserves only matching items, flatMap accepts a collection-producing transform per item and concatenates resulting contents, and mapNotNull combines transformation with dropping absent results. By design, the output shape differs: list of tags per product would be `List<List<String>>` with map, while flatMap gives a single list of tags.

On ordinary Kotlin collections, operations are generally eager and allocate output/intermediate collections; a pipeline processes input through each whole stage. Sequence can evaluate intermediate operations lazily until terminal consumption. Use filter for available products or map for display cards; mapNotNull is appropriate for optional thumbnails. If mapping invalid API records, dropping them changes local count but doesn't mean server pagination offset should advance by filtered count; preserve raw response progress. Choose readability and expected complexity, test empty/duplicates.

**Interview check:** What is flatMap different from Flow flatMapLatest? Collection flatMap concatenates transformed collections; Flow latest operates on asynchronous inner flows with cancellation semantics.

**Follow-up:** Should you use `distinctBy` to hide duplicate pages? It can mask a pagination bug and introduces memory/work; fix keys and consistency first. It may still be appropriate when the backend explicitly permits overlapping records.

### K13. `fold` vs `reduce`, `associateBy` vs `groupBy`

`reduce` takes the first element as the accumulator (and normally fails on an empty iterable unless using a nullable variant). `fold` takes an explicit accumulator allowing different result types. `associateBy` maps one element per key (later duplicate keys replace earlier); `groupBy` collects all values per key.

```kotlin
val total = listOf(1, 2, 3).fold(0) { acc, n -> acc + n }
val byId = products.associateBy { it.id }
val byCategory = products.groupBy { it.category }
```

**Concept and purpose.** Aggregation turns a collection of elements into a smaller representation. fold accumulates from an explicit initial value, which may have different type from elements; reduce uses first element as accumulator and combines rest, so empty collection has no implicit initial value. Use fold for numeric sums or constructing an accumulator even when list could be empty; use reduce where nonempty and same-type combination is guaranteed or use safe variants.

associateBy builds one value for a key and later entries with same key may replace earlier ones. groupBy maps each key to collection of all matching elements; groupingBy can support aggregate operations. For catalogue, associateBy stable ID provides fast lookup but hides duplicates if key invalid; groupBy category keeps all products. Use groupBy with category null explicitly if data permits; avoid key collision defaults. Time typically O(n) expected for hash grouping, additional space proportional to output; sorting and equality costs matter.

**Interview check:** Why fold(0) works on empty list but reduce doesn't? Initial accumulator explicitly defines result for no inputs.

**Follow-up:** What if two API products have a missing ID? `associateBy` can silently overwrite. Validate identity rather than defaulting to a common value.

### K14. `List`, `MutableList`, sequences, complexity

A sequence performs lazy intermediate operations and may avoid temporary collections, especially with `take` or expensive pipelines. A normal collection is often simpler and potentially faster for small data. A sequence is not necessarily asynchronous or thread-safe. A HashMap gives expected constant-time lookup under its normal hash assumptions; sorting is generally O(n log n); ArrayList positional reads are O(1), middle insert/remove O(n).

**Concept and purpose.** List represents ordered elements including duplicates; MutableList adds mutation methods. Kotlin List is read-only through that interface, not necessarily an immutable implementation. ArrayList stores elements in array-backed storage, offers constant-time indexed reads and amortized append, while middle insertion/removal shifts elements. HashMap associates values with key for expected fast lookup, Set expresses membership. Select structures based on access pattern; no universal best collection.

A Sequence describes lazy synchronous iteration, so map/filter/take can stop after enough values without creating all intermediate collections. Normal collections process eager stages and may be simpler/faster for small datasets; Sequence adds iterator overhead and is not coroutine async. Flow is intended for potentially asynchronous results and cancellation. On Android, Paging rather than holding 100k rows in a giant List avoids unnecessary load/memory. A small list of filter chips can be ordinary immutable read-only snapshot.

**Interview check:** Why may sequence be beneficial for map expensive then take(5)? It can stop processing once needed results are found; eager map may compute all elements before take.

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

**Concept and purpose.** Generics parameterize behavior by type, allowing a single reusable class or function to maintain compile-time type safety. A repository may return `Result<Product>` or `Result<User>` without casting Any. Type variance defines how relationships between type arguments affect relationships between generic types. Covariance out allows reading a subtype producer through a supertype producer; contravariance in allows a wider consumer to accept narrower values. A mutable list both produces and consumes T, so it must be invariant for type safety.

For example assigning `List<Dog>` to a read-only `List<Animal>` can be safe, whereas treating `MutableList<Dog>` as `MutableList<Animal>` would permit inserting Cat. `Result<out T>` makes Failure : `Result<Nothing>` usable as result of any success type; Nothing represents no normal value. A star projection means type unknown but safe constrained operations are allowed. On JVM generic parameters are mostly erased at runtime, so reflection/casts require care; reified in inline functions helps with certain checks but does not recover all nested generic types.

**Interview check:** Why is in used for callback `Consumer<in Product>`? A general consumer can accept Product instances; it need not produce Product values.

**Follow-up:** Why does `Failure : Result<Nothing>` fit `Result<List<Product>>`? `Nothing` is the bottom type and covariance permits the substitution; failure carries no result value.

### K16. `inline`, `noinline`, `crossinline`, `reified`

Inlining copies function/lambda code into the call site in eligible cases, reducing function-object overhead and enabling reified generic access. It can increase bytecode size. `noinline` preserves a lambda as a value for storing/passing; `crossinline` prohibits non-local returns where a lambda may run inside another context. JVM generic type erasure ordinarily prevents `T::class` or `value is T`.

```kotlin
inline fun <reified T> matches(value: Any): Boolean = value is T
inline fun execute(action: () -> Unit, noinline callback: () -> Unit) {
    action(); saveCallback(callback)
}
```

**Concept and purpose.** Higher-order functions often accept lambdas which may become callable objects and add invocation/capture cost. inline allows compiler to substitute eligible function body and lambda at call sites. It enables certain nonlocal returns and reified type parameters, and can remove overhead for simple higher-order utilities. But substitution may increase code size and affect public binary contracts; not every inline use improves performance.

noinline means a particular lambda remains a regular value that can be stored or passed where needed. crossinline prevents nonlocal return when callback may be invoked in an object/other context rather than directly within caller. A reified generic used in an inline function can access type information such as T::class or value is T at call site, where ordinary erased generic cannot. Nested generic runtime type arguments may remain unavailable. In Android, reified helpers can simplify typed serialization or navigation where contract supports; validate response schema rather than assume reification solves data validation.

**Interview check:** Can a regular function declare reified T? No; reification relies on inline call-site type availability.

**Follow-up:** Does reified eliminate type erasure for nested generic arguments? No; runtime checks cannot fully infer erased nested arguments like `List<String>` in all cases. Use serializers or type tokens when needed.

### K17. Delegation and property delegates

Interface delegation forwards behavior to a collaborator (`class Manager(logger: Logger) : Logger by logger`), favoring composition over inheritance. Property delegates (`by lazy`, `Delegates.observable`, Compose `by remember`, `StateFlow.collectAsStateWithLifecycle`) customize get/set behavior via delegate conventions. `observable` invokes callbacks on reassignment, not arbitrary mutations inside the referenced object.

**Concept and purpose.** Delegation lets an object or property forward responsibilities to another collaborator rather than inherit all behavior or write boilerplate every time. Interface delegation generates forwarding methods for an implementation supplied to a class. This supports composition and interchangeable collaborators while retaining a clear public contract. Property delegation uses operator getValue and optionally setValue (and provider conventions) to customize read/write behavior.

lazy is a delegate that initializes on first access; Delegates.observable receives assignment changes; Compose State delegates make reading .value concise via by. The by keyword itself doesn't guarantee thread safety, lifecycle awareness, or change observation: those come from delegate's actual implementation and owner. A custom Trimmed delegate can normalize search text, but normalization should be explicit if remote query meaning changes. An observable delegate may not observe nested list mutations. In Android, a screen reading collected State uses by to get current value and benefits from runtime state read tracking, not from syntax alone.

**Interview check:** Why favor interface delegation over base-class inheritance for shared behavior? Can replace collaborator independently, avoid fragile base state and multiple unrelated responsibilities.

**Follow-up:** Why is `val state by viewModel.uiState.collectAsStateWithLifecycle()` concise? It delegates access to a Compose State value; the lifecycle-aware collection and observable state determine updates, not the `by` keyword alone.

### K18. Classes, interfaces, OOP, composition and immutability

Kotlin classes/members are final by default; `open` allows inheritance, `abstract` requires implementation. Interfaces express contracts and may contain default method implementations, abstract classes can hold shared state and constructors. OOP pillars: encapsulation, abstraction, inheritance, polymorphism. Composition is often preferable to deep inheritance because collaborators can be independently replaced and tested.

**Concept and purpose.** Object-oriented design organizes data and behavior around objects. Encapsulation hides mutable representation behind operations; abstraction exposes what callers need without implementation; inheritance models substitutable is-a relationships; polymorphism allows different implementations through same contract. Kotlin classes are final by default, open/abstract/override make inheritance explicit. Interfaces express capability and can provide default functions; abstract class can own constructor and shared state but a class has one class superclass.

In Android, ProductRepository can accept ProductsAPI and ProductDao as constructor collaborators; it does not need to inherit Retrofit or Room. Composition makes test fakes and alternate data sources possible and avoids inheritance coupling. Use interface for a meaningful dependency boundary or behavior; not every helper needs one. Constructor initialization and virtual calls during base init are risky because child state may not be initialized. State should be owned and immutable where possible, rather than exposed mutable public fields.

**Interview check:** When is inheritance appropriate? When subtype truly satisfies base contract and shared invariant; otherwise use composition or delegation.

**Follow-up:** When choose inheritance? A meaningful substitutable `is-a` relationship and shared invariants. Otherwise prefer a dependency. `ProductRepository` can depend on an API interface and DAO rather than extending networking classes.

### K19. Exceptions, Java interop and `try` as expression

Kotlin does not require declaration/catching of checked exceptions in its language type system. `try` is an expression; `finally` is appropriate for cleanup. Java callers may use `@Throws` contracts. Parse and model expected failures at a boundary; don't turn programmer bugs or coroutine cancellation into silent success. `Result<T>` is a convenient failure wrapper but does not automatically know business error semantics.

**Concept and purpose.** Exceptions represent abnormal control flow that interrupts normal execution and unwinds stack until a suitable handler. Kotlin does not enforce checked exception declarations, but callers still need clear contracts for expected failures. try can produce a value, catch selects matching exception, finally performs cleanup during ordinary unwind. use closes supported closeable resources even on failure. Process termination may bypass cleanup; durable data cannot depend on finally alone.

Use typed domain outcome for expected validation/network errors when callers must branch, and reserve invariant errors or exceptions for abnormal problems. Do not catch Throwable indiscriminately or mask bugs as empty success. In coroutines, CancellationException is control signal and must propagate; runCatching catches it too, so adapt appropriately. At Java interop boundary, @Throws can declare checked exceptions for Java callers and platform null types require validation. In catalogue, missing ID should be rejected or reported explicitly, and HTTP failure not silently converted to successful empty result.

**Interview check:** Why is finally not a replacement for Room transaction? It attempts cleanup; atomic rollback protects persisted state if operations fail or process stops.

**Follow-up:** `runCatching` catches `Throwable`, including cancellation. In coroutine code preserve cancellation explicitly rather than blindly returning `Result.failure`.


## 1.3 Deep study — from Kotlin source to runtime behavior

The preceding questions are the quick-review layer. Work through the following in order, and then return to K01–K19 for recall. Examples target Kotlin/JVM as used in Android; other Kotlin backends can have different representations. Compiler-generated code below is a mental model, not guaranteed bytecode.

### K-D01. Properties, reference identity, JVM memory and initialization (K01–K03, K08)

**Why:** Kotlin makes ownership and access easier to reason about, but the compiler's read-only guarantees do not magically make objects or shared memory immutable.

A local val cannot be reassigned; a property val provides a getter and may be computed every time. A var generally provides a setter; a property may have no backing field at all. The backing field (field inside an accessor) exists where the compiler needs storage. A getter with a custom expression can return different values on consecutive reads. Objects allocated on the managed heap can be shared by references; JVM optimizations may eliminate some allocations. Primitive Kotlin Int often maps to JVM int in unboxed situations; nullable and generic positions can box it. Do not predict identity for boxed integers/strings based on caches or interning.

```kotlin
class Counter {
    var count: Int = 0
        private set
    val isEven: Boolean get() = count % 2 == 0 // computed, no stored Boolean
    fun increment() { count++ }
}
val c = Counter()
c.increment()
println(c.isEven) // false, although c is val
```

**How initialization works:** top-level non-constant properties normally initialize with their JVM file class; an object declaration is initialized on first active access to the corresponding JVM class, rather than every constructor call. A companion has an instance associated with its enclosing class; initialization ordering matters if it accesses other static/object state. JVM class initialization is coordinated by the runtime. const val is substituted at compile time in eligible callers, so changing a library constant can require recompiling clients. @JvmField exposes a field rather than an ordinary accessor; @JvmStatic generates suitable Java-facing access. They address interoperability, not performance by default.

**Lazy modes lab:**

```kotlin
class ApiHolder {
    // Default JVM behavior: one successfully initialized value safely published.
    val api by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { buildApi() }
    lateinit var testDependency: String
}
```

Conceptually, lazy stores an initialized-or-uninitialized state plus initializer. SYNCHRONIZED coordinates first access and publication, PUBLICATION permits competing initializer executions but publishes one result, NONE omits synchronization and requires safe confinement/publication. Throwing initializer can be retried; avoid observable one-time side effects in PUBLICATION. A lateinit reference uses an uninitialized sentinel (typically null representation) and getter checks rather than a nullable Kotlin type; accessing too early throws. Assigning it does not give safe thread publication.

**Android example:** singleton Retrofit or Room may be initialized lazily if expensive and not needed until a feature opens. Do not retain an Activity in its initializer. Fragment view binding has a shorter, repeatable view lifecycle; clear it after view destruction. A lazy binding tied to fragment instance may keep the old view.

**Follow-up Q&A**

- *Does val make publishing an object across threads safe?* No. Safe publication and synchronized mutation are distinct. Prefer immutable data and owner-bound state or appropriate synchronization.
- *Why not make count private var and expose a StateFlow?* A read-only Flow is a good observation boundary when asynchronous changes matter; a computed getter suffices for synchronous reads.
- *What if two threads call DatabaseProvider.getDatabase() with a missing inner check?* The lock serializes construction but both can already have read null. Recheck under the lock or let DI own the database. Volatile provides visibility, not an atomic check-create.
- *What happens when the lateinit field is accessed from Java?* Interop depends on generated accessors/field annotations; Kotlin initialization checks should not be treated as a universal Java runtime safety guarantee.

### K-D02. Equality, data classes and immutable value snapshots (K02, K06)

**Mechanism:** structural equality delegates to equals (null-safe); identity compares references. Equal hash keys must have equal hash codes. HashMap uses hash/bucket selection followed by equality, so a mutable key can become unreachable in its original bucket. Data class generated equals/hashCode/copy use primary-constructor properties. A shallow copy shares references; structural comparison of arrays is another trap (use contentEquals/contentHashCode when modeling array contents).

```kotlin
data class Cart(val ids: MutableList<Int>)
val first = Cart(mutableListOf(1))
val second = first.copy()
second.ids.add(2)
println(first.ids) // [1, 2]
println(first == second) // true; both point at the same mutable list
```

Better state model: val ids: List<Int>; update through new snapshots, e.g. old.copy(ids = old.ids + id). Ensure callers cannot mutate a shared backing list; a read-only List type alone is not deep immutability.

StateFlow suppresses equal updates. Mutating the list before copying means previous state was already changed and equality may report no change. Compose also needs an observable change (snapshot state or a newly emitted value). In a RecyclerView diff, areItemsTheSame should compare stable identity and areContentsTheSame compare meaningful rendered content. A title change must keep the same ID and signal a content difference.

**Lab:** put mutable data class Key(var id: Int) into a HashSet, change id, then test lookup. Do not rely on exact result for every hash/collision; the contract is broken. Fix by immutable keys.

**Follow-up:** *Can equals throw or be expensive?* A bad implementation can break collections and slow state comparison. Make it symmetric, consistent and focused. *Why is hashCode not a stable UI key?* Different objects can collide and mutable fields can change hashes. Validate actual identity. *How would you avoid copying an enormous list per character?* Keep immutable list ownership, separate query state, use PagingData or persistent collections if measured.

### K-D03. Type system, nullability, smart casts and Java interop (K04–K05, K07)

Kotlin has nominal types with nullability. Any is a supertype for non-null types, Any? can represent all values; Unit is a value representing no useful return, Nothing cannot produce a value (throw, never return). A nullable Nothing? has only null. This explains why throw works on the right of Elvis, and why failure in a covariant Result can have type Result<Nothing>.

A smart cast is a flow-analysis result; the compiler must know the checked value remains valid. An open/custom getter or concurrently modifiable property is not a stable observation. Avoid forcing !! to silence smart casts. A platform type from Java (shown conceptually as String!) may be used as nullable or non-null; Kotlin cannot prove the external contract. Reflective Gson deserialization may likewise produce values violating Kotlin constructor invariants, making DTO validation essential.

```kotlin
fun requiredId(dto: Product): Int =
    dto.id ?: throw IllegalArgumentException("Missing product id")

fun lengthOrZero(value: Any?): Int = (value as? String)?.length ?: 0
```

**More Kotlin features to know:** typealias does not create a distinct runtime type; @JvmInline value class ProductId(val raw: Int) gives compile-time distinction and may avoid boxing in suitable positions. Nullable, interface and generic usage may require boxing, so do not promise zero allocation. A sealed type expresses alternatives, enum instances express bounded named constants; data object supplies helpful equality/string semantics for singleton alternative. A when expression can return a value; inspect modern compiler exhaustiveness and avoid broad else for closed state.

```kotlin
@JvmInline value class ProductId(val raw: Int)
@JvmInline value class ClientId(val raw: Int)
fun selectProduct(id: ProductId) = id.raw
// selectProduct(ClientId(1)) // compile-time error
```

**Follow-up Q&A:** *Does an Elvis default validate a remote value?* No: zero may be a valid price, not an unknown price or ID. *Why use sealed Error as Result<Nothing>?* It can represent failure for any covariant success type. *When use enum instead?* Status with fixed known values and uniform metadata, especially persisted/network mapping with explicit unknown handling. *When use typealias?* Readable naming for function types, not strong identity distinction. *Why can Gson bypass initializer validation?* Reflective libraries may allocate/populate fields independently of normal Kotlin construction; validate at boundary and test your exact converter.

### K-D04. Class construction, inheritance, interfaces and extensions (K08–K09, K18)

Constructor parameters without val/var are arguments, not automatic public properties. Primary constructor initialization follows property initializers and init blocks in source order; parent initialization completes before child initialization. Calling open members in constructors is dangerous because overridden properties may be uninitialized. Kotlin final-by-default discourages fragile inheritance; an abstract class owns base state, an interface expresses behavior. Interface delegation composes existing implementations. Virtual member dispatch selects an override by runtime type; extension functions select overload by static receiver type and never alter the original class.

```kotlin
open class Animal { open fun sound() = "animal" }
class Dog : Animal() { override fun sound() = "dog" }
fun Animal.label() = "animal extension"
fun Dog.label() = "dog extension"
val a: Animal = Dog()
println(a.sound()) // dog
println(a.label()) // animal extension
```

A member with compatible signature wins over an extension. Extension properties have no own backing field; computed access is fine. Destructuring uses componentN (often data class); changing constructor order can change meaning, so avoid relying on ambiguous positional pairs. Nested class is not automatically tied to an outer instance; inner holds an outer reference and can leak a screen if retained. Anonymous object expresses one implementation; object declaration is singleton.

**Follow-up:** *Why not extend a networking base class across every repository?* Repositories need only API and policy collaborators. Composition makes dependencies replaceable. *What does LSP mean for overridden functions?* Honor input/output and behavior contract; don't narrow accepted inputs or silently change cancellation/error handling. *Can an extension introduce private state?* Not in its receiver; keep conversion pure or put state in an owned collaborator.

### K-D05. Functions, lambdas, inline and delegation (K10–K11, K16–K17)

A function type can be passed, returned and captured. A capturing lambda retains references to values (and sometimes a mutable-variable box). If a singleton stores a callback capturing Activity, it can retain the Activity regardless of Kotlin's concise syntax. Receiver function types permit implicit this; it is argument syntax, not a new class member. Named/default parameters, vararg/spread and operator conventions are compiler conveniences; vararg/spread may allocate arrays.

Inline substitution is especially helpful for small higher-order functions; it enables non-local returns from certain inline lambdas and reified type access. noinline keeps a function object; crossinline rules prevent non-local returns when invocation may cross another execution context. Inlined code can enlarge call sites, complicate binary compatibility and expose public API restrictions.

```kotlin
inline fun <T> measure(block: () -> T): T {
    val start = System.nanoTime()
    try { return block() }
    finally { println(System.nanoTime() - start) }
}
fun firstEven(numbers: List<Int>): Int? {
    numbers.forEach { if (it % 2 == 0) return it } // non-local return
    return null
}
```

Do not assume every library iteration/lambda permits non-local return; inspect actual declaration. reified enables checking/obtaining the call-site type, not recovering every nested erased type argument. An inline value class and inline function are different concepts.

**Property delegate mechanics:** compiler translates delegated access into getValue/setValue calls on delegate (simplified). Delegates.observable compares assignments, not hidden nested mutations; vetoable returns approval before assigning. Compose by syntax gets State.value through a delegate; observable behavior is supplied by State not by the keyword.

```kotlin
class Trimmed(initial: String) {
    private var stored = initial.trim()
    operator fun getValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>): String =
        stored
    operator fun setValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>, value: String) {
        stored = value.trim()
    }
}
class Filter {
    var query by Trimmed("")
}
```

**Scope function reasoning:** choose return value and receiver explicitly. Build Intent with apply, transform nullable input with let, inspect side effect with also, use run/with when computing a result. Avoid nesting and hidden side effects. Scope functions don't create coroutine scopes, synchronized regions or resource cleanup automatically (use use for closeable resources).

**Follow-up:** *Can a callback outlive the scope function?* Yes if registered/stored. *What does crossinline protect against?* Non-local return from a lambda invoked in another execution context. *Should every generic helper be inline?* No; use measured benefit or reified/non-local semantics. *How does delegation differ from inheritance?* Forwarding to a collaborator can vary independently from the class hierarchy.

### K-D06. Collection pipelines, memory complexity and variance (K12–K15)

Collection transformations normally execute eagerly in a chain, allocating intermediates. Sequence evaluates per element until terminal demand; avoids some intermediate collections but adds iterator/lambda overhead and does not become async. Flow adds suspending production/collection and cancellation. Choose according to data size and ownership.

```kotlin
val nums = listOf(1, 2, 3, 4, 5)
val eager = nums.map { print("m"+it+" "); it * 2 }
    .filter { print("f"+it+" "); it > 4 }.take(1)
// map all, then filter all; result [6]
val lazy = nums.asSequence().map { print("m"+it+" "); it * 2 }
    .filter { print("f"+it+" "); it > 4 }.take(1).toList()
// m1 f2 m2 f4 m3 f6; no need for remaining items
```

A list preserves order and duplicates, set expresses membership, map associates keys with values. LinkedHashMap preserves insertion order in ordinary JVM implementation; do not infer arbitrary HashMap iteration order. ArrayList gives cheap indexed access and amortized append; resizing copies backing storage. LinkedList node allocation/cache locality can be worse than arrays; choose API and measured use case. Hash tables need well-behaved hashes, binary search needs sorted input, sorting adds time/memory.

Use fold for an explicit initial result and possibly different accumulator type; reduce cannot handle empty input without a nullable variant. mapNotNull is useful for optional transforms but dropping malformed records can change remote pagination counts. associateBy overwrites duplicate keys; groupBy retains all grouped values; groupingBy can help accumulate without materializing lists. firstOrNull vs singleOrNull distinguish first match vs exactly one match.

```kotlin
interface Producer<out T> { fun get(): T }
interface Sink<in T> { fun put(value: T) }
fun copyAll(from: Producer<String>, to: Sink<Any>) = to.put(from.get())
val unknown: List<*> = listOf(1, "x")
val x: Any? = unknown[0]
```

Declaration-site variance protects legal substitution. A mutable container is invariant because adding a wider value into a narrower container would break its invariant. Use-site out/in projections limit read/write operations; List<*> is not List<Any> with unrestricted writes. JVM erasure makes generic type tests limited. Java wildcards/platform collections add interop nuance.

**Question:** Why is MutableList<Dog> not MutableList<Animal>? If allowed, a Cat could be written into the Dog list. **Question:** Is Sequence always faster? No: benchmark, especially for tiny lists. **Question:** How do these impact Paging? Avoid materializing all pages and preserve remote progress independently of filtered local items.

### K-D07. Exceptions, language organization and practical Kotlin design (K19)

Exceptions unwind the current call stack; finally runs during ordinary unwinding, not when a process is abruptly killed. Checked exceptions are not enforced by Kotlin, but failure contracts still matter. throw has Nothing type; try can produce a value. use closes resources and preserves a primary exception with suppressed close errors where relevant. runCatching wraps Throwable, including cancellation; don't use it blindly across a suspend boundary. Distinguish programmer errors (broken invariant) from expected validation, network and domain errors. require checks argument, check checks state; both throw, so choose whether invalid external data should instead be returned as typed failure.

```kotlin
sealed interface ParseId {
    data class Valid(val id: ProductId) : ParseId
    data object Invalid : ParseId
}
fun parseId(raw: String): ParseId =
    raw.toIntOrNull()?.takeIf { it > 0 }
        ?.let { ParseId.Valid(ProductId(it)) } ?: ParseId.Invalid
```

Visibility public/internal/protected/private: internal is module-level source visibility, not an access-control security boundary; JVM bytecode/interoperability differs. Packages organize names, not security. Kotlin annotations can target field/getter/constructor parameter; serializers/Room inspect different targets, so verify annotation use sites and generated code. Reflection can cost and interact with R8; codegen is an alternative. Learn @Throws for Java callers, SAM conversion, platform nullness annotations and overload/default parameter interoperability. Use explicit API contracts for public interfaces.

**Revision exercise:** model ProductDto (possibly nullable ID), ProductId, Product domain and sealed validation result. Implement immutable updates for a favorite list, map/search functions and tests for null, repeated ID and missing optional price. Explain how you would design Room and Retrofit boundaries without conflating their models.

**Rapid follow-ups:** (1) Why is Kotlin null safety not a runtime guarantee for external data? (2) When can a smart cast not apply? (3) What does a data class copy actually allocate? (4) Does inline remove all allocation? (5) Why is an extension not an override? (6) What does Nothing represent? (7) How would a wrong equals affect StateFlow? (8) What can mutable capture leak? (9) When would a value class be boxed? (10) Why prefer sealed errors to catch-all empty lists? Answer each with a concrete app example.

**Study references:** [Properties](https://kotlinlang.org/docs/properties.html), [Classes](https://kotlinlang.org/docs/classes.html), [Generics](https://kotlinlang.org/docs/generics.html), [Inline functions](https://kotlinlang.org/docs/inline-functions.html), [Delegated properties](https://kotlinlang.org/docs/delegated-properties.html), [Value classes](https://kotlinlang.org/docs/inline-classes.html), [Collections](https://kotlinlang.org/docs/collections-overview.html).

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

**Concept, need and internal working.** A coroutine is a lightweight unit of execution represented by a suspendable computation rather than an operating-system thread. Android's main thread must process touch input, lifecycle callbacks and UI drawing. If it performs a blocking network request, it cannot handle those other messages until the request completes. Coroutines offer a readable sequential style for asynchronous operations, while allowing waiting work to suspend without occupying a thread when the underlying operation supports suspension.

On Kotlin/JVM, the compiler translates eligible suspend code into a continuation-based state machine. At a suspension point it retains the locals and state required to resume. If the requested operation isn't ready, control returns and the dispatcher can schedule other coroutines on available threads. When the result becomes ready, the continuation resumes according to its context and execution proceeds from the next state. If the result is immediately ready, it may not suspend at all. The coroutine still executes on a real thread while running CPU instructions; suspension does not guarantee a new thread or background execution.

**Practical example:** delay(1000) can suspend and free its thread for other work; Thread.sleep(1000) blocks the current thread. A Retrofit suspend API normally waits asynchronously for HTTP. In the catalogue screen, viewModelScope owns the loading coroutine and can cancel it when the ViewModel is removed. The result updates observable UI state on the appropriate context. A suspend function performing Thread.sleep or synchronous file I/O still blocks, which is why dispatchers and main-safe data APIs matter.

**Additional interview question:** Why are coroutines called lightweight? Suspended work doesn't require a dedicated OS thread stack per coroutine. This enables many waiting operations on reused threads, but each coroutine still needs memory and scheduling, and CPU work still requires threads.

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

**Concept and purpose.** Both launch and async are coroutine builders that start a new coroutine inside a CoroutineScope. The choice is driven by whether the caller needs a value. launch returns a Job, allowing cancellation and waiting for completion with join, but no computed result. It fits actions such as saving a preference or updating UI state. async returns `Deferred<T>`, which is also a Job but contains a result or failure; await suspends until completion and returns value or throws.

Sequential suspend calls execute the first operation until completion before starting the second. This is appropriate if orders require profile.accountId. If profile and orders are independent, start both using async within coroutineScope, then await both. Assuming hypothetical independent durations of 300ms and 500ms, sequential completion is roughly 800ms plus overhead, concurrent can be around 500ms plus overhead. This is concurrency, not guaranteed simultaneous CPU use; shared server/network constraints may change timing. coroutineScope waits all children, so structured work doesn't escape scope.

A child failure other than cancellation in normal structured scope can cancel parent and siblings even before await is called. supervisorScope allows independent children to fail, but awaited mandatory failure can still make scope body fail. Handle optional failures inside their own operation using typed outcomes. async { request() }.await() immediately often adds no benefit over direct suspend request.

**Additional interview question:** What if launch completes with exception? Uncaught failure follows parent/root handling; join waits without returning a value or directly rethrowing result like await, but parent may already be cancelled. Always understand the owning scope.

**Follow-up:** What if one fails? In an ordinary structured scope sibling work is cancelled for non-cancellation failures; use supervision with explicit per-task error handling if partial success is desired. Do not create async just to call await immediately.

### C03. CoroutineScope, context, Job, Deferred and ownership

A scope supplies a CoroutineContext and a meaningful lifetime; Job tracks cancellation/completion; Deferred also returns a value. Context may contain dispatcher, Job, name and exception handler. Parent cancellation propagates down. A parent usually waits for children. Screen work belongs to `viewModelScope` or lifecycle scope, not arbitrary application-wide coroutines.

**Concept and purpose.** CoroutineScope is the lifetime owner used to launch coroutines; CoroutineContext is a keyed collection of execution-related elements, not itself a lifetime manager. A dispatcher tells where coroutine continuations are scheduled; a Job tracks active, cancelling, completed or failed work; CoroutineName helps diagnostics, and CoroutineExceptionHandler handles eligible uncaught failures. Deferred extends Job with a result available through await.

Structured concurrency creates a parent-child relationship: parent cancellation propagates to children, normal parent completion waits for its children, and a regular non-cancellation child failure generally propagates upward and cancels siblings. A SupervisorJob changes failure propagation among independent children but not parent cancellation. Context addition can replace elements with same key, so adding an unrelated Job inside launch can accidentally detach lifetime. A suspend function alone doesn't automatically create a scope; coroutineScope/withContext can establish bounded structured operations.

In Android, viewModelScope belongs to logical ViewModel and is cancelled on clear, so search/loading work can survive ordinary rotation under same owner. lifecycleScope belongs to owner lifecycle; repeatOnLifecycle cancels and restarts its child collections. Service/repository long-lived work needs its own explicitly owned scope only if intended beyond screens; persistent sync also needs durable WorkManager state rather than GlobalScope. Use cancellation and join when caller must wait for termination/cleanup.

**Additional interview question:** Why does CoroutineScope(Dispatchers.IO) inside every repository call cause problems? It may create independent Jobs unrelated to caller lifetime. Prefer suspend functions that inherit ownership or inject well-defined scope for genuine external work.

**Follow-up:** Why avoid `GlobalScope`? Unowned work can outlive screens and complicate cancellation/testing. Genuine application-wide work should have an explicitly owned application scope; persisted deferrable work should survive process restart via suitable scheduling such as WorkManager.

### C04. `withContext`, dispatchers and main-safety

`withContext` switches context for a suspending block and waits for completion; it is not fire-and-forget. `Dispatchers.Main` handles UI, `IO` is appropriate for blocking I/O, `Default` for CPU-heavy work, `Unconfined` is specialized and normally not a UI dispatcher. A Retrofit suspend API typically performs its asynchronous HTTP work without needing callers to wrap every invocation in IO; an actual blocking file read must be made main-safe at the data boundary.

```kotlin
suspend fun parseFile(file: File) = withContext(Dispatchers.IO) {
    file.readText()
}
```

**Concept and purpose.** A dispatcher is the coroutine scheduling policy that determines the execution thread or thread pool for coroutine code and its resumptions. Android restricts UI updates and input handling to main thread, so blocking I/O and CPU-heavy tasks must not occupy it. Dispatchers.Main is for UI, Main.immediate may run initial work without dispatch when already on main under suitable conditions, IO is designed for blocking I/O, Default for CPU-intensive work. Unconfined is specialized and should not be normal Android UI policy.

withContext changes context for a defined suspending block, executes it with that context, waits until it and its structured children complete, and returns the result to caller. It is not a new fire-and-forget task like launch. If a ViewModel calls a repository function from Main, repository can use withContext(IO) around synchronous file access, then caller resumes in its original context. Heavy transformation uses Default where measured; Retrofit suspend and Room suspend DAO normally provide main-safe I/O themselves and don't need extra wrapping for every call.

```kotlin
suspend fun loadFileText(file: File): String =
    withContext(Dispatchers.IO) { file.readText() }

suspend fun calculateCards(raw: List<Product>): List<ProductCard> =
    withContext(Dispatchers.Default) { raw.map(::mapCard) }
```

Main-safety means public suspend function can be safely called from main thread without blocking long work. Dispatcher selection belongs near the operation with knowledge of actual workload. On JVM IO and Default can share scheduler resources; do not rely on one coroutine per thread or exact thread pool size. Inject dispatchers where test control is necessary.

**Additional interview question:** Why not run every coroutine inside IO? CPU-bound tasks compete for workers, UI must stay on main, and extra dispatch can be wasteful. Choose based on actual kind of work.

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

**Concept and purpose.** Cancellation allows work that is no longer relevant to stop, freeing resources and preventing obsolete results. It is cooperative: calling Job.cancel requests cancellation, and cancellable suspend functions detect it and throw CancellationException. A running tight CPU loop or blocking legacy function may ignore cancellation until it reaches a check or supported interruptible boundary. Cancel is not equivalent to instantly killing a thread.

Use isActive for loop condition, ensureActive to throw if cancelled, and yield where appropriate to give other work scheduling opportunity and check cancellation. Choose checkpoint frequency based on cost. finally is where synchronous cleanup belongs; if cleanup must suspend, use a narrow bounded NonCancellable region only for essential cleanup. cancelAndJoin requests and waits for completion. withTimeout cancels its scoped block upon deadline; withTimeoutOrNull returns null for its own timeout. Neither reverses remote writes already accepted.

In search, new accepted query cancels previous inner flow. Retrofit coroutine support normally cancels underlying request. Still, a committed database write or external callback may already occur; query/generation ownership and transaction policy must protect stale writes. A real-time voice session should stop recorder/playback/listener according to intended cancellation and resource lifetime.

**Additional interview question:** Why can a cancelled coroutine still execute finally? Cancellation unwinds execution through cleanup like ordinary exception flow; don't use cleanup to continue obsolete business work.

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

**Concept and purpose.** Exception handling in coroutines depends on structured hierarchy rather than merely where try/catch surrounds launch. coroutineScope is a suspend function that creates a child scope, waits for work, and fails if its body or ordinary child fails with a non-cancellation exception. Other children are cancelled because the operation is considered one logical unit. This is useful where all results are required, such as profile and permissions for secure dashboard.

supervisorScope creates supervision, meaning one child failure does not automatically cancel sibling children. That fits independently useful sections, such as optional recommendations. However exceptions are still real failures: launch must handle expected exceptions, async stores result/failure and await throws, and if supervisorScope body throws all children are cancelled. CoroutineExceptionHandler is a last-resort observer at appropriate uncaught root/supervised launch boundaries, not a general replacement for try/catch or a mechanism to resume a failed job. Parent cancellation always propagates downward even under supervision.

Suppose profile succeeds but offers fails. If full screen requires both, coroutineScope failure is reasonable; if offers optional, wrap its specific failure as Section.Failed while keeping profile content. Don't swallow CancellationException or unknown bugs. An outer try/catch around launch call only catches immediate construction-time problems, not asynchronously thrown inside launched body.

**Additional interview question:** Why is ViewModelScope often supervised? Independent child tasks should not automatically kill unrelated screen work, but each expected failure still needs to become appropriate state.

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

**Concept and purpose.** CancellationException represents normal cooperative termination of coroutine work and should remain distinct from network or business failure. It inherits from an exception type caught by broad catch blocks. Therefore code such as catch(Exception) in a suspend PagingSource can catch cancellation and incorrectly map it to cached data or display an error, even though its query no longer owns the screen. Swallowing it does not reliably make cancelled context active again; further cancellable suspension may fail, while non-suspending side effects can still run.

Handle cancellation first and rethrow it, then classify expected IOException, HTTP, decoding or domain errors according to contract. Avoid catch Throwable or runCatching around suspending work without cancellation policy, because runCatching also catches cancellation. For Flow catch, use its upstream/cancellation transparency semantics and still avoid treating cancellation as failure. Do cleanup in finally separately. In provided ProductsPagingSource, catch-all fallback conflates obsolete request with offline failure; improvement should preserve cancellation and narrow fallback.

**Additional interview question:** If cancellation is propagated, can stale DB writes still happen? Yes, if prior write committed or old generation ignores cancellation. Guard writes with query/owner/revision and use transactions; cancellation is one layer of protection.

**Follow-up:** Why is this relevant to the supplied paging project? `ProductsPagingSource.load()` catches every Exception and calls `getCachedDataOrError`; distinguish cancellation, I/O failures, HTTP errors and programming/mapping errors.

## 2.2 Streams, state and operators

### C08. What is Flow? Hot vs cold

Flow is an asynchronous stream abstraction. A flow built with `flow { ... }` is normally cold: upstream runs upon collection and separate collectors can repeat work. SharedFlow and StateFlow are hot; they have their own existence/lifetime independent of a particular collector, with configurable sharing lifetime when produced by sharing operators.

**Concept and purpose.** `Flow<T>` is a coroutine-based stream of zero or more values over time, produced and collected using suspending operations. It is useful when UI needs ongoing data updates, such as Room queries, input text, connectivity or search results, instead of one immediate return. A flow builder is cold: declaring it doesn't run producer; each collection normally executes its upstream separately. emit can suspend, allowing backpressure and sequential downstream handling unless operators introduce concurrency.

Hot streams such as StateFlow and SharedFlow exist independently of a particular collector, expose values according to replay/state policy, and can have many observers. An upstream cold stream can be shared using stateIn/shareIn in explicitly owned scope. Hot does not automatically mean always network active: sharing starts/stops according to policy. StateFlow stores latest; SharedFlow broadcasts; no durable history unless defined elsewhere. Use cold API/repository flow when work should be demand-driven and hot UI state when several consumers need one latest representation.

**Practical example:** a repository flow { emit(api.getProducts()) } can make two requests if two collectors subscribe. Share intentionally in ViewModel when appropriate, or use Paging cachedIn for paging generations. A Room observe query is cold but backed by durable database; each collection can observe invalidation.

**Additional interview question:** Does collecting Flow block the main thread? Collection suspends when appropriate, but CPU/blocking code in producer or collector still executes on its configured context; main-safety is required.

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

**Concept and purpose.** These are distinct communication primitives, not interchangeable "observable" containers. StateFlow is hot read-only current-state abstraction with an initial value, exposes .value and conflates equal values; useful for UI state/query. Slow collectors may skip intermediate values. SharedFlow is hot broadcast with configurable replay, buffer and overflow, useful for transient broadcast notifications or shared stream when every active observer needs emission. With replay zero and no subscribers, it does not retain ordinary past events.

Channel represents point-to-point send/receive with capacity, close and cancellation semantics; multiple receivers generally compete for elements rather than all observing every element. It suits work handoff/producer-consumer where appropriate, not durable event storage. LiveData is lifecycle-aware observable holder, common in legacy Views; observer only active according to lifecycle, has setValue/postValue semantics. Flow integration offers richer coroutine operators and explicit sharing, but lifecycle collection still must be chosen properly.

In Android, current search query and loading state belong in StateFlow, transient snackbar could be SharedFlow under accepted loss policy, buffered work could use Channel with ownership/capacity policy; important payment/navigation/send record needing survival should live in durable or acknowledged state instead. Compose uses collectAsStateWithLifecycle for ordinary screen state.

**Additional interview question:** If StateFlow emits same data class value, will every collector be notified? Equality conflation may suppress it; mutation of shared object may hide changes. Use immutable snapshots.

**Follow-up:** Can SharedFlow replace every UI event? No. For navigation, payments or errors, decide whether the event must be acknowledged or restored, and consider UI handling and durable state. `LiveData` is still relevant in legacy Android; use Flow where its semantics and operators fit.

### C10. `stateIn`, `shareIn`, `SharingStarted`

`stateIn` shares upstream and provides a current state with an initial value. `shareIn` shares upstream with configurable replay. `Eagerly` starts immediately, `Lazily` starts on first subscriber, and `WhileSubscribed` responds to subscriber lifetime and configured timeout/replay expiration. Neither magically makes work survive the process.

```kotlin
val uiState = repository.observeProducts()
    .map { ProductsUiState(items = it) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductsUiState())
```

**Concept and purpose.** stateIn and shareIn convert a cold upstream into a shared hot stream in an explicitly provided CoroutineScope. Without sharing, three collectors of the same cold API flow may each perform work. stateIn returns StateFlow with current value (initial state for common overload), while shareIn returns SharedFlow configured with replay. They differ by state requirement, not merely syntax.

SharingStarted.Eagerly starts upstream immediately in given scope; Lazily begins on first subscriber and then normally stays active while scope lives; WhileSubscribed starts when subscriber count becomes positive and can stop after configured timeout when all leave, with optional replay expiration. This allows a configuration-change collector gap without immediate costly restart if timeout chosen. Scope cancellation stops sharing, irrespective of current subscribers. Error/completion upstream must be modeled or handled before sharing as appropriate; SharedFlow doesn't normally complete collector when upstream finishes.

For example repository.observeProducts can map to immutable UI state and stateIn(viewModelScope, WhileSubscribed(...), initialState). A lifecycle-aware collector will resume and receive latest. For PagingData use cachedIn(viewModelScope), designed to share Paging generations/events; stateIn isn't equivalent to page cache. Test WhileSubscribed with active collector.

**Additional interview question:** What happens if Eagerly used in ViewModel before screen collects? Work can start even if no subscriber needs it; sometimes intended, sometimes wasteful.

**Follow-up:** Why might a `stateIn(WhileSubscribed)` test see only the initial value? Upstream may not start until a collector exists. Use a background test collector if needed.

### C11. `map`, `filter`, `combine` vs `zip`

`map` changes values, `filter` retains matches. `combine` derives a value from latest values after all inputs emitted at least once and reacts to changes of either; `zip` pairs corresponding values. Use `combine` for independent query/filter/current-user state, not for positional event pairing.

```kotlin
combine(query, category) { q, c -> SearchKey(q.trim(), c) }
```

**Concept and purpose.** Flow operators form a transformation pipeline. map transforms each emission; filter allows only matching emissions. Both operate sequentially on the stream in ordinary collection and can invoke suspend transformations where operator supports. combine and zip solve how to work with multiple streams, but have different synchronization semantics.

combine waits until every input emitted at least once, then computes new output with each source's latest values whenever relevant updates occur. Use for selected category, query and sort, because UI requires newest combination. zip pairs first with first, second with second, and so on; if one source finishes or has fewer values, only matched pairs can be emitted. It is suited to corresponding ordered events, not current independent UI settings. If raw query emits s, shoe and sort emits price once, combine can produce latest shoe/price; zip may produce only first pair and wait for next sort.

StateFlow initial values make current inputs available to combine. Do query normalization and distinct when meaningful, then flatMapLatest to execute resulting key. Avoid independent mutable variables updated by separate collectors if fields need consistent combination.

**Additional interview question:** Why might combine not emit even though query changed? The other stream has not yet emitted its first value, so no complete latest pair exists.

**Follow-up:** If one input has never emitted, why no result? `combine` needs latest values from each. StateFlow initial values often solve that requirement.

### C12. `flatMapLatest`, `flatMapConcat`, `flatMapMerge`

- `flatMapLatest`: replaces previous inner flow when a newer input arrives (search).
- `flatMapConcat`: runs inner flows sequentially (ordering matters).
- `flatMapMerge`: concurrently collects multiple inner flows within configured limits (independent work).

**Concept and purpose.** When transforming an upstream value into another Flow, ordinary map produces `Flow<Flow<T>>` and does not automatically collect inner streams. Flattening operators choose how to collect those inner asynchronous operations. flatMapConcat collects inner flow completely, then moves to next, preserving order but blocking later inputs behind long-running work. flatMapMerge can collect multiple inner flows concurrently (with concurrency policy), so completion order can differ. flatMapLatest cancels prior inner collection when a new upstream value arrives and starts latest, matching interactive searches.

Imagine query phone arrives and network takes 1000ms; query case arrives 200ms later and takes 100ms. Merge may render case first, then phone late. Concat may wait behind phone and make case slow, especially if inner never completes. Latest cancels old query collection, reducing unnecessary work; cancellation still relies on cooperation and does not undo external side effects. For repeated independently requested downloads, merge with bound may be appropriate; for ordered write commands, concat or durable queue with explicit semantics; never latest for required operation that must finish.

**Additional interview question:** How does collectLatest differ? It cancels previous collector action on new value; flatMapLatest cancels the previous inner flow, including producer when cooperative.

**Follow-up:** Why not merge search results? Old query responses could arrive after new results. Use latest semantics and scope cache writes/state by query and generation. Avoid cancellation of operations that must be durably completed.

### C13. `debounce`, `distinctUntilChanged`, `collectLatest`

`debounce` waits for a quiet period, `distinctUntilChanged` suppresses equivalent consecutive values, `collectLatest` cancels the previous collector action when a new value arrives. `collect` processes emissions sequentially unless other operators introduce concurrency. Normalize query before deduplication so whitespace-only changes don't trigger new requests.

```kotlin
query.map(String::trim)
    .debounce(300)
    .distinctUntilChanged()
    .flatMapLatest { repository.search(it) }
```

**Concept and purpose.** Debounce suppresses intermediate values that are followed by newer values within a specified quiet interval. It is useful for input-driven operations because calling backend for every typed character wastes bandwidth and can produce stale results. distinctUntilChanged suppresses consecutive equal values, preventing duplicate work when effective query hasn't changed. collectLatest runs latest collector action and cancels previous action when another value arrives.

For a 500ms debounce with s at t=0, sh at t=100, shoe at t=200, effective shoe emits around t=700 if no later input. Consumer query input should update UI immediately; only expensive search is delayed. Normalize whitespace before distinct check if contract permits; applying distinct before debounce prevents equal effective values from resetting timer. With debounce before flatMapLatest, previous query remains active during quiet wait; if immediate cancellation desired, switch latest first and delay within new inner flow. Initial blank query may also be delayed unless duration conditional or separately handled.

**Additional interview question:** Is debounce same as throttle? No. Debounce waits for quiet; throttle restricts frequency according to leading/trailing policy. For continuously moving location, debounce can suppress too many updates.

**Follow-up:** With debounce applied before `flatMapLatest`, an older search remains active until the debounced value emits. Decide whether the UI should label results with the executed query or cancel immediately on raw input and delay inside a new generation.

### C14. `buffer`, `conflate`, backpressure and loss

`buffer` allows stages to overlap using a channel; `conflate` permits a slow collector to skip intermediate values; `collectLatest` cancels previous action. The correct choice depends on whether every event is important. Conflation is fine for latest scroll/sensor info, unsafe for a durable order submission stream that must process each event.

**Concept and purpose.** Backpressure describes what happens when a producer creates values faster than consumer can process them. Ordinary cold Flow sequential emission may suspend until downstream handles item, limiting queue growth. buffer allows producer and consumer to overlap by placing a channel between stages with capacity/overflow policy. It can improve throughput but consumes memory and may delay backpressure.

conflate keeps latest pending value for a slow collector, dropping intermediate values; useful if only newest scroll position or connection state matters. collectLatest cancels prior processing when new emission arrives, rather than merely dropping queued data. Buffer overflow may suspend producer or drop based on configured policy; choose deliberately. Example producer emits 1,2,3 quickly, consumer slow. Without buffer all processed serially. With buffer upstream can queue 2,3. With conflate consumer may see 1 then 3. With collectLatest processing 1 or 2 may be cancelled before completion. Exact timing depends on scheduler.

Do not conflate or drop critical recorded operations such as order submission, message send or sync events that must all be processed; durable queue/ack policy needed. For streaming audio, define ordering and capacity carefully.

**Additional interview question:** Can a huge buffer improve every problem? No; it can hide slow consumer, grow memory and increase latency. Measure and bound capacity.

### C15. `flowOn` vs `withContext`, `onEach`, `onStart`, `catch`, `retry`

`flowOn` affects upstream flow context; collection is in the collector's context. `withContext` changes a specific suspending block. `onStart` can emit loading, `onEach` adds side effects, `catch` handles upstream exceptions under Flow transparency rules, `retry` can re-collect upstream on a qualifying failure. Do not broadly catch and emit empty results for errors; retry only transient failures with bounded exponential backoff/jitter, when the operation is safe to repeat.

**Concept and purpose.** Flow context preservation means producer and operators shouldn't arbitrarily emit values from mismatched coroutine contexts. flowOn changes the execution context of upstream operators before it; downstream collector remains in its own scope context. withContext changes context for one suspending block and returns result, not for all flow stages. If flow builder needs concurrent emission from multiple producers, channelFlow is an appropriate abstraction rather than calling emit from arbitrary launched coroutine.

onStart performs work before upstream starts, onEach observes each value (side effects run in collection chain), catch handles upstream exceptions but not downstream collector exceptions and respects cancellation transparency, retry/retryWhen can re-collect eligible upstream after failure. Recollection may repeat earlier values/network side effects, so retries must be bounded and safe. A common pattern emits loading, runs API and maps success/error for a single query. Putting catch inside flatMapLatest inner flow allows later query to continue after failure; outer catch may terminate whole upstream.

**Additional interview question:** If map-heavy transformation placed before flowOn(Default), where does it execute? Upstream context configured by flowOn; map placed after flowOn runs in downstream context. Choose based on main-safety and CPU cost.

### C16. Lifecycle-aware collection

`repeatOnLifecycle(STARTED)` launches collection while active, cancels it below that state, and restarts as appropriate. Older `launchWhenStarted` suspension behavior can leave upstream work alive. In Compose, `collectAsStateWithLifecycle` is recommended for UI StateFlow. Do not assume every stream should be started/terminated at the same lifecycle.

```kotlin
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collect(::render)
    }
}
```

**Concept and purpose.** Android screens can stop being visible without being completely destroyed and may recreate views during navigation or rotation. Collecting UI-facing streams indefinitely can waste network resources or try to access a destroyed binding. repeatOnLifecycle launches collection when lifecycle at least target state (commonly STARTED), cancels child block below that and restarts when active again. This is stronger than simply pausing processing while upstream keeps operating.

For a Fragment, viewLifecycleOwner must be used for view-related state because Fragment may outlive its view. Multiple flows inside repeat block usually need independent launch children, since collect can run until cancellation. In Compose, collectAsStateWithLifecycle observes ordinary UI state under lifecycle and supplies State for rendering; collectAsState is composition-tied without same lifecycle gating. Pager uses its own compose integration. Lifecycle collection cancellation doesn't necessarily stop upstream shared in ViewModel scope; SharingStarted policy determines that.

**Additional interview question:** Does rotation cancel viewModelScope? Normally not when same logical owner retains ViewModel; Activity/View composition collection restarts, which is why cached/shared data is useful. Process death loses in-memory scope.

**Follow-up:** Does collecting from a Fragment's lifecycle scope protect a destroyed binding? No—the Fragment may outlive its View. Use viewLifecycleOwner for view-related work.

### C17. `callbackFlow`, Channel and resource cleanup

`callbackFlow` bridges callback APIs into a Flow with `trySend` and cleanup in `awaitClose`. Register/unregister with the correct API/thread and handle send failures when required. Channel capacity/overflow behavior must suit its semantics. A callback not unregistered can leak references and run after navigation.

**Concept and purpose.** Many Android APIs use callback registration rather than suspend/Flow (location, sensor, connectivity, WebSocket events). callbackFlow adapts callbacks into a cold Flow with a channel-backed producer. On collection register listener, use trySend/send according to callback semantics, and call awaitClose to unregister or release resource when consumer cancels or flow closes. Registration/removal must obey external thread-safety and lifecycle rules. trySend returns result, so failure/overflow must be handled according to data importance; it does not guarantee every event accepted.

```kotlin
fun observeConnection(): Flow<Boolean> = callbackFlow {
    val listener = ConnectionListener { online -> trySend(online) }
    connectivity.register(listener)
    awaitClose { connectivity.unregister(listener) }
}
```

This is illustrative callback contract. Repeated collections may register multiple listeners unless shared. Channel provides send/receive and buffering; callbackFlow packages callback registration/cleanup into flow. For one-shot callback suspendCancellableCoroutine can be better than stream, with safe one-resume, listener unregistration and cancellation race handling.

**Additional interview question:** What happens if awaitClose is omitted while listener remains registered? Callback can retain screen, leak resource or emit after collection; callbackFlow has checks for misuse. Make cleanup explicit.

### C18. Race conditions, atomic updates, Mutex vs synchronized

A race occurs when correctness depends on interleaving. `MutableStateFlow.update` atomically updates a value, but a multi-step check-then-act across a database or server still requires a suitable transaction/synchronization. Mutex suspends waiting coroutines rather than blocking a thread; JVM synchronization locks a thread and must not contain arbitrary suspension. Mutex is process-local, not a distributed lock.

```kotlin
private val mutex = Mutex()
suspend fun reserveLocal(): Boolean = mutex.withLock {
    if (remaining == 0) false else { remaining--; true }
}
```

**Concept and purpose.** A race condition occurs when correct result depends on execution order of concurrent operations. A read-modify-write count++ is not atomic: two threads can read 0, each compute 1, both write 1, losing an increment. Volatile improves visibility but doesn't make compound operations atomic. AtomicInteger and MutableStateFlow.update coordinate a single value; transform may re-run, so must be pure. If several related fields must update together, use one immutable snapshot or appropriate lock/transaction.

Mutex is coroutine-aware mutual exclusion: a waiting coroutine can suspend rather than block a JVM thread. Use withLock for bounded critical sections and avoid reentrant acquisition; JVM synchronized uses thread monitor, suited to short non-suspending critical sections. Don't hold a monitor across arbitrary suspension. Thread confinement / serial command handling and immutable messages are alternatives. A DB transaction is needed for atomic persistent rows; a server transaction/constraint for cross-device invariants.

In Android, two repository calls refreshing same unfiltered cache can race even with cancellation. Protect clear/insert atomically, define stale response ownership. For token refresh, Mutex ensures one critical region but recheck token inside so waiters do not each refresh. Do not use lock as substitute for idempotent remote writes.

**Additional interview question:** Why limitedParallelism(1) isn't automatically a mutex across suspending operations? A coroutine may suspend and another run before it resumes; logical transaction can still interleave.

**Follow-up:** Why does a Mutex not prevent double booking across devices? Only callers sharing that lock in the same process are coordinated. Server transaction/unique constraint/conditional update is authoritative.

### C19. Practical SDE-2 Flow design checklist

Start from source → normalize/validate → deduplicate → define concurrency/cancellation semantics → map states/errors → share if justified → collect lifecycle-aware. Separate durable state from transient actions. Clarify whether a source starts eagerly, while collected, or survives screens. Explain why your reuse boundary exists rather than saying “StateFlow is hot.”

**Concept and purpose.** Designing a Flow pipeline requires understanding what values mean, who owns production, and which values may safely be delayed, lost or replayed. SDE-2 answers should explain semantics before operators. First decide source type (cold request, observed Room data, current StateFlow, callback stream), identify raw input and canonical key, normalize only per contract and decide duplicate policy. Then select flattening, buffering, debounce and cancellation based on whether latest, ordered or all values matter.

Model loading, content, empty, stale and error without conflating them. Handle recoverable failure at appropriate inner/data boundary, preserve cancellation, and scope cache mutations. Share only when multiple collectors should share upstream; use correct lifetime and sharing policy. Collect in lifecycle owner and use durable storage for data/important events through process loss. Test time, cancellation, errors, multiple collectors and restored state.

For catalogue: uiState.map(query), trim if permitted, debounce just expensive requests, dedup accepted query, flatMapLatest to repository Pager, cachedIn(viewModelScope), collectAsLazyPagingItems. Raw query state may precede effective query; old results need clear UX. Room subscription and operation metadata should not be arbitrated from UI.

**Additional interview question:** How do you know a Flow design is good? Show what happens on slow consumer, new query, failure, cancelled screen, rotation/process death and duplicate inputs. Explain tests, not only operator names.


## 2.3 Deep study — coroutine execution, structured ownership and Flow semantics

### C-D01. What the compiler does to a suspend function (C01)

A suspension point is a place where execution can return to its caller without having completed. Kotlin's JVM compiler typically lowers suspend code to continuation-passing style and a state machine when needed. Conceptually, a Continuation carries context and a resumeWith(result) callback. The compiler adds a continuation argument, stores a label and locals needed after suspension, calls the next suspend operation, and either continues if the result is immediately ready or returns a suspension sentinel. When resumed, the label selects the next state. It is not equivalent to saving a separate OS-thread stack for every coroutine; locals needed across suspension are retained in a continuation object, subject to optimization. The exact generated bytecode is not a public contract.

```kotlin
suspend fun loadSummary(id: Int): String {
    val product = api.getProduct(id)   // possible suspension
    val rating = api.getRating(id)     // possible suspension
    return product.title + ": " + rating
}
```

Conceptual states: 0 calls getProduct; if it suspends, preserve id and continuation state. State 1 receives the result, keeps the needed product/title and starts getRating. State 2 receives rating and returns combined String to caller. If either completes synchronously, no actual suspension at that point is required. Result can transport exceptions. A dispatcher interception decides how resumption is scheduled. Suspend functions may call other suspend functions; ordinary code needs a coroutine/other suitable suspend entry point.

Compare blocking vs nonblocking: Thread.sleep holds the thread doing no useful work. delay schedules resumption and, if it actually suspends, frees that thread for other tasks. A suspend fun { Thread.sleep(500) } still blocks. A Retrofit suspend service normally bridges asynchronous OkHttp, not a guaranteed background dispatcher for your subsequent CPU-heavy mapping. Main-safety is an implementation contract.

```kotlin
fun main() = runBlocking {
    launch {
        print("A ")
        delay(30)
        print("C ")
    }
    print("B ")
}
// Expected B A C with this runBlocking event loop and ordinary launch;
// do not infer scheduling order across different dispatchers.
```

**Follow-ups:** Why does suspend not imply new thread? The compiler provides suspension, context/dispatcher determines execution. Why can many coroutines fit on few threads? Most waiting coroutines are not actively occupying a thread; actual CPU work still uses threads and memory. Can a suspended coroutine retain a large object? Yes, if needed across suspension. How inspect actual output? Kotlin bytecode/decompile in IDE and trace thread names; never rely on compiler-private fields.

### C-D02. Context, dispatchers, Job tree, starts and ownership (C02–C04)

Think of CoroutineContext as a keyed combination of elements (Job, dispatcher, name, exception handler and possibly thread context); plus replaces equal keys. Each structured launch/async normally creates a child Job linked to the parent. CoroutineScope is an owner with context; suspending calls do not inherently create a new scope. coroutineScope creates a scoped child tree and returns only when its children finish. Do not supply a new arbitrary Job to launch to detach a child accidentally.

Main is Android UI dispatch; Main.immediate may begin without redispatch when already on Main and appropriate; avoid inferring ordering if mixing immediate and normally queued work. Default is designed for CPU parallelism, IO for blocking I/O; on JVM IO and Default share underlying scheduler resources and IO permits more blocking parallelism. Their exact number of workers depends on configuration/version, not "one thread per coroutine." limitedParallelism can constrain simultaneous execution in a dispatcher view; it does not serialize an entire suspending transaction.

| Concept | Returns / behavior | Use |
|---|---|---|
| launch | Job; join waits completion | work without a returned value |
| async | Deferred<T>; await gets value or throws | independent concurrent computations |
| withContext | result after scoped work | switch context / structured call |
| coroutineScope | result after children complete | parallel dependent group |
| supervisorScope | result; child failure isolated from siblings | independent result groups |
| runBlocking | blocks caller thread until complete | JVM entry point/test boundary; not main-thread Android UI |

CoroutineStart.DEFAULT schedules normal start, LAZY waits for explicit start/join/await, ATOMIC and UNDISPATCHED have specialized cancellation/start behavior; UNDISPATCHED runs initial segment until first suspension on current thread, not necessarily the final segment. Don't choose them just to enforce fragile ordering. A lazy child left unstarted can prevent its scope from completing.

```kotlin
suspend fun loadCards(): Pair<Profile, List<Card>> = coroutineScope {
    val profile = async { api.profile() }
    val cards = async { api.cards() }
    profile.await() to cards.await()
}
```

Timeline (illustrative): profile 300 ms, cards 500 ms, concurrent elapsed around 500 ms plus overhead if independent and both start; sequential around 800 ms. These are hypothetical, not benchmark measurements. If cards require profile.accountId, launch only after the dependency is known. async followed immediately by await often gains nothing.

**Android lifecycle:** ViewModel scope is owned by the store owner; view scope stops on view destruction, lifecycle repeat collection stops below active state. App-scope work needs meaningful owner and explicit cancellation; persistent guaranteed-attempt work uses WorkManager with durable state. Do not use GlobalScope to fix lost operations.

**Follow-ups:** Is Job.join the same as await? join waits completion without returning child value; await propagates failure/result (caller can also be cancelled). Why use injected dispatchers? main-safety and deterministic scheduling tests. When would IO be wrong? CPU-intensive work or async API unnecessarily wrapped/extra context switches. What if you replace the Job in launch? You can break hierarchy and cancellation.

### C-D03. Exceptions, cancellation, timeouts and cleanup (C05–C07)

Understand the tree, not just try/catch. Cancelling parent requests cancellation of all children. Child CancellationException is normally considered cancellation, not failure of parent. A regular child's non-cancellation failure cancels parent/siblings; the parent propagates according to hierarchy even if the failed Deferred hasn't been awaited. SupervisorJob isolates child failure propagation upward, but uncaught launch errors must still be handled; supervisorScope itself failing cancels its children. CoroutineExceptionHandler observes eligible uncaught exceptions at boundaries and does not rescue already-failed coroutines; async stores result/failure to await, not a generic boundary handler.

```kotlin
suspend fun partialDashboard(): Dashboard = supervisorScope {
    val profile = async { api.profile() }
    val offers = async {
        try {
            api.offers()
        } catch (e: IOException) {
            emptyList<Offer>() // only if representing unavailable is explicitly allowed
        }
    }
    Dashboard(profile.await(), offers.await())
}
```

If profile.await throws in the supervisorScope body, the body fails and remaining tasks are cancelled; optional failures should be represented explicitly rather than an ambiguous empty success. A try/catch around the launch call does not catch asynchronous failures inside it. Catch known expected errors inside the owning coroutine or around a suspending structured scope.

```kotlin
suspend fun loadWithDeadline(): Product? = withTimeoutOrNull(2_000) {
    api.product()
}
```

Timeout is cancellation of the timed block; a remote request may have committed before client observes timeout. withTimeout cancellation may occur near a successful return; ensure acquired resources are owned/closed even on cancellation. For optional UI data, local timeout may produce a clearly represented unavailable state. Do not turn arbitrary CancellationException into ordinary failure.

**Cooperative CPU lab:**

```kotlin
suspend fun computeRows(rows: List<Row>) = withContext(Dispatchers.Default) {
    val result = ArrayList<Summary>(rows.size)
    for ((index, row) in rows.withIndex()) {
        if (index % 64 == 0) ensureActive()
        result += summarize(row)
    }
    result
}
```

Choose cancellation checkpoint based on cost; yield only when beneficial. runInterruptible can bridge some interruptible blocking JVM operations, not all I/O. A narrow finally can close resource synchronously; suspending cleanup may use NonCancellable only for bounded necessary cleanup, not to continue obsolete work. cancelAndJoin waits for termination; cancel alone returns after request.

**Predict:** child A suspends in delay, child B throws IOException in coroutineScope. A receives cancellation, runs finally, then outer caller can catch scope failure. If B merely cancels itself, A normally continues. If B fails in supervisorScope, A can continue provided the body handles failure. **Follow-ups:** why rethrow cancellation in PagingSource? Prevent obsolete cache fallback. Can cancellation undo DB/server effects? No, transaction and idempotency/generation policies matter. Can Handler fix failure? No. What about a lazy async never awaited? It may keep scope from completing.

### C-D04. Flow collection, context preservation, operators and timelines (C08, C11, C12, C15)

A cold flow describes a producer; collecting executes it for that collector. In the basic flow builder, emit is suspending, downstream processes each value before the next emit returns unless an operator changes this. Operators usually create another flow; terminal collect/first/toList triggers execution. flowOn moves upstream context, not downstream; do not emit from arbitrary withContext inside flow because context preservation matters. Use channelFlow for concurrent producers if required and define buffer policy. catch observes upstream failures and is transparent to downstream collector errors/cancellation; retryWhen can re-collect upstream, so already emitted values/side effects may repeat.

```kotlin
val source = flow {
    emit(1); emit(2)
}.map { it * 10 }
source.collect { println(it) } // 10 then 20
source.collect { println(it) } // repeats producer
```

combine uses latest of inputs after each has emitted at least once; zip pairs matching positions and finishes when pairable values end. Example filter A sends "shoe", "bag"; sort B sends "price" then "rating". With order A=shoe, B=price, A=bag, B=rating, combine can produce shoe/price, bag/price, bag/rating (subject to scheduling/conflation); zip pairs shoe/price and bag/rating. Combine is appropriate for current query/filter; zip for paired samples only.

Flatten operators on Flow<Flow<T>>: concat waits one inner flow to finish, merge collects multiple with configured concurrency, latest cancels previous inner before using newest. transform can emit zero or multiple outputs per input; map returns one. filter/mapNotNull remove values intentionally. first cancels collection after matching result, single requires exactly one, take limits. Distinct consecutive equality isn't global uniqueness. onCompletion can observe termination cause, onStart runs before upstream; cancellation prevents arbitrary additional emissions. Use retryWhen with bounded eligible errors.

```kotlin
fun searchFlow(q: String): Flow<SearchState> = flow {
    emit(SearchState.Loading(q))
    emit(SearchState.Results(q, api.search(q)))
}.catch { e ->
    if (e is CancellationException) throw e
    if (e is IOException) emit(SearchState.Failed(q)) else throw e
}
val states = query.flatMapLatest(::searchFlow)
```

Placing catch inside the inner flow permits next query after a recoverable failure. Outer catch may finish entire collection. Flow's exception transparency means emitting values from a catch block inside flow after downstream fails is unsafe; use intended operators. Flow API experimental/preview opt-ins can vary: check dependency version.

**Follow-ups:** Can collectLatest cancel prior inner producer? It cancels collector action; flatMapLatest cancels inner flow collection. Why not merge results? Out-of-order. Is map async? It is a suspending transform but sequential in normal pipeline; use concurrency only if required.

### C-D05. Hot state, events, sharing and lifecycle (C09–C10, C16)

StateFlow always has an initial/current value and equality-based conflation; read value synchronously. Multiple collectors observe latest, not an event ledger. MutableStateFlow.update uses atomic update semantics and may evaluate transform repeatedly. SharedFlow is a configurable broadcast; replay is what new subscribers receive, extra buffer capacity helps existing slow subscribers, and overflow policy trades loss/backpressure. With no subscribers, replay=0 generally means emission is not retained, even with extra buffer. Channel supports send/receive handoff and allocation of elements among receivers; it isn't a replaying broadcast or durable database. Channel close and cancellation have different semantics; handle failed trySend.

```kotlin
private val _query = MutableStateFlow("")
val query = _query.asStateFlow()
private val _signals = MutableSharedFlow<Unit>(replay = 0)
// No subscriber at emission time can mean no signal is observed later.
```

A screen-specific dialog/navigation/payment confirmation must have clear delivery policy. If it must survive loss or be acknowledged, represent it in durable or owner-held state and update it when consumed; avoid accidental replay or losing important events when lifecycle is stopped. For transient simple UI feedback, no-replay stream may be fine.

Sharing: stateIn creates hot state from upstream in supplied scope; shareIn creates shared stream. Eagerly starts without collector, Lazily starts first time and continues until scope ends, WhileSubscribed starts/stops according to collector count and configured stop/replay expiration. In a rotation gap, stop timeout can avoid restarting costly producer. Replay expiration can reset stateIn to initial value. An uncaught upstream exception in a sharing job affects its scope/handling; it is not delivered as terminal exception to ordinary SharedFlow collectors, so model errors before sharing.

Lifecycle: repeatOnLifecycle runs child collection while owner at least STARTED; children cancelled below and restarted. In Fragment use viewLifecycleOwner. For multiple flows, launch separate children within repeat block, because collect normally doesn't return. Compose collectAsStateWithLifecycle bridges ordinary state; Paging compose has its own adaptor. ViewModel survives rotation under same store, not process death. collectAsState ties to composition, not Android STARTED by itself. Sharing scope may keep upstream alive independently.

```kotlin
owner.lifecycleScope.launch {
    owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch { vm.uiState.collect(::render) }
        launch { vm.connectionState.collect(::renderConnection) }
    }
}
```

**Follow-ups:** What happens when two collectors subscribe to cold Retrofit flow? Potential duplicate request. What if one stops StateFlow collection? Current state persists as long as holder exists; upstream may stop per sharing policy. What if StateFlow stores same mutable list? Equality/observability can miss change. Can events guarantee exactly once through process death? Not with in-memory SharedFlow or Channel; design durable id/ack protocol. Why no stateIn around PagingData instead of cachedIn? Paging events/generations require paging-aware caching.

### C-D06. Debounce, backpressure, buffer and search execution (C13–C14)

Timeline under debounce 300 ms:
- t=0 raw "s", t=100 "sh", t=220 "shoe": timer resets.
- t=520 effective "shoe" emits if no more input.
- if active query "hat" was in flight, it remains collected until effective "shoe" reaches flatMapLatest; it may finish during the 300 ms interval.
- t=600 input clears. If blank uses zero debounce, new blank flow starts immediately; otherwise waits to t=900.
- query normalization and distinct should be placed deliberately: distinct before debounce avoids redundant timer resets for same effective value; also apply after if important to suppress reemitted accepted value.

Alternative immediate-cancel design: normalized query.flatMapLatest { q -> flow { if (q.isNotEmpty()) delay(300); emitAll(repository.observe(q)) } }. New input cancels old delay/inner producer immediately. UI must decide whether previously displayed products remain until next generation.

Buffer: consider producer emits 1,2,3 quickly and consumer takes 100 ms. Without buffer, producer waits per consumption; buffer allows overlap up to capacity. SUSPEND backpressure waits; DROP_OLDEST/DROP_LATEST lose items by policy. conflate retains latest pending value, so slow consumer may see 1 then 3; exact scheduling isn't guaranteed. collectLatest cancels processing of previous item at next emission. Choose latest position/scroll updates vs durable orders appropriately. Sampling periodically is not debounce; throttle uses a chosen leading/trailing time rule (often custom), not a universal equivalent.

**Lab:** write runTest for burst with 499/500 ms boundary and old cancellation, not real sleeps. Feed 1..5 with slow collector and compare collect, buffer, conflate, collectLatest; assert invariants rather than fragile schedules.

**Follow-up:** when would buffer increase memory? Large capacity/high payloads. Does conflate preserve all events? No. Why not debounce checkout? It may suppress intentional distinct operations; use guard/idempotency and explicit user intent.

### C-D07. Callback adaptation, Channels and thread safety (C17–C19)

A callback API may outlive screen or fire on Binder/worker threads. Adapt with callbackFlow; register once per collection, preserve successful/failure signal, remove listener in awaitClose when collector cancels. Registration and removal can race, so follow external API's thread-safety requirements and dispatch to appropriate owner. trySend result must be handled if loss isn't allowed. close(error) completes channel with cause. For a one-shot callback use suspendCancellableCoroutine with safe registration/cancellation/one-resume policy instead of keeping a permanent flow; cancellation can race with callback, so avoid double resume.

```kotlin
fun Connectivity.observe(): Flow<Boolean> = callbackFlow {
    val listener = object : ConnectionListener {
        override fun changed(online: Boolean) {
            trySend(online) // latest-state use case; decide how to handle failure
        }
    }
    register(listener)
    awaitClose { unregister(listener) }
}.conflate()
```

Race sample: two threads both read count=0, both compute 1, both write 1. Lost update. Volatile improves visibility, does not turn ++ into atomic increment. AtomicInteger.incrementAndGet or MutableStateFlow.update for one value; Mutex.withLock for compound suspending logic among cooperating coroutines; synchronized for short JVM critical sections with no suspension. A single owner/actor-like loop can serialize commands, but its queue must not lose critical operations or grow unbounded. Thread confinement and immutable messages are valuable alternatives. Atomic/CAS update callback must be pure. A mutex is non-reentrant: reacquiring it in the same operation can hang. Lock order and avoiding I/O inside locks reduce deadlock/contention.

```kotlin
val count = MutableStateFlow(0)
suspend fun incrementMany() = coroutineScope {
    repeat(100) {
        launch(Dispatchers.Default) { count.update { old -> old + 1 } }
    }
}
// After incrementMany completes on initially 0, count.value==100.
```

**Follow-ups:** Why is limitedParallelism(1) not a lock across suspensions? Another coroutine can execute while first is suspended. Can volatile plus check work for singleton? Only with correct double-check or synchronized init. Why cannot client Mutex guarantee server booking? It doesn't coordinate other clients/processes. Why is callbackFlow not hot automatically? Each collection registers unless shared.

**Exercise:** explain a realtime voice feature using callback/stream ownership: distinguish connection state, high-frequency PCM data, transcript updates, critical call handoff, cancellation and lifecycle. Design separate backpressure/loss policy and cancellation cleanup for each; do not claim device-specific behavior without measurement.

**Study references:** [Coroutines guide](https://kotlinlang.org/docs/coroutines-guide.html), [Coroutine specification](https://kotlinlang.org/spec/asynchronous-programming-with-coroutines.html), [Cancellation](https://kotlinlang.org/docs/cancellation-and-timeouts.html), [Exception handling](https://kotlinlang.org/docs/exception-handling.html), [Flow](https://kotlinlang.org/docs/flow.html), [Coroutines best practices](https://developer.android.com/kotlin/coroutines/coroutines-best-practices).

---

# Part 3 — Android internals and framework

### A01. Explain Activity lifecycle and what belongs in each callback

`onCreate`: set up that Activity instance, content, observers, restoration. `onStart/onStop`: visibility-related resources. `onResume/onPause`: foreground/interactivity; avoid heavy work. `onDestroy`: cleanup when called, never rely on it for durable persistence; process death may happen without callbacks. A partially covering screen can pause an Activity without stopping it. Many multi-window details depend on OS behavior.

**Concept and purpose.** An Activity is a system-managed component representing a user-facing interaction with a window. Its lifecycle callbacks tell the application when the component is created, visible, interactive, no longer active or destroyed, so resources can be acquired and released at appropriate times. onCreate initializes content and restores instance state; onStart precedes visible interaction; onResume signals foreground interaction; onPause and onStop mark loss of interaction/visibility; onRestart can occur when stopped Activity returns; onDestroy is final cleanup if invoked.

The system can move Activity between states due to navigation, configuration, multi-window, Home or memory pressure. Lifecycle callbacks generally execute on main thread, so don't run blocking network/database I/O there. Scope UI observation to active lifecycle and screen work to ViewModel when it should survive configuration recreation. A full-screen Activity covering list may stop it, while translucent one may only pause it. Durable writes should happen as part of user operation, not wait for onDestroy because process can be killed without it.

**Interview check:** Why not fetch everything in onResume? It can run repeatedly, trigger duplicates and overwrite state. Use owned state and explicit freshness/refresh policy.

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

**Concept and purpose.** A configuration change changes resources/layout requirements, often causing Activity recreation under default behavior. Crucially the app process may remain, and a ViewModelStore can retain ViewModel across that recreation. Process death removes all in-memory objects, scopes, singleton references, static fields and ViewModels. A task may later be restored by system in a new process, which creates new objects.

Small restorable UI/navigation state can use saved instance state, rememberSaveable or SavedStateHandle when system provides saved state. Durable application data belongs in Room, files or DataStore depending type. For product catalogue, save query/filter and possibly small scroll anchor; reconstruct Pager from repository and DB rather than serialize all PagingData. In-memory coroutine jobs and cachedIn don't survive process death. Force-stop, task removal and system background reclaim have different restoration behavior; don't assume every case restores Bundle.

**Interview check:** What does "Don't keep activities" test? Activity recreation/loss; it is not a complete simulation of killing application process and recovering persisted state.

### A03. ViewModel and ViewModelStoreOwner

ViewModel is scoped to a `ViewModelStoreOwner`; lifecycle-aware state survives recreation when owner retains its store. It is cleared when the owner is permanently removed; `viewModelScope` is cancelled. It shouldn't retain an Activity/View reference. `SavedStateHandle` can preserve query/filter/navigation arguments when the system restores the owner. ViewModel itself cannot survive process death.

**Concept and purpose.** ViewModel is a lifecycle-aware screen-level state holder designed to separate UI state and actions from Activity/Fragment/Composable instances. The ViewModelProvider obtains or creates it by key from a ViewModelStore associated with a ViewModelStoreOwner. Owner can be Activity, Fragment or navigation back-stack entry. The store may be retained across configuration changes; when the owner is permanently removed, store clears and ViewModel.onCleared/viewModelScope cancellation follow.

A ViewModel should not store Activity, View, binding or short-lived context because its lifetime can exceed their lifetimes. Screen business state (query, validation, selected record) can live in ViewModel; small restoration metadata can use SavedStateHandle. Data and long-lived shared state belong repository/local persistence, not global VM. Compose may recompose route many times; resolving viewModel with same owner/key doesn't recreate it every time. Changing factory arguments doesn't automatically replace a retained instance.

**Interview check:** When use shared VM scoped to nav graph? Several destinations intentionally share screen-flow state; for unrelated features use repository instead to avoid coupling.

**Follow-up:** Can two screens share a ViewModel? Yes, with the correct navigation graph/activity owner, but sharing unrelated screen state increases coupling. A repository is a better owner for shared app data.

### A04. `Context`: activity, application and service

Context gives access to resources, system services, app environment and launching components. An Activity context includes theming/UI associations and is shorter-lived; application context normally lasts for the process. Use application context for database/provider or app-level dependency; use Activity context when UI/window behavior requires it.

**Concept and purpose.** Context is access point to Android application environment and platform capabilities, including resources, package info, services, files and component launching. Different Context implementations carry different lifecycle and capabilities. Activity context has UI theme/window/task association and is short-lived. Application context typically lasts for app process and suits database, image/network resource owners that do not require Activity UI. Service context relates to service lifecycle.

Because long-lived objects retain references they hold, storing Activity context in singleton Room provider can keep destroyed Activity/view hierarchy alive. applicationContext avoids this in ordinary database creation, but it cannot supply Activity window/theme behavior for every dialog. ContextWrapper may wrap another context; don't blindly cast Context to Activity. The configuration-specific resources selected can change with locale/night/density, so cache formatted UI values with appropriate invalidation.

**Interview check:** Can you always start Activity from application context? It lacks Activity task context, often requires appropriate NEW_TASK flag and platform eligibility; choose UI owner intentionally.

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

**Concept and purpose.** A Fragment has its own component lifecycle, and its View hierarchy has a separate, potentially shorter lifecycle. A Fragment may remain in back stack while its View is destroyed, then create a new View when user returns. This distinction permits retaining navigation/state while releasing UI objects.

Binding, adapters/listeners and observation tied to old View must be cleared in onDestroyView. Initialize binding during creation, use viewLifecycleOwner.lifecycleScope/repeatOnLifecycle for rendering updates, avoid old binding in ViewModel. Fragment lifecycleScope can legitimately own fragment-level non-view work but won't necessarily stop View interaction when old View destroyed. Compose inside a Fragment's ComposeView also needs suitable composition disposal strategy tied to View lifecycle. A nullable backing binding plus non-null accessor while view valid solves explicit ownership more safely than an unreset lazy binding.

**Interview check:** What if navigation destroys View but ongoing collection captures old binding? UI access may crash or leak; cancel view-bound collection and clear old references.

**Follow-up:** Why not use a single lazy binding? It can retain the old destroyed view; it cannot reset on ordinary view recreation.

### A06. Intents, tasks, back stack and launch modes

Explicit Intents target a known component; implicit Intents describe an action for a matching handler. Tasks contain an activity back stack. `standard` creates instance; `singleTop` reuses an existing top instance via `onNewIntent`; `singleTask`/`singleInstance` and newer task behavior alter stack/task relationships; use only when required. `FLAG_ACTIVITY_NEW_TASK`, `CLEAR_TOP`, `SINGLE_TOP` affect launch behavior. Handle deep links and auth, don't assume one fixed stack.

**Concept and purpose.** An Intent communicates desired operation/component, optionally with action, URI and extras. Explicit targets known component; implicit resolves compatible receivers/activities according to system filter/permissions. A task organizes Activity instances in back stack so Back can return to previous screen. Different launch modes/flags determine create/reuse/clear behavior; navigation in single-Activity Compose typically has a separate destination back stack inside Activity.

With standard, a new instance is normally pushed; singleTop can reuse top instance via onNewIntent, while CLEAR_TOP can pop above a target and recreate/reuse according to flags/mode. NEW_TASK influences task selection; singleTask/singleInstance change task behavior with platform details. Deep links/notifications need validate args, auth and consistent stack. On reuse, handle new Intent not only onCreate. Bundle/Parcel extras should stay small; pass stable record ID or URI instead of large bitmap/data.

**Interview check:** If same deep link opened repeatedly, should each create new screen? Decide product behavior, dedup/pop/reuse with navigation tests, handle new Intent or nav route.

**Follow-up:** What happens if a deep link opens the same transaction twice? Decide whether reuse, replace or push is required; handle Intent/data in both creation and `onNewIntent` if applicable; validate inputs and authorization.

### A07. Services, bound services and foreground services

A Service is an Android component with a lifecycle, not a background thread. By default its callbacks run on the hosting process main thread. Started work and bound interaction solve different problems. Foreground services represent qualifying ongoing user-visible work with notification and platform restrictions. Meeting current foreground-service type requirements, permissions and start deadlines is necessary. Do not assume a foreground service grants unlimited execution.

**Concept and purpose.** A Service is an Android component for work or interaction without directly providing a screen. It does not automatically create a worker thread; callbacks normally run main thread of hosting process. Started service is requested to perform work and ends via stop; bound service allows clients to interact through Binder-like interface while connected. Same-process service may use local Binder; remote IPC has marshaling and thread considerations.

Foreground service is for qualifying user-noticeable ongoing work, such as supported navigation/audio session, with notification, current target-SDK permissions/type and start restrictions. It is not an unrestricted background execution workaround. For app voice feature, choose explicit session owner, release audio/websocket on cancel, reflect background operation only if supported/required. Deferrable persistent data sync better fits WorkManager. Service can still be stopped/killed; persist needed state and don't rely on onDestroy.

**Interview check:** Why not use started Service to fetch every screen API? Additional component lifecycle overhead; ViewModel-owned suspend request is appropriate for transient screen work.

**Follow-up:** For real-time voice or navigation, choose service semantics if the feature appropriately continues while UI leaves. For deferrable sync, WorkManager is more suitable. An Activity coroutine is insufficient for persistent work through process death.

### A08. WorkManager vs Service vs alarms

WorkManager schedules persistent deferrable work, constraints, unique work, chains, retries and backoff. It is not an exact-time scheduler or a guarantee that work runs instantly. Services fit qualifying continuous/interactive lifecycle work. Exact alarm APIs are for legitimate timing needs with current restrictions. Store pending operations durably so workers can recover after process loss.

**Concept and purpose.** Android limits uncontrolled background execution to preserve battery and device health. WorkManager provides persistent, deferrable scheduling with constraints, retry/backoff, unique names and process-restart recovery. It is suited to eligible queued uploads or sync, not exact-time alarms or continuous real-time tracking. Service represents ongoing/interacting component work, with foreground service eligibility for user-visible continuous tasks. AlarmManager serves legitimate time-triggered requirements; exact alarm restrictions vary.

A Worker uses small input metadata, reads durable outbox from Room when work begins, classifies failure and returns retry/failure/success appropriately. It may run later than scheduling or be interrupted by constraint/process. Repeated attempts require idempotent server handling; network constraint doesn't prove server reachable. For search screen, user changing query should cancel a coroutine immediately, not enqueue durable work. For offline edited notes, scheduled sync may recover after process restart.

**Interview check:** Does WorkManager guarantee exact 15-minute interval or immediate run? No; execution depends on constraints/system scheduling and supported policy, not a real-time timer.

**Follow-up:** If user turns off connectivity, should every API be retried by WorkManager? No; a screen search is usually transient. Offline write/outbox sync and suitable uploads may require persistent scheduling.

### A09. BroadcastReceiver, permissions and background restrictions

Receiver handles broadcasts; `onReceive` must be short, typically main-thread callback. Offload suitable longer work with appropriate lifecycle/scheduling mechanism. Understand manifest vs dynamically registered receivers, exported behavior, permissions, sender trust and platform restrictions. Runtime dangerous permissions require explicit user grant; special permissions are separate. Handle denial, rationale, fallback and revocation.

**Concept and purpose.** BroadcastReceiver enables app to respond to system or app broadcasts such as supported connectivity/power events and package notifications. onReceive usually runs on main thread and receiver lifetime is short; perform quick validation/trigger and delegate eligible longer work using appropriate mechanism. goAsync supports bounded async completion, not unlimited running tasks. Dynamically registered receivers need lifecycle-conscious unregister; manifest registration is restricted for certain implicit broadcasts and export behavior depends platform target.

Permissions control access to protected resources. Manifest declarations and runtime dangerous permission grants are distinct; special accesses have own settings/eligibility. Use least privilege and request at actual feature need. Handle denial, revocation and unavailable hardware. External intent/broadcast inputs not trusted; check permission, export and data validity. For voice, microphone permission and current foreground/background restrictions matter; permission alone doesn't establish that recording started successfully.

**Interview check:** If permission revoked during active work, what should happen? Stop protected access, release resources, represent failure/disabled state and offer appropriate user action.

### A10. Android process lifecycle, threads and Application

Android manages process importance based on foreground, visible, service and cached components. Background does not mean immediately killed. `Application` is a process-level object, not durable storage. Keep startup init small, avoid retaining Activity. Main thread processes UI/input/layout and component callbacks. Long blocking work causes jank, ANR and unresponsiveness.

**Concept and purpose.** An Android application typically runs in its own Linux process managed by OS. When component needed, system launches process (commonly via Zygote), starts application main thread and initializes runtime/framework components. System may reclaim lower-priority process under memory pressure; app's lifecycle is based on active components, not a fixed time rule. Application object is a process-level owner, recreated if process restarts, not persistent storage.

The main thread runs Looper which consumes MessageQueue tasks; Handler posts callbacks to specific Looper. Lifecycle, input and drawing tasks depend on main thread availability. Binder mediates IPC between app and system/services, so a blocking call/lock on main can cause delays. Other threads/coroutine dispatchers move suitable work away, but UI updates still follow main-thread rules. One app can configure multiple processes with separate singletons and memory, so process-local locks cannot cover all.

**Interview check:** Why does infinite Looper.loop not itself cause ANR? It continuously processes messages and waits when idle; blocking one task or deadlock prevents progress.

### A11. ANR, leak, OOM and debugging

ANR means a component is not responding within system deadline; often main thread blockage, lock contention, synchronous I/O, expensive initialization or service/receiver timeout. Read ANR traces, main-thread stack and locks, reproduce on representative devices, fix root cause, measure again. A memory leak is unintended reachability; OOM is allocation failure (may happen without a leak). Inspect heap and ownership; clear callbacks, bindings, listeners and scopes.

**Concept and purpose.** ANR, memory leak and OOM are different problems. ANR is system-detected failure to respond within relevant component deadline, often because main thread is blocked by synchronous I/O, CPU work, lock or IPC. A memory leak occurs when data no longer useful remains reachable through references (static, listener, Handler, scope); OOM occurs when allocation can't be satisfied and can happen without leak.

Use ANR traces/main stack plus dependent threads to identify what is waiting or executing; reproduce with realistic conditions, use Perfetto and StrictMode diagnostics. For memory, inspect heap dumps, repeated navigation/rotation and retention paths, clear callbacks/binding/resources at owner lifetime. Bitmap decode and native buffers can allocate much more memory than compressed files. Never hide main problem by allowMainThreadQueries or increasing memory without evidence. Fix root cause and add regression; verify release-like metrics.

**Interview check:** Why can ANR occur despite network on IO? Main may synchronously wait on worker result, monitor/lock, or perform expensive parsing/render afterward.

**Follow-up:** Why isn't `Dispatchers.IO` alone enough? If main thread still waits synchronously on a result, or a lock is held elsewhere, UI still stalls.

### A12. App startup, saved state and practical scenarios

Cold: new process, Application, Activity, first frame. Warm: process exists but Activity may be recreated. Hot: existing UI brought forward with less work. Keep critical startup path minimal, defer unnecessary dependencies and load data asynchronously. For a query entered before process death, persist only the query in SavedStateHandle or saved UI state, reconstruct data from repository/Room. For an offline first-launch empty cache, show initial load/error rather than assuming the dataset is genuinely empty.

**Concept and purpose.** App startup involves process/runtime creation if needed, component initialization, Activity content, layout/draw and useful content readiness. Cold start has no live process, warm retains process with some recreation, hot brings existing UI forward. First display and fully usable content are distinct metrics; moving work after first frame may improve cold startup measurement but delay actual use.

A common mistake is initializing every SDK, database and service on main before rendering. Keep critical path small, defer independent nonessential work, render cache/loading state and measure actual traces. Lazy initialization moves cost, not eliminates it. Saved state reconstructs small UI parameters after recreation; Room/DataStore holds durable data. On first offline launch, no cache means unavailable/retry, not necessarily no products. If cache exists, present local content and stale status.

**Interview check:** What if DB migration causes startup stall? Diagnose trace/lock and access path, retain migration correctness, make appropriate main-safe load and present meaningful progress; don't discard data blindly.


## 3.1 Deep study — Android platform execution, lifecycles and process constraints

### A-D01. From app icon to Activity (A01, A10, A12)

Android is a Linux-based system with managed applications executed by Android Runtime (ART). The APK packages compiled DEX, resources and optionally native libraries; Android resolves manifest-declared components. Zygote preloads common runtime/framework state; normal app processes are forked from a zygote through the system. This reduces some startup overhead via shared pages. ART uses interpretation/JIT/AOT/profile-guided compilation depending on device/runtime and installation state. D8 transforms JVM bytecode to DEX, R8 can shrink/optimize/obfuscate in release. Do not assume all Java/Kotlin source compiles directly to machine code on build.

Conceptual launch on a cold process:
1. Launcher issues an Intent. Android system services resolve permitted component/task and decide whether to bring an existing activity forward or start an instance.
2. If process absent, system arranges process creation; framework initializes runtime/application main thread, application/components (providers may initialize before Application.onCreate).
3. ActivityThread coordinates app-side lifecycle; system server communicates with app through Binder; Activity attaches and receives lifecycle callbacks.
4. Activity sets content (XML inflation or Compose), window/view hierarchy participates in layout and drawing; first rendered frame reaches display pipeline. Deferred content may load subsequently.

Do not memorize unstable internal class/method signatures as API. Process lifetime is system-managed, not equal to screen lifetime. One app generally uses one Linux process but manifest can configure separate ones; static memory/singletons are per process. Binder identity/process permissions differ; one application-level object cannot synchronize two app processes. Linux UID sandbox isolates apps; permissions, exported components and IPC access control matter.

**Follow-up:** Why can Application.onCreate run again? New process creation; no global persistent memory. Why should SDK startup be measured? Provider/init work lies on cold launch critical path; not all init is needed for initial display. What is the difference between ActivityManager/ActivityTaskManager and ActivityThread? System-side manages process/tasks/lifecycle policy, app-side dispatch runs components; exact internals vary. Does pressing Home destroy app? No; task may move background and process can be reclaimed later.

### A-D02. Main thread, Looper, Handler, MessageQueue and Binder (A10–A11)

The main thread runs a Looper processing queued messages/callbacks. Handler is associated with a Looper, lets you post Runnable or send Message; MessageQueue orders due work and can wait efficiently when idle. Input, lifecycle callbacks and UI work arrive via framework mechanisms. The event loop processes one main-thread task at a time. Choreographer coordinates frame-related callbacks with display timing. The Looper.loop call itself is normal, not an ANR; a message blocking progress is the problem.

```kotlin
val main = Handler(Looper.getMainLooper())
val update = Runnable { renderLatestState() }
main.post(update)
// Cancel when screen no longer owns the delayed callback, if needed:
main.removeCallbacks(update)
```

A delayed callback is scheduled to execute no earlier than its due time, not exact real-time guarantee. If main blocked by disk/lock, other messages wait. HandlerThread owns a background Looper; create handler for its explicit looper and quitSafely when done. Ordinary Executor/coroutine preferable for many background tasks; Handler/Looper useful for APIs demanding callback thread or platform scheduling. Do not create Handler on arbitrary thread without Looper.

Binder is Android IPC: proxy/stub marshaling via Parcel transfers data or binder references between processes; service calls may execute on Binder pool threads. AIDL generates typed interfaces for remote service, Messenger can serialize message handling, local binder can provide direct same-process access. Bound remote methods can block calling thread; long IPC should not freeze UI. Parcel is efficient for IPC, not stable persistent database format; Bundle carries small supported data. Large bitmap/list extras can exceed shared Binder transaction limits; pass stable ID/URI and read separately. An exported component/service must validate caller and input.

**Lab:** Post a 2-second blocking sleep on a main Handler in a controlled debug sample (never production); observe UI freezes. Then replace with coroutine delay followed by small UI work. Explanation: the latter suspends, allowing loop to process input. Do not use ANR timeout as permitted blocking budget; jank begins well before a formal ANR.

**Follow-up:** Is Dispatchers.Main just the main Looper? Android dispatcher integrates scheduling with main thread/Handler; abstraction controls coroutine resumption. What is a memory leak here? A Handler queue may retain a Runnable capturing destroyed Activity until execution/removal. Does Binder automatically make a remote API async? No; client-side call may block unless designed otherwise.

### A-D03. Activity lifecycle, task navigation and state restoration (A01–A03, A06, A12)

Trace scenarios (simplified; callback ordering can vary by platform/configuration):
| Scenario | Old screen | New/returning screen | Important state |
|---|---|---|---|
| First start | none | create, start, resume | initialize owner |
| Cover with fullscreen Activity | pause, stop (may be later) | create/start/resume | old can remain in stack |
| Back to old | top finishes | restart/start/resume as applicable | restore retained UI |
| Rotation default | old pauses/stops/destroys | new creates/starts/resumes | retained VM, saved UI |
| Process killed while background | no reliable destroy callback | new process/activity if system restores | persistent store and saved state only |
| Home then return | pause/stop possibility | restart/resume if retained | not necessarily recreation |

Task is a user navigation grouping, not process. standard typically new instance; singleTop reuses when already at top and sends onNewIntent; clear-top can remove activities above target, and depending on mode recreates/reuses target; singleTask changes task reuse behavior and can modify stack, so design with real scenarios. Back navigation in Compose Navigation can be destination stack inside one Activity, not new Activity per screen. Handle deep links with verified URI arguments, authorization and correct back stack, including onNewIntent/duplicate notification taps. For PendingIntent choose explicit immutability/mutability requirements, stable identity and correct flags; use FileProvider/content URIs for deliberate file sharing.

ViewModelProvider stores instances by key in associated ViewModelStore. Activity may retain store across configuration; Navigation back stack entry scopes VM to destination/graph. Owner removed => clear store => onCleared and scope cancellation. Observe old screen cannot retain binding/window/Activity. SavedStateRegistry and SavedStateHandle reconstruct small arguments/query; rememberSaveable stores supported UI values through registry; not arbitrary full results. Saved state is captured by framework at appropriate lifecycle and may not be available on force-stop or intentional task removal. Room/DataStore persist independently of screen restoration. Distinguish onSaveInstanceState from durable business writes.

```kotlin
class SearchViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val query = saved.getStateFlow("query", "")
    fun updateQuery(value: String) { saved["query"] = value }
}
```

**Lab:** type query and rotate; then navigate away/pop; then background process and let system recreate under test. Assert query policy, list reconstruction, and no duplicated obsolete work. A test flag that destroys Activities isn't identical to process death. Save query and stable scroll anchor if required, not PagingData itself.

**Follow-up:** Is onStop always paired in time to save vital data? No guarantee before process termination; persist writes at action/transaction. Why not call search in onResume every time? Can duplicate expensive work; define freshness and owner. Does ViewModel survive process death? No. How handle same deep link twice? Idempotent navigation route and arguments, choose pop/replace/reuse semantics with tests.

### A-D04. Context, resources, Fragment view lifecycle, storage and intents (A04–A06)

Context is a capability to app/environment: Resources, package info, system service lookups, UI components and storage; theming context matters for inflation and dialogs. Activity has window/theme/task association, Application outlives activity in process, Service context owns service. ContextWrapper delegates; avoid treating it as always actual Activity. Android selects resource qualifiers (language, night, density, screen width, etc.), so configuration changes can invalidate assumptions. dp adapts to density; sp respects font scaling (test, don't hardcode text pixels). Use content resolver for content URIs, internal app-specific storage for private data, scoped storage/SAF for user files; choose DataStore for preferences/typed small data, Room for structured durable data, cache directories for disposable data.

Fragment lifecycle and its view lifecycle are distinct. Fragment retained in back stack can destroy view; listener/binding/adapter capturing view must be detached/cleared on onDestroyView. Observe lifecycle using viewLifecycleOwner, start collection only when correct active state. Avoid starting repeated collectors via onResume. Dialog/fragment transactions after saved state can cause state loss; don't solve by blindly allowing state loss. Navigation should respond to current lifecycle/state.

XML View binding generates typed references, reduces incorrect IDs/casts; data binding additionally supports expression/binding mechanics. Compose/View interoperability requires disposing composition with appropriate view lifecycle; business state remains same boundary.

**Follow-up:** Why use applicationContext for Room but Activity for themed dialog? Different lifetimes/capabilities. Why pass ID not bitmap in Intent? Binder budget, restore data reliably. Implicit Intent example ACTION_VIEW can resolve browser; handle unavailable handler/exported/URI validation. What if parent fragment view destroyed but fragment lives? UI collection in fragment lifecycle can access stale binding; use view lifecycle.

### A-D05. Started/bound services, broadcasts, permissions and ContentProvider (A07, A09)

Android components exist for different system-managed entry points. Activity displays UI. Started Service extends work lifetime when appropriate, not a worker thread; stop deliberately. Bound Service provides client/service interaction while bound; choose Binder protocol and handle disconnect. Foreground Service is for qualifying ongoing user-noticeable work with notification and current platform restrictions/start/permission/type requirements. A media, navigation or call session may fit; ordinary transient API request usually doesn't. No blanket permission to start FGS while background; verify target SDK/OS docs before implementation. Process can still die.

BroadcastReceiver receives event; onReceive often main thread, short. goAsync permits bounded asynchronous completion with PendingResult.finish, not unbounded work. Use WorkManager for qualifying durable work. Register dynamic receiver at owner lifetime, unregister, respect exported flag and permission where applicable. Manifest implicit broadcast restrictions vary; don't assume every broadcast wakes your app. Inputs from external senders untrusted. ContentProvider exposes structured content across components/processes via URIs; ContentResolver queries/opens; FileProvider deliberately grants narrow URI access. Provider initialization can affect startup. Protect app-private data, avoid exporting unnecessarily and validate read/write permissions.

Permissions: manifest declares ordinary/dangerous uses, dangerous runtime grants require user decision and rationale/denial/revocation handling; OS-specific special accesses have separate flows. Request at moment of need, minimize scope, degrade gracefully. Permission granted is not guaranteed hardware or service availability. For audio, microphone, phone or foreground use, adapt to exact target SDK and app's actual feature, not generic blanket list.

**Follow-up:** Does startService create a background thread? No. Why not use BroadcastReceiver for a long API call? Receiver lifetime and main thread constraints. What happens after permission revoked during recording? Stop gracefully, release resources, publish accurate error/state. What about remote Binder callback thread? Marshal UI update to owner context.

### A-D06. WorkManager, JobScheduler, AlarmManager and process loss (A08)

Choose by user requirement, not implementation preference:
| Work | Tool | Why |
|---|---|---|
| Screen refresh while visible | ViewModel/repository coroutine | cancellable and transient |
| Persistent deferrable sync | WorkManager | durable scheduling, constraints, retry, chaining |
| User-visible continuous qualifying recording/navigation | foreground service + owned coroutine/resource | explicit active session; platform restrictions |
| Precisely timed eligible user event | AlarmManager under current exact alarm rules | timing-specific, not general sync |
| In-process short delay | Coroutine delay / Handler | lost with process, expected |

WorkManager persists work request metadata, schedules using supported platform mechanisms (implementation depends on OS); constraints specify when work may run, not exact schedule. Worker must cooperate with stop/cancellation and be idempotent if retried. Unique work naming and policy manage duplicates; append/replace/keep depends operation semantics. Input Data is small; put large payload/durable outbox in Room and pass ID. Periodic work is not a timer guaranteeing exact interval. Retry returns Result.retry and backoff; permanent failures Result.failure with recoverable user action if meaningful. Expedited work faces quotas and fallback policy. JobScheduler is platform job facility; WorkManager abstracts compatible persistent work patterns. Doze/app standby may defer background activity.

```kotlin
val work = OneTimeWorkRequestBuilder<SyncWorker>()
    .setConstraints(Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED).build())
    .build()
WorkManager.getInstance(context)
    .enqueueUniqueWork("catalogue-sync", ExistingWorkPolicy.KEEP, work)
```

KEEP may be wrong if new changes arrive while worker finishes; use outbox drained with a durable trigger/reconcile policy. Worker can read pending ops, send idempotent request, update local status transactionally. Connectivity constraint doesn't prove server reachable, so classify failures. Process death may interrupt work after network success but before local mark; use operation ID/status reconciliation.

**Follow-up:** Is WorkManager exact? No. Can you pass 100 MB input? No, persist/file URI or ID. Why can periodic sync not replace a real-time connection? Different timing/resource semantics. If worker is cancelled, must reopen pending state, not mark success.

### A-D07. Debugging ANRs, leaks, memory pressure and startup from platform view (A11–A12)

Main thread must handle input, lifecycle and frames. ANR system deadline depends on component and Android version; avoid treating any one number as universal. Classify: CPU-heavy work on main, blocking I/O, lock wait/deadlock, Binder delay, receiver/service timeout, startup. Inspect main stack and dependent thread stacks. For lock wait determine lock owner and cycle; moving one call to IO is insufficient if main synchronously waits. StrictMode in debug detects certain disk/network/resource violations; Perfetto tracks thread scheduling and frames; trace system/hardware and app together. Memory leak = object remains reachable via roots (static singleton, thread, Handler callback, listener). OOM = allocation cannot be satisfied, even without leaks. Inspect heap dominator/retention path, recreate screen repeatedly, release resources at owner lifecycle. App process may be reclaimed due to memory pressure, unrelated to leak. Do not rely on onDestroy. Cold/warm/hot and performance methodology expanded in Part 10.

**Scenario:** app opens product screen and stalls after Room migration. Main stack has waiting lock; worker is doing large migration. Measure migration and initial DB access; backend architecture may require showing loading instead of blocking. Preserve consistency and migrations, don't simply allow mainThreadQueries or destructive reset. Another scenario: rotated screen has two network calls; identify incorrect scope or re-created cold flow, not assume cache.

**Follow-up:** What is the difference between lifecycle and process lifecycle? Lifecycle tracks component owner; process state determined by system. Can a ViewModel leak? Yes if retained beyond intended owner or holds a view/Activity; view lifecycle is separate. How would a memory snapshot prove a leak? Compare after repeated navigation and inspect retained old instances/references, not just high allocation count.

**Practical oral round:** Draw launcher -> system server -> app process -> Activity -> main queue -> Choreographer -> rendering; trace rotation, Home, back, deep link, process death, permission denial and process restart. For each, explain data ownership, cancellation/restoration and test strategy.

**Study references:** [Processes and app lifecycle](https://developer.android.com/guide/components/activities/process-lifecycle), [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle), [Tasks](https://developer.android.com/guide/components/activities/tasks-and-back-stack), [Handler](https://developer.android.com/reference/android/os/Handler), [Looper](https://developer.android.com/reference/android/os/Looper), [AIDL](https://developer.android.com/develop/background-work/services/aidl), [WorkManager](https://developer.android.com/develop/background-work/background-tasks/persistent), [Permissions](https://developer.android.com/guide/topics/permissions/overview).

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

**Concept and purpose.** Architecture describes how responsibilities, dependencies and data movement are organized so features remain understandable, testable and robust as they grow. Calling Retrofit directly from Activity or composable couples network request, parsing, lifecycle, state and error handling to rendered UI. Recomposition or recreation can repeat requests; replacing backend, adding cache or testing screen becomes difficult.

A practical Android layered design has UI/state holder and data layer, with optional domain/use cases for reused or complex rules. UI sends user actions; ViewModel owns screen state and work; repository coordinates remote and local sources and exposes data contracts. API/DAO implementation and DTO mapping stay below. Data returns as state/PagingData rather than UI deciding how to parse HTTP or write cache. Use constructor injection so dependencies can be replaced. This is not measured by folder count; one simple vertical slice can use fewer classes.

**Interview check:** If server changes response schema, where should change occur? DTO/converter and mapper/repository boundary, not every UI, unless actual business meaning changes.

**Follow-up:** Can a simple app have repository calling an API directly? Yes. A separate data source or use case must add a meaningful boundary, not merely forward one call.

### AR02. MVVM vs MVI and Unidirectional Data Flow (UDF)

MVVM distinguishes View, ViewModel and model/data behavior. MVI typically models UI intents as inputs, reducers/state transitions, and a rendered state. Neither label guarantees quality. UDF is the key: UI events flow upward; one owner reduces state and returns immutable state downward. The UI does not directly write repository or ViewModel internals.

**Concept and purpose.** MVVM (Model–View–ViewModel) is presentation architecture separating UI rendering from screen behavior/data model. ViewModel exposes observable state and handles actions without depending on View. MVI describes input intents/actions, explicit state transition/reducer and rendered state, emphasizing unidirectional data and predictable state. Different implementations vary; neither guarantees reliability automatically.

UDF means actions flow up to owner, state flows down to UI. Composable receives immutable data and callbacks; user types search, ViewModel updates query and drives repository flow, result updates state and UI renders it. Single owner avoids conflicting mutable copies. MVI may formalize events/result reducer, while small MVVM screen can simply use StateFlow plus methods and follow UDF without reducer class. Effects (network/navigation) should have controlled ownership, not be executed each composition. Composite state can retain content with refresh failure; sealed alternatives work when phases truly exclusive.

**Interview check:** Is MVI always better than MVVM? No; formal state machine useful for complex interactions, but unnecessary boilerplate can harm small features. Choose predictable ownership.

**Follow-up:** Is `ProductViewModel` MVI? It uses immutable query state and action callbacks; no formal reducer/intent abstraction is required to call it UDF. It is reasonable MVVM with reactive data, not necessarily a full MVI architecture.

### AR03. What belongs in a ViewModel vs repository vs use case?

ViewModel handles screen-level state and actions, not view rendering, Activity references or HTTP parsing. Repository models data operations and source synchronization. Use cases encapsulate business operations such as eligibility rules or cross-repository logic. Avoid god ViewModels/god repositories and avoid an automatic one-line UseCase per method.

**Concept and purpose.** Each layer owns decisions at appropriate lifetime. ViewModel is a screen-specific state holder; it converts business results into UI state, accepts user actions and starts/cancels screen work. Repository represents data operation contract and coordinates remote/local stores, caching, synchronization, validation and error policy. A use case encapsulates meaningful business operation such as combining multiple repositories or applying eligibility logic reused across screens.

A product list VM should not build Retrofit or run SQL directly; repository creates Pager and data source. UI formatting/navigation remain presentation decisions; data decides stale/identity/consistency. Cross-feature business logic can live in use case, but one-line forwarding wrapper may not add value. Keep view-scoped local focus/expansion in UI if no business dependency, and persistent data out of VM memory. Separation provides focused tests and replaceable implementations.

**Interview check:** When add a use case? When reusable or complex domain logic needs isolation or ViewModel grows beyond screen orchestration, not for each trivial method.

### AR04. Clean Architecture and dependency direction

Core domain rules should be independent of UI/network/framework details where the complexity warrants that separation; abstractions at meaningful boundaries permit substitution. Data implements contracts; dependencies are injected. Android's recommended domain layer is optional. DTO, Room entity and domain/UI model may be separate when shapes/validation/ownership differ; duplication for a trivial model can be overhead.

**Concept and purpose.** Clean Architecture aims to protect high-level business policies from changes in low-level implementation by organizing boundaries and dependency direction. Domain core expresses use cases/models/contracts without Android, network or storage implementation when appropriate. Data implements those contracts, UI invokes domain/data and renders. Conceptually source dependency arrows point toward stable policy; runtime data may flow both ways. Android's recommended architecture allows optional domain and practical repository placement; don't confuse named folders with exact Clean Architecture.

Example Product DTO has nullable JSON and server annotations, Room entity has schema/primary key, domain Product represents validated identity and needed semantics, UI ProductCard formats display values. Mapping isolates change and makes tests focused. However duplicate models for identical trivial data can create needless maintenance. Consider domain abstraction based on complexity, feature reuse and independent evolution. Gradle modules may enforce boundaries in larger projects; avoid cycles.

**Interview check:** Why is ViewModel depending on Retrofit response undesirable? It forces presentation to interpret transport/status and storage options; expose data/domain operation result instead.

**Follow-up:** Why separate `ProductDto` from `ProductEntity`? JSON nullability, DB schema, stable identity, local query needs and UI semantics differ. A mapper becomes a place to enforce invariants and ensure cache fidelity.

### AR05. Single source of truth and offline-first

Choose one authoritative read source for the displayed data. With a true Room-backed offline-first repository, network fetches persist to Room, and UI observes Room. A separate network response stream plus local fallback can be a useful small-app approach but creates inconsistent read paths. Define freshness, query scope and conflict rules; UI should not arbitrate API vs DB.

**Concept and purpose.** Single source of truth defines the authoritative value that consumers observe for specific data. Without this, UI can separately render API response and cached rows, causing inconsistent state/order or stale search mismatch. In offline-first design, device local data source (often Room) is the UI read source; network refresh writes to it transactionally and observed queries update UI. Server can remain authority for remote business facts such as inventory; local truth is presentation projection.

For product list, Room stores canonical products plus query membership/order and remote key. Pager reads local source, RemoteMediator fetches/validates network and commits. On failure existing rows retained with stale status. Network-first fallback instead requests API first, then DB on error; useful when freshness primary but limited offline latency/coverage. User's current project uses partial network-first fallback, not fully offline-first. Local cache may contain only visited subset, so distinguish empty local matches from remote empty result.

**Interview check:** Does offline-first mean never call network? No; sync policy refreshes local source, and consequential actions may require server validation.

### AR06. SOLID principles with Android examples

| Principle | Interview example | Follow-up |
|---|---|---|
| SRP — one reason to change | Separate UI state, networking and cache rules | Too many responsibilities in a PagingSource? Split when needed |
| OCP — extend via contracts | Product data provider can be remote or fake without modifying UI | Avoid abstraction with no likely variation |
| LSP — substitutable implementations | Fake/real repositories respect same error and cancellation contract | Empty result must not mean failure |
| ISP — focused interfaces | Product read repository is not an all-purpose manager with auth/analytics/upload | Design methods around actual consumers |
| DIP — depend on abstractions | VM receives repository contract, not `Retrofit.Builder()` | DI supplies implementation; DIP is design principle |

**Concept and purpose.** SOLID principles guide maintainable object-oriented design. SRP limits a class to cohesive reasons to change (screen state vs data sync); OCP allows extension through suitable abstractions without repeatedly editing stable policy; LSP requires implementations substitute without breaking behavior; ISP avoids forcing a client to depend on methods it doesn't need; DIP directs high-level policy toward abstractions rather than concrete framework implementations.

Apply to project: ProductPagingSource currently loads API, computes keys, writes partial cache and handles fallback; separating mapping and consistent cache policy can improve SRP as complexity grows. Repository contract enables fake and Room-backed implementations if they obey same search/cancellation/error behavior (LSP/DIP). Product read and account/auth operations should have focused contracts if consumers differ (ISP). A strategy for alternate pagination only when real alternatives exist (OCP). Principles trade off against unnecessary abstraction; tiny feature needn't have interface and use case for every method.

**Interview check:** Can SRP mean every class only one function? No, several functions serving one cohesive responsibility are valid; identify reasons to change.

### AR07. Dependency injection vs dependency inversion

DI supplies existing dependencies to objects rather than constructing them internally. DIP says high-level policy should depend on suitable abstractions. Constructor injection makes requirements explicit; framework-created Activities may need field injection. Manual DI is perfectly reasonable for a small project. Hilt/Dagger automate graph wiring and lifetime management, and should not be added solely to make a repo look sophisticated.

**Concept and purpose.** Dependency injection is supplying objects their required collaborators from outside rather than letting them instantiate concrete dependencies internally. Dependency inversion is design principle that high-level policy depends on meaningful contracts, with concrete implementations plugging into those contracts. DI can be manual or container-generated and doesn't require every type be interface; DIP concerns direction and substitution.

A ProductRepository receives ProductsAPI and ProductDao in constructor. Composition root decides how to create Retrofit and Room, owns shared resources, and passes fakes in tests. ViewModel receives repository contract or suitable type. Hilt automates graph creation/lifetime, but manual ViewModelFactory is valid. Constructor injection exposes required non-null dependencies; field injection may be needed for framework-owned components. Service locator retrieves hidden dependencies globally, making tests/lifetime less obvious.

**Interview check:** Why is DI helpful even if concrete repository injected? Caller no longer owns construction and can configure dependency/graph. Interface is useful when substitution needed, not automatic requirement.

### AR08. Error modeling, states and navigation

Preserve distinction between empty success, initial failure, refresh failure with content, append failure, unauthorized and cancellation. A sealed state is helpful for mutually exclusive alternatives; a data class with separate flags is better for independent operations such as refresh with old content. Keep navigation/UI concerns in UI, represent intent/state appropriately, avoid leaking raw HTTP internals or arbitrary exception text to the user.

**Concept and purpose.** Explicit error and state modeling turns vague booleans into meaningful conditions a screen can render and users can act on. Expected failures differ: network unavailable, HTTP auth/rate/permanent error, invalid response, validation, stale cache. Data layer classifies; domain decides retry/reconcile; UI maps to localized message and affordance. Cancellation is not generic error. Avoid throwing user-visible stack traces or representing failure as empty success.

Sealed states fit mutually exclusive phases; composite state fits existing content plus refresh loading or failure. Example list remains visible while append failed, with retry footer. Navigation is UI concern driven by user action or verified outcome, not repository holding NavController. Important outcome may need durable ID/status because transient event can be missed on rotation/process death. Define acknowledgement and one-off policy deliberately.

**Interview check:** Why separate empty from error? User shouldn't be told no products exist if network failed or local coverage incomplete.

### AR09. System-design answer template

1. Clarify functional and non-functional requirements and assumptions.
2. Identify UI, route, actions, state and lifecycle.
3. Decide domain rules, repository and data contract.
4. Choose source of truth, caching, database schema and query scope.
5. Define pagination/search/concurrency and refresh strategy.
6. Failure semantics, retries, stale data, process death and recovery.
7. Security, accessibility, logging, measurements and tests.
8. Discuss trade-offs: what is necessary, optional, and what you would not build.

**Concept and purpose.** Mobile system design evaluates whether you can turn requirements into a reliable client architecture and explain trade-offs. First establish functional behavior (search, paging, offline) and constraints (staleness, latency, dataset size, background, server API). Then define models/contracts and ownership before naming frameworks. Draw UI state/action, repository data read path, remote/local data sources and writes; identify what must remain true during failure.

Trace a user journey and counterexamples: initial cache empty, new search cancelling old, append failure, offline reopen, process death. Discuss authentication/privacy, consistency, memory/network budget, tests and observability. Explain alternatives, e.g. network PagingSource for simple online app vs Room + RemoteMediator when offline-first is required. Timeboxed interview: start working minimum, design incremental improvements with evidence. Use actual project for grounded decisions.

**Interview check:** What is a strong nonfunctional requirement? A measurable or agreed constraint (time-to-content target, size/TTL budget, data correctness) rather than generic "fast and scalable."

### AR10. Trade-off questions

**Why not put all logic in ViewModel?** It may work for a tiny screen; extract complex, reusable operations and data access to maintain independent tests. **Why not put everything in repository?** Data coordination is one responsibility; navigation and UI are not. **Why not use singleton for all dependencies?** Lifetime and resource cost matter. **How to test architecture?** Inject collaborators, use deterministic fakes and verify externally visible state/data outcomes.

**Concept and purpose.** Architecture trade-offs are choices among complexity, correctness, delivery time, maintenance and performance. More layers or abstractions do not automatically improve code. A simple project may need only screen, ViewModel, repository, API/DAO. As query scope/caching becomes more complex, separate validation, synchronization and persistence contracts become justified by distinct responsibilities and tests. Shared expensive instances may need scope; arbitrary singletons can retain state/Activity or mix accounts.

When asked why not another pattern, compare requirements: if only local observable list, simple Room Flow may suffice; for large demand-driven data PagingData reduces manual orchestration; if no offline requested don't invent sync engine. For current project correctness issues (mapping, transaction, cancellation, append fallback) deserve priority over mechanical Hilt/use case migration. Verify improvement with tests and metrics; be honest about limitations.

**Interview check:** How decide when to refactor? Evidence of duplicated logic, unstable invariants, change impact or inability to test, then choose smallest effective boundary.


## 4.1 Deep study — architecture driven by requirements and invariants

### AR-D01. Separation of concerns, two types of arrows and boundaries (AR01–AR04)

Architecture is a response to changes and constraints: backend contract evolves, local store must remain valid, UI must restore and tests need deterministic data. Separating concerns means limiting what a module must know. A dependency arrow describes what a class imports/calls; data-flow arrows describe runtime events/state. They need not have the same direction.

```mermaid
flowchart LR
    Screen -->|calls| VM[ViewModel]
    VM --> UseCase[Optional domain operation]
    VM --> Contract[Repository contract]
    UseCase --> Contract
    Impl[Repository implementation] -. implements .-> Contract
    Impl --> Remote[Remote service]
    Impl --> Local[Local DAO]
    VM -->|state| Screen
```

Android recommended architecture organizes UI and data layers, adding domain/use cases when reuse or complexity merits it. Strict dependency-rule Clean Architecture commonly places repository abstractions/domain models inside a framework-independent core and implementations in data; UI/data depend inward. Android practical architecture may place repository API in data layer, with optional domain depending on it. Both can be reasonable; don't conflate a diagram with Clean Architecture or insist every use case/repository gets an interface. Module boundaries (Gradle) enforce dependency direction better than folders; avoid module proliferation without independent build, reuse or ownership benefit.

For catalogue: Retrofit returns transport DTO; validation maps stable ProductId, optional fields; DAO entity maps storage; repository exposes observable catalogue/domain. Domain rules (e.g., availability/price eligibility) use plain Kotlin where appropriate, not Context. Presentation maps price to currency/locale using known contract and creates user-facing state. The same backend DTO shouldn't be passed to screen if it forces storage and UI to change together.

```kotlin
interface CatalogueRepository {
    fun observe(query: SearchKey): Flow<List<CatalogueProduct>>
    suspend fun refresh(query: SearchKey): RefreshOutcome
}
class ObserveCatalogue(private val repository: CatalogueRepository) {
    operator fun invoke(key: SearchKey) = repository.observe(key)
}
```

This particular use case merely forwards; omit it until it normalizes or orchestrates actual reusable logic. For large catalogue, return PagingData rather than List and adapt presentation accordingly. Decide boundaries based on use cases, not fashion.

**Follow-up:** If backend changes field snake_case to camelCase, which code changes? DTO/converter + mapper, not domain/UI unless semantics change. If storage migrates Room to another engine, repository contract remains stable if guarantees hold. What if API has one screen only? Small repo+VM sufficient. Is domain data model always different? No; separate when meaningful contracts differ.

### AR-D02. MVC, MVP, MVVM, MVI, Redux-style and UDF (AR02–AR03)

MVC historically separates model, view and controller, but Android Activity often mixes roles. MVP presenter issues view commands through interface; useful in imperative legacy UI, presenter lifetime/attachment must be managed. MVVM ViewModel exposes state/commands for UI to observe without holding View. MVI/UDF models inputs, state transitions and effects explicitly; reducers are often pure and serial, side effects owned outside reducer. These are design styles, not guarantees. Choose a single state owner and predictable flow.

```text
Intent: QueryChanged("shoe")
 -> state holder updates raw query immediately
 -> controlled effect computes debounced effective query
 -> repository observes data for that query
 -> state/result event associates effective query with generation
 -> UI renders; user retries -> new intent
```

Avoid two separate mutable sources for same value (TextField local + ViewModel query independently writing each other). Hoist state at appropriate scope. Derived values should be computed from canonical state rather than copied then manually kept in sync. UI logic (expanded card, focus, scroll) may belong in composable, screen business state in ViewModel, application data/persistence in repository; optional domain business operation combines relevant data. A single sealed state works for mutually exclusive screen phases, but a screen with data and refreshing/error simultaneously may need an immutable composite state rather than parallel booleans with invalid combinations.

```kotlin
data class ProductScreenState(
    val rawQuery: String = "",
    val effectiveQuery: String = "",
    val rows: List<ProductCard> = emptyList(),
    val refresh: Refresh = Refresh.Idle,
    val stale: Boolean = false
)
sealed interface Refresh {
    data object Idle : Refresh
    data object Loading : Refresh
    data class Failed(val reason: FailureKind) : Refresh
}
sealed interface Action {
    data class QueryChanged(val text: String) : Action
    data object Retry : Action
}
fun reduce(state: ProductScreenState, action: Action): ProductScreenState =
    when (action) {
        is Action.QueryChanged -> state.copy(rawQuery = action.text)
        Action.Retry -> state.copy(refresh = Refresh.Loading)
    }
```

Illustrative non-Paging model; in real Paging UI keep Paging load states, do not duplicate them as unrelated flags. Reducer Retry alone does not perform I/O; state/effect coordination separate. UI navigation usually responds to user event or modeled outcome; if outcome must survive process death use durable state/ID, not unacknowledged once-only emission. One-time snackbar can be ephemeral by design. Never put Activity/NavController in long-lived domain owner.

**Follow-up:** How prevent old results from changing newer state? Associate generation/query with result and cancellation; ensure update/DB ownership. Can MVI result in redundant boilerplate? Yes, a small screen can expose read-only StateFlow and methods. Which state should survive process death? Durable business data or small restorable parameters, not transient network progress by default.

### AR-D03. SOLID applied to actual failures (AR06–AR07)

SRP: distinguish a reason to change, not "one method/class." PagingSource may reasonably load from network and compute keys in simple app; adding multi-query cache transactions, retry policy and mapping can make SRP boundaries valuable. Example: move DTO validation to mapper, local consistency to repository/mediator, request error conversion to transport boundary.

OCP: extend stable policy through abstractions only when there is evidence of varying behavior. A RetryPolicy interface could permit transient retry vs no retry, but don't build a generic configurable engine for one endpoint. LSP: substitutions obey behavioral contract. Fake repository that ignores cancellation or returns stale out-of-query rows breaks test meaning. ISP: small client-focused contracts; don't inject a giant repository exposing authentication, image upload, products and analytics to screen needing only search. DIP: high-level policy depends on suitable abstraction; concrete system implementations injected from composition root.

```kotlin
interface ProductReader { fun observe(key: SearchKey): Flow<List<CatalogueProduct>> }
interface ProductRefresher { suspend fun refresh(key: SearchKey): RefreshOutcome }

class ProductViewModel(private val reader: ProductReader,
                       private val refresher: ProductRefresher) : ViewModel()
```

Split only if independent consumers or policy justify it; if same cohesive repository contract always needed, keep one. DI is mechanic of providing dependencies, DIP design direction. Service locator globally retrieves hidden dependencies, making callers/ownership harder to test; composition root constructs graph explicitly. Hilt automates graph wiring but cannot fix incorrect scopes or contracts (Part 9).

**Follow-up:** Why not force repositories to inherit a BaseRepository? It can couple unrelated error models/cache policies. Prefer composition of a shared request helper if it genuinely solves consistent boundary behavior. Is a singleton inherently SOLID violation? Not necessarily, resource lifetime may require it; global access and hidden state are the issue.

### AR-D04. Source-of-truth, read/write paths, state machines and errors (AR05, AR08)

Read source is where UI gets authoritative presented data. Server can still be canonical business authority; Room is canonical local projection. Writes may be network-first for consequential operation or offline queued for suitable domain. If UI observes two independent sources and picks newest by timing, conflicting ordering/error semantics emerge. Choose a single observed store and make writes atomic for related local data. Explicit freshness means "last synced 10 minutes ago / cached subset" rather than false claim of live inventory.

Example purchase-like mutation (not implemented in sample): UI submits once with stable operation ID, repository tracks Pending, sends idempotent mutation supported by server, checks status after timeout, writes Confirmed/Failed into local model. State changes have legal transitions; don't set Confirmed solely because spinner disappeared. For catalogue reads, local stale state may coexist with refresh failed. Define empty when successful complete query returns zero, not when I/O fails.

Error responsibility: classify transport/HTTP/decoding/invariant in data; map to domain policy, then UI strings/actions. Logging technical detail belongs in diagnostics, never expose secrets. Expected domain outcome can be sealed; don't catch all Throwable and convert to error. A Retry action should know which operation failed and whether replay safe. Cancellation not business failure.

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Pending: submit with operationId
    Pending --> Confirmed: authoritative success
    Pending --> Unknown: timeout / lost acknowledgment
    Unknown --> Confirmed: reconcile
    Unknown --> Failed: authoritative failure
    Pending --> Failed: permanent rejection
    Failed --> Pending: deliberate safe retry
```

**Follow-up:** Why not store error as String? Loses reason, retry policy, localization and tests; map typed failure to display string. Can repository return Flow<Result<T>>? Yes with coherent semantics, or separate state and exceptions as appropriate; define cancellation. Should navigation be data-layer event? No. UI gets outcome and decides presentation/navigation.

### AR-D05. Modularization, domain operations and interview design choices (AR09–AR10)

Use package-by-feature for cohesion when app grows; feature modules can depend on shared data/core contracts rather than each other. Avoid cyclic dependencies and global "utils". Composition root provides account session scope and resources. For a small practice app, packages plus manual DI may be most readable. For large brokerage app, durable data and cross-feature use cases (transactions, documents, client profile) may justify modules; shared UI library needs clear API and no feature-specific coupling.

Design interview answer sequence: clarify functional requirements, nonfunctional constraints and invariants; draw read/write path; define state model, API/DB schemas and data ownership; explain lifecycle, concurrency, errors, security, performance/test approach; name deferred improvements. Example: list/search + offline, start with repository+Pager+VM. If backend only offset, store progress by query, document drift; if single offline page is accepted, explicitly say partial cache and UI. If production offline-first required, Room source + mediator transaction and local query membership. Strong answer compares alternatives, not "always MVI/Clean/Hilt."

**Exercise:** refactor a sample GodViewModel that calls Retrofit, parses JSON, updates database and sets navigation directly. Propose interfaces, map errors, state transition and unit/integration tests. Then remove any wrapper not solving a problem. Explain reason for each layer.

**Study references:** [Guide to app architecture](https://developer.android.com/topic/architecture), [Architecture recommendations](https://developer.android.com/topic/architecture/recommendations), [UI layer](https://developer.android.com/topic/architecture/ui-layer), [Data layer](https://developer.android.com/topic/architecture/data-layer), [Domain layer](https://developer.android.com/topic/architecture/domain-layer).

---
# Part 5 — Advanced Kotlin and concurrency scenarios

This chapter is the applied continuation of Parts 1–2. The original conversation revisited Kotlin fundamentals, so this handbook reinforces important distinctions through production questions.

### V01. Ten requests get 401 simultaneously — how do you avoid a refresh storm?

Attach the latest token in an interceptor; use a central refresh coordinator that performs single-flight refresh and rechecks whether another request has already refreshed. Bound attempts, exclude refresh endpoint from recursive authentication, atomically store rotated credentials, prevent late refresh from restoring a logged-out session. Retry only safe/idempotent requests or requests supported by idempotency keys.

**Concept and purpose.** Token refresh storm occurs when multiple concurrent requests fail because the same access token expired and each starts its own refresh. This wastes backend resources, can invalidate rotating tokens and causes incorrect session state. A centralized coordinator implements single-flight policy: compare rejected token/session with current credentials, allow one refresh for stale version, make waiters reuse accepted result. A Mutex can serialize suspending callers in a repository coordinator, but must repeat token check inside lock; otherwise ten waiters each refresh serially.

A session generation/version prevents late refresh response from reinstalling old credentials after logout or account switch. Bound retries and avoid recursive refresh endpoint; distinguish invalid session from transient failure; don't replay non-idempotent operation without supported policy. OkHttp Authenticator callback normally synchronous, so use thread-safe compatible coordinator and avoid deadlock/dispatcher starvation, not blindly suspend inside it. Store token safely and redact logs.

**Interview check:** What if first refresh fails? Share/classify failure and coordinate backoff or sign-in; don't let every waiter immediately retry. Account/session generation must match before storing new token.

**Follow-up:** A Mutex around refresh without a token recheck still allows ten sequential refreshes. A synchronous OkHttp Authenticator may need coordination compatible with its calling threads; don't blindly `runBlocking` on a saturated dispatcher. Avoid deadlock if refresh uses same limited client executor. Invalidation and logout should be tied to session generation.

### V02. Dashboard requests with mixed criticality

For profile and required account permissions, failure can invalidate the whole dashboard; use `coroutineScope`. Independent recommendation and analytics operations may fail independently; use supervised children with explicit exception handling. Return a partial state if product requirements allow it rather than leaving an uncaught launch exception. A screen ViewModel owns UI work; application-scoped analytics must have an explicit lifetime.

**Concept and purpose.** Dashboard often requests independent data such as profile, permissions, stats and offers. Parallel async improves critical path when tasks independent, but failure policy depends on business criticality. coroutineScope makes children one logical operation; non-cancellation failure may cancel siblings, appropriate when required data missing makes screen invalid. supervisorScope permits independent failures, but the child or awaited result still needs explicit handling.

Represent optional sections as Loading/Ready/Failed independently; mandatory profile failure can fail whole screen while offer error retains other sections with retry. Avoid one loading Boolean for multiple requests. For 100 independent calls, don't launch unlimited work: server batch endpoint or bounded in-flight concurrency; Semaphore controls permits through suspensions. Cancellation on screen exit stops obsolete work, not durable write.

**Interview check:** Why not catch all exceptions and display empty offers? It implies genuine no offers and swallows cancellation; return meaningful typed unavailable state.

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

**Concept and purpose.** Asynchronous operations complete according to latency, not order invoked. A user types query A then B, but A may arrive later and overwrite B. Search is a latest-value problem: normalize and dedup meaningful query, choose debounce timing, use flatMapLatest for new query stream; uncaught recoverable error inside one query shouldn't kill all subsequent searches.

Assign effective query/generation to UI result and persisted membership. While debounce pending, raw text and searched query may differ, so define if previous list remains visible temporarily. Even if cancellation prevents most old updates, response already committed to database may remain or callback might race. A write guard and query-specific cache prevent outdated A from corrupting B. Test fake A slow, B fast and A->B->A to prove generation check beyond comparing query string.

**Interview check:** Why is flatMapMerge wrong here? It can emit old query and latest query interleaved; search results must belong to current accepted query.

**Follow-up:** Why put catch inside the inner flow? A recoverable error should fail that query, not permanently terminate the outer query stream. With Paging 3, the PagingSource reports `LoadResult.Error`, not a manual list Result.

### V04. Loading-state races

If request A sets `isLoading = true`, request B starts, then A's `finally` sets `isLoading = false`, the UI may hide B's loading indicator. Emit a complete state from the active generation or update by request identity; distinguish independent operations. A shared Boolean cannot accurately represent multiple operations.

**Concept and purpose.** A single isLoading flag cannot represent multiple concurrent operations if each task sets true on start and false in finally. Old task may complete after new starts, hide spinner for ongoing work or set misleading error. Race stems from state ownership and operation correlation, not just needing atomic Boolean.

Model independent sections or one complete state for active generation. An active request token can guard updates: update only if expected generation still matches. For shared concurrent counter, atomic reference count may show aggregate loading but still needs meaningful error/current-result ownership and correct cancellation. For Paging use source/mediator load states for refresh/append instead of duplicating flags. Existing content with background refresh should not disappear.

**Interview check:** Does MutableStateFlow.update alone fix loading race? It ensures one atomic value update, not semantic correctness. Obsolete update must be rejected by generation or appropriate state model.

### V05. Coroutine cancellation and CPU-heavy work

`flatMapLatest` and `collectLatest` don't immediately terminate arbitrary blocking code. Use appropriate suspend APIs, cancellation checkpoints for loops, isolate non-cancellable operations, avoid stale side effects, and test that cancellation does not emit an error or mutate a cache after the new query begins. `withTimeout` cancels its child work, but can't undo a committed remote change.

**Concept and purpose.** Cancellation is cooperative; high-cost CPU work can monopolize a thread until it reaches a cancellation check. Coroutine timeout or flatMapLatest cannot forcibly rewind computation or remote effects. For CPU mapping/analysis, move to Default when appropriate and periodically ensureActive/yield based on cost; for blocking external API, choose supported cancellable/interruptible bridge and dispatcher rather than assume coroutine syntax makes it nonblocking.

Resource operations need owner lifecycle: register and unregister callbacks, close stream/buffer, cancel network and stop audio on defined session end. Keep bounded cleanup in finally; do not continue obsolete computation through NonCancellable. Tests should use controlled barrier to prove old task stops before further state writes when possible, and separately verify query/cache scoped update when cancellation races with completed work.

**Interview check:** What if timeout occurs after server successfully accepted action? Outcome is unknown to client; use operation ID/status reconciliation rather than blindly retry.

### V06. Ticket booking, payment or offline writes

UI guards duplicate taps; Mutex can serialize local access, but the server/database must enforce the invariant atomically (unique constraint/transaction/conditional update). An HTTP timeout is ambiguous: the operation may already be complete. Use server-supported idempotency key and query status before retrying. Durable offline outbox entries must not disappear if process dies; avoid `conflate` or fire-and-forget Channel for consequential writes.

**Concept and purpose.** Concurrency correctness in ticket booking or payment-like systems spans multiple scopes. UI should guard duplicate taps, but local synchronization only coordinates operations in one process. A Room transaction ensures local atomicity, not remote reservation; backend must enforce seat/stock constraints with server transaction/conditional mutation. A client timeout can happen after backend accepted request, so repeating non-idempotent mutation risks double effect.

Use stable operation ID and server-supported idempotency across retries, model Pending/Unknown/Confirmed/Failed and reconcile authoritative status. For offline-eligible writes, persist optimistic local change plus outbox operation in same local transaction; worker retries and reconciles under durable ownership. Never confirm consequential operation just because client queued it or spinner stopped. Handle conflict and cancellation explicitly.

**Interview check:** Why is Mutex insufficient for two users booking same seat? They use different app processes/devices; only server authority can enforce shared invariant.

### V07. StateFlow mutation, atomicity and Compose

`_state.update { it.copy(...) }` is atomic for the holder, but the transformation should be side-effect-free because it may be invoked multiple times under contention. Avoid mutating nested collections or using an existing mutable DTO as a long-lived StateFlow state object. Immutable UI models clarify rendering and equality.

**Concept and purpose.** StateFlow holds latest state and conflates equal values. If nested mutable list changed in place, old state already points to changed data, and emission/composition comparison may see no difference. Immutable state snapshots make transitions meaningful and previous state stable. update atomically reads current state, applies transformation and attempts new value, retrying if contention; transformation can execute multiple times and therefore should not perform side effects.

Use copy with new collections and pure reducer; derive redundant values from canonical data when possible to avoid inconsistent combinations. If separate flows represent one invariant, combining can briefly produce mismatched states; one composite state or DB transaction appropriate. Compose only observes reads of actual observable state; merely changing a Kotlin var inside DTO won't necessarily notify UI.

**Interview check:** Why shouldn't network calls/analytics run inside update lambda? Atomic retry means lambda may run multiple times, causing repeated effects.

### V08. Advanced follow-up drill

- Why does `suspend` not automatically switch dispatcher? It enables suspension; implementation/context decide execution.
- How does `cachedIn` differ from `stateIn`? Paging caches a generation and its loaded pages within a scope; StateFlow gives latest state, not PagingData reuse semantics.
- `Flow.catch` vs `try/catch`? `catch` handles upstream flow errors; the coroutine hierarchy and collector exceptions still matter.
- `buffer` vs `conflate` vs `collectLatest`? Overlap, skip, cancel prior processing respectively; use only if semantics allow loss/cancellation.
- Can a SharedFlow guarantee delivery when UI is absent? Not without appropriate replay/ownership/durable state, and replay has redelivery implications.
- Why preserve `CancellationException`? Control flow, not a failure UI state.
- What survives rotation vs process death? Owner-retained ViewModel vs persisted state/data, respectively.
- Where should retry logic live? At the boundary that knows error classification, operation idempotence and requirements.

**Concept and purpose.** Advanced concurrency questions test reasoning about ownership rather than memorized operators. Start by identifying what must be processed exactly/at least once or only latest, whether result outlives screen, how failure propagates, and which mutable resource is shared. Then choose coroutine scope, Flow operator, synchronization, and durable state. The same operator can be right for UI input and wrong for writes: flatMapLatest suits search but cancels previous booking request; conflate suits latest position but loses historical event.

Use concrete scenarios: per-query cache isolates writes after cancellation; scope owner prevents abandoned screen subscriptions; retry must preserve operation identity; state snapshot avoids invisible mutation. Explain observable failure state and deterministic test. If uncertain about scheduler ordering, identify guarantees and avoid overclaiming exact interleaving.

**Interview check:** How would you answer a tricky output question? Draw parent-child jobs, dispatcher and suspension points, then state guaranteed order vs scheduling-dependent order.


## 5.1 Deep study — solve concurrency scenarios, don't memorize operators

### V-D01. Single-flight authentication and session versioning (V01)

**Requirement:** multiple requests receive 401 using token T1. Only one refresh request should be necessary for that stale token; callers should retry once with T2 if account/session still active. Rest of failure policy: refresh failure invalidates session as appropriate; don't endlessly retry 401 or refresh a logged-out account. Network Authenticator is commonly synchronous, so don't paste suspending code into its callback without a compatible design.

Timeline:
1. A and B send T1, both challenged.
2. A enters coordinator. Check current session/generation and token; if still T1, refresh once.
3. Commit T2 only if session generation unchanged. Leave lock.
4. B enters: current token differs from rejected T1, reuse T2 and avoid another refresh.
5. If logout occurs during refresh, session generation increments and stale result cannot install T2.
6. Retry only with policy for endpoint/replay/idempotence; limit chain and use separate refresh client if recursion/starvation risks.

```kotlin
// Suspended repository-level coordinator sketch; not an OkHttp Authenticator.
class RefreshCoordinator(private val store: SessionStore, private val api: RefreshApi) {
    private val gate = Mutex()
    suspend fun tokenAfter401(rejected: SessionSnapshot): String? = gate.withLock {
        val now = store.current() ?: return@withLock null
        if (now.generation != rejected.generation) return@withLock null
        if (now.token != rejected.token) return@withLock now.token
        val fresh = api.refresh(now.refreshToken)
        // Store must check generation atomically with logout/session changes.
        if (store.replaceIfGeneration(now.generation, fresh)) fresh.token else null
    }
}
```

Lock spans one deliberate remote refresh; waiting coroutines suspend. If first refresh fails, other waiters may attempt again unless error state/backoff is coordinated; production single-flight can share an in-progress Deferred/outcome tied to session and define failure/retry cooldown. Don't log tokens. With authenticator, use supported blocking coordination separate from saturated HTTP worker pools and bounded timeout; validate actual OkHttp behavior.

**Follow-ups:** Why token recheck after lock? Stops serial redundant refresh. What if logout occurs during request? Conditional install by session generation. Why not synchronized with suspend call? JVM monitor can block thread and suspension isn't safe inside arbitrary monitor. What if original POST had side effect? Repeat only with server-supported semantics/idempotency and auth policy.

### V-D02. Fan-out/fan-in, partial success and bounded concurrency (V02)

Clarify which data is mandatory. Profile/authorization failure may need sign-in; recommendations can show independent retry. Use structured parallelism where independent; don't launch 500 requests simultaneously on a list. Batch server endpoint if possible, otherwise bounded concurrency with Semaphore or dispatcher policy appropriate to work. Semaphore permit held across suspension can bound in-flight operations; limitedParallelism controls execution segments, not necessarily in-flight network requests.

```kotlin
sealed interface Section<out T> {
    data class Ready<T>(val data: T) : Section<T>
    data class Failed(val kind: FailureKind) : Section<Nothing>
}
suspend fun <T> optional(block: suspend () -> T): Section<T> =
    try { Section.Ready(block()) }
    catch (e: CancellationException) { throw e }
    catch (e: IOException) { Section.Failed(FailureKind.Network) }

suspend fun dashboard(): DashboardState = supervisorScope {
    val profile = async { api.profile() }
    val offers = async { optional { api.offers() } }
    val stats = async { optional { api.stats() } }
    DashboardState(profile.await(), offers.await(), stats.await())
}
```

If mandatory profile fails and await throws, scope body failure cancels rest. Optional HTTP failures need classification too. Progressive UI can expose section state separately as completed instead of waiting for whole result; preserve generation and lifecycle. Parallel requests can be slower under radio/backend limits; measure.

**Follow-up:** Why not let two widgets update a Boolean loading? Represent each section phase. How make 200 downloads bounded? Semaphore permits per active download, release in finally, queue/backpressure and cancellation; prefer batching if possible.

### V-D03. Search race and state machine with generation guard (V03–V04)

Cancellation is a control signal, not proof that all side effects are impossible. Callback/old request may complete after new input, and DB write made earlier cannot be undone. Use ownership identity (query and generation), tie UI updates to accepted generation, and scope persisted data by query. Generation allocation + check must occur under serialized state owner or atomic conditional update.

```kotlin
data class SearchSnapshot(val generation: Long, val query: String,
                          val rows: List<Product>, val loading: Boolean)
fun applyResults(expected: Long, rows: List<Product>) {
    _state.update { old ->
        if (old.generation != expected) old
        else old.copy(rows = rows, loading = false)
    }
}
```

No side effect in update; it may run repeatedly. A generation check in UI cannot fix unrelated cache writes; DB query membership and generation/revision checks in transaction need separate policy. Distinguish raw query text from searched query. Error must include generation too. Avoid global isLoading toggled from finally of obsolete request.

**Predict:** request A 1000 ms, request B 100 ms, B starts 200 ms later. If no guard and no cancel, B displays then old A overwrites. Latest cancels old collection but stale write can remain. Test fake API with controlled completion/cancel, assert current query and local scope. If old text remains visible while debounce pending, decide UI label; not necessarily a defect if deliberate.

**Follow-ups:** Why not assign results only if query string same? A -> B -> A can reuse same query with different generation; generation or revision helps. What if new request fails? Keep same-query stale results if policy permits, show failure, never mislabel A as B.

### V-D04. CPU, resource cleanup, cancellation and structured timeouts (V05)

A coroutine computation on Default can monopolize CPU until checking cancellation. Partition work and ensureActive periodically; check before expensive mapping/writing. Use main-safe I/O APIs, avoid holding Activity reference. Multiple expensive operations compete for CPU even on correct dispatcher; benchmark and bound. Timeout should reflect meaningful operation deadline, not arbitrary 500 ms. A network or recorder resource must have one well-defined owner, cleanup in finally/onClose, and state transitions that reflect cancellation rather than generic error. For audio/voice-like streams, producer/callback and playback consumer have distinct resource lifetimes; avoid unbounded queued audio, preserve ordering and define backpressure appropriate to use.

```kotlin
suspend fun analyze(items: List<Item>): List<Metric> =
    withContext(Dispatchers.Default) {
        buildList {
            items.forEachIndexed { i, item ->
                if (i % 100 == 0) ensureActive()
                add(analyzeOne(item))
            }
        }
    }
```

Checkpoint may be too infrequent for expensive analyzeOne; inspect actual cost. For cancellation of blocking I/O use supported cancellation/interruptible boundary; do not wrap all in NonCancellable. If external cleanup needs a suspension, restrict it to bounded cleanup.

**Follow-up:** Why does cancellation of a child not undo previously emitted state? It's already visible; publish resulting current state under owner policy. Why don't timeouts prove remote failure? Server may already have committed.

### V-D05. Atomicity, idempotence and durable work (V06)

Three scopes of consistency:
- process-local: Mutex/atomic update/actor controls callers in one process;
- local persistence: SQL transaction groups modifications and constraints;
- distributed: server database/operation protocol enforces cross-client invariants.

Booking/payment-like operation: UI disables repeated submission but cannot enforce exclusivity. Server atomically checks available resource and reserves/creates operation with unique key. Client uses stable operation ID for retry, persists Pending or Unknown if needed, reconciles status after lost response. Never treat timeout as "not booked". Optimistic state can improve responsiveness but must be labeled and reversed/reconciled. For ordinary offline writes, outbox item stored in same local transaction as changed row; unique op ID + server idempotence, retries and conflict strategy. Network call cannot run in atomic local transaction with server; model failure boundary.

```text
Local tx: write optimistic record with pending opId + outbox row.
Worker: dequeue eligible operation -> send opId -> classify response.
Local tx: update confirmed version + remove/mark outbox row.
Crash between network and local tx? Repeat same opId or query status.
```

**Follow-up:** Can at-least-once worker execute twice? Yes, design idempotent handler. Is optimistic checkout always appropriate? No, user must see pending and authoritative confirmation. Can Mutex across workers suffice? No across process/restart or server races.

### V-D06. Atomic state updates, immutability and event loss (V07–V08)

StateFlow update transform can retry, so never send analytics/perform network inside it. Immutable snapshots protect equality and reduce ambiguous mutations. Atomic lastWriteWins is not logically correct for every change. If several fields share an invariant, update a single state or transaction; separate flows combine may temporarily expose inconsistent combination. If independent, separate states may reduce coupling.

```kotlin
data class Selection(val ids: Set<Int> = emptySet(), val submitEnabled: Boolean = false)
fun toggle(id: Int) {
    selection.update { previous ->
        val next = if (id in previous.ids) previous.ids - id else previous.ids + id
        Selection(next, next.isNotEmpty())
    }
}
```

Prefer derive submitEnabled from ids when inexpensive to avoid duplicate state. If adding from callbacks aim single logical owner. Concurrent collectors or actor loops must distinguish critical events from latest state; buffer limits and process loss. Use deterministic tests and fake callback timings.

**Output-based drills with answers**
- Two async tasks where second requires first: sequential dependency, concurrency does not improve critical path unless independent work.
- launch failure under a normal coroutineScope before await: siblings cancel; await isn't the only propagation path.
- cancel while catch(Exception) maps to cache: wrong; rethrow CancellationException.
- SharedFlow(replay=0) emits before UI subscribes: can be lost, not a reliable notification queue.
- A finishes while B loading: stale finally cannot set screen idle; compare generation.
- Atomic counter increments vs read-copy-write: latter race, update/atomic works for single holder.
- A non-reentrant mutex acquired twice by same coroutine: possible deadlock; design no nested acquisition.
- 401 during logout: old session cannot resurrect; generation-conditioned commit.
- withContext(IO) around blocking call then main waits via runBlocking: still blocks caller; use suspend entry.
- PagingData stateIn vs cachedIn: ordinary hot sharing doesn't provide paging event reuse/generation semantics.

**Hands-on:** Build small fake API that responds out of order, returns HTTP 401 twice, and fails append. Use virtual test time, verify generation and token refresh count, cancellation and error visibility. Extend to local outbox only after defining server contract. Explain what you would intentionally not implement in a simple practice app.

---

# Part 6 — Android UI, Compose, Views and rendering

### UI01. XML vs Compose — which is better?

Traditional View UI builds a view hierarchy and imperatively updates view properties; Compose describes UI from state and manages composition, layout and drawing. Both coexist using `ComposeView` / `AndroidView`. Use existing code/team constraints: no automatic rewrite or performance superiority. Test user-visible behavior in either toolkit.

**Concept and purpose.** XML/View system builds a tree of Android View objects, measuring and laying out widgets and imperatively changing properties through code or bindings. Jetpack Compose is declarative: a composable function describes what UI should look like for current state; runtime tracks state reads and updates affected composition/layout/draw work. Both use Android's window/input/rendering infrastructure, and both can be combined via ComposeView and AndroidView. Compose doesn't remove need for lifecycle or performance design.

For product screen using Views, RecyclerView adapter binds products, ViewModel LiveData/Flow updates adapter and text state. Compose LazyColumn receives paging items, query comes from observable State, event callbacks update ViewModel. Compose reduces imperative UI synchronization, but migration, team familiarity, existing widgets, accessibility/testing and performance measurement matter. A simple existing optimized XML screen may not need rewrite.

**Interview check:** Is Compose intrinsically faster? No, rendering/architecture/implementation/device workload determine performance; compare release-like benchmark rather than assumptions.

### UI02. Recomposition, layout, draw and skipping

Recomposition re-executes affected composable scopes when observed inputs change. Compose may skip unaffected scopes. Composition is distinct from layout and drawing, and not every update requires all stages. Recomposition itself is normal; optimization matters if there is measured overhead. Strong skipping and compiler configuration affect skipping behavior—unstable parameter does not necessarily force every recomposition.

**Concept and purpose.** Composition constructs/updates UI tree based on composable inputs and remembered state. Compose compiler/runtime track groups, restartable scopes and observable state reads. When relevant Snapshot State changes, Recomposer schedules invalidated scopes to execute again; eligible scopes with unchanged inputs can be skipped. This is recomposition, not a complete Activity recreation. After composition, layout measures child constraints/size and determines placement; draw creates visual commands.

State read location matters: if read during composition, change can invalidate composition; read in layout or draw may invalidate those later phases without reexecuting earlier work, depending dependencies. Example changing scroll offset for draw/placement can avoid expensive recomposition if read at appropriate phase. Code in composable body should be cheap/pure because recomposition can repeat or be discarded. Skipping depends on compiler version/stability/strong-skipping settings; no universal rule all unstable inputs always recompose.

**Interview check:** If a Text updates, does whole screen redraw/recompose? Only affected work is generally scheduled per state dependencies and runtime; verify actual behavior with tools, not assume.

**Follow-up:** How do you debug frequent recomposition? Layout Inspector and traces, identify expensive work/state reads, stable keys, immutable models, move calculations outside hot paths and measure frame time. Recomposition count alone is not a performance score.

### UI03. State hoisting, remember, saved state and ViewModel

Hoist state to the lowest common owner that needs it. Child accepts value/callback. Local UI state can use `remember`; supported lightweight restorable state uses `rememberSaveable`; screen/business state belongs to ViewModel, with `SavedStateHandle` for restorable arguments; durable data belongs in storage. `remember` survives recomposition, not leaving the composition or system process death.

```kotlin
@Composable
fun ProductSearch(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(value = query, onValueChange = onQueryChange)
}
```

**Concept and purpose.** State hoisting moves mutable ownership to the lowest common component that needs to read/write it. A stateless child takes value plus event callback, so parent or ViewModel controls source of truth. This improves reuse, preview/testing and avoids duplicated state synchronization. Local UI state such as expansion may live in composable; search query driving repository belongs to screen owner.

remember retains object/value at composition location across recompositions until group removed or key changes; it doesn't survive arbitrary recreation. rememberSaveable uses supported saving/restoration mechanisms for small UI values; ViewModel retains screen state across configuration where owner retained, SavedStateHandle restores small parameters on process recreation when available. Durable products belong Room. Avoid remember { mutableStateOf(externalQuery) } if external changes need reflect, unless deliberate editable draft with synchronization policy.

**Interview check:** Why doesn't every UI state belong in VM? Only state needed for shared screen/business logic should live there; local component focus/animation state can stay close to UI.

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

**Concept and purpose.** Compose functions may execute repeatedly or be skipped/discarded. Side effects are operations interacting outside UI description (network, listener registration, analytics, coroutine) and must run in controlled ownership to avoid repeated I/O or leaks. LaunchedEffect(key) starts composition-owned coroutine on entry, cancels/restarts when key changes and cancels when removed; use key representing work identity. DisposableEffect registers resource and supplies cleanup on key change/removal. SideEffect runs after successful composition and is appropriate for publishing rendered state externally, not long async work.

rememberCoroutineScope gives scope for event-triggered work (e.g. button scroll animation). produceState converts async/callback external source to Compose State with producer lifetime. rememberUpdatedState keeps latest callback accessible within long-lived effect that should not restart for callback changes. Example timer once per presence can use LaunchedEffect(Unit) and current callback holder; productID-specific effect key should change for new product. Business network loading usually belongs in VM.

**Interview check:** Does LaunchedEffect(Unit) mean exactly once in app? No, once during that composition entry; removing and inserting it restarts. Composition lifetime and Android STARTED are also separate.

**Follow-up:** Why not start networking in composable body? Recomposition may repeat it with no clear cancellation. Screen work typically belongs in ViewModel and reactive state changes drive it.

### UI05. `derivedStateOf`, stability and snapshots

`derivedStateOf` is useful when input changes more frequently than the derived result consumed by UI, e.g., first visible item > 0. It has overhead; unnecessary for simple cheap calculations. `@Immutable` and `@Stable` are contracts, not magic. A stable model's changes must obey observable guarantees. `data class` with mutable properties is not automatically immutable. `CompositionLocal` supplies scoped values (theme/context-like), not hidden global business dependencies.

```kotlin
val listState = rememberLazyListState()
val showTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
```

**Concept and purpose.** Compose snapshot system provides observable state and tracks reads to invalidate affected work. mutableStateOf stores value and uses mutation policy (commonly structural equality) to determine changes. A plain mutable ArrayList isn't automatically observable, and data class with mutable members doesn't become immutable. @Stable/@Immutable describe contracts about observable mutation and equality; incorrect annotations can cause skipped updates. Strong skipping behavior depends compiler version; stable params may compare equality, unstable identity in supported mode.

derivedStateOf is useful when frequently changing input produces less frequently changing result, e.g. visible item index changes but showTop remains true after first scroll. It avoids unnecessary downstream updates, but has overhead; don't use it for trivial concatenation of equally frequent state. CompositionLocal supplies scoped implicit context such as theme; avoid hiding business dependency. snapshotFlow bridges tracked snapshot reads into Flow for observations like scroll, with equality behavior and pure read block.

**Interview check:** Why might same mutable product DTO not re-render? No observable state assignment/equality change, and same identity may be skipped; expose immutable domain/UI state snapshots.

### UI06. LazyColumn vs Column and RecyclerView

Column composes all children; LazyColumn composes/layouts items as needed. Stable unique keys preserve identity through inserts/reorders; contentType enables reuse patterns for mixed structures. In RecyclerView, ViewHolders reuse row views, ListAdapter/AsyncListDiffer and DiffUtil help compute targeted updates, payloads handle changed fields. Avoid `notifyDataSetChanged` by default for every change, incorrect stable IDs and mutable item lists.

```kotlin
LazyColumn {
    items(products, key = { it.id }, contentType = { "product" }) { product ->
        ProductRow(product)
    }
}
```

**Concept and purpose.** Column composes all children and lays them out, suitable for small fixed UI. LazyColumn composes/measures items as needed around viewport with prefetch/retention policy, reducing work and memory for large lists. Stable unique keys identify items across insertion/reorder; contentType groups compatible item compositions for reuse. Key is identity, not position or mutable hash. LazyListState manages scroll; preserve for same query and reset deliberately for new accepted query.

RecyclerView ViewHolder recycling achieves similar incremental row reuse in traditional View UI. Adapter binds data, layout manager positions and DiffUtil/ListAdapter compute targeted changes from stable identity and content snapshots. Reusing mutated list can break diff comparisons; using notifyDataSetChanged blindly loses efficient updates. Image request binding should cancel obsolete loads. Compose also needs sensible sizing, correct constraints and efficient row content.

**Interview check:** Why key index causes state to attach to wrong product after insert? Composition identity follows position rather than stable item; use immutable ID and handle duplicates at data boundary.

**Follow-up:** What is wrong with `hashCode()` as a missing-ID key? Collisions, equality-driven instability when fields mutate, and identity not guaranteed. Validate server ID or define stable synthetic identity explicitly.

### UI07. Paging UI and load states

`collectAsLazyPagingItems()` presents a PagingData generation and exposes itemCount, indexed access (which informs prefetch), and refresh/append/prepend load states. `retry` retries failed loads; `refresh` requests a new generation. Distinguish full-screen initial loading/error when no items exist from footer append loading/error and refresh failure with existing content. An empty state should correspond to completed successful refresh and no items, not a cache miss/failure. In RemoteMediator, source and mediator states can differ; read the appropriate combined/source/mediator states for UX.

**Concept and purpose.** Paging 3 UI adapters translate PagingData generations into incremental row access and load state information. collectAsLazyPagingItems collects page events, exposes itemCount and nullable indexed entries where relevant, accesses item positions to signal demand and allows refresh/retry. PagingConfig determines prefetch/placeholder policy; placeholder-disabled list contains loaded values, no need to create full total placeholders.

Refresh represents initial/new generation, append loads later page, prepend previous if supported. Retry repeats failed loads in same generation, refresh starts new. UI should render full-screen initial loading/error only if no usable rows, keep rows on append or background refresh failure, show footer retry and nonblocking stale indicator. Empty state requires completed successful relevant query, not cache miss or debounce. With RemoteMediator, local source and remote mediator load states may differ; local data usable while network sync fails.

**Interview check:** If fallback returns cached Page on append failure, does retry show? No error state; current design can duplicate items/stop pagination and hide real failure. Report Error for failed append.

**Follow-up:** What if an offline cached list is shown but sync fails? Keep list usable and show offline/retry status; don't hide failure completely or show a blank screen.

### UI08. Android rendering, frame deadlines and jank

View measure determines size, layout positions, drawing records visual output. Compose composition/layout/draw are separate. Main/UI thread and graphics/rendering components collaborate. At 60/90/120 Hz display refresh intervals are about 16.67/11.11/8.33 ms respectively; these are not fixed per-app guaranteed CPU budgets. Jank occurs when presentation is irregular/misses deadlines. Overdraw means pixels drawn multiple times. Avoid expensive layout/drawing/bitmap processing and main-thread I/O; measure first.

**Concept and purpose.** Rendering produces visible frames from UI descriptions. View measure chooses size based on constraints, layout places elements, draw records visual content; Compose composition adds state-to-tree phase before layout/draw. Choreographer aligns frame-related work with display timing; main thread handles input/measure/layout/draw-command recording, render thread/GPU/compositor participate in hardware-accelerated pipeline. Exact internal pipeline varies device/OS.

At 60 Hz interval ~16.67ms, 90 ~11.11ms, 120 ~8.33ms; app stages may pipeline and don't each have entire interval. Missing deadline or irregular presentation produces jank. Expensive layout, allocations/GC, image decode, heavy main I/O, overdraw or GPU work can contribute. Recomposition count isn't equivalent to jank. Trace actual frames to find bottleneck. On screen with large product images, request correct decode size and avoid unnecessary row transformations.

**Interview check:** Why does faster API not always mean smooth scroll? Main/render workload, bitmap memory, scheduling and layout are separate; observe frame timing and trace stages.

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

**Concept and purpose.** Custom views allow drawing specialized interface beyond standard widgets (whiteboard, progress circle, charts). Canvas provides drawing operations and coordinate space, Paint determines color/stroke/style, Path represents geometry. Framework calls onMeasure for size, onSizeChanged for geometry recalculation, onDraw to record draw commands; invalidate schedules redraw when visuals change, requestLayout when size/position requirements change.

Avoid allocating Paint/Path repeatedly in onDraw, performing blocking I/O or expensive computations every frame. Capture touch DOWN/MOVE/UP/CANCEL, initialize stroke, update geometry and invalidate aligned to frame where appropriate. Reuse resources and measure trade-offs. Compose Canvas uses DrawScope and transforms, dp-to-px conversion; drawWithCache may reuse draw-time computations where beneficial. Native rendering/Skia not automatically faster; quantify bottleneck and JNI overhead.

**Interview check:** If stroke color changes but dimensions same, requestLayout needed? Normally no, redraw via invalidate; layout only when size/layout affected.

### UI10. Image loading and cache behavior

Coil/Glide handle asynchronous image loading, request lifecycle, memory/disk cache and size-aware decode. Set meaningful accessible description or null for decorative images; provide loading/error placeholder; avoid original-resolution bitmaps and heavyweight transformations. Image cache is independent of Room data cache; storing URL is not storing pixels. A cached image is not guaranteed available offline unless the library retained it and keys are unchanged; explicit download/persistence is required for a strong offline image guarantee.

**Concept and purpose.** Loading images efficiently requires network/background fetch, cache lookup, decode/downsample, optional transformations and lifecycle-aware display. Coil/Glide abstract that pipeline and support memory/disk cache depending configuration. A URL is request model/identity, not actual image bytes. Room storing thumbnail URL enables later request, but offline pixel availability depends image cache retention/policy or explicit downloaded storage.

Decode to target size to avoid huge bitmap allocation (width×height×bytes per pixel); compressed JPEG size not decoded memory. Handle null/invalid URL, loading/error placeholders and meaningful accessibility description or decorative null if duplicated by adjacent text. Reused list rows need correct request identity and cancellation; URL can change for same product so cache key/freshness policy matter. Keep dependency/version coherent (Coil version imports/setup).

**Interview check:** Why images disappear offline despite product cache? Entity reverse mapping may drop URL, and even retained URL doesn't guarantee disk image bytes; verify both.

**Follow-up:** What if a row shows wrong image after reuse? Check stable list keys, obsolete request cancellation, image model identity and callbacks. If same product has a changed URL, verify cache invalidation semantics.

### UI11. UI performance and profiling

Use Android Studio Layout Inspector, CPU/Memory Profiler, System Trace/Perfetto, rendering metrics, Macrobenchmark and Baseline Profiles. First reproduce on release-like build and representative device; inspect which stage is slow, make one measured change, compare results. Baseline Profiles optimize selected paths; they don't fix O(n²) operations or blocking I/O.

**Concept and purpose.** UI performance diagnosis begins from user symptom and measurable evidence. Jank means irregular/missed frames, startup time measures first-display/fully drawn, memory churn/leaks have separate metrics. Inspect release-like build on representative devices; compare same workload/network/thermal state. Layout Inspector can inspect composition and recompositions, CPU/Memory profiler finds hotspots/retention, Perfetto system trace frame timelines show scheduling/render phases, Macrobenchmark quantifies user journeys.

Optimize specific bottleneck: expensive mapping in row, unstable identity, unnecessary layout/draw, excessive image decode size, blocking I/O, huge list memory or lock. Baseline Profiles help compile hot paths but won't solve algorithm complexity. Use immutable model and stable keys for correctness, annotate stability truthfully; not every expensive-looking composable needs memoization. Measure before/after and verify no user-visible regression.

**Interview check:** Why not optimize solely for fewer recompositions? Cheap recompositions may be harmless; layout/draw and frame deadlines matter more. Identify expensive work and actual jank.


## 6.1 Deep study — Compose runtime, View system and rendering mechanics

### UI-D01. From declarative code to composition (UI01–UI02)

Compose is Kotlin UI toolkit with compiler/runtime cooperation, not a replacement for Android window/input system. A composable describes UI for inputs. Compose compiler transforms composable calls to cooperate with a Composer; runtime tracks groups/call positions, remembered values and changes. Conceptually it maintains a slot table/group structure, with remembered objects attached to composition locations, and applies node changes to UI tree. It tracks reads of observable snapshot state in restartable scopes. When state changes, invalidated scopes can be scheduled by Recomposer; reachable composable code may execute again and eligible unchanged groups can be skipped. Exact slot representation/compiler masks are implementation details and version-sensitive. Do not treat recomposition as recreating every view or every pixel.

Composition = determine what nodes/values should exist; measure/layout = compute sizes/positions against constraints; draw = render visual content. Observable state reads in composition invalidate composition; reads in layout can invalidate layout phase; draw reads can invalidate draw. Deferred reads can avoid unnecessary earlier work, but correctness first. Recomposition can be cancelled/discarded, hence no side effects in body. A composable is not an Activity. Compose interoperates with View via ComposeView/AndroidView; use appropriate composition disposal when Android view lifecycle ends.

Classic XML: inflater constructs View hierarchy, ViewGroup dispatches measure/layout/draw; imperative setters update properties, call requestLayout/invalidate where needed. RecyclerView recycles views, adapter supplies data, DiffUtil compares. Both use Android render pipeline. Compose doesn't inherently beat every optimized View; migrated code should be measured for startup/layout/jank/accessibility.

```kotlin
@Composable
fun CartHeader(count: Int) {
    // Cheap pure UI description; safe to run more than once.
    Text("Items: " + count)
}
```

**Follow-up:** If one State field updates, does entire Activity recompose? No; scopes reading it invalidated and relevant recomposition/skip occurs. What if no observable read? Runtime cannot infer arbitrary mutable fields changed. What does remember store? Object at a composition location, not global cache or process state. Why not log a network event in body? It can run repeatedly or not commit.

### UI-D02. Snapshot state, change policies, stability and skipping (UI02, UI05)

mutableStateOf produces snapshot-observable state. Reads are tracked according to active snapshot/observer. Writes use mutation policy: default structural equality usually avoids change if equivalent; other policies exist; choose carefully. Snapshots support isolated views of state and applying changes; don't mutate arbitrary ordinary objects and expect runtime observation. StateFlow is separate coroutine holder; collectAsStateWithLifecycle converts observed emissions to Compose State. Two equality barriers can hide mutable changes.

```kotlin
@Composable
fun Incorrect() {
    val items = remember { mutableListOf("a") }
    Button(onClick = { items.add("b") }) { Text("Add") }
    Text(items.joinToString()) // list mutation not observable by itself
}
@Composable
fun Correct() {
    var items by remember { mutableStateOf(listOf("a")) }
    Button(onClick = { items = items + "b" }) { Text("Add") }
    Text(items.joinToString())
}
```

SnapshotStateList is appropriate for owned mutable observable collections; contents still need appropriate observation. Immutable value model with replace-on-update fits ViewModel UDF. Compose stability describes whether runtime/compiler can determine observable changes/equality; an immutable type doesn't change after creation, a stable type obeys notification/equality contracts. @Stable and @Immutable are promises, not conversion. General List interface may be considered unstable because implementation may mutate; persistent immutable collections or stable wrappers can help under measured conditions. Strong skipping introduced default behavior in newer Kotlin/Compose compiler settings: eligible restartable composables can skip with stable parameters compared by equality and unstable parameters by identity; older versions differ. Same mutable object passed unchanged can hide nonobservable mutation. Compiler may memoize lambdas differently by mode. Check compiler reports/Gradle versions instead of memorizing "every unstable input always recompose."

```kotlin
@Immutable
data class ProductCard(val id: Int, val title: String, val formattedPrice: String)
```

Only annotate if contract truthful. Expensive equals of huge lists may cost more than cheap recomposition. Optimize slow code, not count reduction alone. derivedStateOf caches derived observable result and can avoid unnecessary updates when inputs change frequently but derived result only occasionally; overhead makes it unnecessary for simple concatenation. snapshotFlow reads snapshot State in block, emits changed calculated values when observed state changes during collection; it is not general Flow replacement, block should be read-only/pure.

```kotlin
val list = rememberLazyListState()
val showTop by remember { derivedStateOf { list.firstVisibleItemIndex > 0 } }
LaunchedEffect(list) {
    snapshotFlow { list.firstVisibleItemIndex > 0 }
        .distinctUntilChanged() // often redundant with snapshotFlow equality
        .collect { visible -> recordScrollState(visible) }
}
```

**Follow-up:** Why never annotate mutable DTO @Immutable? Violated contract means incorrect skipping/updates. StateFlow update same object? equality may suppress; copy before mutation. Why derivedStateOf rather than remember(key)? If derived Boolean rarely changes despite many source changes, derived state can limit invalidation. CompositionLocal useful for theme/context-like values, not hidden repository or business state if explicit dependency clarifies ownership.

### UI-D03. State hoisting, remember identity, saveable state and events (UI03)

remember retains value while its call/group remains in composition; keys invalidate previous object/function result. It does not persist to disk, survive group removal, or guarantee same object if key changes. rememberSaveable uses SaveableStateRegistry and Saver for supported small values during system restoration; it is not durable store. Local component state belongs to nearest owner; state that drives API query in VM can survive rotation; SavedStateHandle restores raw query, Room stores content. Avoid redundant local state initialized from external state once and then never synchronized. TextField receives value/onValueChange; raw text may differ from effective query due debounce.

```kotlin
@Composable
fun ProductRoute(viewModel: ProductViewModel) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val paging = viewModel.products.collectAsLazyPagingItems()
    ProductContent(query = ui.query, onQueryChange = viewModel::onSearchQueryChanged,
        products = paging)
}
```

Route owns VM/lifecycle/effects, Content renders actions/state, row purely model. Tests/previews feed sample state and fake actions or paging data adapter as needed. For editable form, save small drafts with appropriate owner; durable unsent data may require database. Focus/expanded state often local, business validation and submit eligibility in state holder. Navigation events should correspond to lifecycle and durable result if important.

**Follow-up:** What if remember initialized with user.id but user changes? key or hoist; don't blindly reset while editing. When use rememberSaveable vs VM? UI-local restorable vs screen state with business operations and owner lifetime. Why not put Context in VM? Activity may leak and model logic is harder to test; use appropriate injected application resources/formatter if needed.

### UI-D04. Effects and their lifetimes (UI04)

Selecting correct effect prevents duplicate subscriptions, races and leaks:
| API | Starts / restarts | Cleanup | Typical use |
|---|---|---|---|
| LaunchedEffect(key) | enters composition; key change | coroutine cancelled | async composition-tied action |
| DisposableEffect(key) | enters/key changes | onDispose | subscribe/unsubscribe |
| SideEffect | after successful composition | no paired cleanup | publish committed state to non-Compose object |
| rememberCoroutineScope | returns scope tied to call | scope cancelled on leaving | button/event-triggered suspend work |
| rememberUpdatedState | stores newest value in remembered State | composition owner | long-lived effect sees latest callback without restart |
| produceState | launches producer; key changes | coroutine cancellation / awaitDispose for callbacks | external observable -> Compose State |

```kotlin
@Composable
fun TimeoutBanner(onTimeout: () -> Unit) {
    val currentOnTimeout by rememberUpdatedState(onTimeout)
    LaunchedEffect(Unit) {
        delay(5_000)
        currentOnTimeout()
    }
}
```

Using onTimeout as key would restart timer on lambda identity changes; constant key is deliberate here, not universally right. For selected product detail, use productId key or VM pipeline to cancel old work. Never fire API directly on recomposition. Composition scope may remain when lifecycle STOPPED depending on host; don't equate LaunchedEffect with STARTED collection. For View lifecycle listener, remove the exact registered observer in onDispose. For notification subscription or external resource consider screen/business owner separately.

**Lab:** create a composable listener with logging registration and removal. Recompose with unchanged key => no restart; switch key => dispose/register; navigate away => dispose. Test effect timing rather than assume. If lambda captures old Activity via external subscriber, cleanup and ownership still matter.

**Follow-up:** Why SideEffect instead of writing analytics property directly? Only successful composition commit. Why effect keyed Unit not "run once forever"? On each composition entry. Can get latest callback without timer restart? rememberUpdatedState. Should WorkManager start from every effect? No, user intent/persistent policy.

### UI-D05. Layout constraints, modifiers, lazy lists and RecyclerView (UI06)

Compose parent passes min/max width/height constraints; child measures within constraints, reports dimensions, parent places child. Modifiers wrap behavior in order, so padding before/after clickable/background changes touch area/drawing. Weight distributes remaining space in Row/Column according to constraints; unbounded scroll axis makes weight design different. Avoid nested same-direction unbounded lazy lists without defined constraints. Custom Layout may implement measure/place; intrinsic measurement helps certain layouts but can add cost. Modifier.size in incoming constraints may be coerced; requiredSize deliberately overrides, potentially clipping. Measure is not recomposition.

```kotlin
Modifier
    .clickable(onClick = onOpen)
    .padding(16.dp) // padding included in outer touch area
```

LazyColumn composes/measures viewport plus implementation prefetch/retention; item identity defaults position, stable unique key preserves item state through reordering/removal. contentType groups compatible compositions to improve reuse. Keys are not contentType, nor hash code; prefer validated ID, namespace header/footer IDs when needed. LazyListState has scroll position; remember/save when owner requires. On effective query change, reset scroll deliberately when chosen, not every raw keystroke or recomposition. User scroll events can inform Paging prefetch via indexed access; peek does not signal load.

RecyclerView: adapter creates holder, binds data, layout manager positions; recycle pool retains reusable holders. ListAdapter AsyncListDiffer calculates diffs off UI for immutable list snapshots in typical implementation. areItemsTheSame ID; areContentsTheSame content; getChangePayload partial updates when appropriate. Reusing same mutated list can prevent meaningful diff. Multiple view types and binding lifecycle affect reuse, image loader should cancel obsolete requests. Don't assume notifyDataSetChanged always wrong (some cases appropriate), but it loses targeted changes. PagingDataAdapter/DiffUtil vs LazyPagingItems maintain same data pipeline semantics different presentation.

**Follow-up:** What if item ID missing/duplicate? Fix identity boundary and cache logic; list index defeats identity on reorder. Why not put entire list in Column? Eager all rows. Why LazyColumn still janks? Expensive image/layout/state computations and poor keys still matter.

### UI-D06. Load states, images, accessibility and robust UI (UI07, UI10)

Paging loadState.refresh/append/prepend express load phases; combine mediator/source states deliberately. Initial empty loading show full screen, existing cache refresh nonblocking; append errors retain rows and retry footer. Retry redoes failed loads; refresh starts new generation. Placeholder item null only if configured/available; display appropriate skeleton and safe key. "No results" only after complete relevant query success, not transient debounce/failed network/partial cache. Paging 3 details expanded Part 8 and project review.

Coil/Glide pipeline: request model (URL/cache key, target size) -> memory cache -> disk/network per policy -> decode/downsample/transformation -> render; exact order/cache rules vary by library/version/config. Bitmap memory roughly width × height × bytes per pixel excluding overhead/extra copies; 4000×3000 RGBA_8888 ≈ 48 MB decimal; decode to displayed size. Storing URL in Room doesn't persist pixels. For offline image guarantees define download/storage/eviction instead of depending on incidental disk cache. Don't log signed URLs. Provide placeholder/error, accessibility content descriptions appropriate to meaning. If nearby text duplicates decorative thumbnail, contentDescription null can be suitable. Use meaningful semantics, accessible click targets, dynamic text, TalkBack, RTL and screen sizes. Separate display currency/locale from remote raw price, avoid symbol for missing amount.

**Follow-up:** What if placeholder keeps animating offscreen? Profile ownership and cancellation. How know cached URL still fetches? Verify loader policy/offline scenario, not assume. How test load states without backend? Fake paging source, deterministic load state, inject test data, assert visible labels/retry.

### UI-D07. Rendering path, Choreographer and custom draw (UI08–UI09, UI11)

Display frames are coordinated by VSYNC-related scheduling and Choreographer. Simplified HW-accelerated View/Compose path: application main thread handles UI state/measure/layout and records render commands/display lists; render thread/GPU and graphics stack execute/composite surfaces; SurfaceFlinger composes displayed buffers. Exact pipeline/driver/version vary; UI draw callback is not automatically GPU execution. FrameTime at 60 Hz ~16.7ms, 120 Hz ~8.3ms interval—CPU/GPU stages may pipeline, not a fixed per-method deadline. Overdraw, missed deadlines, long input queues or expensive render tasks can hurt perceived responsiveness. Trace frames and find stage; not every dropped frame is caused by recomposition.

Custom View: onMeasure determines size with MeasureSpec constraints, onLayout positions children (ViewGroup), onSizeChanged recompute geometry, onDraw emits drawing commands; invalidate triggers redraw, requestLayout triggers layout when dimensions change. Canvas draw path/paint, save/restore transform/clip. Use persistent Paint/Path, optimize expensive geometry; touch DOWN/MOVE/UP/CANCEL handle points, coordinate transforms, pointer IDs and pressure if requirement. A single lineTo without moveTo/start path draws unwanted segment; support clean stroke handling. Compose Canvas draw scope uses coordinates in px, convert dp with density; drawWithCache can cache computed draw objects, not universally needed. Hardware acceleration path has supported operation differences; verify.

```kotlin
@Composable
fun ProgressMark(progress: Float) {
    Canvas(Modifier.size(40.dp)) {
        val safe = progress.coerceIn(0f, 1f)
        drawArc(Color.Blue, startAngle = -90f, sweepAngle = safe * 360f,
            useCenter = false, style = Stroke(width = 4.dp.toPx()))
    }
}
```

**Debugging workflow:** reproduce release-like scroll; Perfetto/frame timeline identify main vs render thread vs GPU; Layout Inspector inspect recomposition/measure only as diagnostic. CPU profiler hot function, allocation/heap identify churn, monitor image sizing. Benchmark baseline and comparable change with Macrobenchmark. If expensive calculation in composition, move to state owner/remember with correct key or defer phase reads; no blanket @Stable or remember for everything. Optimize with evidence, not only counter.

**Follow-ups:** Why invalidate vs requestLayout? Draw changed vs sizing changed. Does native/Skia guarantee faster? No, profile whole pipeline and JNI overhead. How to isolate state-dependent layout causing jank? Measure affected phase and reduce expensive reads/invalidations only when correct. What if 120 Hz device has no visible jank but 60 Hz low-end does? Workload/device matters, test representative conditions.

**Practice round:** implement a product screen with hoisted query, route/content separation, stable keys, initial/append errors, stale banner, missing thumbnail and accessible row. Add scroll-to-top on accepted query and test lifecycle/effect restart. Explain each State read and where it invalidates rendering. Add XML RecyclerView version conceptually and compare behavior, not ideology.

**Study references:** [Compose phases](https://developer.android.com/develop/ui/compose/phases), [Stability](https://developer.android.com/develop/ui/compose/performance/stability), [Strong skipping](https://developer.android.com/develop/ui/compose/performance/stability/strongskipping), [State](https://developer.android.com/develop/ui/compose/state), [Side effects](https://developer.android.com/develop/ui/compose/side-effects), [Lists](https://developer.android.com/develop/ui/compose/lists), [Custom drawing](https://developer.android.com/develop/ui/compose/graphics/draw/overview).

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

**Concept and purpose.** Retrofit is a type-safe HTTP client abstraction for declaring endpoint contracts through Kotlin/Java interfaces and annotations. It removes repeated manual URL construction, request creation and response parsing. Retrofit delegates actual network execution to OkHttp, which handles DNS, connection pooling, HTTP/TLS, timeouts, interceptors, caching and calls. A converter (Gson, Moshi or kotlinx.serialization) transforms request/response bodies between domain transport objects and serialized data; it does not itself perform networking.

When repository invokes a suspending interface method, Retrofit maps annotations and arguments to request, creates Call through factory, OkHttp executes HTTP and converter parses returned body. Coroutine integration waits asynchronously and propagates cancellation where supported. `Response<T>` exposes status, headers and nullable body; direct T typically throws for HTTP failure. Both may fail transport/decoding/validation, so check correct contract. In product project, interface uses q, limit, skip and repository/PagingSource computes values. Reuse client appropriately and inject API for tests; validate nullable IDs and metadata before UI/DB.

**Interview check:** Why use @Query vs manually concatenate "?q="? Retrofit handles parameter construction/encoding and omission of nullable args; test endpoint contract for blank search.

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

**Concept and purpose.** HTTP defines methods and status codes to communicate intent and outcome across client/server. GET is intended to retrieve without side-effect semantics, POST commonly creates/acts, PUT replaces resource under known URI, PATCH partially updates, DELETE removes. Safe and idempotent differ: idempotent repeated operation has same intended effect, possibly different response; POST/PATCH behavior depends backend contract. Network timeout doesn't guarantee action failed.

Status codes separate successful response (200/201/204 etc.), client request/auth/permission errors (400/401/403/404/409/429) and server failures (5xx). Treat empty 200 result differently from 204 no content or invalid body. 401 may prompt session-specific refresh, 403 permission denied, 429 rate control/Retry-After, 5xx possible bounded transient retry. Do not map all errors to empty product list; preserve meaningful retry and user status.

**Interview check:** If POST timed out after server created record, should retry automatically? Only with idempotency/status contract; reconcile operation instead of duplicate side effect.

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

**Concept and purpose.** Interceptors intercept HTTP request/response chain to perform shared concerns without duplicating code in every endpoint: auth header, correlation ID, redacted logs, response handling. Application interceptor runs at logical call level and can see cached outcome or follow-up final response. Network interceptor relates to actual network exchange, including certain retries/redirects, and won't run for purely cached result. Choose based on what must observe. chain.proceed continues to next implementation; avoid discarding unclosed response body and unbounded repeat.

Authenticator addresses authentication challenge (401/407 as applicable) and can return replacement request or null; header injection on initial request is interceptor concern. Concurrent 401 requires refresh coordination with recheck, session generation and bounded attempts, not every request refreshing. Keep token reading fast/thread-safe, avoid blocking request thread with arbitrary disk/dispatcher wait. Log redacted headers only.

**Interview check:** Why not use network interceptor for logical analytics count? Redirect/retry may create multiple exchanges and cache-only call may not run; distinguish request vs exchange.

**Follow-up:** Why should token reads be safe and fast? Multiple OkHttp calls can read concurrently; avoid blocking request threads on disk or stale mutable credentials. Never log secrets in a production client.

### N04. Connections, timeouts, retries and backoff

Connection timeout limits establishing a connection; read/write timeouts limit specific I/O waiting intervals; call timeout bounds whole call when configured. Different operations need appropriate budgets. Retry only classified transient errors, respecting cancellation, server rate limit and operation idempotence. Use bounded exponential backoff `delay = min(maxDelay, base * 2^attempt)` with jitter where needed. Avoid retry storms/battery waste.

**Concept and purpose.** Networking performance depends on connection establishment and reusing resources. DNS resolves host, connection/TLS set up transport, HTTP exchanges bytes; connection pooling avoids repeated setup when connection eligible. HTTP/2 may multiplex streams, so calls are not one socket/thread each. Timeout bounds different wait phases: connect establishes connection, read/write apply relevant I/O waits, call can bound entire operation where configured. Choose values based on payload, requirements and realistic network, not universal constants.

Retry handles eligible transient failures only. Exponential backoff increases delay with attempts, caps total and uses jitter to reduce synchronized traffic; respect Retry-After when relevant. Permanent validation/auth failures need action/policy, cancellation must propagate, non-idempotent writes not blindly repeated. Connectivity signal is hint; Wi-Fi may have captive portal or server outage. Actual response/I/O authoritative. Reuse client and inspect timing via sanitized events.

**Interview check:** Why not retry instantly several times? Overloads network/server, wastes battery and can duplicate effects. Bound attempts and classify operation/retryability.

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

**Concept and purpose.** Error handling translates technical failure into appropriate behavior without hiding important distinction. Transport IOException means no usable exchange (possible uncertain server effect); unsuccessful HTTP carries status/headers; successful HTTP may still have empty/malformed body or invalid required fields. Expected domain errors (validation/conflict) have distinct user actions. Programmer invariant failure should not be routinely swallowed as offline. Cancellation is coroutine control, not network failure.

A sealed type describes outcomes explicitly (`Success<T>`, HttpError, NetworkError, InvalidBody), allowing exhaustive rendering and retry decision. Repository can classify raw network outcome and map validated model; UI sees domain/display state, not Retrofit details. In PagingSource, return LoadResult.Error for failed loads and rethrow cancellation. Current project generic catch and cached fallback obscure certain failures and can duplicate append; separate refresh-appropriate cache use and stale status.

**Interview check:** Why not use Result.success(emptyList()) for every HTTP failure? It falsely asserts valid complete empty dataset; UI loses retry/error semantics.

### N06. Pagination: page number, offset, cursor and keyset

Offset/skip `skip=0,20,40` is simple, but insert/delete shifts can cause gaps/duplicates. Cursor/keyset can be more consistent when server defines stable ordering and continuation, but depends on backend contract. Track `total`/has-more/next cursor, not an assumed static dataset. Compare actual returned count with requested size. Initial `loadSize` may differ from `pageSize`. Scope pagination by normalized query/filter/order/account where relevant.

**Concept and purpose.** Pagination divides large dataset into requests/loads, reducing initial latency, memory and bandwidth. Page-number API identifies page and size, offset API skip+limit identifies start index and count, cursor API returns opaque continuation token or keyset based on stable ordering fields. Client should follow server contract rather than infer unsupported page size or cursor. Offset simple but insert/delete/reorder before next position can create duplicates or gaps.

Paging 3 supplies variable loadSize (initial may be larger than pageSize) and key, so compute progress from actual remote returned count or server next metadata. If total known and reached, stop; empty/explicit terminal cursor per contract. Short response alone not always terminal. Query/filter/sort/account are part of result identity. Cache must persist remote progress, not local distinct count, especially if rows filtered/deduped. Cursor can reduce offset shifts but backend needs stable ordering/snapshot semantics.

**Interview check:** If initial load asked 60 but server returns 20 with more available, what should next skip be? Typically 20 under actual-offset contract; use documented next signal, not blindly 60.

### N07. Debounce, throttle, deduplication and HTTP vs application cache

Debounce waits for input to settle; throttle caps rate; dedup groups same logical pending work. They solve different problems: debounce search, guard repeated refresh tap, coalesce identical network requests. HTTP cache obeys cache headers (such as Cache-Control/ETag where used) and transport semantics; Room application cache needs freshness/ownership/invalidation. Avoid silently serving stale sensitive data or another account's cache. Image cache is another separate system.

**Concept and purpose.** Debounce reduces input-triggered churn by waiting for quiet interval, throttle limits action frequency under specified leading/trailing policy, dedup/coalescing avoids identical already-pending work. Search debounce makes sense when user typing; repeated button action may require guard or idempotency not debounce. Request identity includes parameters and user/session; coalesce only same logical work and ownership.

HTTP cache stores response representation according to cache semantics, server validators (ETag, Last-Modified) and freshness directives. Revalidation can return 304 so client reuse stored data. Room cache stores structured product rows, query membership and staleness policy; supports local filtering/paging and durable read path. Image cache separately stores image data as configured. Storing a URL in Room is not storing bitmap. Privacy/ownership and logout invalidation important. Network cache alone does not guarantee full offline-first features.

**Interview check:** Does no-cache mean never store? HTTP no-cache generally requires revalidation before reuse, no-store forbids storage by compliant cache; verify directives rather than override privacy behavior.

### N08. Authentication and Android security

HTTPS/TLS, server-side authorization, safe token storage and rotation, least privilege, redact logs, avoid embedding true secrets in APK, avoid trusting client-only validation. Inputs need server validation; certificate pinning is threat-model-specific and can cause outages during rotation if mishandled. Platform Keystore can hold cryptographic keys; encrypted storage design depends on requirements and library/platform support. Avoid manual insecure trust managers. Do not hardcode production credentials or token values in GitHub examples.

**Concept and purpose.** Mobile app is untrusted client from server perspective; security requires defense both transport and server authorization. HTTPS/TLS encrypts traffic and validates host identity under trusted certificates, protecting transit against ordinary interception. Never weaken certificate validation or expose actual server/client secrets in APK; obfuscation doesn't make embedded secrets safe.

Use appropriate authentication lifecycle, secure storage protected by platform mechanisms/Keystore keys where suitable, access token refresh/rotation, logout cleanup and least privilege. Authorization decisions and input validation belong server-side even if UI hides action. Redact logs, avoid caching another account's private data, validate external deep links/input. Certificate pinning is threat-model-specific and may break legitimate rotation; verify requirement/implementation. Network availability or UI login status alone does not prove allowed access.

**Interview check:** Why not store long-lived secret API key in BuildConfig? APK can be inspected; use backend-side secrets and scoped client credentials appropriate to public app.

### N09. Design and test a networking layer

Inject Api/OkHttp where needed, choose typed DTOs, map domain models, make data operations main-safe and cancellation-aware, distinguish HTTP/transport/validation, expose meaningful states, test with fake interface and MockWebServer including headers, query encoding, status, malformed JSON, timeout, cancellation and repeated requests. Log sanitized correlation IDs, endpoint, timing and error category; avoid PII and tokens.

**Concept and purpose.** A networking layer should expose testable endpoint contracts and domain semantics, not only a successful demo request. Define API interface/DTO, injected client, converter and validation mapper, typed failure/retry policy, repository boundary and observable state. Use fake for ViewModel/repository to simulate controlled responses and cancellation. Use MockWebServer or equivalent local HTTP integration to actually verify method, path, q encoding, skip/limit, headers/body and converter behavior.

Test valid data, true empty result, 204/invalid JSON/missing ID, 401/429/500, timeout/disconnect and cancellation. Validate auth coordination, bounded retries and no stale write. Observe sanitized endpoint template, failure category, time stages, cache hit/retry and correlation ID, not user data/tokens. Real external smoke can supplement stable deterministic tests but not main CI dependency. Inject dependencies to avoid global singleton in tests.

**Interview check:** Why not mock Retrofit response for every test? Fake tests state logic but don't verify actual HTTP annotation encoding or converter behavior; integration tests validate boundary.


## 7.1 Deep study — trace one request and handle every failure boundary

### N-D01. HTTP, DNS, TCP/TLS, connections and retrofit proxy (N01, N02, N04)

When UI asks repository to load products, Retrofit service proxy translates method/annotations into a request description. Retrofit uses a service interface implementation generated at runtime (commonly Java dynamic proxy); method metadata/call adapters/converters are resolved and reused per configuration. Parameters become URL/path/query/headers/body, converter writes request and parses successful response. Call factory (typically OkHttpClient) executes HTTP; coroutine bridge suspends waiting for callback and cancellation normally cancels Call. No requirement to wrap every suspend invocation in IO. Expensive post-response work remains caller responsibility.

Simplified network path for HTTPS: resolve host (DNS), find reusable eligible connection or establish connection to endpoint/proxy; TCP handshake for HTTP/1.1 or HTTP/2 over TCP, TLS negotiates secure channel and validates certificate/host (protocol can vary); send HTTP request, receive headers/body. Connection pooling avoids repeated handshake where eligible. HTTP/2 multiplexes streams on a connection, so independent requests can share transport; HTTP/3 uses different QUIC transport, support depends on client. Don't equate socket count with request count or assume no head-of-line issues in every protocol. OkHttp Dispatcher limits async call scheduling; synchronous callers occupy caller threads. Reuse appropriately scoped client/service; multiple builders with separate pools/caches can waste resources. Consume/close raw response bodies when owning them.

```kotlin
val client = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .callTimeout(30, TimeUnit.SECONDS)
    .build()
val retrofit = Retrofit.Builder()
    .baseUrl("https://example.invalid/") // placeholder, no live service
    .client(client)
    .addConverterFactory(GsonConverterFactory.create())
    .build()
val service = retrofit.create(ProductsApi::class.java)
```

Illustrative time budgets only; choose actual SLO. Base URL trailing slash matters for relative paths; path/URL encoding and @Query null handling should be contract-tested. @Path substitutes URL component, @Query adds query args, @Header per request, @Body converted (not blindly mixing @FormUrlEncoded). @Multipart for supported file uploads; stream large payloads rather than massive byte arrays. API schema may use pagination metadata. Retrofit Response<T> exposes success/status/headers/errorBody; direct T normally throws HttpException for HTTP failure, parser/I/O can still fail. 204/body-null routes need explicit contract.

**Follow-ups:** Why interface not concrete HTTP implementation? declarative contract, injected fakes, adapter logic. Why client singleton? reuse resources with lifecycle/credential boundaries; not magic thread safety for external state. If initial request takes 500 ms on mobile, what to inspect? DNS/connect/TLS/TTFB/body, queues, decoding and UI; EventListener timings with privacy. Can Gson guarantee Kotlin null-safety? No, validate external fields, use configured converter/codegen and test.

### N-D02. Interceptor chain and authentication (N03, N08)

An application interceptor works at logical call level and may see a cached response, redirect final result or short-circuit. Network interceptor is called for actual eligible network exchanges, can inspect network request/response and may be repeated on follow-ups; not invoked for purely cached result. Chain.proceed returns response; an interceptor may wrap request and inspect response subject to contract; close any discarded response body before repeating where applicable. Authenticator responds to authentication challenge (commonly 401, proxy variant 407) with follow-up or null; avoid infinite loops. Order matters: header injection, retry policy, logging/redaction, caching. Do not read large bodies in logger or log tokens, signed URLs, sensitive data.

```mermaid
flowchart LR
  VM[Repository call] --> RT[Retrofit mapping]
  RT --> APP[Application interceptors]
  APP --> CACHE[Cache / network decision]
  CACHE --> NET[Network interceptors and exchange]
  NET --> SERVER[Server]
  SERVER --> NET
  NET --> APP
  APP --> RT
```

Simplified, not exact internal interceptor ordering; auth/retry/redirect branches can repeat some steps. Auth token refresh single-flight covered Part 5. Secure storage depends threat model: never embed true server/API secrets in APK; user tokens protected by appropriate key/storage design with Android Keystore where relevant; server verifies every operation. HTTPS/TLS protects in transit but cannot guarantee client is trustworthy; no insecure trust-all HostnameVerifier or permissive cert manager. Pinning is specialized, has key/certificate rotation and availability trade-offs, not default recommendation for all projects. Network security configuration controls cleartext policy/custom trust for legitimate domains/builds. Use non-production debug logs with redaction.

**Follow-ups:** Why interceptor not use runBlocking for DataStore access on every request? Blocks limited HTTP threads, can deadlock/starve; maintain safely owned token snapshot/appropriate synchronous API. Why Authenticator not add Authorization for first call? Challenge handling distinct from preemptive auth header. Why not retry every 401? Session invalid or wrong permissions; recheck token, limit attempts. Should UI decide 429 policy? Data knows retryability; UI presents action/status.

### N-D03. Status codes, idempotency, throughput, retries and timeouts (N02, N04–N05)

GET and HEAD designed safe (no intended state-changing effect); PUT/DELETE are idempotent by intended server semantics, PATCH/POST depend on contract. Idempotent != same response/status. A timeout means no successful response observed, not no operation committed. Request ID for tracing != idempotency key unless server enforces it. For payment/booking use stable opId and server status reconciliation; avoid blind retry.

Connect timeout pertains to establishing connections, read/write timeouts to waiting on relevant I/O operations, call timeout total call budget including queue/exchanges per API behavior. Request cancellation frees work when supported. A fixed timeout isn't SLO; set budgets based on operation/payload/network and allow user cancellation. Distinguish DNS, TLS, offline I/O, 408/429/5xx, 401/403, 400 and 2xx invalid body/schema. A 404 detail is not necessarily an empty search. 304 Not Modified is cache revalidation context, not ordinary empty 200 body. 409 conflict requires reconciliation or clear error. 422 if API defines validation. 429 may include Retry-After seconds/date; respect server where appropriate. Don't retry permanent auth/validation errors or canceled calls.

Backoff example (hypothetical): capped base 0.5s, attempts 0/1/2/3 => cap-controlled windows 0.5/1/2/4s; add random jitter within window to spread clients. Avoid integer overflow in exponent; bound attempts and cumulative time. Retry only operations allowed to repeat.

```kotlin
suspend fun <T> readWithRetry(block: suspend () -> T): T {
    var delayMs = 250L
    repeat(2) {
        try { return block() }
        catch (e: CancellationException) { throw e }
        catch (e: IOException) {
            // Demo: only suitable transient IO; classify actual exception more narrowly.
            delay(kotlin.random.Random.nextLong(0, delayMs + 1))
            delayMs = (delayMs * 2).coerceAtMost(2_000L)
        }
    }
    return block()
}
```

This is three total attempts, no HTTP classification or Retry-After; not a paste-ready production policy. Catch TLS/permanent errors appropriately, preserve cause, check operation safety. Failure should emerge as typed domain failure or exception, not empty successful list.

**Follow-up:** What if cache fallback runs on cancellation? Wrong generation/failure; rethrow. What if retry hits rate limit again? bounded policy; inspect response and wait permitted window; no storms. Why not retry POST every network exception? Effect uncertain and duplicates possible.

### N-D04. HTTP caching vs Room, debounce and request coalescing (N06–N07)

HTTP cache stores responses by cache key and relevant request headers; honors Cache-Control/Vary/validators as supported. Fresh cached response can avoid network; stale revalidation may use ETag/If-None-Match or Last-Modified/If-Modified-Since. Server 304 permits reusing cached representation under protocol cache rules. no-store tells compliant cache not to store; no-cache generally requires revalidation before reuse, not synonymous with no-store. App Room is separate structured projection with its own query membership, TTL, security/clear policy; HTTP cache may not serve joined sorted/searchable local subset. Don't override server privacy directives casually. Image cache distinct. Multi-account cache keys and logout cleanup matter.

Debounce postpones input until quiet, throttle restricts rate by specified policy, dedup prevents same logical work; coalescing shares in-flight request result (key includes params/auth/session). If consumers independently cancel, shared job ownership must define who cancels last/unneeded request. HTTP request identity includes sort/filter/account/query, not only URL path. App cache not guarantee real-time inventory; label freshness.

Pagination contract: page number offset effectively derived from fixed size; offset skip position; keyset cursor based on stable ordering fields e.g. (createdAt,id); opaque cursor supplied by server should not parse. Imagine sorted rows IDs [1,2,3,4], first offset=0 limit=2 => [1,2], new row inserted before 1: next offset2 may repeat 2. Keyset "after known tuple" avoids that particular shift; still can miss newly inserted data before cursor or updates; refresh/snapshot token needed for consistent snapshot. Backend must guarantee tie-breakers and stable cursor semantics. Respect actual loadSize, returned count/server next metadata, total may change. Maintain query scope and terminal signal. Detailed Paging internals Part 8.

**Follow-ups:** Is a short page always terminal? Only if contract; some servers cap/shorten. Is an empty local result proof no remote matches? No. Why not compute remote skip from persisted row count? Dedup/validation/eviction changes local count. Can HTTP cache alone make app offline-first? No local authoritative model/query guarantees.

### N-D05. Test the boundary and practical API exercise (N09)

Build a small client with API DTO, validator, sealed failure, repository and fake remote. Test actual request construction with MockWebServer: enqueue JSON body, check recorded method/path/query/headers; then 400/401/429/500, valid empty, 204, invalid JSON, delayed body, disconnect/cancel. Ensure response closed where raw body owned; don't rely on production internet. Library names/packages differ by OkHttp version; adapt dependency/imports. API contract tests use fake/local server plus optional live smoke, never assert production exact data.

```kotlin
// Illustrative MockWebServer 3/4-style API; adapt version.
server.enqueue(MockResponse().setResponseCode(200)
    .setBody("""{"products":[],"total":0,"skip":0,"limit":20}"""))
val result = api.list(skip = 0, limit = 20)
val request = server.takeRequest()
assertEquals("GET", request.method)
assertEquals("0", request.requestUrl?.queryParameter("skip"))
assertTrue(result.isSuccessful)
```

Test special chars and whitespace normalization, omitted q vs explicit query, invalid ID, nullable body, duplicate IDs, HTTP status retained, response size cap, cancellation propagates. Inspect correlation ID, sanitized endpoint template, durations and failure category; raw queries may be personal. Monitoring compare p50/p95 and error distribution; network availability from ConnectivityManager is hint only (captive portals/DNS/server failures).

**Study references:** [Retrofit](https://square.github.io/retrofit/), [OkHttp calls](https://square.github.io/okhttp/features/calls/), [Interceptors](https://square.github.io/okhttp/features/interceptors/), [HTTP semantics RFC 9110](https://www.rfc-editor.org/rfc/rfc9110), [HTTP caching RFC 9111](https://www.rfc-editor.org/rfc/rfc9111), [Android network security configuration](https://developer.android.com/privacy-and-security/security-config).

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

**Concept and purpose.** SQLite is a relational, embedded database engine on Android that stores structured rows in a local file and supports SQL, indexes and transactions. Room is a Jetpack abstraction over SQLite using @Entity to define schema, @Dao to declare operations and @Database to configure entities/version. Compiler-generated DAO code maps rows/arguments, validates supported SQL at build time and integrates suspend/observable queries, making SQLite access more maintainable without removing need for schema/SQL knowledge.

An entity represents stored shape, primary key identifies row, DAO exposes read/write operations; database owns connection/configuration and migration. Suspend DAO returns one snapshot non-blockingly according to supported API, Flow reruns when relevant tables invalidate, PagingSource supports incremental list reads. In-memory cache lost on process death, Room persists. Prefer scoped single DB instance using applicationContext, avoid main-thread blocking. Use DataStore for small preference settings, not relational multi-page catalogue.

**Interview check:** Why not use SharedPreferences for products? Query/sort/relationships, atomic multi-row writes and pagination not natural key-value settings; Room provides structured consistency.

**Follow-up:** `suspend getCachedProducts(): List` vs `Flow<List>` vs `PagingSource`? One-time snapshot, observation, and incremental Room-backed reads; choose based on feature and list size. Query invalidation is often table-oriented; an update can rerun a query even if visible results do not change.

### DB02. Primary keys, nullability, uniqueness and indices

Prefer stable IDs representing actual server identity, never default a missing ID to 0 if it can collapse records. Choose appropriate nullability, defaults and constraints. Index frequent filtering/join/order paths; composite indexes depend on leftmost columns and SQL query pattern. Indexes consume space/writes; not every column needs one. Inspect query plans and realistic row count. `%LIKE%` substring search may not use ordinary B-tree index effectively; choose appropriate FTS or query design for scale.

**Concept and purpose.** A primary key is a stable unique identifier for row. Auto-generated local key useful for local-only entities; remote product ID must represent actual server identity if used for upsert and UI keys. Nullability/defaults communicate missing data: unknown price differs from zero, missing ID cannot be invented because duplicates and replacement may corrupt cache. Unique constraints enforce equal key combination, foreign keys represent relations.

An index provides data structure (typically B-tree in SQLite) for efficient access by matching predicate/order, avoiding full scan where planner chooses it. Index cost is additional storage and write maintenance, so choose based on frequent query patterns. Composite (queryKey, position) helps membership WHERE queryKey ORDER BY position, often leftmost-prefix dependent. Full substring LIKE with leading wildcard often can't exploit normal prefix index; FTS may suit token search with different semantics. Parameter binding prevents injection; escape wildcard intentionally where required.

**Interview check:** Why not use id ?: 0? Distinct invalid records can collide under same primary key, REPLACE overwrites; reject or quarantine invalid identity.

### DB03. Relationships, foreign keys, transactions and ACID

Model one-to-many via parent/child tables where appropriate. Foreign keys enforce relationships; index frequent foreign-key joins when useful. Relationship mappings may issue additional queries; avoid unbounded N+1. Transactions group reads/writes into atomic units; ACID = atomicity, consistency, isolation, durability. Transaction rollback protects local state, not a remote API call combined with DB write.

```kotlin
@Transaction
suspend fun replaceAll(items: List<ProductRow>) {
    clearProducts()
    upsertAll(items)
}
```

**Concept and purpose.** Relational databases model relationships among entities via keys (one-to-one, one-to-many, many-to-many through junction table). Foreign key constrains references; joins/Room relation query retrieve relevant combined data. A transaction groups operations so related state changes appear atomically. ACID means atomicity (all-or-nothing), consistency (constraints/invariants), isolation (concurrent observations controlled) and durability (committed state survives defined failure).

In product cache, clearing old rows and inserting new page as separate operations can leave empty cache if insertion fails/cancellation/process interruption. Wrap validated write set in one Room transaction, rollback restores previous snapshot on failure. Fetch remote before transaction to avoid long lock; group product upsert, membership/keys/freshness for query. SQLite serializes writers; WAL can permit reader snapshots concurrently under configuration. Transaction doesn't prevent late logically stale response unless generation/revision guard, and cannot atomic-commit remote server with local database.

**Interview check:** Why Mutex alone insufficient for database atomicity? Lock can serialize callers but doesn't provide rollback or durable all-or-nothing rows; use SQL transaction.

**Follow-up:** If clear succeeds and insert fails, what happens without transaction? Cache can be empty or partial. If grouped in a correct Room transaction, operations roll back together. For multiple DAOs, `database.withTransaction { ... }` is appropriate.

### DB04. `@Insert` conflict strategies vs `@Upsert`

ABORT fails on conflict; IGNORE skips conflict; REPLACE may delete conflicting row and insert new row, affecting foreign keys/triggers. Upsert chooses insert/update according to Room-supported behavior. Do not delete/reinsert all records unnecessarily. Define whether a refresh replaces entire query result or merges changes; update remote metadata in same transaction.

**Concept and purpose.** Insert conflict policies define what occurs when row violates constraint, often existing primary key. ABORT reports failure/rolls affected operation, IGNORE skips conflicting insertion, REPLACE deletes/replaces conflicting row under SQLite semantics rather than ordinary in-place update. This may affect relationships/triggers/defaults. Room @Upsert in supported versions provides insert-or-update behavior for entity and can be suitable when same product should retain references.

Which to use depends identity/requirements: new server product updates same ID, choose upsert and preserve relevant fields; missing ID reject. Search result order/membership separate from product rows; refreshing query A should replace A membership and keys, not delete products referenced by B. For duplicate raw IDs, clarify backend contract and advance remote offset independent of DB dedup. Test conflict behaviors and rollback.

**Interview check:** If existing product is referenced by query membership foreign key, why REPLACE may be risky? Delete/insert behavior can trigger FK actions or disrupt references; examine actual schema/strategy.

### DB05. Migrations and schema versioning

Increment version and supply a valid migration path from supported older versions; preserve important data, export schemas, test with populated old databases. A nullable added column may use ALTER TABLE; non-null requires a correct default or table migration. Destructive migration is deliberate only for disposable data, not user records. Test data preservation and queries, not just no crash.

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE products ADD COLUMN thumbnail TEXT")
    }
}
```

**Concept and purpose.** Migration changes database schema between installed app versions without losing required data. Room validates opened schema against expected version. When add/rename/split/change columns, update version and provide valid path covering all supported older versions (manual or supported auto migration with exported schema). Adding nullable optional column may be simple ALTER TABLE; introducing non-null field needs meaningful default or data transformation. Entity code change alone doesn't update old installed DB reliably.

Export schema history, test actual migration with populated old DB, verify row values and new queries/constraints. In-memory DAO test doesn't prove disk reopen/migration. Destructive fallback deletes/rebuilds, acceptable only intentionally disposable cache with clear offline consequences, not user data. Release rollout/version compatibility and migration performance should be considered; don't block main or hide schema problems.

**Interview check:** What if user jumps from v1 to v3? Need complete migration path v1->v2->v3 or supported direct path, not only latest transition. Test both.

### DB06. Offline-first vs network-first fallback

Offline-first reads local canonical data, then refreshes network and stores results; all displayed data flows through local source. Network-first fallback requests API before returning cache on failure, useful when data must be fresh but slower offline and inconsistent with a local source-of-truth design. Both are legitimate when aligned to requirements, but name them accurately. For catalogue, local cache displayed instantly improves latency and resilience. First offline launch with empty cache must say unavailable, not “no products found” unless query completed with genuine empty result.

**Concept and purpose.** Offline-first is an architecture prioritizing usable local data even without network, rather than a try-network-then-fallback trick. UI observes local source of truth and network synchronization updates it, so online/offline share same read path, ordering and validation. Network-first attempts remote each time and displays cache only on failure, often simpler if live freshness critical but offline waits and results can differ.

For catalogue, if Room stores visited pages/query membership and Pager reads DAO PagingSource, cached rows display even while mediator refreshes or fails. New network results committed and Room invalidates to present. If first launch offline no rows, show unavailable; if local subset 0 search matches, don't claim remote complete empty. Define stale age/stock revalidation. Current code caches only first unfiltered page and fallback can return unrelated query data, so accurately call limited network-first cache.

**Interview check:** Is storing every API response in DB enough to be offline-first? No, UI must read local authoritative state and define consistency, coverage, staleness and sync.

### DB07. Cache freshness, eviction, user/query scope and offline UI

Choose freshness based on business meaning (timestamp, version, server cache policy, user action). Persist metadata if process death matters. If refresh fails preserve valid cache and expose sync error; if price/stock-sensitive, indicate staleness and revalidate before consequential action. Scope by account, normalized search, filters, ordering and schema as appropriate; evict least useful cache entries with size/time policy. Logout clears account-scoped data and cancels stale work.

**Concept and purpose.** Cache is a deliberately retained copy to reduce request latency and improve resilience. Freshness defines how old it may be for given business condition. TTL timestamp, server revision or invalidation event may trigger refresh; stale-while-revalidate allows displaying valid old data while updating in background. Eviction controls storage/retention (age, size, least-use policy). Account/query/filter/sort identity matters to prevent unrelated results or another account's private data.

A product description may tolerate staleness; price/stock should be revalidated before important action. Persist fetchedAt/end/remote key per query, show stale/partial coverage and sync failure. Device clock may change, use server revision if contract. Logout clears scoped rows/cancels old work; old response must not reinstall. Image and HTTP cache differ; offline bitmap budget separate. Don't clear old cache before successful compatible replacement.

**Interview check:** If query cache is 24h old and network fails, show empty? No; if policy permits, show correct stale rows and age/error, otherwise explain unavailable per requirement.

### DB08. Offline writes, outbox and conflict resolution

Persist optimistic local edit and pending operation in same database transaction, process via worker/repository, mark synced on success. Use operation ID, bounded retry and idempotence; retry errors should retain state. Conflict policy depends on business: server-wins, client-wins, version/ETag conditional update, field merge, manual resolution. Client timestamp can be wrong; use server revision where needed. Room transaction cannot make server call atomic.

**Concept and purpose.** Offline reads are easier than offline writes because locally accepted modification may conflict with remote state while disconnected. Outbox pattern stores optimistic change and pending operation (operation ID, entity ID, base revision, payload/type, status) in same local transaction. UI observes pending state; worker/repository sync sends when eligible. Server must deduplicate operation ID if supporting retries and enforce revision/business rules. On authoritative success update local revision/status and mark outbox atomically.

A lost response after server acceptance leaves Unknown/Pending; retry same ID or reconcile status. Conflict policy may be server-wins, client-wins, field merge or manual resolution depending domain; device timestamp alone unreliable. Deletes may need tombstone/version to avoid resurrection. Consequential booking/payment-like action cannot be confirmed locally without server authority. Avoid silent dropped queue events.

**Interview check:** What if process crashes between local note update and outbox insert? Same transaction prevents unsynced optimistic row without durable pending operation; separate calls may lose intent.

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

**Concept and purpose.** Paging 3 coordinates incremental loading and lifecycle. Pager creates `Flow<PagingData<T>>`, a generation using fresh PagingSource. LoadParams has key and loadSize; Refresh, Append, Prepend distinguish load direction; LoadResult Page includes data and neighboring keys, Error preserves failed load for retry. Initial request can be larger than pageSize, so compute remote progress correctly. getRefreshKey chooses new generation anchor policy; invalidation replaces source, cachedIn caches paging events in scope, not disk.

When cache is offline-first, DAO PagingSource reads Room. RemoteMediator responds to refresh/append/prepend needs, calls network using query-specific remote keys, validates rows, and writes products+membership+keys transactionally. Room invalidation causes local paging UI update. Network result doesn't directly bypass local source. initialize freshness can skip/launch refresh. Keep existing data on remote error and display appropriate combined/source/mediator states. Search creates new Pager with its query key; local row count may differ from remote offset because dedup/eviction. Decide top-only vs bidirectional and correct keys.

**Interview check:** Why is RemoteMediator not magic offline solution? Need schema, transactional keys, freshness, query isolation, invalidation, error/stale UX, identity and tests.

**Follow-up:** What if user changes search while append running? New Pager/query key, cancellation, isolated result membership and keys; stale query write must not affect new list. What if same products appear in multiple searches? Common product table plus per-query membership table/order. What if offline cache is partial? Explicitly communicate only cached subset, don't make false claims of full results.

### DB10. Room tests and inspector

In-memory DAO tests verify insert/query/sort/constraint/transaction rollback; migration tests use older schemas; repository tests verify API updates, no deletion on failed sync, cache consistency, query isolation and metadata. Database Inspector can aid runtime diagnosis without proving correctness. Test first offline launch, subsequent offline launch, overlapping pages, stale cache, search, process restart and retry.

**Concept and purpose.** Room tests demonstrate that actual SQL/database invariants hold, which fake DAO alone cannot guarantee. In-memory Room is suitable for insert/query/order/foreign key/conflict/rollback/invalidation under supported runtime; disk-backed test verifies reopen/persistence. Migration test uses historical schema and representative values, validates schema and data after migration. Database Inspector aids manual diagnosis but isn't automatic regression proof.

For catalogue test null/duplicate identity, description/image mapping round trip, query membership order, failed refresh rollback, offline first launch vs warm cache, later pages and search isolation, cancellation and remote progress. RemoteMediator integration fake API plus Room; verify data and metadata commit together. On conflict test both constraint enforcement and desirable emitted state. Cleanup DB after test and deterministic fake network.

**Interview check:** Why rollback test throw after clear? It reproduces precise risk; existing valid rows must remain if next insert fails inside transaction.


## 8.1 Deep study — SQLite, Room, Paging 3 and synchronization invariants

### DB-D01. SQLite engine, Room code generation and observable queries (DB01–DB02)

SQLite is embedded relational engine, reads/writes a database file with pages, B-tree/index structures and transactional locking/journaling. SQL planner chooses access path using predicates, indices, statistics and constraints. Room is typed abstraction/code generation: @Entity schema mapping, DAO implementations generated from annotated methods and checked SQL where possible, database/version lifecycle. Room doesn't replace SQL knowledge. A DAO suspend query returns one snapshot, Flow observed query reruns when relevant tables invalidate, PagingSource loads local ranges incrementally. Room query invalidation is table-based in common cases, may rerun even if projected result unchanged; distinctUntilChanged if meaningful. Room suspend/Flow APIs are main-safe, not every arbitrary mapper after query. No allowMainThreadQueries as production workaround.

A primary key denotes row identity; nullable backend id should be rejected or explicitly quarantined, not zero. A unique index enforces distinct key combination; foreign key protects relation if declared and enforced by schema. B-tree helps equality/range/order matching prefix; index (queryKey, position) supports queryKey=? ORDER BY position, but not automatically WHERE position=? across all keys. EXPLAIN QUERY PLAN shows scan/index paths; use with realistic data. Extra index increases storage/write/migration cost. Covering index may avoid table lookups when projection in index; planner decides. Leading wildcard substring often can't benefit from typical B-tree prefix indexes; FTS tokenization/ranking is different semantics from LIKE. Parameter binding prevents SQL injection; literal wildcard handling still needs escaping when required.

```sql
CREATE INDEX IF NOT EXISTS idx_membership_query_position
ON query_membership(query_key, sort_position, product_id);
EXPLAIN QUERY PLAN
SELECT product_id FROM query_membership
WHERE query_key = 'shoe' ORDER BY sort_position, product_id;
```

SQLite type affinities and NULL behavior: missing is not empty string/zero; comparison NULL requires IS NULL, unique constraints can permit multiple NULLs under SQLite behavior. Define schema and validations, bind arguments (Room @Query). Numeric display price and monetary arithmetic require specified precision/currency; do not infer contract from UI symbol.

**Follow-up:** Why not store JSON blob for everything? Difficult query/index/constraints/migrations and incremental reads; JSON appropriate if opaque and no relational access. Why use relation table? Shared product entities and query membership order independent. Why not index all columns? Write/space cost and planner may not use.

### DB-D02. Transactions, ACID, conflict policies and concurrent reads (DB03–DB04)

Atomicity all-or-nothing; consistency constraints/invariants maintained by correct transaction logic; isolation observations of concurrent transactions according to engine isolation; durability committed data survives defined failures/configuration. SQLite typically serializes writers; rollback journal/WAL affect concurrent readers and checkpointing. WAL records changes in log and permits readers to see consistent snapshots while writer commits under supported configuration; not unlimited concurrent writers. Exact Room journal mode/thread policies version/config-dependent. Use transaction for related writes/reads, not long network request. Database lock doesn't serialize server state or stale generation ordering.

```kotlin
// Mapping and validation already complete.
db.withTransaction {
    memberships.deleteFor(queryKey)
    productDao.upsertAll(products)
    memberships.insertAll(newMemberships)
    keys.upsert(nextRemoteKey)
}
```

If membership insertion fails after deletion, rollback retains old state. Avoid deleting canonical product table on query refresh; other query membership references same item. ABORT raises conflict and current operation fails, IGNORE can silently skip, REPLACE SQLite deletes conflicting row then inserts (relation/triggers/FK consequences), Upsert supports insert/update semantics per version. Test exact conflict behavior, primary key, defaults and relations. SQL constraints enforce identity even if two callers race; choose compare condition for versioned data too.

```sql
UPDATE products SET title = :title, revision = :newRevision
WHERE id = :id AND revision < :newRevision;
```

Conceptual row update when server revision monotonic and contract known; inspect rows affected, not assume timestamp is authoritative. For @Relation Room can generate extra queries; @Transaction ensures consistent read snapshots across statements when needed; use JOIN/projections for performance and avoid N+1. Aggregation/indices should match query pattern.

**Follow-ups:** Why transaction not only Mutex? Rollback/atomic persistence, readers and multiple sources. Why transaction not enough to prevent old response overwrite? Need ordering policy (revision/generation/ownership). What happens when clear then insert separate calls and process killed? Cache can be empty. What if one invalid row fails insert? Explicit whole-page reject vs skip policy; transaction prevents partial unplanned corruption.

### DB-D03. Migrations, preferences, schema tests and storage ownership (DB05, DB10)

Migration transforms stored schema/data when app versions change. Export historical schemas; define version path across all supported starts, e.g. 1->2->3 or direct valid path. Auto migrations handle supported changes with schema information, manual for ambiguous data transformations/renames/splits. New nonnull column needs correct default or rebuild/migrate data. Room validates final schema; schema matching not enough if values lost. Destructive migration intentional only for disposable cache, not critical user data. Plan rollback/release policy; older app may not understand newer schema. Treat schema export and actual migration test as CI check.

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE products ADD COLUMN thumbnail_url TEXT")
        // If old schema had an image column and intended migration retains it:
        // db.execSQL("UPDATE products SET thumbnail_url = image WHERE image <> ''")
    }
}
```

Use exact column/version from actual schema, not speculative example. In-memory DAO tests exercise real SQLite constraints/queries but not durable reopen/migrations. MigrationTestHelper with exported old schemas, insert representative old values, run migration and validate schema & rows/queries; test leap versions and rollback strategy. Database inspector/debug SQL can inspect but not proof of behavior. Query bind parameters avoid interpolated untrusted SQL. DataStore transactional preference/proto updates suitable for small settings, SharedPreferences legacy synchronous/asynchronous operations and pitfalls; not substitute relational catalogue. File storage for images/blobs; cache directory subject to eviction.

**Follow-ups:** Why not database v1 exportSchema=false in production? Losing version baseline/migration testing. If cache can be rebuilt, destructive reset maybe valid but offline UX and metadata policy must be intentional. Why applicationContext? Lifecycle, not synchronization. Why no Room per screen? shared resource/consistency.

### DB-D04. Paging 3 generations, load types, keys and UI demand (DB09)

Pager creates Flow<PagingData<T>>; collection yields a generation with PagingSource, load events and presentation. A fresh instance generated upon invalidation/refresh; query change selects different stream. PagingConfig pageSize=20, initialLoadSize commonly default 3x -> 60 requested, prefetchDistance=5 approximate access distance, enablePlaceholders false loads actual items; maxSize can permit page drops and has sizing constraints. API may cap load size; use requested hint and actual server progress. LoadParams.Refresh can have initial/refresh key; Append/Prepend get keys from page; LoadResult.Page has data/next/prev and optional positional counts supporting placeholders. Error retains presented data for retry. Invalid/invalidated source behavior depends supported API. getRefreshKey uses anchor and loaded page semantics to derive a key for next generation; don't infer fixed page size if load varies. cachedIn shares paging events in scope, not disk.

```text
Stable dataset, request size = 60 then 20, total=87:
Refresh skip0 => 60, next60
Append skip60 => 20, next80
Append skip80 => 7, next=null
If server cap 10 on second request -> next70 under normal offset contract.
```

For simple forward-only source prevKey null + refresh key null resets to top and cannot reload preceding dropped pages. For bidirectional, use explicit server previous cursor or exact segment offsets and load bounds; previous=skip-limit mixes current request size with previous page size. Example refresh skip=10 requested60 then prepend offset0 size20 overlaps [10,19] of current page. Anchor semantics depend count/key, test short initial and clamp. Offset insertion/deletion drift; cursor stable ordering tie-breaker or snapshot contract reduces issues. Retain raw remote count/next token even if validation/dedup changes local row count. Do not return initial fallback Page on append failure. UI initial/append error + retry distinct, source vs mediator load states. New query raw/effective and cache keys must match.

**Follow-up:** Why not infer nextKey from total alone? Need actual offset progress. Why not hardcode page=1? APIs differ and initial load may be multiple pageSize. Why no getRefreshKey with prev+size? Variable sizes and clamped offsets can be incorrect. Does cachedIn restore after process death? No, DB persists. When use PagingData.map/filter? Transform presentation with proper caching, not replacing full remote contract/keys and local completeness.

### DB-D05. Offline-first local source and RemoteMediator (DB06, DB09)

Network-first fallback starts remote then cache on defined failure; normal UI uses network items. Offline-first observes local source immediately, refreshes remote asynchronously, writes local and lets invalidation update presentation. Server may remain business authority. Full offline behavior depends scope/coverage, freshness, cache misses, first launch and user requirement. Local subset search can be useful but must say cached subset; if server ranking desired, persist membership query results and remote order. Query key includes normalized query, filters, sort and account if relevant.

```mermaid
sequenceDiagram
  participant UI
  participant Pager
  participant Room
  participant Mediator
  participant API
  UI->>Pager: collect(query A)
  Pager->>Room: local PagingSource loads
  Room-->>UI: cached rows
  Pager->>Mediator: refresh if freshness policy
  Mediator->>API: skip=0
  API-->>Mediator: rows, next metadata
  Mediator->>Room: atomic products + A membership + keys
  Room-->>Pager: invalidate
  Pager-->>UI: newly presented local data
  UI->>Pager: demand near end
  Pager->>Mediator: append as required
```

Room is read boundary; mediator doesn't directly deliver remote rows to UI. initialize can skip/launch initial refresh based on query freshness; cached metadata includes last valid fetch/end/remote next offset. PREPEND may terminal for forward-only, REFRESH starts top, APPEND uses persisted query remote key and remote end flag, not Room total. Fetch network outside transaction; on success validate + commit rows/membership/keys together; on failure preserve previous and return MediatorResult.Error; rethrow cancellation. Query A cannot clear B membership. Canonical products have revisions conflict rules if different query results refer same product. Expire memberships independently and delete orphan products carefully. Stable position order and primary key query+product identity, index query+position, optional account scoping. Don't allow old account refresh resurrect after logout.

**Lab:** design schema product(id,title,...), query_membership(key,id,position), query_keys(key,nextOffset,fetchedAt,end). Simulate A refresh, A append, B refresh, A offline launch, A failure. Assert A and B isolation, atomic rollback, stale info and nextKey. Part 15 already has target architecture; these mechanisms explain why.

### DB-D06. Cache lifecycle, sync/outbox, conflicts and testing (DB07–DB08, DB10)

Cache decisions: TTL based on price/inventory vs description risk, stale-while-refresh for read UX, explicit last synced, size/page/retention budget, eviction by age/use. Compare server version/checkpoint for revisions; local timestamp only approximate (device clock changes). HTTP and image cache distinct from Room; privacy account scoping/retention and logout. Offline with no cache: unavailable/retry not true empty. Search local subset might produce 0, still not global complete. Reconnect connectivity hint; coordinate refresh instead of every screen triggering storm. Avoid background sync if doesn't meet product need.

Offline writes are harder: local transaction writes optimistic entity and outbox (opId, entityId, baseRevision, payload, created state, attempt metadata). Worker drains pending ops; retries same opId with server-side idempotence; mark/sync in local tx; crash after server success before local commit reconciled. Conflict policy server-wins/client-wins/field merge/manual depends domain. Last-write-wins by device time is unsafe if clock skew and critical data. Use ETag/If-Match or server revision if contract, conflict response -> user resolution. Deletes need tombstones/version to avoid resurrection. For consequential operations don't guarantee confirmed state offline; define which actions eligible.

```text
Local edit -> Pending op stored transactionally -> Worker with network constraint
-> server accepts/rejects/conflicts -> local reconciled state -> observed UI
Failure/cancel -> retain pending or show actionable failed state, no silent deletion.
```

Tests: DAO ordering/constraint/rollback and migration preservation; remote mediator fake API + actual in-memory Room; stale while offline; no cache, warm cache reopen, separate query keys, short page remote count, append failure doesn't clear; duplicate and old-generation response; cancellation rethrown; process restart with pending ops, retry idempotence and conflict. Use process/durable simulation as appropriate, not fake only for SQLite. Explain isolation and source-of-truth in an interview by tracing exact order of state and remote writes.

**Study references:** [Room](https://developer.android.com/training/data-storage/room), [Room migrations](https://developer.android.com/training/data-storage/room/migrating-db-versions), [Paging network + database](https://developer.android.com/topic/libraries/architecture/paging/v3-network-db), [PagingSource](https://developer.android.com/reference/androidx/paging/PagingSource), [Offline-first architecture](https://developer.android.com/topic/architecture/data-layer/offline-first), [SQLite query planner](https://sqlite.org/queryplanner.html), [SQLite WAL](https://sqlite.org/wal.html).

---

# Part 9 — DI, testing, debugging and code quality

### T01. DI vs DIP, manual DI, Dagger, Hilt and constructors

DI separates creation from consumption. Constructor dependencies are visible, immutable when possible, and easily replaced with fakes. Field injection for framework-created Activity is a common exception. Dagger generates graph wiring; Hilt standardizes Android integration, components and lifecycle. For small apps, a composition-root/manual provider and ViewModel factory are acceptable. Prefer constructor injection for repository/use case/VM.

```kotlin
class ProductRepository(private val api: ProductsAPI, private val dao: ProductDao)
class ProductViewModel(private val repository: ProductRepository) : ViewModel()
```

**Concept and purpose.** Dependency injection separates creation of object from its use. Instead of ProductRepository constructing Retrofit and Room internally, receive API/DAO through constructor, exposing required dependencies and allowing production or fake instances. Dependency inversion is principle high-level policy depends on abstractions rather than low-level concrete details; DI is one implementation mechanism and can use concrete collaborators too.

Manual DI creates graph in composition root and factory, straightforward for small project. Dagger generates code at compile time to fulfill dependency graph; Hilt builds Android-specific components/entry points and scopes, reducing manual wiring for large apps. Constructor injection preferred for ordinary classes because required dependency visible and immutable; field injection common when Android framework constructs Activity. Avoid global ServiceLocator hidden dependencies and inappropriate scope. Graph does not fix incorrect contract or resource lifetime automatically.

**Interview check:** Why not use Hilt in every small coding task? Manual DI can provide same separation with less setup; Hilt benefits growing graph, consistent scopes and test replacement.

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

**Concept and purpose.** Hilt integrates Dagger-generated dependency graph with Android lifecycles. @HiltAndroidApp sets application graph, @AndroidEntryPoint supports injection targets, @Inject constructor supplies creatable dependency, @Module/@InstallIn contributes bindings to chosen component, @Provides constructs configured object and @Binds maps interface to injectable implementation. Qualifier distinguishes same type with different purpose (production vs refresh client, IO vs Default dispatcher).

Component scope reuses one instance per component lifetime, not globally across all processes. SingletonComponent application; ActivityRetainedComponent logical activity across rotation; ActivityComponent per instance; ViewModelComponent per VM; ServiceComponent per service, etc. Child can use parent bindings, parent must not depend on shorter child. @HiltViewModel works with VM owner/provider, survives config if owner retained. Scope shared Retrofit/DB where lifetime appropriate; don't annotate everything Singleton and retain Activity. Context qualifier application vs activity matters.

**Interview check:** Can ActivityScoped dependency be used by singleton repository? Shorter lifetime invalid; design parent-owned abstraction or scoped owner.

### T03. Unit vs integration vs instrumented/UI test

Unit verifies isolated behavior on JVM (often fast). Integration verifies collaborators (Room with genuine SQL, Retrofit with MockWebServer). UI tests verify user-visible interaction (Compose UI test / Espresso). Local vs instrumented is runtime distinction, not a guarantee of unit vs integration. Test business state, error, cancellation, persistence and critical flow; don't chase percentage without meaningful assertions.

**Concept and purpose.** A unit test verifies constrained behavior of one unit (mapper, pure rule, VM state) using controlled collaborators. Integration test verifies interactions/actual boundaries such as Room SQL transaction or HTTP annotations with local server. UI test validates user-visible behavior and interactions, often instrumentation on emulator/device; broader end-to-end uses multiple real layers. Runtime distinction local JVM vs instrumented does not exactly equal unit vs integration.

Use fast many targeted tests for core rules, representative real seam tests and smaller critical UI journey tests. Prioritize failure/cancellation/race/empty states, not only happy path or percentage coverage. Example tests validate mapping description and ID, paging offsets, query debounce, DB rollback and retry footer. Avoid production network, arbitrary sleeps and tests asserting private implementation rather than behavior. Coverage demonstrates executed lines not correctness.

**Interview check:** Why can't unit tests alone prove database integrity? Fake DAO doesn't implement actual constraints, invalidation/migration or transaction rollback; use real Room integration.

### T04. Test doubles: fake, stub, mock, spy

Fake = simplified working implementation, stub = predetermined answer, mock = interaction verification, spy = wraps real behavior with selected observation. Prefer a small fake repository for state transitions. Verify interactions only when the interaction itself matters (e.g., canceled old query makes no further DB writes), not implementation details likely to change.

**Concept and purpose.** Test doubles replace dependencies with controlled behavior to isolate or observe code. A stub returns predefined response, fake provides working simplified implementation (e.g. in-memory repository), mock verifies interactions (call count/args), spy wraps real object while observing or overriding selected behavior. Choose by what test should prove. Fakes can model Flow timings, errors and cancellation more naturally than many expectations; mocks useful for essential interactions such as no insert on cancelled query.

Example fake API emits controlled products then IOException for append; mapper/VM tests assert state, and verify repository called correct query once after debounce where request count is requirement. Fake does not perfectly emulate SQLite or HTTP, so integration tests use real database/local HTTP server. Avoid mocking private helpers and overspecifying call order unrelated to behavior. Keep test data meaningful: title different from description to catch wrong mapping.

**Interview check:** Why might a mock-based test pass despite bug? Stub may return prevalidated values or expected interaction without testing real boundary; include contract/integration cases.

### T05. Coroutine `runTest`, scheduler, dispatcher injection and Main rule

`runTest` creates controlled test scope with virtual time; use a shared TestCoroutineScheduler. StandardTestDispatcher queues tasks; `runCurrent`, `advanceTimeBy`, `advanceUntilIdle` execute deterministically. Inject dispatchers for blocking/CPU operations when timing control matters. Replace `Dispatchers.Main` in local JVM tests for `viewModelScope`, then restore in rule finally/finished. Don't use `Thread.sleep` to test debounce. Long-lived collectors belong in background test scope or are cancelled.

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(val dispatcher: TestDispatcher = StandardTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) { Dispatchers.setMain(dispatcher) }
    override fun finished(description: Description) { Dispatchers.resetMain() }
}
```

**Concept and purpose.** Coroutine tests need deterministic control of scheduling rather than relying on real delays and thread races. runTest supplies controlled TestScope and TestCoroutineScheduler. StandardTestDispatcher queues work until scheduler runs, advanceTimeBy moves virtual time, runCurrent executes currently due tasks, advanceUntilIdle drains scheduled work where finite. delay on test-controlled dispatcher can skip real waiting. Inject dispatchers when implementation switches context; share same scheduler across them.

ViewModel scope references Main; local JVM environment often needs Dispatchers.setMain(testDispatcher) and reset afterward via rule. Infinite collectors use backgroundScope or explicit cancellation. StateFlow conflation and WhileSubscribed active collector requirement matter. At debounce boundary, advance time then runCurrent, because tasks scheduled exactly at target may not run until requested. Unmanaged socket/IO clocks not automatically virtual. For fake old/new search, use controlled signal/virtual delay and assert cancellation/request count/result.

**Interview check:** Why Thread.sleep makes tests flaky? Depends scheduler/machine timing, wastes minutes and doesn't prove exact virtual interval. Use deterministic control and barriers.

**Follow-up:** Why might `advanceTimeBy(500)` not run exactly at boundary? Advance virtual time then run currently scheduled tasks; use scheduler-specific behavior. All test dispatchers must share the scheduler. `stateIn(WhileSubscribed)` needs an active collector when asserting upstream updates.

### T06. How test ViewModel, Flow and PagingData?

Fake inputs/outputs, assert initial/query/loaded/error states and query generation. For Flow emissions use lifecycle-independent test collection (e.g., Turbine if dependency exists or deterministic collector). Paging test helpers such as `asSnapshot` can exercise loads/scrolls from PagingData with supported paging-testing version; direct PagingSource `load` tests verify keys, errors and cancellation. Avoid asserting internal `Pager` implementation via mocks. Test actual query timing, new query replacing old, retry and rotation behavior.

**Concept and purpose.** ViewModel tests should prove observable behavior: initial state, query updates, accepted debounced query, existing results loading, meaningful failure/retry and lifecycle restoration where relevant. Inject fake repository with controlled Flow, collect under test scope and assert sequence/current state according to conflation. Turbine or deterministic collectors can help observe values. Ensure stateIn WhileSubscribed has active collector, cancel infinite streams.

Paging tests have two levels: directly call PagingSource.load for Refresh/Append/Prepend and assert key/data/error/cancellation, then use Paging-testing snapshot helpers in supported versions for end-to-end generation, scroll/load. Test variable loadSize and actual returned count, terminal empty, total nullable, append failure retaining rows, query switching and stable identity. cachedIn is Paging-aware generation sharing, not ordinary StateFlow assertion. Compose integration checks visible loading/footer and retry.

**Interview check:** What if test verifies only repository called once, not data? Add state assertions and failure/generation tests; interactions should support requirement, not replace behavior evidence.

### T07. Room migration, Retrofit HTTP and UI test strategy

Test DAO with in-memory Room, schema migration on old database values, transaction rollback and real SQL ordering. MockWebServer validates status, data serialization, request paths, query params, cancellation, headers and retry. UI test user types query, sees pages & errors, clicks retry, rotates, tests offline cached state and accessibility semantics. Screens should not rely on arbitrary sleep or production network. Don't claim tests have been added unless they exist and ran.

**Concept and purpose.** Integration test exercises genuine external behavior under controlled environment: Room with real SQLite, Retrofit with local HTTP server, Compose/Espresso tests via semantics/widget actions. Room in-memory verifies queries/order/constraints/transactions/invalidation; migrations require on-disk historical schema, representative values and version change. Network MockWebServer tests annotations, encoding, parsing, status, cancellation and retries without production endpoint.

Compose UI tests verify initial loading/content, query input, no-results vs unavailable, append retry with prior rows retained, lifecycle and accessibility. Fake data/test clocks avoid flaky waits; wait for meaningful state/idle. Simulate process restart using appropriate mechanism (not just rotation), DB persistence and SavedState restoration. Different test environments have limits: local JVM fast, Android runtime needed for actual framework, UI tests more integration cost. Build representative release-like checks for R8/variant.

**Interview check:** Why not disable migration to make tests pass? Production user/cache data and schema invariants matter. Test supported versions and intentional disposable policy.

### T08. Debugging production crashes, ANRs and memory

1. Establish affected versions/device/OS and impact.
2. Inspect crash stack, relevant application frame, event/context, ANR trace or heap dump.
3. Reproduce under realistic timing/network/lifecycle conditions.
4. Determine root cause with logs/breakpoints/Perfetto/profile.
5. Fix ownership, cancellation, validation or synchronization, add regression test.
6. Verify release metrics after controlled rollout.

Crashlytics can report crash/ANR patterns if integrated; avoid logging secrets/PII. Main-thread locks and `runBlocking` may cause ANR even when actual work is on IO. Heap retention paths identify leak owners; high allocation rate alone doesn't prove leak.

**Concept and purpose.** Debugging is evidence-driven process rather than random changes. For crash, identify affected release/device and causative stack frame with mapping/causes; for ANR inspect main thread and lock/worker stacks; for memory use heap retention paths and repeated screen transitions; for network use sanitized correlation/error/timing; for UI jank trace frame work. Reproduce under realistic lifecycle/connectivity and establish failure invariant.

Example duplicate-product crash: inspect paging load type/offset/count and IDs, fallback first-page append and null-id mapping. Fix root cause and add mapper + append regression, not change key to index. Example voice leak: inspect session owner and callbacks/audio resources after cancellation. Use Crashlytics/vitals if actually integrated, profiler/Perfetto, StrictMode/debug, logs without personal data. Verify fix and monitor staged release; do not claim metrics absent evidence.

**Interview check:** What if failure disappears under debugger? Timing changed; use deterministic fake/barrier, traces/logs and race-specific tests rather than assume fixed.

### T09. Code review and engineering quality

Review in order: requirement correctness, success+failure+cancel/edge cases, state ownership, concurrency/API/DB consistency, security/accessibility, performance evidence, regression tests and maintainability. Distinguish blocker vs suggestion. Avoid abstraction-only refactors when no benefit. Handle lifecycle/scope, inspect cache contracts and add tests for difficult concurrency. Validate release builds, R8 rules for reflection/serialization if needed, and build variants/signing.

**Concept and purpose.** A code review evaluates correctness and maintainability beyond formatting. Start with requirements/data contracts; trace success, failures, cancellation and lifecycle; inspect state ownership, identity, cache/transaction consistency and concurrency. Then security, access, accessibility, performance evidence, tests and release constraints. Classify blocker (data corruption, leak, cancellation, broken security/UX) vs optional improvement (naming or abstraction). Provide concrete reproduction and suggested test.

For catalogue, correct description mapper, missing ID, stale offline fallback and transaction first, then refresh keys/DI and proper Room-backed paging. A code review shouldn't demand Clean Architecture for its own sake; justify boundaries by tested problem. R8/serialization/migrations need release-specific coverage. Document behavior not obvious from code (query scope, cache partial). Keep logs redacted and example config clean.

**Interview check:** If interviewer points out issue in your project, how respond? Acknowledge evidence, explain cause/trade-off and propose prioritized fix/regression test; don't claim bug couldn't occur without run.

### T10. CI/CD and release interview context

Use Git review, deterministic Gradle build, unit/integration tests, lint/static analysis, signed AAB, internal testing, staged release and monitoring. Understand flavors/build types, debug vs release, R8 shrinking/obfuscation/resource shrinking, keep rules and reflection. Protect keystore/secrets in CI, never commit credentials. For an Android role with release automation, explain what is measured/automated and how rollback/release gates work.

**Concept and purpose.** CI continuously verifies changes with repeatable build/tests/lint, CD packages and safely deploys/release artifacts according to approval/gates. Android Gradle variants combine build types (debug/release) and flavors (e.g. staging/production); AGP/Kotlin/JDK/SDK/Gradle compatibility matters. Use pinned wrapper/dependencies, generated Hilt/Room code, reproducible tasks. Release builds can differ due R8 code shrink/optimization/obfuscation and resource shrinking; required keep rules for reflection/JNI, mapping files for crash symbolization.

CI pipeline checkout desired commit, lint/test/assemble/bundle, securely access signing credentials, verify package/versionCode, upload draft/internal track, staged rollout then monitor. Never commit secrets or keystore, avoid logs. Version bump and rollback/roll-forward deliberate; DB migration may complicate downgrade. AAB serves Play distribution; APK/testing uses suitable build/install artifact. Test actual release target and don't confuse successful upload with public rollout.

**Interview check:** Why unit tests pass debug but release fails parsing? R8 reflection/metadata/keep behavior or configuration; verify release build, converter codegen/actual rules.


## 9.1 Deep study — DI graph mechanics, meaningful tests and release ownership

### T-D01. Manual DI to Dagger/Hilt graph (T01–T02)

DI means supplying required collaborators, not requiring a framework. A composition root constructs object graph and scopes shared instances. Manual factory is simple for small app and test setup; hidden service locator/global singleton makes requirements harder to see. Dagger uses compile-time generated component/factory/provider code to satisfy graph; Hilt supplies Android-specific component hierarchy, entry points/VM integration and lifecycle. It can catch missing/duplicate bindings and cycles at compile time, but cannot prove lifetime semantics/business correctness. No runtime reflection is necessary for ordinary generated constructor binding. Interface binding tells graph which implementation; third-party class configured via @Provides; qualifier differentiates two of same type. KSP/kapt/Gradle versions determine setup, check exact docs.

Consider a simplified component hierarchy: SingletonComponent (application process) -> ActivityRetainedComponent (logical activity through config) -> ActivityComponent per Activity instance and ViewModelComponent per ViewModel. ServiceComponent and other Android components have their respective lifecycle/parents. Child can use parent binding; parent's dependency must not rely on child (invalid lifetime). Scope caches one instance for a component instance, not across processes or all activities. Unscoped creates as requested (can be retained by consumer). @ActivityScoped cannot safely be injected into Singleton or ordinary ViewModel. @ActivityRetainedScoped can share across ViewModels within retained owner as appropriate; @ViewModelScoped one per ViewModel graph. Scope expensive/shared/stateful dependencies only when useful. HiltViewModel created by ViewModel provider/navigation owner, not by directly constructing/injecting into another object.

```kotlin
@HiltAndroidApp
class StudyApp : Application()

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun httpClient(): OkHttpClient = OkHttpClient.Builder().build()

    @Provides @Singleton
    fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://example.invalid/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    fun productsApi(retrofit: Retrofit): ProductsApi =
        retrofit.create(ProductsApi::class.java)

    @Provides @IoDispatcher
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO
}

interface ProductRepositoryContract { /* feature contract */ }
class RoomProductRepository @Inject constructor(
    private val api: ProductsApi,
    private val dao: ProductDao
) : ProductRepositoryContract

@Module
@InstallIn(SingletonComponent::class)
abstract class Bindings {
    @Binds abstract fun productRepository(impl: RoomProductRepository): ProductRepositoryContract
}

@HiltViewModel
class ProductVM @Inject constructor(
    private val repository: ProductRepositoryContract,
    private val savedStateHandle: SavedStateHandle
) : ViewModel()
```

Teaching module fragment; DB/DAO provider, actual repository methods, Gradle plugin/dependencies and Activity @AndroidEntryPoint needed. Scoped DB provider uses @ApplicationContext, database instance and DAO. Interface @Binds abstract method cheaper/simpler wiring than @Provides returning new manual impl where constructor injectable. Qualify two API clients or dispatchers, don't expose unqualified duplicate. Lazy<T> / Provider<T> defer access or repeated retrieval as scope permits; they differ from singleton semantics. Assisted/runtime arguments not automatically injectable; use supported SavedStateHandle/navigation args or assisted construction patterns.

**Follow-up:** What happens if Activity rotates? Activity component recreated, retained graph/VM may persist. Why not @Singleton all repos? Resource lifetime and retention; state ownership/per-account scope. Can Hilt detect memory leak from singleton storing callback? No, graph can be valid but references wrong. How replace bindings in tests? Plain constructor fakes for unit, Hilt test module replacement for integration when graph itself matters.

### T-D02. What to test, test pyramid and doubles (T03–T04)

Test pyramid helps balance fast deterministic logic, real integration seams and higher-cost device UI. Local JVM test avoids device framework (or uses appropriate simulation); instrumented means Android runtime, not necessarily end-to-end. Unit verifies behavior of a small unit, integration collaborator contracts, UI behavior from user perspective; E2E combines layers. Test risky behavior first (mapper incorrect identity/desc, cancellation, DB atomicity, query race), not trivial getter coverage. Coverage shows executed code, not meaningful assertions or all schedules. A fake implements realistic simplified contract, stub returns predetermined, mock verifies interaction, spy wraps real and can produce fragile partial behavior. Prefer fakes for repository/Flow/paging tests, real SQLite for transactions, local HTTP server for protocol. Verify interactions only when requirement is "once per query" or "no DB write on cancellation", not private helper order.

Example defect test before fix: input Product id=7,title Bag,description Leather, rating, URL; entity round-trip must preserve each required field; null ID input rejected without wiping old cache. Test named for invariant rather than method. Arrange Act Assert; fixtures explicit relevant values, no random network. If testing broad data source use fake controlled response; same contract all implementations. Include boundary/negative/empty/duplicate and process-restart behavior.

```kotlin
@Test fun duplicateIdDoesNotBecomeTwoMembershipRows() {
    val first = ProductId(7)
    val ordered = listOf(first, first)
    val distinct = ordered.distinct()
    assertEquals(listOf(first), distinct)
}
```

Tiny pure example only; actual DB constraint/remote progress test must assert persisted state and offset separately. A good test fails for a meaningful wrong implementation, not just repeats algorithm.

**Follow-up:** Should everything mocked? No, fake SQLite cannot validate rollback/schema. What is flaky test? nondeterministic timing/dependency/state; control clocks, scheduler, network, cleanup and device conditions; don't hide failures with sleep/retries.

### T-D03. Testing coroutines and Flow with virtual time (T05–T06)

runTest creates TestScope with scheduler; delays on controlled dispatchers skip virtual time. StandardTestDispatcher enqueues tasks until scheduler runs; UnconfinedTestDispatcher starts new top-level test coroutines eagerly in certain situations but ordering isn't production guarantee. All injected test dispatchers should share scheduler. MainDispatcherRule set/reset Main in local JVM tests; choose dispatcher and runTest scheduler coherently (main replacement can share scheduler). ViewModel scope lifetime cleaned with owner/test rule; infinite flows belong backgroundScope/cancel. advanceTimeBy doesn't necessarily execute tasks at target instantly; runCurrent for due current time. advanceUntilIdle runs pending scheduled tasks (careful perpetual loops); no real sleep. External unmanaged dispatchers/blocking I/O are not virtual-time controlled.

```kotlin
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@Test fun debounceUsesLastValue() = runTest {
    val raw = MutableStateFlow("")
    val calls = mutableListOf<String>()
    backgroundScope.launch(StandardTestDispatcher(testScheduler)) {
        raw.debounce(300).distinctUntilChanged().collect { calls.add(it) }
    }
    runCurrent()
    raw.value = "s"
    advanceTimeBy(100)
    raw.value = "sh"
    advanceTimeBy(100)
    raw.value = "shoe"
    advanceTimeBy(299)
    runCurrent()
    assertTrue(calls.isEmpty())
    advanceTimeBy(1)
    runCurrent()
    assertEquals(listOf("shoe"), calls)
}
```

The test matches this deliberate pipeline initial blank also debounced; immediate-clear design needs different expectation. For latest cancellation, fake query flow emits signal in finally and delay until controlled input; collect accepted states, then emit new query and verify old cancellation and no stale state. Use CompletableDeferred/barrier not sleep. StateFlow conflation may skip intermediate states; test latest invariants or observe intended transition with test scheduler. SharedFlow without subscriber loses zero-replay emission; start collector first. stateIn(WhileSubscribed) needs active collector. Turbine is optional helper test flow emissions and cancellation; check versions.

Paging: call PagingSource.load with LoadParams.Refresh/Append/Prepend as appropriate; assert LoadResult.Page keys/data, Error exact type, cancellation throws. Example pseudo test fake returns 60 of 87; params Refresh(null,60,false); result next60. Then short append, terminal, no cache duplicate. Paging-testing asSnapshot can simulate scroll and collect data from Pager; test query generation/cachedIn behavior and not just list at one instant. RemoteMediator tests pair with actual DB and fake API; test loadType/state/keys transactions. Don't assume instrumentation needed for every pure key math function.

**Follow-up:** How to test process-restorable query? Create SavedStateHandle with saved values and reconstruct VM; real system recreation separately. Why mock Dispatchers.Main? VM uses Main; local JVM lacks actual Android Main. Why is advanceTimeBy after value set not enough? Collector may not have executed emission/timer registration; runCurrent strategically and assert. Can virtual time test actual Retrofit timeout? Local server/real clock integration or injected timeout policy, not magically virtualized socket.

### T-D04. HTTP/Room integration and Compose UI tests (T07)

Local HTTP server records requests and sends deterministic responses; version-specific MockWebServer API. Verify URL/query encoding, limits, parse, status, transport failure, auth header redaction, cancellation, retry count. Real DB tests: Room.inMemoryDatabaseBuilder(applicationContext, DB::class.java).build() in supported environment; seed entities, DAO transactions, ordering, unique constraints, invalidation. Rollback test deliberately throw after deletion inside db.withTransaction and assert old rows present. Disk reopen/migration test exported old version and schema/data preservation. Dependency graph integration with Hilt test binding overrides only if necessary.

```kotlin
// Example instrumentation-style transaction regression, adapted to actual DAO names.
@Test fun rollbackKeepsOldRows() = runTest {
    dao.insertProducts(original)
    try {
        db.withTransaction {
            dao.clearProducts()
            error("simulate insertion failure")
        }
    } catch (e: IllegalStateException) {
        assertEquals("simulate insertion failure", e.message)
    }
    assertEquals(original, dao.getCachedProducts())
}
```

Order/equality of entities must match expected query; use single deterministic fixture. Test close/reopen separately. UI tests ComposeTestRule semantics rather than pixels when possible; tag search field/rows appropriately, user-facing label and retry action meaningful. Test from empty initial loading, completed data and append error retains rows; fake repository/paging pipeline with deterministic state; avoid production endpoint. Test configuration changes, accessibility, font size, RTL and low connectivity where required. Screenshot tests catch layout but not business behavior; emulator/device tests can be fragile if arbitrary sleeps; wait for observable condition/idle respecting async work. Espresso for View screen interactions; interoperability supported.

```kotlin
// Illustrative UI test assuming ProductContent with query callback and tags.
composeRule.setContent { TestCatalogueRoute(fake) }
composeRule.onNodeWithTag("productSearch").performTextInput("shoe")
composeRule.onNodeWithText("Retry").assertExists().performClick()
// Arrange a fake append failure before this assertion; don't rely on real timing.
```

**Follow-up:** Why can't fake DAO prove transaction? Real locking/constraint/rollback matter. Why UI tests not verify Kotlin private method? Behavior end-to-end. What if tests show no failure despite bug? Incorrect fixture (title==description) or no assertion; choose distinguishing data.

### T-D05. Production debugging and review (T08–T09)

Use symptom -> evidence -> hypothesis -> controlled reproduction -> fix -> regression -> monitoring. Crash stack root may be chained cause, R8 obfuscation mapping required; identify app frame, build/version/device/lifecycle. ANR main thread blocked vs waiting, inspect dependencies; memory leak heap reference path GC root; WorkManager pending/retry state; network failure request ID/loadType and sanitized status; DB inspector/SQL query plan schema/order. StrictMode debug, debugger breakpoints (can change timing), logs with correlation (no PII), Perfetto system trace with slices, profiler memory allocations/heap, Compose Layout Inspector, Android vitals after release. Reproduce rotation, slow network, process recreation, permission denial and concurrent operations. Use assertions/invariants, don't suppress programmer error with empty list. In review distinguish correctness blocker vs stylistic; prioritize reproductions, code comments explain why. Test regressions, lint and release variant mapping.

**Scenario:** user's list duplicate key crash. Inspect PagingSource params, next offsets, API raw IDs, DAO cached fallback, ID default zero and order; reproduce append IOException; fix error handling and identity rather than key=index. Add mapper, append error and UI test. **Scenario:** high ANR after launch; inspect main stack, startup trace and SDK initializer; defer measurable init, confirm hit rate and user-visible readiness. **Scenario:** voice continues after closing; identify owning session, Job tree, AudioRecord/AudioTrack/websocket callback cleanup; verify intended background vs cancelled mode.

### T-D06. Gradle, dependency resolution, CI/CD and releases (T10)

Build types debug/release modify optimization/signing/test; flavors represent variant dimensions e.g. staging/production; AGP generates combined variants/tasks. Gradle constructs task graph from dependencies; incremental/build cache reuse only valid when inputs/outputs declared and environment compatible. Wrapper pins Gradle; align AGP/Kotlin/JDK/SDK/dependency versions. Dependency resolution can choose versions due transitive graph; use version catalogs/constraints/locking as appropriate; inspect dependencyInsight. KSP/kapt generate Room/Hilt code; don't edit generated output. D8 dexes; R8 shrinks/optimizes/obfuscates release, keep reflection/JNI/serialization as actual requirements, don't disable all optimization blindly; resource shrinking separate coordinated feature. Release testing important since debug may not reproduce R8/reflection problems.

CI pipeline:
1. checkout intended commit, pinned tools/cache and validate secrets exist without logs;
2. compile, lint, JVM tests, selected emulator/instrumented tests;
3. release assemble/bundle chosen flavor with signing from protected secret storage, not committed keystore;
4. keep artifacts and mapping/symbols, verify versionCode monotonic and package ID;
5. internal test/staged rollout, monitor crashes/ANRs/user feedback; halt/roll forward with new higher version if regression. Play rollback not necessarily instant downgrade; data migration compatibility matters.

**Follow-up:** Why AAB not APK for Play? Bundle allows platform delivery optimization; direct device testing uses APK or generated install set; verify current Play requirements in actual release workflow. Can tag version before build success? Team policy; avoid accidental consumed version, explicit retry/revert plan. Why CI green not enough? Device/runtime, production backend/config and release-only behavior need confidence and staged verification. Why don't commit signing credentials? Private key allows app signing and is security-sensitive.

**Study references:** [Hilt](https://developer.android.com/training/dependency-injection/hilt-android), [Test coroutines](https://developer.android.com/kotlin/coroutines/test), [Testing fundamentals](https://developer.android.com/training/testing/fundamentals), [Compose tests](https://developer.android.com/develop/ui/compose/testing), [Android build](https://developer.android.com/build), [App optimization](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization).

---

# Part 10 — Performance, memory, battery and startup

### P01. How do you optimize without guessing?

Define user-observed symptom and measurement, reproduce on representative device/release-like build, isolate root cause with trace/profiler, change one relevant thing, remeasure and check correctness/compatibility. Distinguish median/p95/worst-case, device temperature/network, warm/cold conditions. Do not cite numbers without describing how measured.

**Concept and purpose.** Performance optimization means improving a user-observed metric under comparable conditions, not making code appear clever. Define symptom (slow first content, jank, memory growth, battery/network usage), metric (TTID/TTFD, frame timing, heap/retention, latency distribution), baseline device/build/workload/network, and expected trade-off. Reproduce before changing, inspect trace/profiler to identify bottleneck, modify one causal factor, measure again and verify correctness.

For catalogue, don't jump to changing pageSize because scroll feels slow; measure initial API response, payload/decode, main thread frame time, cache/image hit rates. Distinguish median/p95/worst and cold/warm, low-end vs fast phone. Use Macrobenchmark for user journeys, Microbenchmark for CPU hot loop, Perfetto for system scheduling/frame, memory profiler for heap/allocation. Don't invent percentage gains or compare debug before vs release after.

**Interview check:** What counts as a strong performance story? Verified before/after metrics under same setup, bottleneck evidence, personal change and regression validation.

### P02. Cold/warm/hot startup, TTID and TTFD

Application process creation and initialization affect cold start; existing process changes warm/hot cost. Time to initial display vs fully drawn/user-ready are different metrics. Reduce first-frame critical path, defer nonessential SDK/init, avoid blocking database migrations or parsing on main, use startup benchmarks and traces. Baseline Profiles optimize selected code paths; Macrobenchmark measures end-to-end journeys. Don't “optimize” by moving work off main if UI waits synchronously for it anyway.

**Concept and purpose.** Startup consists of app process/runtime initialization, component initialization, Activity/window content rendering and first useful data. Cold start occurs when process absent, warm retains process but may recreate Activity, hot resume existing UI. TTID time to first display; TTFD or user-ready metric reflects fully drawn/useful state. Defer nonessential work and avoid long synchronous init, but don't report first frame improvement when data becomes much later.

ART uses runtime compilation/profile mechanisms; Baseline Profiles allow important paths to be preoptimized under supported toolchain, Startup Profiles can improve DEX layout. They don't fix blocking network or algorithm. Use release-like Macrobenchmark startup modes/compilation settings and traces. Lazy service creation shifts initialization to first use; measure both. Cached product content can render promptly with background refresh instead of waiting on API if architecture supports. Avoid destructive data migration for speed.

**Interview check:** Why would cold and warm timings differ? Existing process may already have runtime/dependencies/cache; compare same mode, not Activity recreation only.

### P03. Jank, rendering, list performance

Check frame deadlines and trace stages; large JSON parsing, image decode, repeated allocations, expensive layouts, unstable list keys and UI updates may contribute. Use as-needed loading, size-appropriate images, cache policies and immutable state. Compare release-like scrolling before/after. Recomposition counts and dropped frames are distinct; no blanket “Compose is faster” claim. Remove redundant UI work rather than blindly rewriting.

**Concept and purpose.** Jank is visible missed/irregular frame presentation. Display interval depends refresh rate; UI/main thread, render thread/GPU and compositor work have coordinated deadlines. High CPU mapping, main lock/I/O, large bitmap decode/upload, layout/recomposition and overdraw can contribute. Use frame trace to identify actual stage and scheduling rather than assuming Compose or RecyclerView itself slow.

Lazy list renders viewport-related items, stable identity preserves state, correct diff and contentType/reuse reduce unnecessary work. Decode thumbnails near display size, avoid sorting/formatting large data on every row, use state holder for computation, defer expensive work appropriately. Paging reduces loaded rows but keys/cache policies still need correctness. Recomposition can be cheap; count alone not a score. Compare realistic release-like scroll with same items/network/cache and test correctness/accessibility.

**Interview check:** Why 16ms rule not absolute per function? Refresh rate varies and pipeline has overlapping stages/deadlines; measure frame timeline, not arbitrary individual budget.

### P04. Heap, memory pressure, GC, bitmaps and caches

Memory leak = reachable despite no longer needed; high use can be valid; OOM = unable to allocate. GC reclaims unreachable memory and allocation pressure can hurt responsiveness. Decode images near target dimensions; bound memory cache, clear old views/listeners, use application context appropriately. Avoid `Bitmap` overloads or native resource leaks. Use heap dumps, allocation profiling and long-running sessions.

**Concept and purpose.** Android memory includes managed heap objects, native/resource allocations and graphics/cache buffers. Garbage collector reclaims unreachable managed objects; leak occurs when unused object remains referenced through GC root (static, callback, thread, scope), causing gradual retention. OOM occurs when allocation cannot be satisfied, including valid large working set without leak. High allocation churn contributes GC pressure/jank.

Bitmap decoded memory approximately width×height×bytes/pixel plus overhead; compressed file size misleading. Decode images to target size, bound cache and release native/media resources. In Fragment clear binding/listener, don't retain Activity through Singleton; cancel owned coroutines/listeners. Inspect heap retention path after repeated navigation/rotation; compare retained old objects and allocation/profile, not judge solely MB usage. Avoid weak refs as universal fix; correct ownership.

**Interview check:** Why a 2MB JPEG can cause OOM? Decoded bitmap may take tens of MB, plus copies/cache/GPU; choose size-aware decode.

### P05. Battery, network polling and execution constraints

Repeated network polling, wake locks, high-frequency location, aggressive retries and unnecessary services waste power. Use event-driven refresh, batch operations, bounded retries, WorkManager constraints and appropriate foreground service only where product/task qualifies. Distinguish background work needed while app is gone from UI-driven search that should stop when irrelevant. Observe Android vitals and device telemetry before making claims.

**Concept and purpose.** Power use comes from CPU/GPU, network radio, location/sensors, wakeups and persistent work. High-frequency polling, retries, wake locks and unused background services increase drain. Event-driven refresh, debounce/coalesce, cache validation, bounded retry with jitter, appropriately configured sensor/location updates and resource release can reduce waste. Use WorkManager constraints for qualifying deferrable durable sync; foreground service only for legitimate continuous user-visible need with platform rules.

For product search, waiting 300–500ms before request can reduce calls but delays effective result; measure requests/interaction and latency. Cancel obsolete query/owner, avoid repeated reconnect storm. Audio/session work must stop on cancel if background mode not intended. Connectivity is hint not backend truth. Battery stats/system traces and actual device power measurements required; don't infer battery percentage simply by fewer requests.

**Interview check:** Why not use exact Alarm or continuous polling for periodic sync? OS scheduling/power restrictions and user requirement; durable deferrable scheduling more appropriate when exact time unnecessary.

### P06. Whiteboard/native rendering project story (verify personal details)

The source discussion included a smart-classroom whiteboard example referencing Skia, Frame Buffer, C++/JNI and reported latency reduction from roughly 250 ms to 27 ms. Arithmetic: `(250 - 27) / 250 ≈ 89.2%` latency reduction; `250 / 27 ≈ 9.26x` factor. These figures are from the shared prep discussion, not independently measured here. Do not include them in a public portfolio unless they are your verified achievement and you have permission to disclose.

Strong project answer template: “Responsive writing mattered. We measured [actual metric and instrument], identified [actual bottleneck], changed [my concrete implementation], then validated the result under [device/workload]. We observed [verified before/after], with [accuracy/resource/edge-case checks].”

Follow-ups: What did the original 250 ms measure? End-to-end pen-to-visible stroke or one processing stage? Which timestamps? Average or percentile? Why JNI/Skia rather than Kotlin only? JNI boundary overhead? What changes exactly? How handled 1,000 strokes, erasing, shapes, different resolutions, CPU/GPU and memory? How verified no accuracy regression? What did you personally do? Do not invent batching, GPU migration or lock-free strategies.

**Concept and purpose.** Whiteboard drawing performance is about end-to-end interaction: touch samples -> stroke model/geometry -> draw command/rasterization -> rendering buffers and compositor -> visible output. Skia is graphics library used in rendering contexts, native C++ can handle measured computational/drawing hotspots, JNI connects managed and native code. JNI crossings/array copies and resource management have cost; direct native work isn't automatically faster than Kotlin/Canvas. Buffering may improve throughput or introduce latency; measure what stage bottleneck is actually in.

Reuse Paint/Path and geometry, avoid per-point allocations/full unnecessary redraw, choose suitable batching only if fidelity preserved. Measure consistent timestamp boundaries (pen-to-display vs processing-only), device, stroke complexity and distribution; verify native resource lifecycle/accuracy/erasing/rotation. Earlier latency figures are discussion examples, not independently measured. Explain actual contribution, no invented techniques or claims.

**Interview check:** Why latency 250ms->27ms alone not sufficient? Need metric definition, same workload/device, evidence and ownership; could compare different stages, not real end-to-end.

### P07. Performance scenarios to practice

- Cold startup slow after SDK addition: trace startup and defer nonessential init, benchmark.
- List image scroll jank: check decode size, cache, row complexity, allocations, paging and frame traces.
- Main thread waiting on a repository: inspect lock/wait, use main-safe implementation and avoid synchronous waiting.
- Memory growth after repeated navigation: heap retention, scopes, binding/listener cleanup, verify GC eligibility.
- Retry storm causes battery/data spike: rate limit, bounded backoff/jitter, cancel irrelevant work.

**Concept and purpose.** SDE-2 performance interview scenarios test ability to isolate mechanism and choose measurable fix. Startup slower after SDK: trace provider/Application/main, defer optional initialization, verify first useful content. Scroll images jank: inspect decode size, frames and cache; request appropriate thumbnails, correct keys and avoid hot mapping. ANR: read main stack and waiting lock/I/O, remove synchronous main waiting. Heap grows after navigation: inspect GC-root path and view ownership, clean listeners/binding/scopes. Battery/network spike: measure request rates and retry/cancellation, coordinate backoff.

In every answer distinguish symptom from cause; include reproduction, candidate fix, measurable verification and regression. Performance cannot sacrifice data correctness, accessibility or session cancellation. If metrics unknown, state how to collect rather than guess. User's catalogue can be profiled cold/warm, long list, slow connection, fast query burst and offline reopen.

**Interview check:** What should you do if optimization improves speed but breaks cache consistency? Correctness is prerequisite; redesign and remeasure, don't ship misleading fast output.


## 10.1 Deep study — diagnose performance using measurements rather than guesses

### P-D01. Measurement design, startup and ART (P01–P02)

Start with explicit symptom: from launch to visible first frame or usable content? From input to rendered result? Scrolling frame deadline? Memory retains old instances? Metrics differ. Define a representative device, OS, build (release-like/profileable), dataset, network conditions, cold/warm/hot, thermal state, repetition. Compare median/p95 and variation; no single lucky trace. Do not compare debug build before with release after and claim code improvement. Benchmark repeated user journey (Macrobenchmark + trace), tight function (Microbenchmark), inspect traces and profiler for root cause. Added instrumentation can perturb timing, so separate diagnosis from final measurement.

Cold launch: process absent -> Zygote fork/runtime, providers/Application init, Activity creation, UI composition/inflation/layout, first frame; warm process retains some state but UI may recreate, hot brings existing activity forward. TTID first display, TTFD fully drawn/ready (reportFullyDrawn when meaningful), user-perceived readiness may include cache/network. Avoid blocking initial render on optional SDK/DB/JSON; initialize critical deps only, defer independent tasks when requirements allow. Lazy first access can merely move cost to interaction, so measure end-to-end. ART runtime uses JIT/AOT/profile-guided optimization; Baseline Profiles identify frequently used code paths to optimize ahead of relevant executions, can improve start/navigation/scroll, not solve algorithm or blocking. Startup Profiles help build-time DEX layout in supported tooling; check versions. Measure with/without profiles and real build.

```kotlin
// Illustrative macrobenchmark structure, requires separate benchmark module.
@Test fun coldStartup() = benchmarkRule.measureRepeated(
    packageName = "com.example.catalogue",
    metrics = listOf(StartupTimingMetric()),
    iterations = 10,
    startupMode = StartupMode.COLD,
    compilationMode = CompilationMode.Partial()
) {
    pressHome()
    startActivityAndWait()
}
```

Choose correct compilation setup, target app manifest/profileable, device and consistent iterations. Report actual results only; this isn't an executed benchmark.

**Follow-up:** Why TTID improves but TTFD worse? Deferred work moves beyond first frame; app appears but isn't useful. How compare process cold? Force appropriate benchmark startup conditions, don't confuse Activity recreation with fresh process. Where look first for provider SDK overhead? Startup trace and main thread initialization. Can startup profile fix server slow? No.

### P-D02. Frame pipeline, jank and profiling a list (P03)

At 60 Hz interval ~16.67ms, 90 ~11.11ms, 120 ~8.33ms. OS schedules app/render/composition pipeline with deadlines; frames can overlap, not every stage gets entire interval. Jank = missed/irregular presentation. Main thread performs input, state/layout/draw recording; rendering thread/GPU may also bottleneck. Choreographer, frame timeline and SurfaceFlinger concepts in Part 6. Distinguish slow UI work from delayed scheduling (CPU contention), GPU/overdraw/fill, heavy image decode/upload, garbage collection, Binder wait and thermal throttling. Frame timing vs recomposition count; cheap frequent recomposition acceptable, one expensive layout can be worse. Smoothness measured by time/deadlines/p95, actual device. Avoid costly logging/profiling overhead in production.

Diagnose catalogue scroll:
- record release-like scrolling same list and images, network/cache conditions;
- inspect frame timeline/Perfetto areas; main slice repeated mapping/sorting at every row -> move to appropriate data/state boundary; decode huge image -> request target size/thumbnail; heavy drawing -> reduce overdraw/complexity; lock wait -> find owner;
- if item identity changes each recomposition, use stable IDs; avoid false @Stable; avoid entire list materialization; use contentType if heterogeneous and beneficial;
- benchmark before/after and ensure correct images/order/state/accessibility. Don't optimize memory by evicting all images if it causes network churn.

```kotlin
// Example of trace region for synchronous CPU work, not around suspended block.
Trace.beginSection("catalogue-map")
try {
    mapProducts(raw)
} finally {
    Trace.endSection()
}
```

Trace names omit sensitive payloads. For cross-thread/async use appropriate async trace APIs, not mismatched begin/end. Layout Inspector and Compose compiler reports help spot instability; use as diagnostic not final score. Frame metrics, JankStats, Macrobenchmark FrameTimingMetric and Android vitals (where integrated) can quantify user journeys; correlate symptoms with device/versions.

**Follow-up:** Why 100 recompositions may be fine? Work cheap/not always layout/draw, frame deadlines matter. Why 8.33ms not strict function budget? Pipelined rendering and scheduling. How determine CPU vs GPU? system trace frame phases and hardware-render data; compare controlled workload. What if scrolling stops during API response? Inspect decode/parse/mapping and main queue; asynchronous network doesn't guarantee post-processing off main.

### P-D03. Memory: managed heap, native resources, GC and bitmaps (P04)

ART GC reclaims unreachable objects. GC roots include live threads/stack, static/class references, JNI references, framework owners. Leak = unnecessary object still reachable; OOM = allocation failure when resources insufficient, not automatically leak. Allocation churn may cause GC pressure even if eventually reclaimed. Managed heap vs native allocation, graphics and buffers can differ; profilers need correct view. Check heap dump dominator/reference chain, repeated navigation old Activity/ViewModel/Fragment view instances, callback cleanup. Large static singleton cache retaining view is classic leak; lifecycle disposal of listener/coroutine/audio/bitmap/renderer important. WeakReference can help certain caches but not fix unclear resource ownership; avoid reliance on GC timing for closing resources.

Bitmap approximate memory width * height * bytes per pixel. 1920×1080 RGBA 4 bytes ≈ 8.3MB raw; 4000×3000 ≈ 48MB, decoded output/transform copies and GPU buffers extra; JPEG compressed file size misleading. Decode to display size, use image library pooling/cache policy, limit prefetch and max retained pages if compatible with paging keys/UX. Large continuous audio buffers/queues: choose bounded design, session cancellation; avoid copying large arrays unnecessarily, don't drop required audio indiscriminately. Native resources C++ memory, JNI global references and GPU allocations require explicit release; use RAII/close/finally, profiling appropriate native allocation. Never hold Activity in application scope.

**Lab:** rotate/pop list screen repeatedly; dump heap after suitable GC conditions, inspect retained old Activity and owner path. If retained by Handler callback/listener, cancel/unregister/clear with view lifecycle. Verify user behavior and repeat. Measure cache size/cold warm hit rate; memory reduction causing slow re-fetch may trade speed for usage.

**Follow-ups:** Difference memory leak vs OOM? Retention vs allocation failure. Why is high memory not proof leak? valid cache/working set, profile growth/reachability. Why compressed 1MB JPEG uses >8MB decoded? Pixel representation. Can singleton Room use app Context? Yes, correct lifetime; doesn't guarantee all members safe.

### P-D04. Battery, background execution and network efficiency (P05)

High-frequency polling, location/sensor updates, repeated radio/network requests, wake locks and ongoing CPU/GPU work cost power. Batch requests/operations where consistent with latency requirements; listen event-driven/push where appropriate, debounce search, cache validators, bounded retry with jitter, cancel obsolete screen work. Doze/background limits defer eligible work; WorkManager constraints for suitable persistent sync, foreground service only for qualifying user-visible continuous tasks. Exact timing, periodic frequencies and permission rules vary. Location accuracy/update interval trade-offs, don't track silently or continuously without requirement/consent. Screen-off and low-battery conditions matter. Test Battery Historian/system battery stats or power metrics with known setup; don't quote savings from theoretical request counts. Monitor data usage, retry count, wake time and active sessions; ensure no stranded background voice/audio/network. Release resources on cancellation or session end.

**Scenario:** each character sends HTTP request, user types 10 characters over 800ms. Debounce can dramatically reduce calls depending pauses but adds result delay; measure requests per search and responsiveness together. Reconnect auto-retry across screens can create burst; central policy/coalesce and server rate limits. Do not use connectivity check as proof of online API reachability.

**Follow-up:** Why not use foreground service for all sync? User-visible requirements/restrictions and battery. Why not keep socket always connected for every feature? Resource/lifetime/privacy trade-off. What if WorkManager network constraint met but server offline? Retry classified I/O and bounded policy.

### P-D05. Whiteboard/native (Skia, JNI, framebuffer) and evidence (P06)

This is conceptual rendering interview depth inspired by example in original study conversation. Do not claim reported metrics as yours without verification (see P06). A stroke path: input events -> sample/coalesce/transform coordinates -> model updates -> draw/graphics commands -> raster/composite -> display. Latency end-to-end includes input scheduling, main loop, CPU preprocessing, rendering/GPU and display scheduling. Skia graphics library can rasterize/render via supported backends; Android drawing uses graphics stack; direct/native implementation may remove work at a particular bottleneck but also introduces JNI call/marshal overhead, buffer ownership and safety risks. Framebuffer/surface/buffers represent pixels presented via graphics pipeline; exact API/device path differs, don't assume direct framebuffer write in ordinary Android app. Double/triple buffering reduces tearing/schedules producer-consumer but latency trade-off. Measure each stage with timestamps, use consistent event/clock/display definitions; distinguish processing time from pen-to-visible latency. Reuse Paint/Path, geometry and suitable batching, avoid per-point allocation and repeated full-scene redraw where contract allows; do not sacrifice stroke fidelity/input ordering. Native code may help measured hot loops, not automatically all Canvas. JNI crossing for every tiny operation can be worse than bulk; ensure synchronization, lifetime, release JNI refs and buffer bounds. Verify rendering equivalence, erasing, 1000 objects, rotation, varying device/resolution, memory, concurrency and pressure events. Prefer no new native code if high-level optimization meets target.

Given illustrative original numbers 250ms->27ms: reduction 223ms, ~89.2%, ~9.26x ratio; not independently verified. Require same workload/device/metric and distribution (average/p95), before/after trace and personal contribution. A reported per-stage time is not necessarily actual display latency. Good interview narrative explains bottleneck and alternatives measured, not "C++ is faster".

**Follow-up:** How measure input-to-photon? Need timestamps/instrumentation or suitable external measurement and consistent display; software trace alone may measure a proxy. Why JNI overhead matters? Marshal/copy/transitions and synchronization. What if frame rate improves but strokes lag? Latency vs throughput; buffering trade-offs. How verify no leak? Native/managed resource lifetime and repeated sessions, not one successful draw.

### P-D06. Debug a problem from first symptom to fix (P07)

| Symptom | Evidence to collect | Candidate fix to test | Regression |
|---|---|---|---|
| Cold launch slow | TTID/TTFD, init trace, release build | defer optional init; baseline profile after measurement | first useful content still timely, no feature init race |
| Scrolling jank | frame trace/main/render, decode/alloc | sized images, stable keys, remove hot mapping | stable IDs, cache policy, frame percentile |
| ANRs | traces/main stack and lock owner | remove blocking IPC/I/O/wait, smaller work | network/timeouts, lifecycle and release vitals |
| Heap grows after navigation | heap dumps old owners/GC roots | listener and binding/resource cleanup | repeated rotation/back, no lost required background work |
| Battery/Data spikes | retry counts/network/power traces | coalesce/backoff, constraints, cancellation | offline errors/reconnect correct |
| Native drawing lag | input/draw/render timestamps, buffer cost | measured batching/reuse, fewer crossings | fidelity, latency distribution, memory |

Explain one real feature you implemented with verified evidence. If no performance numbers, articulate measurement methodology instead of inventing percentages. Time-to-content, jank, crash/ANR rates and resource use are separate metrics; a trade-off should be explicit.

**Study references:** [App startup](https://developer.android.com/topic/performance/vitals/launch-time), [Rendering performance](https://developer.android.com/topic/performance/vitals/render), [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview), [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview), [Memory](https://developer.android.com/topic/performance/memory), [Android vitals](https://developer.android.com/topic/performance/vitals).

---

# Part 11 — Mobile system design and machine coding

## 11.1 The design interview framework

Start with requirements, users, data contracts and constraints. Define non-functional targets only if interviewer provides or agrees (offline capability, latency, paging, memory, reliability). Design API/data models, state ownership, cache strategy, consistency, concurrency, lifecycle, failure handling, UI behavior, security, observability, test plan and trade-offs. Avoid overengineering a 90-minute task.

**What a design interview assesses.** Mobile system design asks whether you can translate product requirements into a reliable client-side system, not simply name technologies. Functional requirements describe what people can do (search, edit or book); non-functional requirements describe the qualities and constraints that make those actions dependable (availability, responsiveness, battery use, privacy, and behavior under poor connectivity). Clarify the most important flows and constraints first; confirm assumptions rather than inventing scale figures.

Then walk through a request or user action end to end. Identify the state owner, data contracts, persistence boundaries and source of truth; sketch dependency direction and the sequence of UI intent → ViewModel → repository → data source → observable UI update. Explain what happens on success, cancellation, failure, a retry and process death. Discuss the server contracts a client needs, especially identity, pagination and consistency. A small design with defensible decisions is stronger than a complicated diagram that leaves failure behavior unspecified.

**Interview follow-up:** How does the answer change if offline reads are optional and the app is a 90-minute prototype? A simpler network-backed repository plus saved UI state may be enough. State how persistent storage can be introduced when the product actually requires it.

### SD01. Design a product listing screen with search, pagination and offline reading

Clarify server search, paging contract, filters/sort/account, offline coverage and staleness. UI renders list and state. ViewModel owns query/filter, normalizes/dedups and creates new Pager per effective query. Repository creates Room-backed PagingSource with RemoteMediator when offline-first is required. Network persists products, query memberships/remote key transactionally. Cached subset appears immediately. On refresh failure keep data, append errors show footer; empty means actual no results. Handle stale generation, duplicate items, query-scoped keys, cancellation and process restoration. Test fake repository, PagingSource, DAO/migrations, HTTP and UI.

**Concept and design rationale.** Product discovery combines three independent concerns: requesting an initial list, retrieving more results only when demanded, and showing useful data when the network is unavailable. Start by establishing whether search is a server query or a filter over the complete local catalogue. These have different completeness guarantees. Agree on page or cursor arguments, sort order, unique product IDs, query scoping and the server's end-of-list signal. A product payload is not necessarily a record of where the product appears in a particular search.

A ViewModel owns the effective query and presents immutable observable state. Debouncing and distinctness stop redundant requests; switching to the new query generation cancels obsolete collection. With offline-first reads, Room's product and result-membership tables produce ordered pages and remain the UI's data source. A RemoteMediator requests the corresponding server page, atomically upserts its records and query-specific membership/keys, and Room invalidates its PagingSource. The UI loads newly committed rows instead of mixing unrelated network results into a second list. A failed refresh retains useful cache; a failed append preserves earlier pages and exposes retry. Empty, stale, refreshing and unavailable are different states.

**Practical example:** typing "phone" and then "laptop" creates different result generations and cache memberships. Even if an old request completes after cancellation, it must not overwrite laptop's ordering or keys. Restore the query from saved state and rebuild the appropriate stream instead of saving PagingData itself.

**Additional interview question:** Can offline search return everything? Only if the device holds all eligible searchable data; otherwise say that results are limited to cached content. Decide this contract explicitly.

**Follow-up:** Why not manual pagination? Paging 3 handles incremental demand, generation lifecycle and load-state abstractions; manual can be simple for fixed bounded data or custom contract. Paging doesn't replace correct keys or DB design.

### SD02. Design Instagram/news feed

Infinite cursor feed with stable ordering, duplicate detection, local cache and images, pull-to-refresh, offline reads. Room as read source and RemoteMediator for network if appropriate; separate refresh vs append. Consider stale feed, removed posts, changing list order, caching policies, memory and image sizes, process death and restoring scroll anchor. For likes/comments use optimistic state only with reconciliation; server is authoritative. Don't hold the entire feed in memory.

**Concept and design rationale.** An infinite feed is an ordered, changing collection whose full contents may be too large to fetch or render. Incremental retrieval limits bandwidth and memory. A cursor (often an opaque token tied to an ordering boundary) is generally useful for timelines that change while browsing; offset paging can shift if new posts are inserted. The backend must define the exact ordering and pagination consistency rather than leaving the client to infer it.

Model post identity separately from feed membership and rank if feeds overlap. A local cache can provide immediate rendering and survive poor connectivity. The repository fetches pages; with Room and RemoteMediator the UI observes ordered result rows. Refresh reconciles the top or the appropriate snapshot while append extends the current feed. Stable item keys help retain correct UI identity when items move. Image loading should use appropriately sized thumbnails, bounded caches and cancellation for recycled/offscreen UI work.

**Practical example:** showing a liked state immediately is an optimistic UI update. Record the intent, send an idempotent request where the backend supports it and reconcile with the returned server state; revert or mark pending on failure as required. Deleted or reordered posts need explicit reconciliation. Preserve the visible item's anchor when new posts arrive rather than jumping the user's reading position.

**Additional interview question:** Why not load every post on startup? It wastes bandwidth, storage and memory and delays initial content. Measure time to first content, scroll frame timings and request/cache behavior, not just page count.

### SD03. Design messaging/WhatsApp-style chat

Local message table keyed by stable client/server IDs, send state (pending/sent/delivered/failed), WebSocket or suitable realtime channel, pagination of history (older messages), durable outbox, reconnection with cursor/sequence, dedup/ordering, retry idempotence, push for offline notifications. UI observes local DB. Reconcile server acknowledgements; ensure new messages don't disrupt scroll unexpectedly. Avoid claiming exactly-once delivery without protocol; use at-least-once plus dedup where appropriate.

**Concept and design rationale.** Messaging is a distributed state problem: sender, receiver, device storage and server may observe an operation at different times. A long-lived WebSocket is an example of a low-latency bidirectional transport; it does not make the conversation durable or guarantee delivery across disconnects. Persistent message identity, acknowledgements, ordering and a recovery mechanism must be defined at the protocol and storage layers.

On send, generate a client operation/message ID, write the pending message and durable outbox entry together and let the UI observe the database. The transport attempts delivery; the server acknowledges with an identifier and authoritative ordering/status. Apply the acknowledgement to the original pending row rather than creating a duplicate. Retry uncertain outcomes using the same operation identity if the backend deduplicates it. When reconnecting, request changes after the last reliable sequence/cursor and merge idempotently. Older history can be paged separately from incoming live messages; use timestamps for display but an agreed order for reliable merge.

**Practical example:** after a socket drops just after the user sends "Hello", the client cannot tell whether the server accepted it. A persisted pending row remains visible; reconciliation or an idempotent retry resolves it after reconnect. Process death does not erase the outbox.

**Additional interview question:** Is a WebSocket enough for notifications when the app is not running? No. Use the appropriate push mechanism and fetch/reconcile authoritative messages when the app returns. Respect user settings, authentication, privacy and background execution constraints.

### SD04. Design live tracking/ride or delivery

Clarify update frequency, foreground/background eligibility and permission, network failure, precision/battery, privacy consent. Location provider streams latest position; use appropriate conflation for latest map updates (not durable events), lifecycle/resource management, transport reconnection, server authoritative trip state, rate limit and stale data indicator. Use WorkManager for suitable deferrable tasks, not continuous exact location tracking. Test permission denial, network loss, process death and battery/accuracy trade-offs.

**Concept and design rationale.** Live tracking presents a continuously changing location or trip state, which requires different policies from a static API screen. Clarify whether the device publishes its own position or consumes another device's positions, whether tracking is user-visible, what freshness and accuracy the product requires and when tracking must stop. More frequent high-accuracy samples can improve the map but increase battery/network cost. A foreground service may be appropriate for a legitimate eligible user-visible tracking task, with applicable permission and notification requirements; it is not a blanket bypass of background limits.

Keep location acquisition, network publishing/receiving and screen rendering separate. A stream of coordinates can be filtered or sampled according to product constraints; a map normally needs only the latest valid fix, while a durable trip event such as "completed" must not be silently dropped. Include a timestamp/sequence and reject obsolete updates when the contract supports that. Observe authoritative trip state; stop listeners and network work with their actual owner, and reconnect or reconcile after interruptions.

**Practical example:** if a courier's phone loses data briefly, the customer's map may show the last known location with its age; don't animate fabricated positions as confirmed GPS. On reconnection, accept current valid coordinates and update trip status. Persist a route history only if required and authorized.

**Additional interview question:** Why not run a periodic worker every few seconds? WorkManager is for deferrable persistent work with platform scheduling constraints, not reliable second-by-second continuous tracking.

### SD05. Offline-first notes

Room source of truth; local CRUD immediately, outbox records operation within same transaction, WorkManager schedules suitable sync; IDs, revisions and conflict policy. UI shows pending/errors, recover from process death, retry with idempotence. Migration preserves user-generated data. Distinguish deleted/tombstone and offline conflict. Test failure during sync and duplicate/older operations.

**Concept and design rationale.** Offline-first notes prioritize local availability for reads and edits. A note must still open and be editable without connectivity, so the database stores its current local representation. To reliably upload changes made while offline, store a durable outbox describing pending operations; cache-only reads do not solve offline writes.

When the user creates or edits a note, commit the new local data and outbox entry in one transaction. Observable queries emit the new content immediately. A sync worker loads pending operations and sends them using the agreed identifiers, versions and idempotency contract. Only after authoritative acknowledgement should it clear the corresponding operation or mark it synced. Keep conflict policy explicit: a simple last-write policy may be acceptable for some fields, whereas revision checks, field-level merge or user-assisted resolution may be necessary to protect valuable edits. Preserve deletions with tombstones or durable delete operations until remote reconciliation is complete.

**Practical example:** the user edits a note, then the process dies before the network request. A later worker finds the persisted operation and sends it. If the app retried after a lost response, a stable operation ID prevents a second creation when the server supports deduplication. A conflicting server revision is surfaced rather than silently replacing the user's work.

**Additional interview question:** Why write the note and outbox atomically? Otherwise a crash between those writes can leave an unsynced note without a pending operation, or an operation referring to missing data.

### SD06. File upload and video streaming

Uploads: persist operation metadata if recovery required, use appropriate worker/service according to user visibility and platform rules; resumable upload if supported, progress, cancellation, retries and server status; validate file type/size and permissions, never claim persisted success before server acknowledgment. Video: adaptive streaming, playback lifecycle, buffering, cache policy, release player/resources, network errors and accessibility; select media components rather than invent codecs.

**Concept and design rationale.** Uploading a file transfers user-owned content to a server; video streaming downloads and decodes media incrementally for playback. Both may involve large data and unreliable networks, so buffering the entire file in memory is usually inappropriate. They have different lifecycle goals: an explicitly requested upload may need durable recovery, while an ordinary player often belongs to a visible screen or eligible media-service lifetime.

For upload, use a suitable URI or accessible persisted copy, verify metadata and server constraints, stream bytes, report progress and expose cancellation. For process restart recovery, save the upload session ID, file reference, confirmed byte range or completed parts and operation state. Resumability requires server support; retries of a create/complete request need agreed idempotency or status lookup. Select valid platform scheduling/execution according to operation size, urgency and user visibility. Mark success only when the server confirms it.

For playback, Media3/ExoPlayer is an appropriate Android abstraction for common streaming formats. Adaptive bitrate streaming permits different quality segments depending on available throughput and buffer conditions. Observe playback/buffering/error states and manage surface, audio focus and resource release with the appropriate owner. Cache only under service licensing and storage policies.

**Practical example:** a large attachment pauses after losing connectivity. Resume from a confirmed offset when supported, otherwise initiate a controlled restart instead of assuming all transmitted bytes were committed.

**Additional interview question:** What makes progress different from completion? Client bytes written to a socket do not prove remote validation or durable acceptance; status/acknowledgement establishes the final result.

### SD07. Payment/ticket booking architecture

Server authoritative seat/payment transaction, conditional update/unique constraint, idempotency keys, handle timeout as unknown status, prevent duplicate taps locally, present pending/confirmed/failed clearly. Use auth/Secure transport appropriate to app. Do not store sensitive financial data casually. Mutex and Room transaction only protect their local scope. Query transaction status on ambiguous failure rather than blind retry.

**Concept and design rationale.** Booking and payment operations affect durable, shared resources where two users may request the same inventory and retries can produce serious duplicates. A local flag, synchronized block, Mutex or Room transaction can prevent some duplicate actions on one device, but cannot coordinate all clients. The server must enforce availability, authorization and consistency. Clarify holds, expiry, pricing, confirmation, cancellation and the payment provider's state transitions before designing the client.

Represent the flow as states such as selection, submitting, pending/unknown, confirmed or failed. Disable duplicate taps for usability and give each logical attempt a stable operation or idempotency key when supported. The server may reserve inventory using atomic constraints or conditional updates and return the transaction reference. The client observes status, handles expired holds and revalidates price/availability. Network timeout is ambiguous: the remote transaction may already have committed. Query the existing transaction or retry using the same idempotency key under the backend contract, never assume failure solely from the timeout.

**Practical example:** two users select the last ticket. The server atomically confirms only one valid booking; the losing request receives an availability failure and the app refreshes inventory. If the winner's confirmation response is lost, the app displays pending and reconciles by reference.

**Additional interview question:** Why not mark the order confirmed immediately after a click? Optimistic display is risky for a financial/inventory commitment. Show submission progress; confirmation depends on authoritative server/provider status.

### SD08. Food delivery/e-commerce home

Catalogue/category/filter/list Paging; cached display, search debounce, availability/price freshness, cart business rules and server revalidation, independent API sections with supervision where allowed, loading/error states, user-scoped cache. For payment/order, explicit state and consistency. Use meaningful use cases for discounts/cart, not every read. Profile images/scroll, test invalid inventory/slow network.

**Concept and design rationale.** An e-commerce home screen usually combines heterogeneous sections—categories, recommendations, banners, availability, search and cart. Independently fetched sections have different freshness needs and failure impact. Model the overall screen and section-specific states so an unavailable optional recommendation does not necessarily hide categories or the cart. Define catalogue identity, user and location scope, page contract, pricing and inventory freshness, rather than treating all data as interchangeable.

The ViewModel coordinates effective filters, search and UI intent. Repositories map network/database entities, manage page and refresh policies, and expose observable data. Use structured concurrency for child requests; supervision with deliberate per-section failure handling may be useful where partial content is valid. Keep cache identity scoped by relevant account, region and query. The cart is a separate domain state with enforceable business rules, and price or stock must be revalidated by the server before order commitment.

**Practical example:** when recommendations time out but categories and the cart load successfully, render those useful sections and a retry for recommendations. If an item cached at one price becomes unavailable or changes price, explain the update during cart/checkout rather than silently charging the old display amount. Design bounded image sizes and stable list keys for smooth browsing.

**Additional interview question:** Would you introduce a use case for every API call? Not automatically. Introduce a domain operation when it owns meaningful reusable business rules or coordination, such as price validation or cart changes, instead of adding pass-through layers mechanically.

## 11.2 Timed machine-coding exercises

| Exercise | Minimum vertical slice | SDE-2 extensions |
|---|---|---|
| API catalogue | Retrofit, repository, ViewModel, list, loading/empty/error, retry | Search, pagination, mapping, image loading, tests |
| Search with cancellation | Input, debounce, dedup, latest-result semantics | Normalize, empty query behavior, cancellation tests, saved state |
| Offline notes/catalogue | Room, DAO, repository, observable UI | Migration, freshness, outbox/conflict, query-scoped cache |
| Ticket booking | Selection, submit, pending/failure/status | Idempotence, server race, timeout reconciliation |
| Chat / image feed | Paginated local history or image list | Reconnection, dedup, cache, lifecycle, media performance |

**What machine coding assesses.** A machine-coding round tests whether you can convert a short specification into a working, maintainable application within a time limit. The minimum vertical slice is a complete working path, from input/data through the operation and observable UI result. Implement and run it first; add data validation, error and empty states, lifecycle-aware collection and tests next. Extensions are useful only after the required behavior works. Make the simplest choices that meet the requirements and use dependency boundaries where they enable change or testing.

**Interview follow-up:** What would you do if you have ten minutes remaining and pagination still fails? Explain the specific failing contract, correct the essential load/key behavior or show a smaller working slice honestly, and describe remaining work. Do not fake an end-of-list result or claim untested features are complete.

Suggested 90-minute flow: 5–10 min requirements; 15–20 min data and architecture; 25–30 min working UI+state; 15–20 min requested extras and failures; remaining time tests, run, explain trade-offs. Use compact structure `data/`, optional `domain/`, `presentation/`; build working vertical slice before abstractions. Interview expectations vary; prioritize stated requirements.


## 11.3 Deep study — complete mobile system-design walkthroughs

For each hypothetical system, give a 30-second core answer, then draw and defend the detailed plan. Sizes/latency/constraints are questions to clarify, not assumed performance claims. These are proposed designs, not implemented features in the supplied 10 files. Server-side contracts described are requirements to agree with backend, not features a client can guarantee. Prioritize a vertical slice in machine coding.

### SD-D01. Product catalogue, search and paging — the complete read path (SD01)

**Requirements:** catalogue search/filter/sort; infinite scroll; offline with previously downloaded products; show loading/empty/stale/errors; restore last relevant query? Clarify exact offline coverage (all catalogue vs visited pages), server search/ranking, currency, stock freshness and cache size. Nonfunctional goals include response latency, bandwidth, low-end memory and correct identity. Don't assume 100k rows must fit in RAM.

**Contracts** (examples): GET /products?limit=20&cursor=... or offset skip; response rows + next cursor/total (actual DummyJSON uses offset). GET /products/search?q=...; stable IDs and ordered result contract; detail endpoint if required. Server may define price currency, availability version and categories. App model DTO->domain/entity, validate ID, unknown optional data. Local products table, query membership(key,id,position), remote keys(key,nextOffset/end/fetchedAt/revision). Index key+position. Image loader independent cache; size/eviction.

```mermaid
flowchart TD
    UI[Compose route] --> VM[query/filter state holder]
    VM -->|effective query + cachedIn| P[Pager / Repository]
    P --> PS[Room query PagingSource]
    PS --> DB[(Products, membership, keys)]
    P --> RM[RemoteMediator]
    RM --> API[Data service]
    API --> RM
    RM -->|validate and transaction| DB
    DB -->|invalidation| PS
    P -->|PagingData and load states| UI
```

Flow: user opens => effective blank query (immediate if chosen), local source returns cached data, sync based on age; first refresh fetch network outside transaction. Commit accepted products and membership+remote key for query only, preserve previous data on failure. Scroll demand triggers append using persisted progress. User types search; normalize per contract, debounce, latest generation, query-scoped rows/keys, same products shared canonical table with revision policy. Never use unfiltered cache as search results; if offline partial local search mode explicit. Retry failed append within generation, refresh starts new. Query restoration through small SavedStateHandle; DB data across process kill. UI prices formatted known currency, missing images accessible, stale/empty distinguished. Revalidate price/availability for consequential checkout.

**Example walkthrough:** query A loads 60 then 20, query B starts. A append fails while B reading cache. Correct: A failure cannot replace B; A membership remains, B refresh failure shows its own stale or unavailable. Reopen A offline: show persisted loaded pages and incomplete indicator. If backend offset drift after insertion, controlled refresh/dedup with documented trade-off; backend cursor/snapshot preferred when possible. If invalid ID rejected, remote progress based on server count/cursor not local distinct rows.

**Trade-offs:** simple network PagingSource enough if no offline; first-page fallback cheaper but inconsistent search and misses later pages. RemoteMediator richer correctness, schema/transaction/tests required. Complete offline server-wide search expensive/unsuitable for unbounded catalogue; cache subset clearly. Measure time-to-content, request count, duplicate IDs, cache age, frame timings. Tests mapper, variable keys, cancellation, query isolation, rollback, stale reopen and UI states.

**Interviewer:** How would you implement it in 90 minutes? Start API+VM+Paging screen, test keys, add debounce; then bounded honest Room cache if asked, explain limitations, next phase local PagingSource/RemoteMediator. What if 401 during append? auth policy, no unrelated cache; retry same generation after renewal when safe. Why not use StateFlow<List> with whole catalogue? Memory/incremental demand and generation semantics.

### SD-D02. Feed (Instagram/news style): mutable ordering and media (SD02)

Clarify feed ordering (chronological/ranked), new posts, pagination updates, likes/hide/delete, background and offline coverage. Server API feed(cursor,limit,filter) returns opaque cursor/ordered IDs and item metadata. Use cursor with stable continuation; if rank changes between calls, refresh or snapshot generation per backend. Use unique stable post IDs; local feed membership with position/remote key, posts table, author metadata, image/video URL. UI observes Room (if offline), mediator remote updates, new item banner/pull-to-refresh avoids jumping scroll anchor. Hide deleted/blocked post and remove from membership according to backend. Cache account-scoped and limit retained feed; not unlimited media prefetch.

Feed read path: UI demand -> Pager -> local feed -> mediator -> API -> commit query membership+keys -> invalidation. For like: optimistic UI with pending action ID if allowed, server toggle semantics must be idempotent/explicit desired state (set liked=true vs toggle repeated). Server revision and latest desired action prevent late response undoing newer tap. Failed like shows actionable state/revert based on contract. Video playback one visible owner/player reuse, lifecycle stop/pause; adaptive streaming and data saver; avoid auto playing all rows. Image loader sized thumbnails. Push notification links validate route/account.

**Follow-up:** New post inserted at top while user at item 100: keep stable anchor/banner, avoid automatically scrolling top. User hides post offline: local overlay/tombstone and pending op, reconcile, don't resurrect on refresh. Is cursor always consistent? Only if backend contract defines snapshots or stable continuation; ranked order changes. How cap cache? TTL/size/query retention, preserve current visible/read anchors and pending user edits. Test scroll/media reuse, cursor expiry, duplicates/reorder, stale feed, offline actions. Metrics time-to-first-feed, request count, frames, video startup/rebuffer and data use.

### SD-D03. Realtime chat with offline sends and reconnection (SD03)

Requirements: conversations, message ordering, older history, send/receive, offline draft/send, delivery/read status, push while background, attachments? Clarify guarantees: at-least-once plus dedup, correct conversation scope, end-to-end encryption if requested (complex protocol; don't invent). Server messageId, clientMessageId (idempotency), conversationId, server sequence/revision, content/timestamp, delivery state. Local messages PK stable local/client identity with unique server ID (nullable until ack); ordered by server sequence for acknowledged with deterministic pending placement. conversations table last seen cursor/read status, outbox row (client ID,payload,next attempt). History paginates older cursor, live stream adds updates independent of history. UI observes local rows sorted stable; maintain bottom anchor when user at bottom, new message indicator otherwise.

```mermaid
sequenceDiagram
    participant UI
    participant DB as Room/outbox
    participant Sync as Session and sender
    participant S as Server
    UI->>DB: local message Pending + outbox (tx)
    DB-->>UI: pending bubble
    Sync->>DB: read eligible op
    Sync->>S: send(clientMessageId, content)
    S-->>Sync: ack(serverId, seq)
    Sync->>DB: transaction dedup + mark sent
    S-->>Sync: live inbound messages
    Sync->>DB: upsert by identity / cursor
    DB-->>UI: observable state
```

On disconnect, connection state and bounded backoff, reconnect from last confirmed cursor, request missing range if sequence gaps. Socket session owner per account/app feature scope, not arbitrary GlobalScope; background push for notifications, resource rules. Ping/pong and heartbeat per protocol; reconnect only when appropriate. Ack lost -> retry same ID / server status, do not create new bubble. Incoming echo before ack merges by IDs. Outbox persistent process death; rejected operation failed/retry. Attachments store durable references and upload state, verify size/permissions/security, retry/resume server support. Read receipts coalesce latest read cursor if contract.

**Follow-up:** Why SharedFlow alone not message store? Loss on lifecycle/process, no durable query. How handle out-of-order events and duplicate WebSocket data? sequence/cursor + stable ID/upsert, backfill. What if send succeeds then process killed before ack? Reconcile same ID, server dedup. Multiple devices? server authority for delivered/read states; sync versions. Security: authenticated service, least data retention, redacted logs. Test fake socket disconnect/reconnect, duplicate/late echo, outbox restart, attachment failure, history append and user scrolling. Measure send-to-ack, message gap/reconnect, memory.

### SD-D04. Live location/trip tracking (SD04)

Clarify foreground-only map or continuous trip/navigation; who can view location, accuracy/interval, background restrictions/consent, battery and offline. Data source fused location/provider callback -> validate timestamps/accuracy -> latest stream for map, persistent queue only if required for historical trace. Server trip state authoritative, event IDs/sequence for location uploads, ack/backfill policy. Use sample/throttle or distance/accuracy filters appropriate to requirement; don't debounce constant movement into no updates. State includes location, age, accuracy, trip state, network/permission; UI marker interpolation can smooth visually but must not imply false location precision. Stop listener at owner/session end; FGS type/permissions/status required for eligible background tracking; don't use WorkManager as always-running GPS loop. Use WorkManager for bounded eligible queued upload.

```text
Location callback -> owned callbackFlow -> policy/filter
    -> latest state -> map
    -> durable bounded queue only if product needs track
    -> transport batch -> server trip state
```

If network lost, local last position with stale indicator; reconnect sends eligible recent buffered points or sync cursor, based on privacy/retention and server contract. If OS revokes permission, stop recording, display explanation/fallback without background retry storm. Map rendering and sensor sampling costs measured. Security: least authorized viewers, retention and data minimization, no raw precise paths in logs.

**Follow-up:** conflate safe for latest marker? Yes if intermediate not semantically required; unsafe for full route history, store necessary points. What if GPS inaccurate indoors? represent quality and timestamp, don't fabricate. How preserve trip through process loss? server + durable small session metadata, appropriate background architecture, user-visible state. Tests fake provider, denial/revocation, old timestamps, network gap, lifecycle cleanup, battery trade-offs.

### SD-D05. Offline-first notes and edits (SD05)

CRUD notes with offline editing, reopen after process death, cross-device sync as specified. Local notes table id (client UUID stable), fields, local version, server revision, deleted/tombstone, pending status. Outbox operationId, entityId, mutation kind, baseRevision, payload, attempt/state. Observe Room Flow/PagingSource. Transaction creates/updates note + outbox. Worker sends when eligible; server supports operation ID dedup and conditional revision. On success store server revision and reconcile pending operations, mark/remove outbox atomically. Crash after remote accepted but before local commit -> repeat same opId/status. Multiple rapid local edits can coalesce only when safe and order semantics retained; don't discard delete. On remote changes pull since cursor, merge/conflict. Server-wins loses local edits; client-wins overwrites remote; field merge only meaningful with field versions/base; manual conflict for divergent text. Store both where unresolved, user sees conflict. Tombstones prevent deleted note reappearing; clean only after agreed sync/retention. Encrypt sensitive notes only with threat model and appropriate secure storage; never log contents.

**Follow-up:** Why not use one dirty Boolean? Doesn't prove operation ordering/retries or crash recovery. Can user edit while worker syncing older revision? record new pending op and conditionally apply ack, don't overwrite newer local content. What if migration adds field? preserve user notes; destructive migration bad. Test process restart, duplicate sends, conflicting updates, delete resurrection, offline first empty, migration. Metrics sync queue age, conflicts, retries without logging text.

### SD-D06. Uploads and video streaming (SD06)

Uploads clarify file types/size, retry/resume, background eligibility and privacy. URI via system picker, persist URI permission when granted/API appropriate or copy into app-owned durable staging only if needed and authorized; never assume transient permission persists. Validate MIME/size client + server; stream chunks, avoid loading full file. Persist uploadTask localId, URI/reference, size, server uploadId, offset/state, checksum if protocol, attempts. Server signed URL/session expiry handling, resume cursor acknowledged by server, not just local bytes written. Worker or qualifying foreground user-visible service according to product/OS; progress based on actual bytes acknowledged/sent as labeled. Cancel remote session if supported and clean temp file safely. Network failure retry only per protocol; status after unknown finalization. UI observes app DB/task state.

Video: server manifest/adaptive streaming (HLS/DASH where supported), player selects bitrate for bandwidth/decode, buffer and playback position, surface/lifecycle ownership, audio focus, pause/resume, errors/DRM rights if applicable. Use established Media3 player; do not implement codec; cache segments under policy/licenses/storage, distinguish streaming vs authorized offline downloads. Avoid player per row; release or reuse appropriate owner. Measure time-to-first-frame, rebuffer ratio, data/battery. Accessibility captions/content and controls.

**Follow-up:** Upload fails 95%: resume via server protocol or restart with same operation ID if no resume. Why not read entire file ByteArray? memory/OOM, stream. User leaves app: depends on explicit feature/background rules; persisted task handles process death. What if URL expired? refresh credentials/session with policy, don't log. Video is buffering yet network good? inspect decode, bitrate, buffer and backend; measure.

### SD-D07. Payment/seat booking and consistency (SD07)

Hypothetical design, not actual transaction advice: availability displayed from server and cache clearly stale. Choose selection then submit with stable client operation ID, auth and version/availability constraints. Server atomically reserves based on stock/seat capacity plus unique operation; payment provider/server owns authoritative confirmation; client never marks confirmed merely from successful local request. Separate Pending, Unknown (timeout), Confirmed, Failed, Expired, Cancelled as defined. Persist operation ID/status for process recovery; polling/backoff or server event notification to reconcile. Server hold expiration and status are authoritative, not device countdown; UI timer informational. Duplicate tap guard reduces accidental requests but backend idempotence ensures duplicates not double effects. For sensitive payload use provider-approved SDK, minimize locally stored payment info; no raw card data/logs. Offline read may be allowed, offline consequential writes often not suitable absent protocol.

**Follow-up:** Two users same seat simultaneously? backend transaction/unique conditional reserve, one accepted; client mutex insufficient. Timeout after payment? query same operation status, don't blindly charge again. App killed after redirect? durable operation/token as appropriate, restore and reconcile. User rotates during submit? retained VM/local durable status, no duplicate. Tests racing requests fake response conflicts, ambiguous timeout/status, cancellation, process restoration, button guard, server contract. Track pending age/failure categories with privacy.

### SD-D08. Delivery/e-commerce home and cart (SD08)

Sections: categories, recommendations, promotions, search, cart, availability. Independent optional sections can load supervised, required identity/account state handled separately. Catalogue Room query membership, remote page contract and stale label. Cart domain holds itemId, quantity, selected options, price snapshot/currency, server cart revision; quantity constraints and stock authoritative at submit. Use immutable state, optimistic local updates if product policy supports, outbox or network-first for cart synchronization; version/operation ID to handle rapid plus/minus and multiple devices. Avoid using mutable UI price as payment amount. Server revalidates items, fees, price and inventory before confirming order; present changes for review. Address/location permission/data privacy, user chooses; delivery tracking design above. Payment consistent state machine, idempotent submission. Large feed images/CDN caching and low data policy. Screen loads independent sections, each own loading/error; stale account data removed on logout.

**Follow-up:** Promotions API fails: other sections usable; no global spinner. Price changes while offline: label stale and revalidate rather than confirm old amount. Two plus taps and out-of-order responses: latest cart revision, server validation, atomic updates. How avoid cart count inconsistency? derive from canonical cart owner, observe across screens. Test stock, price change, coupon validation, auth/logout, lost response, cache scope, slow network and retry.

### 11.4 Machine-coding implementation drills and scoring

For 60–90 minutes, demonstrate core flow, then correctness extras, not huge architecture. Use a runnable project/template only if allowed; state requirements and dependency availability. Suggested sequence: requirements + UI state (5–10), model/API/fake data (10–15), repository/VM (15–20), UI/interaction (20), errors/paging/offline (10–20), tests/demo (remaining). Explain trade-offs and what remains. Build incremental vertical slices; test one high-risk invariant early. For catalogue, run fake response first, verify actual keys/search then integrate network/cache. For chat, local message list and pending->sent state first, fake ack, then persistence/reconnect if time. Notes: local CRUD durable first, sync protocol second. Ticket booking: enforce server-authoritative state in simulated repo (clearly mock), demonstrate duplicate taps and timeout. Video upload: selection/progress/error/cancel, mock transport if no actual backend. Additional exercises for list diff, timer, download queue, form validation, weather/cache, shopping cart, audio playback controls: distinguish UI-only vs backend/media platform requirements.

**Rubric (practice, not industry universal):** correctness 30%, state/lifecycle 20%, failure/edge cases 15%, maintainable boundaries 15%, tests 10%, communication/trade-offs 10%. Score yourself after each exercise and convert weaknesses to specific tests. Interviewer may prioritize different requirements. Strongest signal is explaining the invariant and testing it, not adding layers.

**Design rehearsal:** choose each system, draw APIs/schema/state sequence and failure replay, give 3 alternatives and 5 tests; answer how to migrate from prototype to production. Keep security/accessibility/observability and offline behavior realistic.

---

# Part 12 — DSA, project deep dives, behavioral and mocks

## 12.1 Core DSA patterns

Learn complexity and communicate your reasoning before coding. A practical target from the original plan was roughly 30 easy, 50 medium and 10 hard problems, not a mandatory count. If the company has intensive algorithmic rounds, adjust depth accordingly. Cover arrays, strings, hash maps/sets, two pointers, sliding window, prefix sums, stacks/queues/monotonic stack, binary search boundaries, linked-list cycle/reversal, trees/heap/graphs/BFS/DFS, intervals, recursion/backtracking, topological sort, DP basics, trie/union-find where useful.

**What to understand before coding.** Time complexity estimates how work grows with input size; space complexity accounts for additional memory, including recursion depth where relevant. Big-O describes asymptotic bounds, not actual milliseconds. State whether a hash map bound is expected, whether sorting modifies input, and whether output space is excluded. A loop is not automatically quadratic because it contains another loop: count total operations using the maintained invariant. Likewise, recursion does not automatically imply exponential work.

For each problem, clarify input constraints and edge cases, demonstrate a correct brute-force approach, locate its bottleneck, then choose an invariant or data structure that removes repeated work. Trace a small example before implementing and justify why no valid candidate was lost. After coding, test empty, singleton, duplicates, boundaries and any worst-case pattern. This reasoning is more transferable than memorizing solutions.

### DSA01. Frequency counting and first unique character

```kotlin
fun firstUnique(s: String): Char? {
    val counts = mutableMapOf<Char, Int>()
    for (c in s) counts[c] = (counts[c] ?: 0) + 1
    return s.firstOrNull { counts[it] == 1 }
}
```

Expected O(n) time, O(k) distinct characters. Two passes preserve order. Discuss Unicode grapheme clusters if product requires more than Kotlin Char semantics.

**Concept and purpose.** Frequency counting uses a map (or a bounded array when the alphabet is known) to maintain how many times each value appears. It converts repeated searches through a collection into membership or frequency lookups. A straightforward solution for "first unique character" scans the whole string for each candidate and can take quadratic time. Recording counts once makes each later candidate check an expected constant-time hash lookup.

The first pass establishes the invariant that the count for each visited character equals its occurrences in the processed prefix. After the complete pass, the second scan follows original input order and returns the first character with count one. Iterating arbitrary map keys would not necessarily give that same order. If no count equals one, return null according to the function contract. For "swiss", s occurs three times and w and i occur once, so the answer is w.

The solution traverses the string twice, giving expected O(n) time and O(k) auxiliary space for k distinct characters under normal hash-map behavior. A fixed-size frequency array could provide bounded space for a specified alphabet, but should not be assumed for arbitrary user text. Kotlin Char represents a UTF-16 code unit; a user-perceived character may comprise multiple code units.

**Additional interview question:** What changes if the input is a stream and you need the current first unique character after every item? Combine frequency counts with an ordered candidate queue, removing invalid candidates from the front; each item is added/removed at most once, subject to the chosen input and memory contract.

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

**Concept and purpose.** Two pointers maintain two positions while scanning a data structure. The pattern is useful when moving a boundary allows us to discard candidates safely, avoiding repeated nested scans. In a palindrome check, start at both ends; the relevant left and right characters must match, because a palindrome reads the same forwards and backwards. If they match, the remaining decision lies in the interior.

Maintain the invariant that all relevant characters outside the current inclusive interval have matched. If the task ignores punctuation, advance the left pointer and retreat the right pointer past non-alphanumeric characters while the pointers have not crossed. Compare the remaining characters under the stated case policy. A mismatch immediately makes the string invalid; on a match move both inward. Empty input or one relevant character is a palindrome under the usual definition. For "A man, a plan, a canal: Panama", the comparisons succeed with that punctuation/case policy for these characters.

Each pointer moves monotonically; across the complete execution every character is examined at most a constant number of times, giving O(n) time and O(1) auxiliary space for this Char-based solution. Creating a normalized reversed copy could be simpler but introduces proportional allocation; broader Unicode interpretation needs a clearly agreed contract.

**Additional interview question:** How does this pattern solve pair sum in a sorted array? Compare the sum of the current extremes with the target; too small means discard the left value, too large means discard the right. The sorted invariant is what justifies the decision.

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

**Concept and purpose.** A sliding window maintains a contiguous segment of an array or string while expanding or shrinking a boundary. Many substring or subarray problems can be reduced from enumerating all O(n²) segments to maintaining the properties of the active segment incrementally. For the longest substring without repeated characters, the active window must contain distinct characters.

The right pointer visits each character. The map holds the most recently seen index of each character. If the new character's previous index is inside the current window, move left to one position after that previous occurrence; otherwise keep left unchanged. Update last-seen index and the best valid width (right - left + 1). The invariant is that the current inclusive window contains no duplicate and is the longest such suffix ending at right. Using maxOf prevents the left boundary from moving backward when an old repeated character lies outside the active window.

For "abba", start with "ab" (best 2), encounter the second b and move left to index 2, then encounter a whose earlier index 0 is outside the window. The current valid window becomes "ba" rather than incorrectly expanding left to index 1. Best remains 2. Expected O(n) time and O(k) additional storage follow from one traversal and constant average-time map operations.

**Additional interview question:** When is sliding window not straightforward? If expanding/shrinking does not allow safely eliminating candidates, the usual monotonic reasoning fails. For sum constraints with negative numbers, an alternative such as prefix sums may be required.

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

**Concept and purpose.** Binary search eliminates half of a search interval at each step. It is useful not merely for finding a value in a sorted array, but for a search space with a monotone predicate, such as locating the first index at which a condition becomes true. Sorting or monotonicity is the precondition that makes discarding half safe.

For exact lookup with inclusive bounds, maintain the invariant that if the target exists within the remaining candidates, it is between l and r. Calculate the midpoint with l + (r - l) / 2 rather than (l + r) / 2 to avoid overflow for ordinary nonnegative array indices. If the middle value is less than the target, all positions up to it are too small; update l = m + 1. If greater, update r = m - 1. Equal returns a valid index. Bounds crossing means no candidate remains. For [2, 4, 6, 9, 12] and target 9, compare 6, discard its left part, then find 9.

Repeated halving gives O(log n) comparisons and O(1) auxiliary space in the iterative array implementation. A random-access array allows constant-time indexing; binary search on a linked list doesn't inherit that advantage. When duplicates are present, equality alone does not establish first/last occurrence.

**Additional interview question:** How do you find the first element greater than or equal to x? Use a half-open candidate range [0, size), and narrow toward the earliest true predicate a[i] >= x, returning size when none exists.

### DSA05. Additional patterns and follow-ups

- Valid parentheses/monotonic stack: O(n), stack tracks unresolved elements; test empty/mismatched.
- Merge intervals: sort then merge O(n log n); define endpoint overlap.
- Linked-list cycle: slow/fast pointers O(n) time O(1) space; test single and self-loop.
- Breadth/depth traversal: O(V+E) graph traversal; visited set prevents cycles; recursion may overflow stack.
- Top K: bounded heap O(n log k), memory O(k); compare full sorting and quickselect.
- Prefix sums: repeated range queries O(1) after O(n) build; beware overflow, use Long if needed.
- Basic dynamic programming: define state/recurrence/base cases; climb stairs or grid DP before optimization; explain time and space.

Interview routine: clarify, example, brute-force, bottleneck, improved algorithm, complexity, implement, test. Practice 45–60 min most days when schedule allows; track patterns and mistakes rather than problem total.

**Concept, purpose and selection of patterns.** Algorithm patterns are tools for maintaining an invariant or exploiting a structural property. A stack provides last-in-first-out access, useful for nested delimiters: push openings and ensure the next close matches the top. A monotonic stack keeps unresolved indices in sorted-by-value order; when a new value breaks that order, pop resolved entries. Although a loop may pop several entries, each index is pushed and popped at most once. A queue provides first-in-first-out access, enabling breadth-first search to visit an unweighted graph in layers; depth-first search explores a branch before backtracking, useful for component/cycle reasoning with the appropriate visited state.

Intervals can be merged after sorting starts because no later interval starts earlier; maintain a current range and combine overlapping endpoints. For linked-list cycle detection, fast and slow pointers eventually meet if a cycle is reachable, otherwise one reaches null. A bounded priority queue gives top-k results without storing or sorting every item. Prefix sums serve repeated additive-range queries: prefix[r + 1] - prefix[l] for an inclusive interval, provided the prefix convention and numeric type are correct. Dynamic programming stores overlapping subproblem results; define state, transition, base cases and evaluation order before optimizing storage. Graph topological sorting applies to directed acyclic dependency relations; a cycle needs detection. Backtracking explores candidate choices with pruning, often requiring exponentially many paths.

**Practical example:** a catalogue can use a map keyed by product ID for deduplication, a bounded heap for top-k scoring when all candidates are available and interval reasoning for disjoint time ranges. State the contract before choosing the pattern.

**Additional interview question:** How do you justify amortized O(n) for a monotonic stack with a nested while loop? Count total pushes and pops across the whole input rather than multiplying two nominal loop bounds.

## 12.2 Project deep dives and behavioral

Prepare three verified stories: a technical performance improvement; a complex feature you owned (e.g., catalogue project for learning, or an actual production feature from your experience); a real bug/incident with evidence. Use **problem → constraints → architecture → personal contribution → failed options/trade-offs → measurable result → verification → learning**. Separate individual contribution from team work. The whiteboard story above is a source-chat example requiring ownership/metric confirmation. The catalogue code does not establish production usage, performance or test coverage; present it as a practice project.

**Concept and purpose.** A project deep dive tests engineering ownership: which decision was yours, which alternatives you evaluated, how the implementation behaves and how you verified its result. A behavioral question assesses your judgment and collaboration in a specific situation. STAR makes the explanation evidence-based: situation establishes context, task states the responsibility and constraints, action explains the decisions and work you personally did, and result states the observed outcome or learning. Use the team's contribution where appropriate without overstating individual ownership.

For the catalogue practice project, for instance, the situation is exploring API integration, incremental loading, search and offline behavior. Explain the chosen data path from Compose through ViewModel and repository to Retrofit/Room, what the supplied code actually does and what improvements you would propose for query-scoped cache, error/cancellation handling and tests. Distinguish implemented behavior from desired SDE-2 architecture. For a production example, replace these details with your verified contribution, an actual problem, evidence and the real outcome. If you have no measured numeric impact, explain qualitative observed evidence or what you would measure rather than inventing a metric.

**Interview follow-up:** Tell me about a design you would change today. Name one real limitation, its user or maintenance consequence, the alternative and its trade-off, and a specific test or measurement that could validate the improvement. A credible answer shows learning without claiming the alternative was already shipped.

For your Android background, possible discussion areas are lifecycle-safe realtime voice, transactions/documents, client profile data, coroutines and testing; select a feature you actually implemented and can explain without revealing proprietary code. Do not imply a particular sync, caching or testing mechanism unless verified.

Behavioral answers use STAR: situation, task, action, result. Prepare examples of disagreement, code review, tight deadline, failure/mistake, ownership, design choice, debugging, mentoring, ambiguity, why leaving, why SDE-2 and why company. State what changed and what you learned. Do not fabricate impact data or title progression.

**Tell me about yourself — template:** “I'm an Android developer working with Kotlin and modern Android architecture. I've delivered features involving [verified technologies/ownership], and I'm focusing on owning design, lifecycle, failure handling, testing and debugging end to end. One project I can explain deeply is [verified example]. I'm looking for an SDE-2 role where I can take greater responsibility for reliable, maintainable features.”

**Why ready for SDE-2?** “I want to move beyond implementing individual screens: I reason about state ownership, API contracts, concurrency, lifecycle, data consistency and meaningful testing, and can justify trade-offs with evidence. I'm strengthening the areas where I still need production depth.”


## 12.3 Deep study — algorithm patterns, interview execution and engineering stories

This chapter is a practical Android-oriented DSA roadmap, not a substitute for solving varied problems independently. Interview bar varies by company. For each pattern, clarify constraints, work example, derive invariant, code, discuss complexity and test. Snippets are independent teaching fragments; names/imports may need adapting.

### DSA-D01. Complexity, arrays, strings, hashes and prefix sums (DSA01, DSA05)

Time complexity describes growth with n, not seconds. Space includes extra data; clarify output vs auxiliary. Amortized ArrayList append O(1) despite occasional resize; HashMap expected O(1) under ordinary good distribution, not guaranteed worst-case. Sort O(n log n) generally; binary search O(log n) sorted; nested loops may be O(n^2) unless each pointer advances bounded total. JVM boxed Int collections allocate differently from IntArray; use primitive arrays when useful, not premature optimization. Kotlin String indexing Char represents UTF-16 code units, not all Unicode user-perceived characters; clarify input. Overflow: sum/target difference may need Long, midpoint l+(r-l)/2.

**Two-sum** (hash lookup): one pass map value->index; before insert, find prior complement. Does not reuse same index. For duplicates [3,3], target6 finds prior 3. Use Long for complement where Int overflow matters.

```kotlin
fun twoSum(a: IntArray, target: Int): IntArray? {
    val seen = HashMap<Long, Int>()
    for (i in a.indices) {
        val needed = target.toLong() - a[i].toLong()
        val j = seen[needed]
        if (j != null) return intArrayOf(j, i)
        seen[a[i].toLong()] = i
    }
    return null
}
```

Expected O(n) time, O(n) memory; compare brute force O(n^2) O(1). If sorted and need only existence/pair values, two pointers. Frequency counting enables first unique/anagram/grouping; use sized arrays only for known bounded alphabet. prefix sums: pref[i+1]=pref[i]+a[i]; sum inclusive l..r = pref[r+1]-pref[l], O(n) build O(1) range. Hash of previous prefix sums counts subarrays equal k even with negative numbers.

```kotlin
fun countSubarrays(a: IntArray, k: Long): Long {
    val count = hashMapOf(0L to 1L)
    var sum = 0L
    var answer = 0L
    for (v in a) {
        sum += v
        answer += count[sum - k] ?: 0L
        count[sum] = (count[sum] ?: 0L) + 1
    }
    return answer
}
```

Walk [1,-1,1], k=1: prefix 0,1,0,1; counts 1 + 0 + 2 =3. Expected O(n). **Follow-up:** Why not fixed sliding window for sum with negatives? Removing/adding does not monotonically adjust sum; prefix hash works. Why Long answer? number of subarrays can be n(n+1)/2.

### DSA-D02. Two pointers, sliding window and intervals (DSA02–DSA03, DSA05)

Two pointers use monotonic progression on sorted data or symmetric input. Palindrome ignores characters only if requirement defines; two pointer moves inward, O(n). For sorted pair sum, if too small move left rightward, too large move right leftward, because ordering eliminates a set of candidates. Sliding window maintains invariant on contiguous range; for unique substring map last seen, left never moves backward. Example "abba": r=0 a left0 best1; r=1 b best2; r=2 b left2; r=3 a last0, left remains2, best2. Resetting left to prior+1 without max would incorrectly include duplicate.

Fixed-size window max sum: initial sum k items, slide subtract outgoing/add incoming. Variable-size window with nonnegative sum threshold: expand right, shrink left until condition holds, each pointer moves at most n => O(n); harmful if negatives break monotonic reasoning. Frequency map window for at most k distinct counts, shrink when count of keys exceeds k; decrement/remove precisely.

```kotlin
fun atMostKDistinct(a: IntArray, k: Int): Int {
    if (k <= 0) return 0
    val freq = HashMap<Int, Int>()
    var left = 0
    var best = 0
    for (right in a.indices) {
        val x = a[right]
        freq[x] = (freq[x] ?: 0) + 1
        while (freq.size > k) {
            val y = a[left++]
            val remaining = freq.getValue(y) - 1
            if (remaining == 0) freq.remove(y) else freq[y] = remaining
        }
        best = maxOf(best, right - left + 1)
    }
    return best
}
```

O(n) expected, O(k) current keys plus transient extra. Intervals: sort by start, merge if next.start <= current.end when touching counts as overlapping; define closed/half-open. Example [1,3],[2,6],[8,10] -> [1,6],[8,10]. For scheduling, sort by end when greedy proof, or sweep start/end events with tie rule. Don't accidentally mutate input interval arrays reused elsewhere. Complexity sort O(n log n), merge O(n).

**Follow-up:** Why sliding window O(n) despite inner while? left advances at most n overall. What if Unicode text? choose code point/grapheme representation as requirement. What if intervals touch? clarify semantics; busy time scheduling half-open endpoints may not overlap.

### DSA-D03. Binary search, boundaries and search on answer (DSA04)

Binary search requires monotonic predicate/sorted data. Half-open interval [lo,hi) useful for lower bound; invariant all positions before lo less than target, all >= hi at least target. While lo<hi, mid safe, if a[mid]<target move lo=mid+1 else hi=mid. Return first index >= target including a.size when none. For upper bound first > target use <=. For exact search check index valid and equal. Duplicates never rely on arbitrary exact matching for first/last.

```kotlin
fun lowerBound(a: IntArray, target: Int): Int {
    var lo = 0
    var hi = a.size
    while (lo < hi) {
        val m = lo + (hi - lo) / 2
        if (a[m] < target) lo = m + 1 else hi = m
    }
    return lo
}
```

Trace [1,2,2,5], target2: lo0 hi4 mid2 val2 => hi2; mid1 val2 => hi1; mid0 val1 => lo1; return1. Empty =>0. Answer-space search: find minimum feasible capacity/time for a predicate monotonic false->true. Define feasibility and safe bounds before searching; use Long for large values. Example allocate workloads given maximum capacity; greedy feasibility only under particular ordering constraints, prove. Rotated sorted array search conditions depend duplicates; duplicates can degrade elimination to linear. Follow-up: What if input isn't sorted? binary search invalid, sort if many queries worth cost or hash map. How avoid endless loop? interval strictly reduces.

### DSA-D04. Stack, queue, monotonic stack, linked list (DSA05)

Stack LIFO unmatched opens, undo/DFS; queue FIFO BFS; deque both ends for sliding max. Kotlin ArrayDeque supported versions; Java ArrayDeque non-null elements and efficient end operations. Avoid using MutableList removeAt(0) O(n) for queue. Valid parentheses: stack expected opening or expected closing; fail early mismatch; empty valid per requirement. Monotonic stack stores unresolved indices; for next greater answer pop smaller values when greater arrives. Each pushed/popped once O(n) despite nested loop. Define strict greater vs >=, duplicate policy. Sliding max deque removes expired front and dominated values at back; O(n), memory O(k).

```kotlin
fun nextGreater(a: IntArray): IntArray {
    val result = IntArray(a.size) { -1 }
    val waiting = ArrayDeque<Int>()
    for (i in a.indices) {
        while (waiting.isNotEmpty() && a[waiting.last()] < a[i]) {
            result[waiting.removeLast()] = a[i]
        }
        waiting.addLast(i)
    }
    return result
}
```

If -1 a legitimate result, choose index or nullable output. Example [2,1,4] -> [4,4,-1]. Linked list reversal: preserve next before changing pointer; invariant prev is reversed prefix, current unprocessed suffix. Floyd cycle: slow+1/fast+2, meet iff cycle, reset one pointer to head and advance both to entry when required. Compare identity not value; null checks. O(n) time/O(1) space. Dummy head simplifies delete/merge edge cases. Recursion stack O(n) can overflow; iterative reversal.

```kotlin
class Node(val value: Int, var next: Node? = null)
fun reverse(head: Node?): Node? {
    var prev: Node? = null
    var cur = head
    while (cur != null) {
        val next = cur.next
        cur.next = prev
        prev = cur
        cur = next
    }
    return prev
}
```

**Follow-up:** Why need preserve next? Otherwise lose remaining chain. How detect cycle with HashSet? O(n) extra; Floyd O(1). Does stack process each element twice? at most push/pop once, amortized linear.

### DSA-D05. Trees, BFS/DFS, graph cycles and topological sort (DSA05)

Tree connected acyclic graph concept; binary tree max two children, BST ordered invariant depends duplicate policy. DFS pre/in/post order, BFS level order. Inorder BST yields sorted under invariant. Height balanced ~log n, degenerate O(n), recursion call stack height. For graph adjacency lists BFS/DFS O(V+E), use visited (mark on enqueue for BFS to avoid duplicates). BFS shortest path in unweighted/equal-cost graph; weighted nonnegative Dijkstra priority queue; negative edges require different algorithms. Directed vs undirected cycle detection differs; directed DFS recursion color 0/1/2 or Kahn count; undirected parent/visited. Graph may disconnected, iterate all nodes for component questions.

```kotlin
fun shortestHops(graph: List<List<Int>>, start: Int): IntArray {
    val dist = IntArray(graph.size) { -1 }
    val q = ArrayDeque<Int>()
    dist[start] = 0
    q.addLast(start)
    while (q.isNotEmpty()) {
        val u = q.removeFirst()
        for (v in graph[u]) if (dist[v] == -1) {
            dist[v] = dist[u] + 1
            q.addLast(v)
        }
    }
    return dist
}
```

Assumes valid node indices/start; clarify graph representation. Topological sort Kahn: count indegree, enqueue zero indegree, remove and decrement neighbors; processed count < V => cycle, otherwise ordering (not necessarily unique). Example dependencies A->B,A->C,B->D,C->D: A first, B/C any, D after both. Union-find tracks connected components for undirected dynamic unions with path compression/rank; amortized almost constant per op, not for arbitrary directed reachability/deletion. Trie stores prefix paths for dictionary/autocomplete, memory trade-off; server search relevance isn't equivalent to prefix matching.

**Follow-up:** DFS vs BFS for shortest? BFS equal edges, DFS not guaranteed. Why mark when enqueue? Avoid repeated enqueues. Why recursion risky? deep graph call stack, iterative alternative. Use in Android? dependency/feature DAG, navigation graph reachability, not forcing custom graph into simple list.

### DSA-D06. Heap, sorting, greedy, recursion and dynamic programming (DSA05)

PriorityQueue min-heap gives O(log k) push/pop, O(1) peek. Top K largest: maintain min heap size k, after each insert pop smallest if bigger than k, resulting top k not necessarily sorted until extracted. Time O(n log k), O(k); sort entire O(n log n), quickselect expected O(n) with worst-case caveats and partition. When k<=0 or k>n clarify result. Comparator use compareTo rather than subtraction overflow. Heap duplicates allowed.

```kotlin
fun topK(a: IntArray, k: Int): List<Int> {
    if (k <= 0) return emptyList()
    val heap = java.util.PriorityQueue<Int>()
    for (v in a) {
        heap.add(v)
        if (heap.size > k) heap.poll()
    }
    return heap.toList().sortedDescending()
}
```

Final sorting O(k log k), for k<=n fits bound (k=1 O(n)). Merge sort stable O(n log n) and auxiliary storage; quicksort average O(n log n), worst O(n^2) without guarantees/strategies; insertion sort small/nearly sorted; not promise implementation of library sort across types/backends. Greedy needs proof: interval scheduling choose earliest finish for max nonoverlap, exchange argument; not all local optimal choices globally optimal. Backtracking explores decision tree, maintain path, undo, prune. Generate subsets O(2^n × n) output cost; duplicate handling sorted/skip at depth. Recursion base and progress; stack depth constraints.

DP when overlapping subproblems + optimal substructure, define state recurrence/base and evaluation order. Climbing stairs ways[0]=1, ways[1]=1; ways[n]=ways[n-1]+ways[n-2], O(n) time O(1) rolling, Long can overflow for large n. Coin change min count for positive denominations: dp[0]=0, dp[x]=min(dp[x-coin]+1) for valid reachable; O(amount*coins), O(amount), sentinel safe. Greedy fails for coins [1,3,4], amount6 (4+1+1 vs3+3). Grid unique paths or min path uses up/left; obstacles change recurrence. Knapsack 0/1 descending capacity when rolling array prevents reuse, unbounded ascending; clarify requirements.

```kotlin
fun minCoins(coins: IntArray, amount: Int): Int {
    require(amount >= 0 && coins.all { it > 0 })
    val dp = IntArray(amount + 1) { Int.MAX_VALUE }
    dp[0] = 0
    for (x in 1..amount) {
        for (c in coins) if (c <= x && dp[x - c] != Int.MAX_VALUE) {
            dp[x] = minOf(dp[x], dp[x - c] + 1)
        }
    }
    return if (dp[amount] == Int.MAX_VALUE) -1 else dp[amount]
}
```

Bound huge amount per constraints; algorithm pseudo-polynomial by amount. DP isn't magic caching everything; define state, transitions and prove. **Follow-up:** Why heap not sorting all? memory/large stream. Why greedy not coin change? counterexample. What if DP memory huge? exploit recurrence rolling when previous cells enough; don't optimize before correctness.

### 12.4 Practice ladder, behavioral deep dives and answer rubric

| Pattern | First exercise | SDE-2 follow-up |
|---|---|---|
| Hash | two sum / anagram / first unique | streaming, duplicates, overflow, Unicode |
| Prefix sums | range sum | count subarrays with negatives |
| Two pointer/window | palindrome / unique substring | at most K distinct, fixed window, negative counterexample |
| Binary search | find target | lower/upper bound, monotonic capacity |
| Stack/queue | valid brackets | next greater, sliding max |
| Intervals | merge | meeting scheduling tie rules |
| Linked list | reverse | cycle entry, merge sorted |
| Tree | traversals | level order, BST validation with bounds, LCA assumptions |
| Graph | BFS/DFS components | topo/cycle, shortest nonnegative paths, union-find |
| Heap | top K | merge k sorted streams, bounded memory |
| Backtracking | subsets/permutations | duplicate prune, combinations |
| DP | stairs | coin change, grid, knapsack |

Do not memorize 90 solutions; practice explaining why, counterexamples, complexities and alternatives. Timebox 25–40 minutes, then review and solve again from scratch later. Actual interview: clarify null/empty/duplicates/size/order/overflow; example, brute force, optimize/invariant, code and trace; test. If stuck, communicate partial correct approach and improve. Android-specific coding often emphasizes architecture/concurrency and practical UI/data, but DSA rounds may be separate.

**Project story bank** (templates, verify exact contribution and evidence before using):
1. Practice product project: four requirements; why Retrofit + Paging + query StateFlow; honest current network-first partial fallback; identify mapper/cancellation/transaction defects; explain prioritized fixes and test plan; don't claim target RemoteMediator already exists.
2. Realtime voice/VoIP feature from actual Android experience: clarify feature ownership, session lifecycle, audio/input/output constraints and tool handoff; describe state/cancellation/resource cleanup and tests you really implemented or propose; measure connection/perceived latency only with verified logs.
3. Transaction/document/client feature: clarify product requirements, screen/data ownership, deep links or permission/error path; describe a difficult bug and how verified; avoid company-private data/code.
4. Engineering improvement: release automation/test/refactor, actual before/after workflow/time if measured; rollback/signing/testing guardrails and lessons.

**STAR with SDE-2 depth:** Situation concise context, Task success criteria/constraints, Action your concrete decisions and trade-offs, Result verified evidence and lesson. Add what you would do differently. Separate team action from yours. If no quantitative result, describe validated behavior or observed reduced failure and method, not invented number. For whiteboard/native metrics, explicitly verify ownership before claiming.

**Common follow-up answer drills:**
- "Why SDE-2?" Demonstrate ability to own feature design/implementation/failures/test/release and candid learning areas, not years alone.
- "Tell me about disagreement." State two options and shared constraints/evidence, how aligned, measured outcome; not blame.
- "Describe production bug." symptom -> scope -> root cause -> fix/test -> release/monitor; what prevention added.
- "Feature late under deadline?" prioritize critical vertical slice and negotiate optional scope, protect correctness/privacy, communicate risk.
- "How mentor/review?" ask requirement/invariant first, distinguish blocker/suggestion, offer reproducible test and rationale.
- "Why leave/current team?" focus on growth and responsibilities without criticizing private people.
- "What is your biggest technical gap?" concrete learning action (e.g. deepen multi-query Room consistency and tests), not fake strength.
- "How would you improve code today?" incremental correctness, evidence and constraints; compare to rewrite.
- "Have you used X in production?" distinguish learning project, proposed improvement and production reality. Honest gaps are preferable to fabricated details.

**Interview closing:** ask what SDE-2 means on team, feature ownership/testing/release expectations, architecture trade-offs and mentorship. Record unclear questions after mock; classify definition, mechanism, application, edge case or testing; revisit specific chapters. Chapters 13–16 give extensive product-specific mock questions and refactor plan; leave their implementation claims unchanged.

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

