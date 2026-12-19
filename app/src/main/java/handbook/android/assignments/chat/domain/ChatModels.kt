package handbook.android.assignments.chat.domain

import kotlinx.coroutines.flow.*

enum class Delivery {
    SENDING,
    SENT,
    FAILED,
}

data class Message(
    val clientId: String,
    val text: String,
    val timestamp: Long,
    val delivery: Delivery,
    val serverId: String? = null,
)

interface MessageStore {
    fun observe(): Flow<List<Message>>

    suspend fun get(id: String): Message?

    suspend fun upsert(message: Message)
}
