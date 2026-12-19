# API Integration and UI State Management

## What this assignment is

A product-list screen backed by an HTTP API. The exercise is about representing loading, content, empty results, and failures as explicit UI state.

## What we solved

The Retrofit adapter maps remote prices into minor currency units. ProductStore retains existing data on refresh failures and prevents duplicate concurrent refreshes.

## Start here and follow the flow

Start at [ProductsScreen.kt](ui/ProductsScreen.kt). Follow its callbacks into [ProductsViewModel.kt](viewmodel/ProductsViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** ProductApi → ProductSource → ProductRepository → ProductStore.state → ProductsViewModel → ProductsScreen.

| File | Responsibility |
| --- | --- |
| [ProductApi.kt](data/ProductApi.kt) | Feature repository, transport or persistence adapter |
| [ProductRepository.kt](data/ProductRepository.kt) | Feature API repository |
| [Resource.kt](domain/Resource.kt) | API loading, success and error model |
| [ProductStore.kt](domain/ProductStore.kt) | Feature refresh rules and state |
| [ProductsScreen.kt](ui/ProductsScreen.kt) | Compose screen and UI callbacks |
| [ProductsViewModel.kt](viewmodel/ProductsViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Open the screen, pull to refresh, and observe the loading indicator and product rows. With networking unavailable, inspect the error and retry path.

## Testing and current limits

The existing regression tests are in [ProductStoreTests.kt](../../../../../../test/java/handbook/android/assignments/apiintegration/ProductStoreTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 3.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ProductStore.kt](domain/ProductStore.kt)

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
