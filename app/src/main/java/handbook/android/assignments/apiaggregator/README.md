# Multi-Source API Aggregator

## What this assignment is

A dashboard that loads independent sections without forcing every section to succeed or complete together.

## What we solved

The dashboard flow emits per-source loading/data/error results and contains individual failures. The ViewModel refreshes independent mock sources and retains their section states.

## Start here and follow the flow

Start at [AggregationScreen.kt](ui/AggregationScreen.kt). Follow its callbacks into [AggregationViewModel.kt](viewmodel/AggregationViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** AggregationScreen refresh → AggregationViewModel → dashboard independent mock sources → per-section results → screen.

| File | Responsibility |
| --- | --- |
| [DashboardAggregator.kt](domain/DashboardAggregator.kt) | Feature models, contracts and business rules |
| [AggregationScreen.kt](ui/AggregationScreen.kt) | Compose screen and UI callbacks |
| [AggregationViewModel.kt](viewmodel/AggregationViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Refresh all sections. Weather succeeds, News simulates a failure, and Rates completes later. Observe partial results arriving independently.

## Testing and current limits

The existing regression tests are in [DashboardAggregatorTests.kt](../../../../../../test/java/handbook/android/assignments/apiaggregator/DashboardAggregatorTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 16-17.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [DashboardAggregator.kt](domain/DashboardAggregator.kt)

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
