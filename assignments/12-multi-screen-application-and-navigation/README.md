# 12. Multi-Screen Application and Navigation

## Follow this assignment

1. Start at [NavigationScreen.kt](android/NavigationScreen.kt), the Compose entry point.
2. Follow callbacks and state in [NavigationViewModel.kt](android/NavigationViewModel.kt).
3. Read [A12Navigation.kt](core/A12Navigation.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** NavigationScreen → ShoppingGraph (products → details → cart / wishlist) → NavigationViewModel → CartStore → shared state across destinations.

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Cart logic:** this assignment owns its ViewModel and shopping graph and reuses [the cart domain from assignment 09](../09-shopping-cart-and-wishlist/core/A09Cart.kt).

**Syllabus:** Google Keep Document.pdf, pp. 12.

**Implementation status:** Compose nested shopping graph, ID arguments and shared cart; deep links and durable restoration pending.

**Reference Kotlin:** [A12Navigation.kt](core/A12Navigation.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Product list/details/search/wishlist/cart, navigate by IDs, shared state, back stack, deep links and no needless re-fetch.

## Architecture and data flow

Navigation Compose graph -> screen ViewModels scoped to entries -> shared cart repository -> Room. SavedStateHandle carries route IDs; route types define valid destinations. Product details reads by ID.

## Implementation explanation

Destination sealed interface enumerates routes. Details validates positive ID; parseProductId handles invalid input. HandbookApp demonstrates NavHost with per-entry ViewModels, but is not the requested shopping navigation graph. In a full solution register typed or validated product/{id} and external deep link, then render details from repository.

## Edge cases and testing plan

Invalid and missing IDs, duplicate navigation, rotate details, navigate back to prior list, process restore, deep link to absent product, shared cart across screens. Use TestNavHostController for UI tests.

## SDE-2 extensions and remaining work

Scope cart repository to application or feature graph; preserve selected tab/search in SavedStateHandle; cache list by freshness; launchSingleTop only when duplicates are undesirable. Validate external deep links and authorization. Missing: actual five-screen graph, deep-link registration and navigation tests.

## Interview questions and answers

### 1. Why pass IDs instead of whole objects?

Small stable arguments avoid stale or oversized objects and enable repository reload after recreation.

### 2. What is a NavBackStackEntry?

A destination instance with lifecycle, SavedStateRegistry and ViewModelStore; it determines ViewModel scope.

### 3. Screen versus graph-scoped ViewModel?

Screen scope isolates state per entry; graph scope shares temporary state across destinations in that feature.

### 4. Where should cart state live?

Shared repository backed by durable storage; multiple screen ViewModels observe it rather than owning competing copies.

### 5. What does SavedStateHandle restore?

Small serializable saved state across eligible process recreation, not arbitrary dependencies or persistent business data.

### 6. Why might navigating back re-fetch?

Recreating ViewModel or restarting cold Flow may trigger fetch; retain screen state and use repository cache/freshness policy.

### 7. How do you handle malformed deep links?

Validate path/arguments, authorization and existence; display error or safe destination instead of crashing.

### 8. When use launchSingleTop?

When navigating to a destination already at top should not create another copy, such as top-level tabs.

### 9. How preserve tab back stacks?

Save/restore state with popUpTo options for top-level navigation; keep each graph's back-stack semantics explicit.

### 10. How test navigation without real backend?

Inject fake repositories and TestNavHostController, click screen actions, assert current destination and arguments.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
