package handbook.android.assignments.shoppingnavigation.data

import handbook.android.shared.domain.Product
import handbook.android.shared.shopping.*

/** Feature-owned in-memory persistence adapter over the common cart engine. */
class NavigationRepository {
    private val store =
        CartStore(
            CartState(),
            object : CartPersistence {
                override suspend fun save(state: CartState) {}
            },
        )
    val state = store.state

    suspend fun change(product: Product, delta: Int) = store.change(product, delta)

    suspend fun wishlist(id: Int) = store.wishlist(id)

    suspend fun coupon(code: String?) = store.coupon(code)
}
