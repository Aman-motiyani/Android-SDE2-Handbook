package handbook.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.navigation.compose.*
import coil.compose.AsyncImage
import handbook.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val deps = Dependencies.get(applicationContext)
        setContent { MaterialTheme { HandbookApp(deps) } }
    }
}
class ProductsVM(source: ProductSource) : ViewModel() {
    private val store = ProductStore(ProductRepository(source))
    val state = store.state
    init { refresh() }
    fun refresh() { viewModelScope.launch { store.refresh() } }
}
class SearchVM(private val saved: SavedStateHandle, source: ProductSource) : ViewModel() {
    val query = saved.getStateFlow("query", "")
    // FakeStore has no search endpoint: this adapter filters the remote list, not a true server query.
    val state = searchStates(query, { term -> source.fetch().filter { it.title.contains(term, true) } })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchState())
    fun query(value: String) { saved["query"] = value }
}
class PagerVM : ViewModel() {
    private val pager = Pager { page -> delay(350); Page((1..15).map { n -> val id = (page-1)*15+n; Product(id, "Product $id", id*100L) }, 5) }
    val state = pager.state
    init { next() }
    fun next() { viewModelScope.launch { pager.load() } }
    fun refresh() { viewModelScope.launch { pager.load(refresh = true) } }
}
class OfflineVM(private val repo: OfflineRepository) : ViewModel() {
    val products = repo.products.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _status = MutableStateFlow(ListState<Product>())
    val status = _status.asStateFlow()
    init { refresh() }
    fun refresh() { if (_status.value.loading) return; _status.value = ListState(loading = true); viewModelScope.launch {
        try { _status.value = ListState(error = repo.refresh().exceptionOrNull()?.description()) }
        finally { _status.value = _status.value.copy(loading = false) }
    } }
}
@Composable private fun ProductRow(p: Product) {
    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (p.image.isNotBlank()) AsyncImage(model = p.image, contentDescription = p.title, modifier = Modifier.size(68.dp))
        Column { Text(p.title, style = MaterialTheme.typography.titleMedium); Text("Price: ${p.priceCents / 100}.${(p.priceCents % 100).toString().padStart(2, '0')}"); Text(p.category) }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ProductsList(state: ListState<Product>, refresh: (() -> Unit)? = null) {
    val content: @Composable () -> Unit = {
        LazyColumn(Modifier.fillMaxSize()) {
            if (state.loading && state.items.isEmpty()) item { CircularProgressIndicator(Modifier.padding(16.dp)) }
            if (state.error != null) item { Text(state.error ?: "Error", color = MaterialTheme.colorScheme.error); if (refresh != null) Button(onClick = refresh) { Text("Retry") } }
            if (!state.loading && state.error == null && state.items.isEmpty()) item { Text("No products", Modifier.padding(16.dp)) }
            items(state.items, key = { it.id }) { ProductRow(it) }
        }
    }
    if (refresh != null) PullToRefreshBox(isRefreshing = state.loading, onRefresh = refresh) { content() } else content()
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun HandbookApp(deps: Dependencies) {
    val nav = rememberNavController()
    val routes = listOf("API Integration", "Search with Debounce", "Pagination", "Offline First", "Custom Image Loader", "Booking", "Chat", "Download Manager", "Cart / Wishlist", "Notes", "Analytics SDK", "Multi-screen Navigation", "Stopwatch", "Music Player", "Location Tracking", "File Upload Manager", "Drawing", "API Aggregation", "Notification System", "Real-time Dashboard")
    Scaffold(topBar = { TopAppBar(title = { Text("Android SDE-2 Handbook") }, navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }) }) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { LazyColumn { items(routes.indices.toList()) { index -> TextButton(onClick = { nav.navigate("demo/$index") }) { Text("${index + 1}. ${routes[index]}") } } } }
            composable("demo/0") { val vm: ProductsVM = viewModel(factory = viewModelFactory { initializer { ProductsVM(deps.source) } }); val s by vm.state.collectAsStateWithLifecycle(); ProductsList(s, vm::refresh) }
            composable("demo/1") { val vm: SearchVM = viewModel(factory = viewModelFactory { initializer { SearchVM(createSavedStateHandle(), deps.source) } }); val q by vm.query.collectAsStateWithLifecycle(); val s by vm.state.collectAsStateWithLifecycle(); Column { OutlinedTextField(q, vm::query, label = { Text("Search") }, trailingIcon = { TextButton(onClick = { vm.query("") }) { Text("Clear") } }, modifier = Modifier.fillMaxWidth()); if(q.trim() == s.query) ProductsList(s.result) else Text("Searching...") } }
            composable("demo/2") { val vm: PagerVM = viewModel(); val s by vm.state.collectAsStateWithLifecycle(); PaginationScreen(s, vm::next, vm::refresh) }
            composable("demo/3") { val vm: OfflineVM = viewModel(factory = viewModelFactory { initializer { OfflineVM(deps.offline) } }); val rows by vm.products.collectAsStateWithLifecycle(); val s by vm.status.collectAsStateWithLifecycle(); ProductsList(s.copy(items = rows), vm::refresh) }
            composable("demo/4") { ImageLoaderDemo() }
            composable("demo/5") { BookingDemo() }
            composable("demo/6") { ChatDemo() }
            composable("demo/7") { TransfersDemo(upload = false) }
            composable("demo/8") { CartDemo() }
            composable("demo/9") { NotesDemo() }
            composable("demo/10") { AnalyticsDemo() }
            composable("demo/11") { NavigationDemo() }
            composable("demo/12") { StopwatchDemo() }
            composable("demo/13") { MusicDemo() }
            composable("demo/14") { LocationDemo() }
            composable("demo/15") { TransfersDemo(upload = true) }
            composable("demo/16") { DrawingDemo() }
            composable("demo/17") { AggregationDemo() }
            composable("demo/18") { RemindersDemo() }
            composable("demo/19") { RealtimeDemo() }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun PaginationScreen(state: PageState, next: () -> Unit, refresh: () -> Unit) {
    val list = rememberLazyListState()
    val nearEnd by remember { derivedStateOf { val last = list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1; list.layoutInfo.totalItemsCount > 0 && last >= list.layoutInfo.totalItemsCount - 3 } }
    LaunchedEffect(nearEnd, state.next, state.busy, state.error, state.end) { if (nearEnd && !state.busy && !state.end && state.error == null) next() }
    PullToRefreshBox(isRefreshing = state.busy && state.products.isEmpty(), onRefresh = refresh) {
        LazyColumn(state = list, modifier = Modifier.fillMaxSize()) {
            items(state.products, key = { it.id }) { ProductRow(it) }
            if (state.busy) item { CircularProgressIndicator(Modifier.padding(16.dp)) }
            if (state.error != null) item { Text(state.error ?: "Error"); Button(onClick = next) { Text("Retry page") } }
            if (state.end) item { Text(if (state.products.isEmpty()) "No products" else "End of feed") }
        }
    }
}
