package handbook.android.assignments.apiaggregator.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.apiaggregator.domain.Section
import handbook.android.assignments.apiaggregator.domain.dashboard
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class AggregationViewModel : ViewModel() {
    private val _states = MutableStateFlow<Map<String, Section>>(emptyMap())
    val states = _states.asStateFlow()
    private var job: Job? = null
    private val sources: Map<String, suspend () -> String> =
        mapOf(
            "Weather" to
                {
                    delay(350)
                    "26 C"
                },
            "News" to
                {
                    delay(800)
                    error("Simulated unavailable")
                },
            "Rates" to
                {
                    delay(1200)
                    "Mock exchange rate"
                },
        )

    init {
        refresh()
    }

    fun refresh() {
        job?.cancel()
        job =
            viewModelScope.launch {
                dashboard(sources).collect { (name, state) ->
                    _states.value = _states.value + (name to state)
                }
            }
    }
}
