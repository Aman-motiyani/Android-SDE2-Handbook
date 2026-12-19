package handbook.android.assignments.apiintegration.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.assignments.apiintegration.ProductRepository
import handbook.assignments.apiintegration.ProductSource
import handbook.assignments.apiintegration.ProductStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class ProductsViewModel(source: ProductSource) : ViewModel() {
    private val store = ProductStore(ProductRepository(source))
    val state = store.state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch { store.refresh() }
    }
}
