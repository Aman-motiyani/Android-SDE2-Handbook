# Event Logger and Analytics SDK

## What this assignment is

An analytics client that queues events and uploads them in batches.

## What we solved

AnalyticsClient reads a bounded batch and removes only events that the server explicitly acknowledges. Unacknowledged events remain queued for a later flush. The current queue and acknowledgement transport are simulated.

## Start here and follow the flow

Start at [AnalyticsScreen.kt](ui/AnalyticsScreen.kt). Follow its callbacks into [AnalyticsViewModel.kt](viewmodel/AnalyticsViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** AnalyticsScreen log/flush → AnalyticsViewModel → AnalyticsClient → DemoEvents + simulated acknowledgement → pending/status → screen.

| File | Responsibility |
| --- | --- |
| [AnalyticsClient.kt](data/AnalyticsClient.kt) | Feature repository, transport or persistence adapter |
| [DemoEvents.kt](data/DemoEvents.kt) | Feature repository, transport or persistence adapter |
| [AnalyticsModels.kt](domain/AnalyticsModels.kt) | Feature models, contracts and business rules |
| [AnalyticsScreen.kt](ui/AnalyticsScreen.kt) | Compose screen and UI callbacks |
| [AnalyticsViewModel.kt](viewmodel/AnalyticsViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Log several events and choose Flush batch of 3. Observe pending count and the acknowledgement status; inspect how the queue handles partial acknowledgements in the smoke scenario.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 11-12.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [AnalyticsClient.kt](data/AnalyticsClient.kt)

**Compose demo:** [AnalyticsScreen.kt](ui/AnalyticsScreen.kt). See the coverage report for remaining integrations.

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
