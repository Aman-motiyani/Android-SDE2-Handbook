package handbook.android.assignments.locationtracking.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.locationtracking.viewmodel.LocationViewModel
import handbook.android.shared.DemoColumn
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun LocationScreen(vm: LocationViewModel = viewModel()) {
    val tracking by vm.tracking.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    DemoColumn {
        Text("Simulated location stream (no device location collected)")
        Button(onClick = vm::toggle) { Text(if (tracking) "Stop" else "Start tracking") }
        history.asReversed().forEach {
            Text("${it.latitude}, ${it.longitude} · ${it.accuracyMeters}m")
        }
    }
}
