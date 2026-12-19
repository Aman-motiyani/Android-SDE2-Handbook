# 03. Pagination and Infinite Scrolling

## Follow this assignment

1. Start at [PaginationScreen.kt](android/PaginationScreen.kt), the Compose entry point.
2. Follow callbacks and state in [PaginationViewModel.kt](android/PaginationViewModel.kt).
3. Read [A03Pagination.kt](core/A03Pagination.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** PaginationScreen scroll/refresh → PaginationViewModel → Pager.load → PageState → pagination content.

**Regression tests:** [test/](test/).

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 4-5.

**Implementation status:** Android demo: android/PaginationViewModel and PaginationScreen.

**Reference Kotlin:** [A03Pagination.kt](core/A03Pagination.kt)

## Problem statement and acceptance criteria

Load first page, next near bottom, distinguish loading modes, retry same page, deduplicate product IDs, stop at final page, refresh safely. Manual pagination before Paging 3.

## Architecture and data flow

LazyListState threshold -> PaginationViewModel -> Pager -> mock page source. PageState tracks items, next page, busy, end and error. Generation identifies refresh epoch.

## Implementation explanation

Under a small synchronized lock, reserve a page and mark busy; perform IO outside the lock. Apply response only if generation still matches. next increments only after success. Refresh increments generation and clears prior state. A completed flag prevents an old finally block from clearing a newly-started retry. Compose watches nearEnd and state, avoiding automatic retries after error.

## Edge cases and testing plan

Trigger concurrent load at the same index; one request. Refresh while page is in flight; stale page must be dropped. Duplicate IDs across pages appear once. Empty feed and final page stop. Failed page retries same number. Mock API in host has five pages; no real paginated endpoint.

## SDE-2 extensions and remaining work

Cancel obsolete network jobs to reduce wasted work; cursor pagination avoids page drift on changing datasets. Preserve old data during refresh if required. Paging 3 provides LoadState, PagingSource invalidation and RemoteMediator for Room. Missing: real HTTP API, process restoration, Paging 3 variant implementation.

## Interview questions and answers

### 1. Why not check isLoading without synchronization?

Two threads can both observe false and launch requests. Reserve page and set busy atomically.

### 2. Why is the lock not held during API call?

Refresh must be able to invalidate in-flight work and state updates should not block on slow IO.

### 3. How do you reject stale results?

Capture generation at reservation and compare before commit. Refresh advances generation even if old cancellation fails.

### 4. Should next page increment when request starts?

No; increment on successful commit. Failure needs the same page number for retry.

### 5. Initial loading versus append loading?

Initial loading has no rows; append retains rows and displays a footer. Their error presentations should also differ.

### 6. Why deduplicate by product ID?

Page boundaries can overlap and duplicate items may break stable keys. IDs represent identity more reliably than display fields.

### 7. What if a page contains no new rows?

Respect server next cursor or total-pages contract; advance the page on successful response and guard repeated cursors to avoid infinite loops.

### 8. What causes endless auto-retry in Compose?

An effect keyed on loading state can re-run after failure while threshold remains true. Gate on error and expose explicit retry.

### 9. When prefer cursor pagination?

Frequently changing datasets, where offsets may skip or repeat records after inserts; cursor must be stable and server-defined.

### 10. How does Paging 3 help?

It manages refresh/append/prepend, invalidation, load states, retries and page lifecycle. RemoteMediator coordinates remote fetches with a local database.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
