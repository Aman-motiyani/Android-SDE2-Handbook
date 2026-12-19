package handbook.android.assignments.notifications.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.notifications.domain.Reminder
import handbook.android.assignments.notifications.data.ReminderRepository
import handbook.android.assignments.notifications.domain.ReminderScheduler
import handbook.android.assignments.notifications.domain.ReminderStore
import handbook.android.shared.id
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class RemindersViewModel : ViewModel() {
    private val _rows = MutableStateFlow<List<Reminder>>(emptyList())
    val rows = _rows.asStateFlow()
    private val _fired = MutableStateFlow<List<String>>(emptyList())
    val fired = _fired.asStateFlow()
    private var nextId = 1
    private val jobs = mutableMapOf<Int, Job>()
    private val repo =
        ReminderRepository(
            object : ReminderStore {
                override suspend fun enabled() = _rows.value.filter { it.enabled }

                override suspend fun upsert(reminder: Reminder) {
                    _rows.update { list -> list.filterNot { it.id == reminder.id } + reminder }
                }

                override suspend fun delete(id: Int) {
                    _rows.update { list -> list.filterNot { it.id == id } }
                }
            },
            object : ReminderScheduler {
                override fun schedule(reminder: Reminder) {
                    jobs[reminder.id] =
                        viewModelScope.launch {
                            delay(
                                (reminder.triggerAtEpochMillis - System.currentTimeMillis())
                                    .coerceAtLeast(0)
                            )
                            _fired.update { it + reminder.title }
                            jobs.remove(reminder.id)
                        }
                }

                override fun cancel(id: Int) {
                    jobs.remove(id)?.cancel()
                }
            },
        )

    fun save(existing: Reminder?, title: String) {
        if (title.isNotBlank())
            viewModelScope.launch {
                repo.save(
                    Reminder(existing?.id ?: nextId++, title, System.currentTimeMillis() + 10_000)
                )
            }
    }

    fun delete(reminder: Reminder) {
        viewModelScope.launch { repo.delete(reminder.id) }
    }
}
