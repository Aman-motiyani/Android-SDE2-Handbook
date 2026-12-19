# Multi-Screen Shopping Navigation

## What this assignment is

A nested shopping flow with product search, product details, cart, and wishlist destinations.

## What we solved

A feature-owned ViewModel keeps shared shopping state across the nested destinations. Navigation passes product IDs rather than full mutable product objects and handles a missing product. Cart domain logic is reused from shoppingcart.

## Start here and follow the flow

Start at [NavigationScreen.kt](ui/NavigationScreen.kt). Follow its callbacks into [NavigationViewModel.kt](viewmodel/NavigationViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** NavigationScreen → ShoppingGraph (products → details → cart / wishlist) → NavigationViewModel → CartStore → shared state across destinations.

| File | Responsibility |
| --- | --- |
| [NavigationRepository.kt](data/NavigationRepository.kt) | Feature repository, transport or persistence adapter |
| [ShoppingDestination.kt](domain/ShoppingDestination.kt) | Feature models, contracts and business rules |
| [NavigationScreen.kt](ui/NavigationScreen.kt) | Compose screen and UI callbacks |
| [NavigationViewModel.kt](viewmodel/NavigationViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Open product details, add a product to the cart, open Cart, then Wishlist. Return to the product flow and verify the same feature-scoped shopping state is still displayed.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 12.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ShoppingDestination.kt](domain/ShoppingDestination.kt)

**Compose demo:** [NavigationScreen.kt](ui/NavigationScreen.kt). See the coverage report for remaining integrations.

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
