package handbook.android.assignments.downloadmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.downloadmanager.data.DownloadRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DownloadViewModel : ViewModel() {
    private val manager = DownloadRepository(viewModelScope)
    val states = manager.states

    fun start(name: String) = manager.start(name)

    fun stop(name: String, pause: Boolean) = manager.stop(name, pause)
}
