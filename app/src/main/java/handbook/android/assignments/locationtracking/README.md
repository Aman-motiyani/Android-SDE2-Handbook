# Location Tracking

## What this assignment is

A stream of location points filtered into a useful recent history.

## What we solved

The core filters duplicate or inaccurate points. The ViewModel toggles collection and bounds the visible history. The current Android demo generates simulated coordinates; it does not request or collect device location.

## Start here and follow the flow

Start at [LocationScreen.kt](ui/LocationScreen.kt). Follow its callbacks into [LocationViewModel.kt](viewmodel/LocationViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** LocationScreen toggle → LocationViewModel → simulated coordinates → filteredLocations → history flow → screen.

| File | Responsibility |
| --- | --- |
| [LocationFilter.kt](domain/LocationFilter.kt) | Feature models, contracts and business rules |
| [LocationScreen.kt](ui/LocationScreen.kt) | Compose screen and UI callbacks |
| [LocationViewModel.kt](viewmodel/LocationViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Start tracking to generate points, inspect the history, and stop tracking. Read the core filter and smoke scenario for duplicate and accuracy behavior.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 14-15.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [LocationFilter.kt](domain/LocationFilter.kt)

**Compose demo:** [LocationScreen.kt](ui/LocationScreen.kt). See the coverage report for remaining integrations.

## Problem statement and acceptance criteria

Request permissions, current coordinates, live updates, start/stop, history, local persistence, handle denied/revoked permission and permitted background tracking.

## Architecture and data flow

FusedLocationProviderClient callback -> callbackFlow -> filteredLocations -> repository -> Room/history -> ViewModel -> Compose. Foreground service for explicit background tracking if permitted.

## Implementation explanation

Core accepts coordinates in valid ranges and accuracy threshold, deduplicates adjacent elapsed timestamps. Platform adapter should check permission, register LocationCallback, trySend results and call removeLocationUpdates in awaitClose. Use elapsedRealtimeNanos converted to ms for freshness; treat approximate location as separate mode rather than hard failure.

## Edge cases and testing plan

Denied permission, approximate only, revocation while active, provider disabled, stale or inaccurate fix, cancellation and callback unregister, background restrictions. Test fake location flow and track history insert ordering.

## SDE-2 extensions and remaining work

Adapt intervals/distance to battery needs; explicit stop and ongoing notification; persist selected points, avoid unnecessary precise location collection, handle service kill with user consent. Missing: real FusedLocationProviderClient, permission UI, foreground service and persistence.

## Interview questions and answers

### 1. Coarse versus fine permission?

Coarse grants approximate location; fine enables more precise location when user allows. Design useful degraded mode.

### 2. Why use callbackFlow?

It bridges listener callbacks into cancellable Flow with thread-safe trySend and awaitClose cleanup.

### 3. Why awaitClose?

Keeps callback flow active and unregisters listener when collector is cancelled, preventing leaks and unnecessary battery usage.

### 4. How choose update intervals?

Based on UX, motion and battery; high accuracy and frequent updates increase energy use.

### 5. Can you rely on lastLocation?

It may be null or stale. Check elapsed timestamp and accuracy; request fresh location if necessary.

### 6. Why use monotonic location timestamp?

It supports age calculation within a boot unaffected by wall-clock adjustments.

### 7. What if permission is revoked during tracking?

Stop updates, handle SecurityException, reflect permission state and prompt only when user initiates relevant action.

### 8. Can you start a location service from background anytime?

No. Foreground service start and while-in-use permission restrictions apply; verify current platform rules for chosen target SDK.

### 9. What should you persist?

Only necessary user-authorized history with timestamps/accuracy and explicit retention policy.

### 10. How test location without moving?

Inject deterministic Flow of synthetic points and permission state; test filtering, lifecycle and data persistence separately.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
