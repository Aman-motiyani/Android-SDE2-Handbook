package handbook.assignments.a10_notes_application

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class Note(
    val id: String,
    val title: String,
    val body: String,
    val created: Long,
    val modified: Long,
)

interface NotesStore {
    fun observe(): Flow<List<Note>>

    suspend fun upsert(note: Note)

    suspend fun delete(id: String)

    suspend fun insertIfAbsent(note: Note): Boolean
}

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
