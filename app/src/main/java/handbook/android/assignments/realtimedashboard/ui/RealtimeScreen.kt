package handbook.android.assignments.realtimedashboard.ui

import handbook.android.assignments.realtimedashboard.viewmodel.RealtimeViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.shared.DemoColumn
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun RealtimeScreen(vm: RealtimeViewModel = viewModel()) {
    val paused by vm.paused.collectAsStateWithLifecycle()
    val metrics by vm.metrics.collectAsStateWithLifecycle()
    DemoColumn {
        Text("Simulated real-time metrics")
        Button(onClick = vm::toggle) { Text(if (paused) "Resume" else "Pause") }
        metrics.values
            .sortedBy { it.name }
            .forEach { m ->
                key(m.name) {
                    Text("${m.name}: ${m.value}")
                    LinearProgressIndicator(
                        progress = { (m.value / 100).toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        "Updated ${java.text.DateFormat.getTimeInstance().format(java.util.Date(m.updatedAt))}"
                    )
                }
            }
    }
}
