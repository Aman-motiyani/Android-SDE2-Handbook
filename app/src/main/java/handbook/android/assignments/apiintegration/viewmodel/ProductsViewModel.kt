package handbook.android.assignments.apiintegration.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.apiintegration.data.ProductRepository
import handbook.android.assignments.apiintegration.domain.ProductStore
import handbook.android.shared.domain.ProductSource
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
