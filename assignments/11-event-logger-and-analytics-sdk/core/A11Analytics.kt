package handbook.assignments.a11_event_logger_and_analytics_sdk

import handbook.shared.attempt
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class Event(
    val id: String,
    val name: String,
    val properties: Map<String, String>,
    val created: Long,
)

interface EventQueue {
    suspend fun insert(event: Event)

    suspend fun oldest(limit: Int): List<Event>

    suspend fun delete(ids: Set<String>)
}

/** At-least-once delivery: server deduplicates by event ID. Schedule flush via durable work. */
class AnalyticsClient(
    private val queue: EventQueue,
    private val upload: suspend (List<Event>) -> Set<String>,
    private val batchSize: Int = 50,
) {
    init {
        require(batchSize > 0)
    }

    private val mutex = Mutex()

    suspend fun logEvent(event: Event) {
        require(event.id.isNotBlank() && event.name.isNotBlank())
        queue.insert(event.copy(properties = event.properties.toMap()))
    }

    suspend fun flush(): Result<Int> =
        mutex.withLock {
            attempt {
                val batch = queue.oldest(batchSize)
                if (batch.isEmpty()) return@attempt 0
                val acknowledged = upload(batch).intersect(batch.map { it.id }.toSet())
                queue.delete(acknowledged)
                acknowledged.size
            }
        }
}
