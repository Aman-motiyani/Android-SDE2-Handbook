package handbook.android.assignments.stopwatch.ui

import handbook.android.assignments.stopwatch.viewmodel.StopwatchViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun StopwatchScreen(vm: StopwatchViewModel = viewModel()) {
    val ms by vm.display.collectAsStateWithLifecycle()
    val laps by vm.laps.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) {
        Text(
            "${ms / 1000}.${(ms % 1000)/100} seconds",
            style = MaterialTheme.typography.headlineMedium,
        )
        Row {
            TextButton(onClick = vm::start) { Text("Start") }
            TextButton(onClick = vm::pause) { Text("Pause") }
            TextButton(onClick = vm::reset) { Text("Reset") }
            TextButton(onClick = vm::lap) { Text("Lap") }
        }
        laps.forEachIndexed { i, v -> Text("Lap ${i+1}: $v ms") }
    }
}
