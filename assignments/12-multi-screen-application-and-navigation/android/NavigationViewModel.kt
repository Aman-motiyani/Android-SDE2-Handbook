package handbook.assignments.a12_multi_screen_application_and_navigation.android

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.shared.demoProducts
import handbook.android.shared.id
import handbook.assignments.a09_shopping_cart_and_wishlist.CartPersistence
import handbook.assignments.a09_shopping_cart_and_wishlist.CartState
import handbook.assignments.a09_shopping_cart_and_wishlist.CartStore
import handbook.shared.Product
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class NavigationViewModel : ViewModel() {
    private val store =
        CartStore(
            CartState(),
            object : CartPersistence {
                override suspend fun save(state: CartState) {}
            },
        )
    val state = store.state
    val products = demoProducts()

    fun change(p: Product, delta: Int) {
        viewModelScope.launch { store.change(p, delta) }
    }

    fun wish(p: Product) {
        viewModelScope.launch { store.wishlist(p.id) }
    }

    fun coupon(enabled: Boolean) {
        viewModelScope.launch { store.coupon(if (enabled) "SAVE10" else null) }
    }
}
