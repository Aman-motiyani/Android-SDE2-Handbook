package handbook.assignments.a07_chat_application.android

import handbook.android.shared.id
import handbook.assignments.a07_chat_application.Message
import handbook.assignments.a07_chat_application.MessageStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// 07. Fake server and in-memory message store; replace with Room/WebSocket in production.
internal class DemoMessages : MessageStore {
    private val data = MutableStateFlow<Map<String, Message>>(emptyMap())

    override fun observe() = data.map { it.values.toList() }

    override suspend fun get(id: String) = data.value[id]

    override suspend fun upsert(message: Message) {
        data.update { it + (message.clientId to message) }
    }
}
