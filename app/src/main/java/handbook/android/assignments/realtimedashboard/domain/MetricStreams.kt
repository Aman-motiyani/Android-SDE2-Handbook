package handbook.android.assignments.realtimedashboard.domain

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class Metric(val name: String, val value: Double, val updatedAt: Long)

/** Latest state by metric. Pause stops subscriptions; resubscribe on resume. */
@OptIn(ExperimentalCoroutinesApi::class)
fun liveMetrics(sources: List<Flow<Metric>>, paused: Flow<Boolean>): Flow<Map<String, Metric>> =
    paused
        .distinctUntilChanged()
        .flatMapLatest { isPaused -> if (isPaused) emptyFlow() else merge(*sources.toTypedArray()) }
        .runningFold(emptyMap<String, Metric>()) { old, update ->
            if ((old[update.name]?.updatedAt ?: Long.MIN_VALUE) > update.updatedAt) old
            else old + (update.name to update)
        }
        .distinctUntilChanged()
