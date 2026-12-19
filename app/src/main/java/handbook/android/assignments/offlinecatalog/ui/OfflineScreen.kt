package handbook.android.assignments.offlinecatalog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import handbook.android.assignments.offlinecatalog.data.OfflineRepository
import handbook.android.assignments.offlinecatalog.viewmodel.OfflineViewModel
import handbook.android.shared.ProductsList
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun OfflineScreen(repository: OfflineRepository) {
    val vm: OfflineViewModel =
        viewModel(factory = viewModelFactory { initializer { OfflineViewModel(repository) } })
    val products by vm.products.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    ProductsList(status.copy(items = products), vm::refresh)
}
