# Custom Drawing Canvas

## What this assignment is

A touch drawing surface with committed strokes, an active gesture, undo, redo, and clear.

## What we solved

The screen records points from drag gestures and draws the current gesture separately from committed drawing state. Drawing keeps undo/redo history; a new edit after undo clears the redo branch.

## Start here and follow the flow

Start at [DrawingScreen.kt](ui/DrawingScreen.kt). Follow its callbacks into [DrawingViewModel.kt](viewmodel/DrawingViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** DrawingScreen drag gesture → DrawingViewModel → Drawing.add/undo/redo/clear → drawing flow → Canvas.

| File | Responsibility |
| --- | --- |
| [Drawing.kt](domain/Drawing.kt) | Feature models, contracts and business rules |
| [DrawingScreen.kt](ui/DrawingScreen.kt) | Compose screen and UI callbacks |
| [DrawingViewModel.kt](viewmodel/DrawingViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Draw multiple strokes, undo and redo them, clear the canvas, then undo the clear. Undo a stroke and draw a different one to inspect the redo-history rule.

## Testing and current limits

The existing regression tests are in [DrawingTests.kt](../../../../../../test/java/handbook/android/assignments/drawingcanvas/DrawingTests.kt). The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 15-16.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [Drawing.kt](domain/Drawing.kt)

## Problem statement and acceptance criteria

Freehand strokes, brush size/color, erase, clear, undo/redo, gestures, rotation state and export image.

## Architecture and data flow

Pointer input -> transient stroke points -> committed immutable Stroke -> Drawing history -> Compose Canvas. ViewModel owns committed drawing; active pointer stroke stays local.

## Implementation explanation

Drawing.add copies points and records previous strokes; erase removes selected index; clear commits empty list; undo and redo move snapshots; new edit clears redo. History capped at 50 snapshots. Demo uses detectDragGestures, draws line segments, and commits at drag end. Current demo fixed black width, no image export.

## Edge cases and testing plan

Undo after clear, redo after undo, new edit clears redo, cancellation during gesture, single point, resize/orientation, long stroke memory use. Test model independent of rendering. Draw at normalized coordinates or transform document coordinates after resize in full implementation.

## SDE-2 extensions and remaining work

Brush palette and width selector; stroke hit testing for eraser; use Path or incremental drawing for large input; snapshot or rasterize to Bitmap off main where safe, save via MediaStore/document picker. Missing: brush controls, erase UI, export, process persistence, scalable rendering and single-tap dots.

## Interview questions and answers

### 1. Why separate active and committed strokes?

Pointer updates are frequent; keep transient state local and commit one undo operation at gesture end.

### 2. How implement undo/redo?

Maintain past and future stacks (or command log). Undo moves current to future; redo reverses; new action clears future.

### 3. Why bound undo history?

Long drawings consume memory; bound commands/snapshots and consider structural sharing or checkpoints.

### 4. What is pointerInput used for?

Coroutine-based gesture handling; keys control restart when dependencies change and cancellation follows composition.

### 5. How support eraser?

Stroke hit testing removes selected strokes, or pixel erase uses compositing; choose semantics consistent with undo and export.

### 6. Why document coordinates rather than screen pixels?

A stable coordinate system allows rendering on different sizes and densities after rotation.

### 7. How avoid excessive recomposition?

Confine fast pointer state to draw layer and avoid rebuilding unrelated UI; simplify/sample points and cache paths.

### 8. How export drawing?

Render document strokes into bounded Bitmap at chosen resolution and save through appropriate storage API, handling IO errors.

### 9. Why not store Bitmap in SavedStateHandle?

Large state can exceed Bundle transaction limits. Persist document/file and store only ID or path.

### 10. What tests are most valuable?

Deterministic undo/redo/clear/erase invariants, history bounds and coordinate mapping; UI tests for gesture and export behavior.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
