package handbook.android.assignments.debouncedsearch

import handbook.android.assignments.debouncedsearch.domain.*
import handbook.android.shared.domain.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class SearchPipelineTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun searchCancelsPreviousImmediately() = runTest {
        val queries = MutableStateFlow("")
        val started = mutableListOf<String>()
        val completed = mutableListOf<String>()
        val job = launch {
            searchStates(
                    queries,
                    { q ->
                        started.add(q)
                        delay(1000)
                        completed.add(q)
                        listOf(product.copy(title = q))
                    },
                )
                .collect()
        }
        runCurrent()
        queries.value = "first"
        advanceTimeBy(400)
        runCurrent()
        assertEquals(listOf("first"), started)
        queries.value = "second"
        advanceTimeBy(1401)
        runCurrent()
        assertEquals(listOf("second"), completed)
        job.cancel()
    }
}
