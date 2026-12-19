package handbook.assignments.a18_multi_source_api_aggregator

import handbook.shared.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class Assignment18Tests {
    private val product = Product(1, "Test", 100)

    @Test
    fun dashboardContainsPartialFailure() = runTest {
        val result = dashboard(mapOf("a" to { "good" }, "b" to { error("bad") })).toList()
        assertTrue(result.any { it.second == Section.Data("good") })
        assertTrue(result.any { it.second is Section.Error })
    }
}
