package handbook.android.assignments.chat.data

import handbook.android.assignments.chat.domain.Message
import handbook.android.assignments.chat.domain.MessageStore
import handbook.android.shared.id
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
