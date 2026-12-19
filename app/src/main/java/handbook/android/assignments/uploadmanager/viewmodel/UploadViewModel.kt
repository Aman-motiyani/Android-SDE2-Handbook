package handbook.android.assignments.uploadmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.assignments.downloadmanager.TransferManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class UploadViewModel : ViewModel() {
    private val manager =
        TransferManager(viewModelScope, 2) { _, progress ->
            repeat(40) {
                delay(100)
                progress((it + 1) * 25L, 1000)
            }
        }
    val states = manager.states

    fun start(name: String) = manager.start(name)

    fun stop(name: String, pause: Boolean) = manager.stop(name, pause)
}
