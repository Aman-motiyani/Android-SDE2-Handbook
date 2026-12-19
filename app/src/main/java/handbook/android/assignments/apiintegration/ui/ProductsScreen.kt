package handbook.android.assignments.apiintegration.ui

import handbook.android.assignments.apiintegration.viewmodel.ProductsViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import handbook.android.shared.ProductsList
import handbook.assignments.apiintegration.ProductSource
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun ProductsScreen(source: ProductSource) {
    val vm: ProductsViewModel =
        viewModel(factory = viewModelFactory { initializer { ProductsViewModel(source) } })
    val state by vm.state.collectAsStateWithLifecycle()
    ProductsList(state, vm::refresh)
}
