package handbook.android.assignments.uploadmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.uploadmanager.data.UploadRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class UploadViewModel : ViewModel() {
    private val manager = UploadRepository(viewModelScope)
    val states = manager.states

    fun start(name: String) = manager.start(name)

    fun stop(name: String, pause: Boolean) = manager.stop(name, pause)
}
