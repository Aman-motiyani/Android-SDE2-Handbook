package handbook.android.assignments.chat.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.chat.domain.Delivery
import handbook.android.assignments.chat.viewmodel.ChatViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun ChatScreen(vm: ChatViewModel = viewModel()) {
    val messages by vm.messages.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("Simulated chat; prefix ! to test failure")
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(messages, key = { it.clientId }) { m ->
                Text("${m.text} · ${m.delivery}")
                if (m.delivery == Delivery.FAILED)
                    TextButton(onClick = { vm.retry(m) }) { Text("Retry") }
            }
        }
        OutlinedTextField(
            text,
            { text = it },
            label = { Text("Message") },
            modifier = Modifier.fillMaxWidth(),
        )
        Row {
            Button(
                onClick = {
                    vm.send(text)
                    text = ""
                }
            ) {
                Text("Send")
            }
            TextButton(onClick = vm::receive) { Text("Simulate incoming") }
        }
    }
}
