package handbook.android.assignments.infinitepagination

import handbook.android.assignments.infinitepagination.domain.*
import handbook.android.shared.domain.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class PagerTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun refreshRejectsStalePage() = runTest {
        var count = 0
        val pager = Pager {
            count++
            if (count == 1) {
                delay(500)
                Page(listOf(product), 2)
            } else Page(listOf(product.copy(id = 2)), 1)
        }
        val stale = launch { pager.load() }
        runCurrent()
        pager.load(refresh = true)
        stale.join()
        assertEquals(listOf(2), pager.state.value.products.map { it.id })
    }
}
