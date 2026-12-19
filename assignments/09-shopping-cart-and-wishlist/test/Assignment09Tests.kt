package handbook.assignments.a09_shopping_cart_and_wishlist

import handbook.shared.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class Assignment09Tests {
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
