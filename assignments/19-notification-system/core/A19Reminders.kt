package handbook.assignments.a19_notification_system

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

/** DB is authoritative; system alarms are derived state, repaired on startup/reboot. */
class ReminderRepository(
    private val store: ReminderStore,
    private val scheduler: ReminderScheduler,
) {
    suspend fun save(reminder: Reminder) {
        require(reminder.id >= 0 && reminder.title.isNotBlank())
        store.upsert(reminder)
        scheduler.cancel(reminder.id)
        if (reminder.enabled) scheduler.schedule(reminder)
    }

    suspend fun delete(id: Int) {
        store.delete(id)
        scheduler.cancel(id)
    }

    suspend fun reconcile(now: Long) {
        store.enabled().filter { it.triggerAtEpochMillis > now }.forEach(scheduler::schedule)
    }
}
