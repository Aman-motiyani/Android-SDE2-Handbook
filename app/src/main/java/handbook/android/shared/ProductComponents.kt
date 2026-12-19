package handbook.android.shared

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import handbook.android.shared.domain.ListState
import handbook.android.shared.domain.Product
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun ProductRow(p: Product) {
    Row(
        Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (p.image.isNotBlank())
            AsyncImage(
                model = p.image,
                contentDescription = p.title,
                modifier = Modifier.size(68.dp),
            )
        Column {
            Text(p.title, style = MaterialTheme.typography.titleMedium)
            Text("Price: ${p.priceCents / 100}.${(p.priceCents % 100).toString().padStart(2, '0')}")
            Text(p.category)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsList(state: ListState<Product>, refresh: (() -> Unit)? = null) {
    val content: @Composable () -> Unit = {
        LazyColumn(Modifier.fillMaxSize()) {
            if (state.loading && state.items.isEmpty())
                item { CircularProgressIndicator(Modifier.padding(16.dp)) }
            if (state.error != null)
                item {
                    Text(state.error ?: "Error", color = MaterialTheme.colorScheme.error)
                    if (refresh != null) Button(onClick = refresh) { Text("Retry") }
                }
            if (!state.loading && state.error == null && state.items.isEmpty())
                item { Text("No products", Modifier.padding(16.dp)) }
            items(state.items, key = { it.id }) { ProductRow(it) }
        }
    }
    if (refresh != null)
        PullToRefreshBox(isRefreshing = state.loading, onRefresh = refresh) { content() }
    else content()
}
