# Shopping Cart and Wishlist

## What this assignment is

A shopping cart supporting quantity changes, a wishlist, totals, and a discount coupon.

## What we solved

CartStore serializes updates so concurrent changes do not overwrite each other. CartState derives subtotal, discount, and final price using integer minor currency units. The Android demo uses an in-memory persistence adapter.

## Start here and follow the flow

Start at [CartScreen.kt](ui/CartScreen.kt). Follow its callbacks into [CartViewModel.kt](viewmodel/CartViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** CartScreen quantity/wishlist/coupon → CartViewModel → CartStore → CartState → screen.

| File | Responsibility |
| --- | --- |
| [CartRepository.kt](data/CartRepository.kt) | Feature repository, transport or persistence adapter |
| [CartScreen.kt](ui/CartScreen.kt) | Compose screen and UI callbacks |
| [CartViewModel.kt](viewmodel/CartViewModel.kt) | Feature state and scoped UI actions |
| [CartStore.kt](../../shared/shopping/CartStore.kt) | Common engine reused by assignments; feature repository owns its instance |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Increase and decrease product quantities, toggle wishlist membership, and enable SAVE10. Follow each action to the recalculated totals.

## Testing and current limits

The existing regression tests are in [CartStoreTests.kt](../../../../../../test/java/handbook/android/assignments/shoppingcart/CartStoreTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 9-10.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [CartStore.kt](../../shared/shopping/CartStore.kt)

**Compose demo:** [CartScreen.kt](ui/CartScreen.kt). See the coverage report for remaining integrations.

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
