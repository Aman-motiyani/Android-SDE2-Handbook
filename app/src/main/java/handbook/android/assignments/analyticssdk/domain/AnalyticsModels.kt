package handbook.android.assignments.analyticssdk.domain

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
