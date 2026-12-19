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
| [ProductPageSource.kt](domain/ProductPageSource.kt) | Product page and injectable offset/limit contract |
| [DemoProductPageSource.kt](data/DemoProductPageSource.kt) | Generated demo adapter, separate from the ViewModel |
| [ProductPagingSource.kt](data/ProductPagingSource.kt) | Load parameters, offsets, refresh keys and recoverable IO/HTTP errors |
| [PaginationRepository.kt](data/PaginationRepository.kt) | Paging configuration and fresh source factory |
| [PaginationViewModel.kt](viewmodel/PaginationViewModel.kt) | Constructor injection and ViewModel-scoped Paging cache |
| [PaginationScreen.kt](ui/PaginationScreen.kt) | Stable keys, load-state presentation, retry and refresh |

All feature code stays here; reused models remain in [shared](../../shared/README.md).

## Try the example

Open Pagination, scroll through the feed and pull to refresh. Loading more shows a footer; refreshing a populated feed uses the pull indicator while keeping rows. Scroll back after loading far ahead to reload dropped pages. Initial failures show a retry action; append/prepend errors keep existing rows and retry the failed load. A refresh failure reports that previous products are still shown.

## Testing and current limits

[Pagination tests](../../../../../../test/java/handbook/android/assignments/infinitepagination/PagerTests.kt) exercise load sizes, page boundaries, empty/final results, retry, cancellation, anchor refresh keys and Paging flow snapshots. [SmokeTests](../../../../../../test/java/handbook/android/SmokeTests.kt) retains one scenario for each of the twenty assignments. Tests use controlled sources, not live HTTP. Compose gestures and scroll restoration still need device verification.

**Syllabus:** Google Keep Document.pdf, pp. 4-5.

**Implementation status:** Paging 3 study implementation with an injectable generated data adapter.

**Reference Kotlin:** [ProductPagingSource.kt](data/ProductPagingSource.kt)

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
