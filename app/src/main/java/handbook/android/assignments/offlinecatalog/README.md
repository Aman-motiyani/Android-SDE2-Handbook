# Offline-First Product Catalog

## What this assignment is

A product catalog that reads from local storage and refreshes that storage from a remote API.

## What we solved

Room is the source of the observed product list. OfflineRepository fetches new data and replaces the cache transactionally; a failed network refresh leaves cached products available.

## Start here and follow the flow

Start at [OfflineScreen.kt](ui/OfflineScreen.kt). Follow its callbacks into [OfflineViewModel.kt](viewmodel/OfflineViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** OfflineScreen → OfflineViewModel → OfflineRepository → ProductSource + RoomProductCache → observed products → OfflineScreen.

| File | Responsibility |
| --- | --- |
| [OfflineRepository.kt](data/OfflineRepository.kt) | Feature repository, transport or persistence adapter |
| [RoomProductCache.kt](data/RoomProductCache.kt) | Feature repository, transport or persistence adapter |
| [ProductCache.kt](domain/ProductCache.kt) | Feature models, contracts and business rules |
| [OfflineScreen.kt](ui/OfflineScreen.kt) | Compose screen and UI callbacks |
| [OfflineViewModel.kt](viewmodel/OfflineViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Load products with networking available. Reopen the screen offline after data has been cached and inspect the cached rows and refresh status.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 5-6.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [OfflineRepository.kt](data/OfflineRepository.kt)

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
