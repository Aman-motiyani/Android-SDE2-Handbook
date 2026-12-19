# Search with Debounce

## What this assignment is

A search screen that reacts to text input without starting unnecessary requests for every keystroke.

## What we solved

SavedStateHandle retains the query. The search pipeline trims input, waits for a short debounce, and cancels the previous search as soon as a newer query arrives. The FakeStore adapter filters a fetched product list because that API has no search endpoint.

## Start here and follow the flow

Start at [SearchScreen.kt](ui/SearchScreen.kt). Follow its callbacks into [SearchViewModel.kt](viewmodel/SearchViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** SearchScreen.query → SavedStateHandle → searchStates (debounce/cancel) → SearchViewModel.state → ProductsList.

| File | Responsibility |
| --- | --- |
| [SearchPipeline.kt](domain/SearchPipeline.kt) | Feature models, contracts and business rules |
| [SearchScreen.kt](ui/SearchScreen.kt) | Compose screen and UI callbacks |
| [SearchViewModel.kt](viewmodel/SearchViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Type several characters quickly, change the query while a search is running, then clear it. Trace query changes through the search pipeline into the result list.

## Testing and current limits

The existing regression tests are in [SearchPipelineTests.kt](../../../../../../test/java/handbook/android/assignments/debouncedsearch/SearchPipelineTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 3-4.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [SearchPipeline.kt](domain/SearchPipeline.kt)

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
