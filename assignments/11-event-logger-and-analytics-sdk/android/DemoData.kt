package handbook.assignments.a11_event_logger_and_analytics_sdk.android

import handbook.android.shared.id
import handbook.assignments.a11_event_logger_and_analytics_sdk.Event
import handbook.assignments.a11_event_logger_and_analytics_sdk.EventQueue
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// 11. In-memory queue; network acknowledgement is deliberately simulated.
internal class DemoEvents : EventQueue {
    val pending = MutableStateFlow<List<Event>>(emptyList())

    override suspend fun insert(event: Event) {
        pending.update { old -> if (old.any { it.id == event.id }) old else old + event }
    }

    override suspend fun oldest(limit: Int) = pending.value.take(limit)

    override suspend fun delete(ids: Set<String>) {
        pending.update { it.filterNot { e -> e.id in ids } }
    }
}
