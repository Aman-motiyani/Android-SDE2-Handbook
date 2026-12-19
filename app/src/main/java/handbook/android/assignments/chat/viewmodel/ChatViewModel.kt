package handbook.android.assignments.chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.chat.data.ChatRepository
import handbook.android.assignments.chat.data.DemoMessages
import handbook.android.assignments.chat.domain.Delivery
import handbook.android.assignments.chat.domain.Message
import handbook.android.shared.id
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class ChatViewModel : ViewModel() {
    private val repo =
        ChatRepository(DemoMessages()) { msg ->
            delay(350)
            if (msg.text.startsWith("!")) error("Simulated failure")
            "server-${msg.clientId}"
        }
    val messages =
        repo.messages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun send(text: String) {
        if (text.isNotBlank())
            viewModelScope.launch {
                repo.send(Message(id(), text.trim(), System.currentTimeMillis(), Delivery.SENDING))
            }
    }

    fun retry(m: Message) {
        viewModelScope.launch { repo.send(m) }
    }

    fun receive() {
        viewModelScope.launch {
            repo.receive(
                Message(
                    id(),
                    "Incoming demo message",
                    System.currentTimeMillis(),
                    Delivery.SENT,
                    id(),
                )
            )
        }
    }
}
