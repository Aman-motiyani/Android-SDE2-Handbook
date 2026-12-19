package handbook.android.assignments.analyticssdk.data

import handbook.android.assignments.analyticssdk.domain.Event
import handbook.android.assignments.analyticssdk.domain.EventQueue
import handbook.android.shared.id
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
