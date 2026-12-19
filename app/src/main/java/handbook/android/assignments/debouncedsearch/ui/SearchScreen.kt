package handbook.android.assignments.debouncedsearch.ui

import handbook.android.assignments.debouncedsearch.viewmodel.SearchViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import handbook.android.shared.ProductsList
import handbook.assignments.apiintegration.ProductSource
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun SearchScreen(source: ProductSource) {
    val vm: SearchViewModel =
        viewModel(
            factory =
                viewModelFactory {
                    initializer { SearchViewModel(createSavedStateHandle(), source) }
                }
        )
    val query by vm.query.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    Column {
        OutlinedTextField(
            value = query,
            onValueChange = vm::query,
            label = { Text("Search") },
            trailingIcon = { TextButton(onClick = { vm.query("") }) { Text("Clear") } },
            modifier = Modifier.fillMaxWidth(),
        )
        if (query.trim() == state.query) ProductsList(state.result) else Text("Searching...")
    }
}
