package handbook.android.assignments.uploadmanager.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.uploadmanager.viewmodel.UploadViewModel
import handbook.android.shared.TransferContent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun UploadScreen(vm: UploadViewModel = viewModel()) {
    val states by vm.states.collectAsStateWithLifecycle()
    TransferContent(upload = true, states = states, start = vm::start, stop = vm::stop)
}
