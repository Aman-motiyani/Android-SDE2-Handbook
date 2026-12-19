package handbook.assignments.a13_timer_and_stopwatch.android

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.assignments.a13_timer_and_stopwatch.Stopwatch
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class StopwatchViewModel : ViewModel() {
    val stopwatch = Stopwatch { SystemClock.elapsedRealtime() }
    private val _display = MutableStateFlow(0L)
    val display = _display.asStateFlow()
    private val _laps = MutableStateFlow(emptyList<Long>())
    val laps = _laps.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                _display.value = stopwatch.elapsed()
                delay(100)
            }
        }
    }

    fun start() = stopwatch.start()

    fun pause() = stopwatch.pause()

    fun reset() {
        stopwatch.reset()
        _laps.value = emptyList()
    }

    fun lap() {
        stopwatch.lap()?.let { _laps.value = _laps.value + it }
    }
}
