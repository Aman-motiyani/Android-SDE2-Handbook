package handbook.android.assignments.apiintegration

import handbook.android.assignments.apiintegration.data.*
import handbook.android.assignments.apiintegration.domain.*
import handbook.android.shared.domain.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class ProductStoreTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun refreshRetainsDataOnError() = runTest {
        var fail = false
        val store =
            ProductStore(ProductRepository { if (fail) error("network") else listOf(product) })
        store.refresh()
        fail = true
        store.refresh()
        assertEquals(listOf(product), store.state.value.items)
        assertNotNull(store.state.value.error)
        assertFalse(store.state.value.loading)
    }

    @Test
    fun duplicateRefreshSkipped() = runTest {
        var calls = 0
        val store =
            ProductStore(
                ProductRepository {
                    calls++
                    delay(500)
                    listOf(product)
                }
            )
        val first = launch { store.refresh() }
        runCurrent()
        store.refresh()
        first.join()
        assertEquals(1, calls)
    }
}
