package handbook.android.assignments.shoppingcart

import handbook.android.shared.domain.Product
import handbook.android.shared.shopping.*
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class CartStoreTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun cartUpdatesAreSerialized() = runTest {
        val cart =
            CartStore(
                CartState(),
                object : CartPersistence {
                    override suspend fun save(state: CartState) {
                        delay(1)
                    }
                },
            )
        (1..25).map { launch { cart.change(product, 1) } }.joinAll()
        assertEquals(25, cart.state.value.items[1]?.quantity)
        assertEquals(2500L, cart.state.value.finalPrice)
    }
}
