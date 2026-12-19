package handbook.android.assignments.infinitepagination.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.infinitepagination.domain.PageState
import handbook.android.assignments.infinitepagination.viewmodel.PaginationViewModel
import handbook.android.shared.ProductRow
import handbook.android.shared.id
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun PaginationScreen(vm: PaginationViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    PaginationContent(state, vm::next, vm::refresh)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaginationContent(state: PageState, next: () -> Unit, refresh: () -> Unit) {
    val list = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val last = list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            list.layoutInfo.totalItemsCount > 0 && last >= list.layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, state.next, state.busy, state.error, state.end) {
        if (nearEnd && !state.busy && !state.end && state.error == null) next()
    }
    PullToRefreshBox(isRefreshing = state.busy && state.products.isEmpty(), onRefresh = refresh) {
        LazyColumn(state = list, modifier = Modifier.fillMaxSize()) {
            items(state.products, key = { it.id }) { ProductRow(it) }
            if (state.busy) item { CircularProgressIndicator(Modifier.padding(16.dp)) }
            if (state.error != null)
                item {
                    Text(state.error ?: "Error")
                    Button(onClick = next) { Text("Retry page") }
                }
            if (state.end)
                item { Text(if (state.products.isEmpty()) "No products" else "End of feed") }
        }
    }
}
