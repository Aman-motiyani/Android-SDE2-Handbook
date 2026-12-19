package handbook.android.assignments.infinitepagination.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import handbook.android.assignments.infinitepagination.data.PaginationRepository
import handbook.android.assignments.infinitepagination.viewmodel.PaginationViewModel
import handbook.android.shared.ProductRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaginationScreen(repository: PaginationRepository) {
    val vm: PaginationViewModel =
        viewModel(factory = viewModelFactory { initializer { PaginationViewModel(repository) } })
    val products = vm.products.collectAsLazyPagingItems()
    val refreshState = products.loadState.refresh
    val appendState = products.loadState.append
    val prependState = products.loadState.prepend
    val empty = products.itemCount == 0

    PullToRefreshBox(
        isRefreshing = refreshState is LoadState.Loading && !empty,
        onRefresh = { if (refreshState !is LoadState.Loading) products.refresh() },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item(key = "demo-label") { Text("Demo feed · Paging 3", Modifier.padding(16.dp)) }
            if (refreshState is LoadState.Loading && empty) {
                item(key = "initial-loading") { CircularProgressIndicator(Modifier.padding(16.dp)) }
            }
            if (refreshState is LoadState.Error) {
                item(key = "refresh-error") {
                    PagingError(
                        if (empty) "Could not load products."
                        else "Could not refresh. Showing previous products.",
                        products::retry,
                    )
                }
            }
            if (prependState is LoadState.Loading) {
                item(key = "prepend-loading") { CircularProgressIndicator(Modifier.padding(16.dp)) }
            }
            if (prependState is LoadState.Error) {
                item(key = "prepend-error") {
                    PagingError("Could not load earlier products.", products::retry)
                }
            }
            items(count = products.itemCount, key = products.itemKey { it.id }) { index ->
                products[index]?.let { ProductRow(it) }
            }
            when (appendState) {
                is LoadState.Loading ->
                    item(key = "append-loading") {
                        CircularProgressIndicator(Modifier.padding(16.dp))
                    }
                is LoadState.Error ->
                    item(key = "append-error") {
                        PagingError("Could not load more products.", products::retry)
                    }
                is LoadState.NotLoading ->
                    if (
                        refreshState is LoadState.NotLoading && appendState.endOfPaginationReached
                    ) {
                        item(key = "end") {
                            Text(
                                if (empty) "No products" else "End of feed",
                                Modifier.padding(16.dp),
                            )
                        }
                    }
            }
        }
    }
}

@Composable
private fun PagingError(message: String, retry: () -> Unit) {
    Column(Modifier.padding(16.dp)) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Button(onClick = retry) { Text("Retry") }
    }
}
