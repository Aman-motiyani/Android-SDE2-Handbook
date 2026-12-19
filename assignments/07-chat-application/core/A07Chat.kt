package handbook.assignments.a07_chat_application

import handbook.shared.attempt
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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

/** Transport contract: server deduplicates by clientId and echoes it in acknowledgements. */
class ChatRepository(
    private val store: MessageStore,
    private val sendRemote: suspend (Message) -> String,
) {
    private val guard = Mutex()
    private val sending = mutableSetOf<String>()
    val messages =
        store.observe().map {
            it.sortedWith(compareBy<Message> { it.timestamp }.thenBy { it.clientId })
        }

    suspend fun send(message: Message) {
        val pending =
            guard.withLock {
                if (
                    message.clientId in sending ||
                        store.get(message.clientId)?.delivery == Delivery.SENT
                )
                    return
                val item =
                    (store.get(message.clientId) ?: message).copy(delivery = Delivery.SENDING)
                store.upsert(item)
                sending.add(item.clientId)
                item
            }
        try {
            val result = attempt { sendRemote(pending) }
            guard.withLock {
                if (store.get(pending.clientId)?.delivery != Delivery.SENT) {
                    store.upsert(
                        result.fold(
                            { pending.copy(delivery = Delivery.SENT, serverId = it) },
                            { pending.copy(delivery = Delivery.FAILED) },
                        )
                    )
                }
            }
        } finally {
            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                guard.withLock { sending.remove(pending.clientId) }
            }
        }
    }

    suspend fun receive(message: Message) =
        guard.withLock { store.upsert(message.copy(delivery = Delivery.SENT)) }
}
