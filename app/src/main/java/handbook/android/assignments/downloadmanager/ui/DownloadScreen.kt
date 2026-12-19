package handbook.android.assignments.downloadmanager.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.downloadmanager.viewmodel.DownloadViewModel
import handbook.android.shared.TransferContent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun DownloadScreen(vm: DownloadViewModel = viewModel()) {
    val states by vm.states.collectAsStateWithLifecycle()
    TransferContent(upload = false, states = states, start = vm::start, stop = vm::stop)
}
