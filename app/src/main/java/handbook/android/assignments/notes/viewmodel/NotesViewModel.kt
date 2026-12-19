package handbook.android.assignments.notes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.notes.data.DemoNotes
import handbook.android.assignments.notes.domain.Note
import handbook.android.assignments.notes.data.NotesRepository
import handbook.android.shared.id
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class NotesViewModel : ViewModel() {
    private val repo = NotesRepository(DemoNotes())
    private val query = MutableStateFlow("")
    private val modified = MutableStateFlow(true)
    val notes =
        repo
            .search(query, modified)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _deleted = MutableStateFlow<Note?>(null)
    val deleted = _deleted.asStateFlow()

    fun search(value: String) {
        query.value = value
    }

    fun sort(value: Boolean) {
        modified.value = value
    }

    fun save(existing: Note?, title: String, body: String) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repo.save(Note(existing?.id ?: id(), title, body, existing?.created ?: now, now))
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch { _deleted.value = repo.delete(note) }
    }

    fun undo() {
        viewModelScope.launch {
            _deleted.value?.let {
                repo.undo(it)
                _deleted.value = null
            }
        }
    }
}
