package handbook.android.assignments.realtimedashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.realtimedashboard.domain.Metric
import handbook.android.assignments.realtimedashboard.domain.liveMetrics
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class RealtimeViewModel : ViewModel() {
    private val _paused = MutableStateFlow(false)
    val paused = _paused.asStateFlow()
    private val sources =
        listOf("CPU", "Memory", "Requests").mapIndexed { index, name ->
            flow {
                var tick = 0
                while (currentCoroutineContext().isActive) {
                    emit(
                        Metric(
                            name,
                            ((tick++ * 7 + index * 17) % 100).toDouble(),
                            System.currentTimeMillis(),
                        )
                    )
                    delay(400L + index * 300L)
                }
            }
        }
    val metrics =
        liveMetrics(sources, paused)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun toggle() {
        _paused.value = !_paused.value
    }
}
