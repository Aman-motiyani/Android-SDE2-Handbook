package handbook.android.assignments.stopwatch.domain

fun interface MonotonicClock {
    fun nowMillis(): Long
}

data class TimerState(
    val runningSince: Long? = null,
    val accumulated: Long = 0,
    val laps: List<Long> = emptyList(),
)

/** UI tick is only a render trigger, not the time source. */
class Stopwatch(private val clock: MonotonicClock) {
    private var state = TimerState()

    @Synchronized
    fun elapsed(): Long =
        state.accumulated +
            (state.runningSince?.let { (clock.nowMillis() - it).coerceAtLeast(0) } ?: 0)

    @Synchronized
    fun start() {
        if (state.runningSince == null) state = state.copy(runningSince = clock.nowMillis())
    }

    @Synchronized
    fun pause() {
        state = state.copy(accumulated = elapsed(), runningSince = null)
    }

    @Synchronized
    fun reset() {
        state = TimerState()
    }

    @Synchronized
    fun lap(): Long? {
        if (state.runningSince == null) return null
        val time = elapsed()
        state = state.copy(laps = state.laps + time)
        return time
    }

    @Synchronized fun snapshot() = state

    @Synchronized fun remaining(duration: Long) = (duration - elapsed()).coerceAtLeast(0)
}
