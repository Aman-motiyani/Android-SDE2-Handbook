package handbook.android.assignments.analyticssdk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.analyticssdk.data.AnalyticsClient
import handbook.android.assignments.analyticssdk.data.DemoEvents
import handbook.android.assignments.analyticssdk.domain.Event
import handbook.android.shared.domain.description
import handbook.android.shared.id
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class AnalyticsViewModel : ViewModel() {
    private val queue = DemoEvents()
    val pending = queue.pending.asStateFlow()
    private val _status = MutableStateFlow("Idle")
    val status = _status.asStateFlow()
    private val sdk =
        AnalyticsClient(
            queue,
            { batch ->
                delay(300)
                batch.map { it.id }.toSet()
            },
            3,
        )

    fun log(name: String) {
        if (name.isNotBlank())
            viewModelScope.launch {
                sdk.logEvent(Event(id(), name, emptyMap(), System.currentTimeMillis()))
            }
    }

    fun flush() {
        viewModelScope.launch {
            _status.value = sdk.flush().fold({ "Acknowledged $it events" }, { it.description() })
        }
    }
}
