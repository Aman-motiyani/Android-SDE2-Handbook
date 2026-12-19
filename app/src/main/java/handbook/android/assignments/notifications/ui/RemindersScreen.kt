package handbook.android.assignments.notifications.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.notifications.domain.Reminder
import handbook.android.assignments.notifications.viewmodel.RemindersViewModel
import handbook.android.shared.DemoColumn
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun RemindersScreen(vm: RemindersViewModel = viewModel()) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    val fired by vm.fired.collectAsStateWithLifecycle()
    var title by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<Reminder?>(null) }
    DemoColumn {
        Text("Simulated reminders: in-app events after 10 seconds, not OS alarms")
        OutlinedTextField(title, { title = it }, label = { Text("Reminder") })
        Button(
            onClick = {
                vm.save(editing, title)
                title = ""
                editing = null
            }
        ) {
            Text("Schedule")
        }
        rows.forEach { r ->
            Text(r.title)
            Row {
                TextButton(
                    onClick = {
                        title = r.title
                        editing = r
                    }
                ) {
                    Text("Edit")
                }
                TextButton(onClick = { vm.delete(r) }) { Text("Delete") }
            }
        }
        fired.forEach { Text("Fired: $it") }
    }
}
