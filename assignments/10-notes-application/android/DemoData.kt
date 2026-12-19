package handbook.assignments.a10_notes_application.android

import handbook.android.shared.id
import handbook.assignments.a10_notes_application.Note
import handbook.assignments.a10_notes_application.NotesStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// 10. Fake notes data source, reactive search and undo.
internal class DemoNotes : NotesStore {
    private val data = MutableStateFlow<Map<String, Note>>(emptyMap())

    override fun observe() = data.map { it.values.toList() }

    override suspend fun upsert(note: Note) {
        data.update { it + (note.id to note) }
    }

    override suspend fun delete(id: String) {
        data.update { it - id }
    }

    override suspend fun insertIfAbsent(note: Note): Boolean {
        while (true) {
            val old = data.value
            if (note.id in old) return false
            if (data.compareAndSet(old, old + (note.id to note))) return true
        }
    }
}
