package handbook.android.assignments.apiaggregator

import handbook.android.assignments.apiaggregator.domain.*
import handbook.android.shared.domain.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardAggregatorTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun dashboardContainsPartialFailure() = runTest {
        val result = dashboard(mapOf("a" to { "good" }, "b" to { error("bad") })).toList()
        assertTrue(result.any { it.second == Section.Data("good") })
        assertTrue(result.any { it.second is Section.Error })
    }
}
