package handbook.assignments.a09_shopping_cart_and_wishlist

import handbook.shared.Product
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CartItem(val product: Product, val quantity: Int)

data class CartState(
    val items: Map<Int, CartItem> = emptyMap(),
    val coupon: String? = null,
    val wishlist: Set<Int> = emptySet(),
) {
    val subtotal: Long
        get() =
            items.values.fold(0L) { total, item ->
                Math.addExact(
                    total,
                    Math.multiplyExact(item.product.priceCents, item.quantity.toLong()),
                )
            }

    val discount: Long
        get() = if (coupon == "SAVE10") subtotal / 10 else 0

    val finalPrice: Long
        get() = subtotal - discount
}

interface CartPersistence {
    suspend fun save(state: CartState)
}

class CartStore(initial: CartState, private val persistence: CartPersistence) {
    private val mutex = Mutex()
    private val _state = MutableStateFlow(initial)
    val state = _state.asStateFlow()

    private suspend fun edit(transform: (CartState) -> CartState) =
        mutex.withLock {
            val next = transform(_state.value)
            next.finalPrice // validate overflow before committing
            persistence.save(next)
            _state.value = next
        }

    suspend fun change(product: Product, delta: Int) = edit { old ->
        val quantity =
            ((old.items[product.id]?.quantity ?: 0).toLong() + delta).coerceIn(0, 99).toInt()
        old.copy(
            items =
                if (quantity == 0) old.items - product.id
                else old.items + (product.id to CartItem(product, quantity))
        )
    }

    suspend fun coupon(code: String?) = edit {
        require(code == null || code == "SAVE10")
        it.copy(coupon = code)
    }

    suspend fun wishlist(id: Int) = edit {
        it.copy(wishlist = if (id in it.wishlist) it.wishlist - id else it.wishlist + id)
    }
}
