package handbook.android.assignments.notes.data

import handbook.android.assignments.notes.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class NotesRepository(private val store: NotesStore) {
    @OptIn(FlowPreview::class)
    fun search(query: Flow<String>, byModified: Flow<Boolean>): Flow<List<Note>> =
        combine(
            store.observe(),
            query.debounce(300).map { it.trim() }.distinctUntilChanged(),
            byModified,
        ) { notes, term, modified ->
            notes
                .filter { it.title.contains(term, true) || it.body.contains(term, true) }
                .sortedWith(
                    compareByDescending<Note> { if (modified) it.modified else it.created }
                        .thenBy { it.id }
                )
        }

    suspend fun save(note: Note) {
        require(note.title.isNotBlank() || note.body.isNotBlank())
        store.upsert(note)
    }

    suspend fun delete(note: Note): Note {
        store.delete(note.id)
        return note
    }

    suspend fun undo(note: Note) = store.insertIfAbsent(note)
}
