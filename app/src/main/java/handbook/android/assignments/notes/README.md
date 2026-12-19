# Notes Application

## What this assignment is

A notes collection with editing, search, sorting, deletion, and undo.

## What we solved

NotesRepository provides reactive filtering and sorting. Undo uses insert-if-absent behavior so restoring a deleted note does not overwrite a newer note with the same ID. The demo store is in memory.

## Start here and follow the flow

Start at [NotesScreen.kt](ui/NotesScreen.kt). Follow its callbacks into [NotesViewModel.kt](viewmodel/NotesViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** NotesScreen search/save/delete/undo → NotesViewModel → NotesRepository → DemoNotes → notes flow → screen.

| File | Responsibility |
| --- | --- |
| [DemoNotes.kt](data/DemoNotes.kt) | Feature repository, transport or persistence adapter |
| [NotesRepository.kt](data/NotesRepository.kt) | Feature repository, transport or persistence adapter |
| [NotesModels.kt](domain/NotesModels.kt) | Feature models, contracts and business rules |
| [NotesScreen.kt](ui/NotesScreen.kt) | Compose screen and UI callbacks |
| [NotesViewModel.kt](viewmodel/NotesViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Create a note, edit it, search by text, change the sort setting, then delete and undo. Trace the notes flow after each action.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 10-11.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [NotesRepository.kt](data/NotesRepository.kt)

**Compose demo:** [NotesScreen.kt](ui/NotesScreen.kt). See the coverage report for remaining integrations.

## Problem statement and acceptance criteria

CRUD notes, local persistence, reactive search and sorting, empty states, deletion confirmation and undo.

## Architecture and data flow

NotesScreen/NoteEditor -> NoteViewModel -> NotesRepository -> NotesStore (Room contract). Query and sort preferences combine with observable notes.

## Implementation explanation

NotesRepository.search combines notes, 300ms-debounced normalized query and sort mode. Filter title/body case-insensitively; sort creation or modified date with ID tie-breaker. save rejects fully blank notes. delete returns snapshot for undo; insertIfAbsent prevents undo overwriting a recreated note.

## Edge cases and testing plan

Empty query, whitespace note, rapid typing, same timestamps, search after note changes, delete then undo while note with same ID exists. Test DAO insert conflict and transactional undo. Small data in-memory filtering only; large lists should use SQL/FTS.

## SDE-2 extensions and remaining work

Room DAO Flow with parameterized query, flatMapLatest on query, FTS index for large datasets, editor draft via SavedStateHandle or persistent draft. Define last-write/merge policy for simultaneous edit. Missing: concrete DAO/UI, undo Snackbar timer and process-restored editor.

## Interview questions and answers

### 1. Why Flow from Room for notes?

Observable query re-emits after relevant table changes, keeping list and search in sync without manual refresh.

### 2. When should filtering move to SQL?

Large datasets, paging or indexing needs; avoid reading all rows and filtering repeatedly on main.

### 3. Why combine query and sort with data?

Any of the three changing should recompute the visible list from current inputs.

### 4. How avoid SQL injection?

Use bound DAO query parameters; never interpolate raw user input into SQL.

### 5. Why debounce local search?

It avoids expensive filtering/query churn during rapid typing; small datasets may not need debounce.

### 6. What should a note ID be?

Stable unique ID created once, independent of title or list position.

### 7. How implement undo safely?

Capture deleted snapshot and reinsert only if absent, or use a soft-delete tombstone with a transaction.

### 8. Does ViewModel persist editor draft across process death?

Not by itself. SavedStateHandle for small drafts or a durable store for larger/important content.

### 9. How handle conflicting edits?

Compare versions or modified timestamps; choose explicit conflict resolution rather than silent accidental overwrite.

### 10. Why separate editor and list ViewModels?

Their lifecycle and state responsibilities differ. Shared repository synchronizes persistent data without UI state coupling.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
