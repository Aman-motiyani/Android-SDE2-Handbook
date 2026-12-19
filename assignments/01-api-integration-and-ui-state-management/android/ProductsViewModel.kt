package handbook.assignments.a01_api_integration_and_ui_state_management.android

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.assignments.a01_api_integration_and_ui_state_management.ProductRepository
import handbook.assignments.a01_api_integration_and_ui_state_management.ProductSource
import handbook.assignments.a01_api_integration_and_ui_state_management.ProductStore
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
