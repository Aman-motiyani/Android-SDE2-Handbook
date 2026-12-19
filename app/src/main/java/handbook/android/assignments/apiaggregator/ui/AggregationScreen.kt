package handbook.android.assignments.apiaggregator.ui

import handbook.android.assignments.apiaggregator.viewmodel.AggregationViewModel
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
fun AggregationScreen(vm: AggregationViewModel = viewModel()) {
    val states by vm.states.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) {
        Button(onClick = vm::refresh) { Text("Refresh all") }
        states.forEach { (name, s) -> Text("$name: $s", Modifier.padding(8.dp)) }
    }
}
