# 09. Shopping Cart and Wishlist

## Follow this assignment

1. Start at [CartScreen.kt](android/CartScreen.kt), the Compose entry point.
2. Follow callbacks and state in [CartViewModel.kt](android/CartViewModel.kt).
3. Read [A09Cart.kt](core/A09Cart.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** CartScreen quantity/wishlist/coupon → CartViewModel → CartStore → CartState → screen.

**Regression tests:** [test/](test/).

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 9-10.

**Implementation status:** Compose cart/wishlist/coupon; in-memory persistence; Room and server sync pending.

**Reference Kotlin:** [A09Cart.kt](core/A09Cart.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Add/remove, quantity limits, subtotal/coupon/final price, persistent cart and wishlist. Business rules not in Composable.

## Architecture and data flow

Product model -> CartStore -> CartPersistence -> immutable CartState -> UI. Map keyed by product ID; totals derived from current items, not separately mutable state.

## Implementation explanation

Store serializes transformations with Mutex. Quantity clamped 0..99; zero removes product. Integer minor units avoid floating-point price error. Math.addExact/multiplyExact detect overflow. SAVE10 is a deterministic mock coupon. Persist before publishing state. Wishlist toggles by ID.

## Edge cases and testing plan

Negative and extreme delta, zero removal, invalid coupon, overflow, concurrent increments, persistence failure. Assert finalPrice equals subtotal less discount, restore same snapshot after restart.

## SDE-2 extensions and remaining work

Room transaction for line items/coupon/wishlist, flow-backed authoritative DB, server pricing/tax/stock, coupon eligibility and expiry. Persisted state must be read at startup; cancellation after durable commit can leave in-memory state stale, solved by observing DB. Missing: actual Room persistence, UI, server sync and real coupon rules.

## Interview questions and answers

### 1. Why store price in minor units?

Integer arithmetic avoids binary floating-point rounding errors; define currency and rounding explicitly.

### 2. Why derive total instead of store it?

Derived total cannot silently diverge from item quantities when an update is missed.

### 3. What does immutable UI state mean?

Replace snapshots rather than mutate existing collections in place, making updates observable and predictable.

### 4. How prevent lost concurrent increments?

Serialize read-modify-write under Mutex or use an atomic database update/transaction.

### 5. Should coupon discount come from client?

Client can preview; server is authoritative for checkout and validates eligibility, time and discount policy.

### 6. What happens at quantity zero?

Remove item from cart rather than store an invalid zero-quantity line.

### 7. How handle stock changes?

Validate with server at checkout and surface adjustments; local optimistic quantity is not reservation.

### 8. Why use a Room transaction?

Ensure item/coupon changes persist atomically and observers see a consistent total calculation input.

### 9. What if persistence fails?

Do not publish committed UI state; surface error and allow retry. Durable state should be authoritative.

### 10. How reconcile multiple devices?

Use server versions and merge/replace policy; handle conflict and idempotent updates rather than trusting last local state.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
