# Concurrent Ticket Booking

## What this assignment is

A limited-seat booking system where several requests may arrive at the same time. The central invariant is that confirmed bookings must never exceed the available seats.

## What we solved

BookingService protects validation, inventory updates, and booking history with one Mutex. Repeating the same booking ID and quantity returns the prior confirmation; reusing an ID with a different quantity is rejected.

## Start here and follow the flow

Start at [BookingScreen.kt](ui/BookingScreen.kt). Follow its callbacks into [BookingViewModel.kt](viewmodel/BookingViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** BookingScreen.book → BookingViewModel → concurrent BookingService.book calls → inventory snapshot → screen.

| File | Responsibility |
| --- | --- |
| [BookingService.kt](domain/BookingService.kt) | Feature models, contracts and business rules |
| [BookingScreen.kt](ui/BookingScreen.kt) | Compose screen and UI callbacks |
| [BookingViewModel.kt](viewmodel/BookingViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Tap Launch 20 concurrent booking attempts. The demo starts with 10 seats, so expect 10 confirmed bookings and zero remaining seats. Repeating the action must not make inventory negative.

## Testing and current limits

The existing regression tests are in [BookingServiceTests.kt](../../../../../../test/java/handbook/android/assignments/ticketbooking/BookingServiceTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 7.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [BookingService.kt](domain/BookingService.kt)

## Problem statement and acceptance criteria

Maintain limited inventory, concurrent users, atomic validation and commit, cancellation and booking history; no overbooking.

## Architecture and data flow

BookingService owns inventory and booking ID map. Mutex serializes book() and snapshot(). BookingResult is sealed, with invalid, sold out, conflict and confirmed outcomes.

## Implementation explanation

Under mutex validate ID/count; return prior confirmation for matching repeated ID; reject ID with different count. Check available then decrement and store booking before releasing. No suspension point between decrement and record. Caller may cancel after commit, so query by id for outcome.

## Edge cases and testing plan

100 concurrent attempts for 20 seats -> exactly 20 success. Test count zero, negative count, duplicate ID and conflicting payload. Test cancellation while waiting on Mutex and after commit. Reconcile confirmed totals with original inventory.

## SDE-2 extensions and remaining work

In a real backend use a DB transaction with conditional update or row lock, unique booking ID, reservation TTL and payment idempotency; never trust client inventory. Missing: durable backend, distributed coordination, cancellation of already confirmed reservations (distinct from cancelling an attempt).

## Interview questions and answers

### 1. What is a race condition in naive booking?

Two requests read the same remaining count before either decrements, both pass validation and oversell.

### 2. Why Mutex rather than synchronized?

Mutex suspends waiting coroutines without blocking a thread; synchronized is valid for short non-suspending JVM critical sections.

### 3. Could AtomicInteger alone solve this?

A CAS loop can maintain inventory, but inventory plus booking history and ID deduplication require a multi-field atomic invariant.

### 4. Is a Mutex reentrant?

No. Calling code that reacquires the same Mutex before release can deadlock.

### 5. What is idempotency?

Retrying the same logical operation with the same ID returns its existing outcome instead of reserving inventory twice.

### 6. What if cancellation arrives after commit?

A successful booking may exist although the caller did not receive a response. Lookup by operation ID resolves ambiguity.

### 7. Why not use GlobalScope for booking?

It ignores lifecycle and ownership. Scope operations to an explicit service or request, and persist authoritative results if needed.

### 8. Why is local locking insufficient for distributed clients?

Different devices/processes have different locks. Server-side storage must enforce global inventory invariants.

### 9. How would a database enforce availability?

Conditional update with remaining >= requested in one transaction; commit booking record and inventory together and check affected row count.

### 10. What is a useful stress test invariant?

Sum of confirmed quantities plus remaining equals initial inventory; remaining never negative and duplicate IDs never consume extra capacity.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
