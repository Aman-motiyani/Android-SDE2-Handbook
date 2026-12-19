package handbook.android.assignments.analyticssdk.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.analyticssdk.viewmodel.AnalyticsViewModel
import handbook.android.shared.DemoColumn
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun AnalyticsScreen(vm: AnalyticsViewModel = viewModel()) {
    val pending by vm.pending.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("screen_view") }
    DemoColumn {
        Text("Analytics SDK: in-memory queue, simulated acknowledgements")
        OutlinedTextField(name, { name = it })
        Row {
            Button(onClick = { vm.log(name) }) { Text("Log event") }
            TextButton(onClick = vm::flush) { Text("Flush batch of 3") }
        }
        Text(status)
        Text("Pending: ${pending.size}")
        pending.forEach { Text(it.name) }
    }
}
