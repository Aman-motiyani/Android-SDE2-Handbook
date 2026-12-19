package handbook.android.assignments.notifications.domain

data class Reminder(
    val id: Int,
    val title: String,
    val triggerAtEpochMillis: Long,
    val enabled: Boolean = true,
)

interface ReminderStore {
    suspend fun enabled(): List<Reminder>

    suspend fun upsert(reminder: Reminder)

    suspend fun delete(id: Int)
}

interface ReminderScheduler {
    fun schedule(reminder: Reminder)

    fun cancel(id: Int)
}
