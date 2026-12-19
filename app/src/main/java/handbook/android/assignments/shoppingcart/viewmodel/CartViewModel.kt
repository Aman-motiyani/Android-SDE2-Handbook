package handbook.android.assignments.shoppingcart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.shoppingcart.data.CartRepository
import handbook.android.shared.demoProducts
import handbook.android.shared.domain.Product
import handbook.android.shared.id
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class CartViewModel : ViewModel() {
    private val store = CartRepository()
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
