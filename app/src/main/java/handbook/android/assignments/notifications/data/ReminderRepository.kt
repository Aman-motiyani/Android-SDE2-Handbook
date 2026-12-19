package handbook.android.assignments.notifications.data

import handbook.android.assignments.notifications.domain.*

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
