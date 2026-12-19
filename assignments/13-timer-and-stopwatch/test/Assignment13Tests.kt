package handbook.assignments.a13_timer_and_stopwatch

import handbook.shared.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class Assignment13Tests {
    private val product = Product(1, "Test", 100)

    @Test
    fun stopwatchDoesNotCountPausedTime() {
        var now = 1L
        val timer = Stopwatch { now }
        timer.start()
        now = 101
        timer.pause()
        now = 1000
        timer.start()
        now = 1050
        assertEquals(150L, timer.elapsed())
    }
}
