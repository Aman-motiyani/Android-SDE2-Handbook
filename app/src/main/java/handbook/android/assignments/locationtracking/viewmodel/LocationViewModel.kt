package handbook.android.assignments.locationtracking.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.locationtracking.domain.LocationPoint
import handbook.android.assignments.locationtracking.domain.filteredLocations
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class LocationViewModel : ViewModel() {
    private val _tracking = MutableStateFlow(false)
    val tracking = _tracking.asStateFlow()
    private val _history = MutableStateFlow<List<LocationPoint>>(emptyList())
    val history = _history.asStateFlow()

    init {
        viewModelScope.launch {
            tracking.collectLatest { active ->
                if (active)
                    filteredLocations(
                            flow {
                                var n = 0
                                while (currentCoroutineContext().isActive) {
                                    emit(
                                        LocationPoint(
                                            12.97 + n++ * .0001,
                                            77.59,
                                            SystemClock.elapsedRealtime(),
                                            8f,
                                        )
                                    )
                                    delay(1000)
                                }
                            }
                        )
                        .collect { p -> _history.update { (it + p).takeLast(100) } }
            }
        }
    }

    fun toggle() {
        _tracking.value = !_tracking.value
    }
}
