package handbook.android.assignments.notes.domain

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
