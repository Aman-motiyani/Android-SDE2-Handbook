package handbook.android

import android.content.Context
import android.graphics.BitmapFactory
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import android.content.ComponentName
import handbook.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Composable private fun DemoColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
}
private fun id() = UUID.randomUUID().toString()
private fun demoProducts() = (1..4).map { Product(it, "Product $it", it * 499L) }
private fun money(cents: Long) = "%d.%02d".format(cents / 100, cents % 100)

// 05. Real HTTP encoded-byte cache. This deliberately does not use Coil.
private class ImageDisk(context: Context) : DiskImages {
    private val dir = File(context.cacheDir, "handbook-images").apply { mkdirs() }
    private fun file(key: String) = File(dir, MessageDigest.getInstance("SHA-256").digest(key.toByteArray()).joinToString("") { "%02x".format(it.toInt() and 255) })
    override suspend fun read(key: String): ByteArray? = withContext(Dispatchers.IO) { file(key).takeIf { it.isFile && it.length() <= 4_000_000 }?.readBytes() }
    override suspend fun write(key: String, bytes: ByteArray) = withContext(Dispatchers.IO) {
        val target = file(key); val temp = File.createTempFile("image-", ".tmp", dir)
        try { temp.writeBytes(bytes); if (!temp.renameTo(target)) throw java.io.IOException("Cache rename failed") }
        finally { temp.delete() }
        Unit
    }
}
class ImageDemoVM(context: Context) : ViewModel() {
    private val client = OkHttpClient()
    private val loader = ImageBytesLoader(viewModelScope, ByteLru(8_000_000), ImageDisk(context)) { url ->
        require(url.startsWith("https://")) { "HTTPS required" }
        suspendCancellableCoroutine { cont ->
            val call = client.newCall(Request.Builder().url(url).build())
            cont.invokeOnCancellation { call.cancel() }
            call.enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) { if (cont.isActive) cont.resumeWithException(e) }
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                    try { val bytes = response.use { r ->
                        check(r.isSuccessful) { "HTTP ${r.code}" }; val body = checkNotNull(r.body)
                        val buffer = java.io.ByteArrayOutputStream(); val chunk = ByteArray(8192)
                        body.byteStream().use { input -> while (true) { val n = input.read(chunk); if (n < 0) break; check(buffer.size() + n <= 4_000_000) { "Image too large" }; buffer.write(chunk, 0, n) } }
                        buffer.toByteArray()
                    }; if (cont.isActive) cont.resume(bytes) }
                    catch (e: Exception) { if (cont.isActive) cont.resumeWithException(e) }
                }
            })
        }
    }
    suspend fun bitmap(url: String) = withContext(Dispatchers.Default) {
        val bytes = loader.load(url)
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        require(options.outWidth > 0 && options.outHeight > 0) { "Invalid image" }
        var sample = 1
        while (options.outWidth / sample > 1024 || options.outHeight / sample > 1024) sample *= 2
        options.inJustDecodeBounds = false; options.inSampleSize = sample
        checkNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)) { "Decode failed" }
    }
}
@Composable fun ImageLoaderDemo() {
    val context = LocalContext.current.applicationContext
    val vm: ImageDemoVM = viewModel(factory = viewModelFactory { initializer { ImageDemoVM(context) } })
    var draft by rememberSaveable { mutableStateOf("https://picsum.photos/400/300") }
    var url by rememberSaveable { mutableStateOf("") }; var generation by rememberSaveable { mutableIntStateOf(0) }
    DemoColumn { Text("Custom image loader (encoded-byte cache; disk eviction not implemented)")
        OutlinedTextField(draft, { draft = it }, label = { Text("HTTPS image URL") }, modifier = Modifier.fillMaxWidth())
        Row { Button(onClick = { url = draft.trim(); generation++ }) { Text("Load twice") }; TextButton(onClick = { url = "" }) { Text("Cancel") } }
        if (url.isNotBlank()) repeat(2) { index -> key(index, url, generation) {
            val result by produceState<Result<android.graphics.Bitmap>?>(null, url, generation) { value = attempt { vm.bitmap(url) } }
            val image = result?.getOrNull()
            if (image != null) Image(image.asImageBitmap(), "Downloaded image ${index + 1}", Modifier.fillMaxWidth().height(180.dp))
            else Text(result?.exceptionOrNull()?.description() ?: "Loading image...")
        } }
    }
}

// 07. Fake server and in-memory message store; replace with Room/WebSocket in production.
private class DemoMessages : MessageStore {
    private val data = MutableStateFlow<Map<String, Message>>(emptyMap())
    override fun observe() = data.map { it.values.toList() }
    override suspend fun get(id: String) = data.value[id]
    override suspend fun upsert(message: Message) { data.update { it + (message.clientId to message) } }
}
class ChatDemoVM : ViewModel() {
    private val repo = ChatRepository(DemoMessages()) { msg -> delay(350); if (msg.text.startsWith("!")) error("Simulated failure"); "server-${msg.clientId}" }
    val messages = repo.messages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun send(text: String) { if (text.isNotBlank()) viewModelScope.launch { repo.send(Message(id(), text.trim(), System.currentTimeMillis(), Delivery.SENDING)) } }
    fun retry(m: Message) { viewModelScope.launch { repo.send(m) } }
    fun receive() { viewModelScope.launch { repo.receive(Message(id(), "Incoming demo message", System.currentTimeMillis(), Delivery.SENT, id())) } }
}
@Composable fun ChatDemo(vm: ChatDemoVM = viewModel()) {
    val messages by vm.messages.collectAsStateWithLifecycle(); var text by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(12.dp)) { Text("Simulated chat; prefix ! to test failure")
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) { items(messages, key = { it.clientId }) { m -> Text("${m.text} · ${m.delivery}"); if (m.delivery == Delivery.FAILED) TextButton(onClick = { vm.retry(m) }) { Text("Retry") } } }
        OutlinedTextField(text, { text = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
        Row { Button(onClick = { vm.send(text); text = "" }) { Text("Send") }; TextButton(onClick = vm::receive) { Text("Simulate incoming") } }
    }
}

// 08 and 16. Shared scheduler, with a deterministic fake transport.
class TransfersDemoVM : ViewModel() {
    private val manager = TransferManager(viewModelScope, 2) { _, progress -> repeat(40) { delay(100); progress((it + 1) * 25L, 1000) } }
    val states = manager.states
    fun start(name: String) = manager.start(name)
    fun stop(name: String, pause: Boolean) = manager.stop(name, pause)
}
@Composable fun TransfersDemo(upload: Boolean, vm: TransfersDemoVM = viewModel()) {
    val states by vm.states.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { vm.start(it.toString()) } }
    DemoColumn { Text(if (upload) "Simulated upload: document picker selects a URI; no bytes sent." else "Simulated download: two concurrent transfers, no files written.")
        if (upload) Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Select file") }
        Button(onClick = { repeat(3) { vm.start("${if (upload) "Upload" else "File"}-${id().take(5)}") } }) { Text("Queue three tasks") }
        states.values.forEach { s -> key(s.id) { Text("${s.id}: ${s.status}"); LinearProgressIndicator(progress = { (s.bytes.toFloat() / (s.total ?: 1000L)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            Row { if (s.status in setOf(TransferStatus.QUEUED, TransferStatus.RUNNING)) { TextButton(onClick = { vm.stop(s.id, true) }) { Text("Pause") }; TextButton(onClick = { vm.stop(s.id, false) }) { Text("Cancel") } }
                if (s.status in setOf(TransferStatus.PAUSED, TransferStatus.CANCELLED, TransferStatus.FAILED)) TextButton(onClick = { vm.start(s.id) }) { Text("Restart") } }
        } }
    }
}

// 09. In-memory persistence adapter, with cart calculations in the core.
class CartDemoVM : ViewModel() {
    private val store = CartStore(CartState(), object : CartPersistence { override suspend fun save(state: CartState) {} })
    val state = store.state
    val products = demoProducts()
    fun change(p: Product, delta: Int) { viewModelScope.launch { store.change(p, delta) } }
    fun wish(p: Product) { viewModelScope.launch { store.wishlist(p.id) } }
    fun coupon(enabled: Boolean) { viewModelScope.launch { store.coupon(if (enabled) "SAVE10" else null) } }
}
@Composable fun CartDemo(vm: CartDemoVM = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    DemoColumn { Text("Cart and wishlist (in-memory demo)")
        vm.products.forEach { p -> Text("${p.title}: ${money(p.priceCents)}"); Row { TextButton(onClick = { vm.change(p, -1) }) { Text("−") }; Text("${state.items[p.id]?.quantity ?: 0}", Modifier.padding(12.dp)); TextButton(onClick = { vm.change(p, 1) }) { Text("+") }; TextButton(onClick = { vm.wish(p) }) { Text(if (p.id in state.wishlist) "Unwish" else "Wish") } } }
        Text("Subtotal ${money(state.subtotal)} · Discount ${money(state.discount)}"); Text("Total ${money(state.finalPrice)}"); Row { Checkbox(state.coupon != null, { vm.coupon(it) }); Text("SAVE10", Modifier.padding(12.dp)) }
    }
}

// 10. Fake notes data source, reactive search and undo.
private class DemoNotes : NotesStore {
    private val data = MutableStateFlow<Map<String, Note>>(emptyMap())
    override fun observe() = data.map { it.values.toList() }
    override suspend fun upsert(note: Note) { data.update { it + (note.id to note) } }
    override suspend fun delete(id: String) { data.update { it - id } }
    override suspend fun insertIfAbsent(note: Note): Boolean {
        while (true) { val old = data.value; if (note.id in old) return false; if (data.compareAndSet(old, old + (note.id to note))) return true }
    }
}
class NotesDemoVM : ViewModel() {
    private val repo = NotesRepository(DemoNotes()); private val query = MutableStateFlow(""); private val modified = MutableStateFlow(true)
    val notes = repo.search(query, modified).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _deleted = MutableStateFlow<Note?>(null); val deleted = _deleted.asStateFlow()
    fun search(value: String) { query.value = value }; fun sort(value: Boolean) { modified.value = value }
    fun save(existing: Note?, title: String, body: String) { if (title.isBlank() && body.isBlank()) return; viewModelScope.launch { val now = System.currentTimeMillis(); repo.save(Note(existing?.id ?: id(), title, body, existing?.created ?: now, now)) } }
    fun delete(note: Note) { viewModelScope.launch { _deleted.value = repo.delete(note) } }
    fun undo() { viewModelScope.launch { _deleted.value?.let { repo.undo(it); _deleted.value = null } } }
}
@Composable fun NotesDemo(vm: NotesDemoVM = viewModel()) {
    val notes by vm.notes.collectAsStateWithLifecycle(); val deleted by vm.deleted.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }; var title by rememberSaveable { mutableStateOf("") }; var body by rememberSaveable { mutableStateOf("") }; var editing by remember { mutableStateOf<Note?>(null) }; var modified by rememberSaveable { mutableStateOf(true) }
    DemoColumn { Text("Notes (in-memory store)"); OutlinedTextField(query, { query = it; vm.search(it) }, label = { Text("Search") }); Row { Checkbox(modified, { modified = it; vm.sort(it) }); Text("Sort by modified", Modifier.padding(12.dp)) }
        OutlinedTextField(title, { title = it }, label = { Text("Title") }); OutlinedTextField(body, { body = it }, label = { Text("Body") }); Button(onClick = { vm.save(editing, title, body); editing = null; title = ""; body = "" }, enabled = title.isNotBlank() || body.isNotBlank()) { Text("Save") }
        if (deleted != null) TextButton(onClick = vm::undo) { Text("Undo deletion") }
        notes.forEach { n -> Text(n.title); Text(n.body); Row { TextButton(onClick = { editing = n; title = n.title; body = n.body }) { Text("Edit") }; TextButton(onClick = { vm.delete(n); if (editing?.id == n.id) { editing = null; title = ""; body = "" } }) { Text("Delete") } } }
    }
}

// 11. In-memory queue; network acknowledgement is deliberately simulated.
private class DemoEvents : EventQueue {
    val pending = MutableStateFlow<List<Event>>(emptyList())
    override suspend fun insert(event: Event) { pending.update { old -> if (old.any { it.id == event.id }) old else old + event } }
    override suspend fun oldest(limit: Int) = pending.value.take(limit)
    override suspend fun delete(ids: Set<String>) { pending.update { it.filterNot { e -> e.id in ids } } }
}
class AnalyticsDemoVM : ViewModel() {
    private val queue = DemoEvents(); val pending = queue.pending.asStateFlow(); private val _status = MutableStateFlow("Idle"); val status = _status.asStateFlow()
    private val sdk = AnalyticsClient(queue, { batch -> delay(300); batch.map { it.id }.toSet() }, 3)
    fun log(name: String) { if (name.isNotBlank()) viewModelScope.launch { sdk.logEvent(Event(id(), name, emptyMap(), System.currentTimeMillis())) } }
    fun flush() { viewModelScope.launch { _status.value = sdk.flush().fold({ "Acknowledged $it events" }, { it.description() }) } }
}
@Composable fun AnalyticsDemo(vm: AnalyticsDemoVM = viewModel()) {
    val pending by vm.pending.collectAsStateWithLifecycle(); val status by vm.status.collectAsStateWithLifecycle(); var name by rememberSaveable { mutableStateOf("screen_view") }
    DemoColumn { Text("Analytics SDK: in-memory queue, simulated acknowledgements"); OutlinedTextField(name, { name = it }); Row { Button(onClick = { vm.log(name) }) { Text("Log event") }; TextButton(onClick = vm::flush) { Text("Flush batch of 3") } }; Text(status); Text("Pending: ${pending.size}"); pending.forEach { Text(it.name) } }
}

// 12. Separate Compose navigation graph; shared cart VM scoped to the demo destination.
@Composable fun NavigationDemo(vm: CartDemoVM = viewModel()) {
    val nav = androidx.navigation.compose.rememberNavController(); val state by vm.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) { Row { TextButton(onClick = { nav.popBackStack() }) { Text("Back") }; TextButton(onClick = { nav.navigate("cart") }) { Text("Cart") }; TextButton(onClick = { nav.navigate("wishlist") }) { Text("Wishlist") } }
        ShoppingGraph(nav, vm, state)
    }
}
@Composable private fun ShoppingGraph(nav: NavHostController, vm: CartDemoVM, state: CartState) {
    NavHost(nav, startDestination = "products") {
        composable("products") { var query by rememberSaveable { mutableStateOf("") }; DemoColumn { OutlinedTextField(query, { query = it }, label = { Text("Search products") }); vm.products.filter { it.title.contains(query, true) }.forEach { p -> TextButton(onClick = { nav.navigate(Destination.Details(p.id).route()) }) { Text(p.title) } } } }
        composable("product/{productId}", arguments = listOf(navArgument("productId") { type = NavType.IntType })) { entry -> val p = vm.products.find { it.id == entry.arguments?.getInt("productId") }; DemoColumn { if (p == null) Text("Product missing") else { Text(p.title); Button(onClick = { vm.change(p, 1) }) { Text("Add to cart") }; TextButton(onClick = { vm.wish(p) }) { Text("Toggle wishlist") } } } }
        composable("cart") { DemoColumn { state.items.values.forEach { Text("${it.product.title} × ${it.quantity}") }; Text("Total ${money(state.finalPrice)}") } }
        composable("wishlist") { DemoColumn { vm.products.filter { it.id in state.wishlist }.forEach { p -> TextButton(onClick = { nav.navigate(Destination.Details(p.id).route()) }) { Text(p.title) } } } }
    }
}

// 14. Service-backed MediaController; user chooses an actual local audio file.
@Composable fun MusicDemo() {
    val context = LocalContext.current; var controller by remember { mutableStateOf<MediaController?>(null) }; var error by remember { mutableStateOf<String?>(null) }
    var position by remember { mutableLongStateOf(0) }; var duration by remember { mutableLongStateOf(0) }; var playing by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val future = MediaController.Builder(context, SessionToken(context, ComponentName(context, PlaybackService::class.java))).buildAsync()
        var active = true
        future.addListener({ if (active) { try { controller = future.get() } catch (e: Exception) { error = e.description() } } }, context.mainExecutor)
        onDispose { active = false; controller = null; MediaController.releaseFuture(future) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) controller?.apply { setMediaItems(uris.map { MediaItem.fromUri(it) }); prepare(); play() }
    }
    LaunchedEffect(controller) { while (isActive) { controller?.let { position = it.currentPosition.coerceAtLeast(0); duration = it.duration.coerceAtLeast(0); playing = it.isPlaying }; delay(200) } }
    DemoColumn { Text("Media3 playback; select local audio files. URI grants are not persisted across process death."); error?.let { Text(it) }; Button(onClick = { picker.launch(arrayOf("audio/*")) }, enabled = controller != null) { Text("Select audio") }
        Row { TextButton(onClick = { controller?.seekToPreviousMediaItem() }, enabled = controller != null) { Text("Prev") }; Button(onClick = { controller?.let { if (it.isPlaying) it.pause() else it.play() } }, enabled = controller != null) { Text(if (playing) "Pause" else "Play") }; TextButton(onClick = { controller?.seekToNextMediaItem() }, enabled = controller != null) { Text("Next") } }
        Slider(value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f,1f) else 0f, onValueChange = { controller?.seekTo((it * duration).toLong()) }, enabled = duration > 0); Text("${position / 1000}s / ${duration / 1000}s")
    }
}

// 15. Simulated coordinates; actual Android permission/service integration is a separate exercise.
class LocationDemoVM : ViewModel() {
    private val _tracking = MutableStateFlow(false); val tracking = _tracking.asStateFlow()
    private val _history = MutableStateFlow<List<LocationPoint>>(emptyList()); val history = _history.asStateFlow()
    init { viewModelScope.launch { tracking.collectLatest { active -> if (active) filteredLocations(flow { var n = 0; while (currentCoroutineContext().isActive) { emit(LocationPoint(12.97 + n++ * .0001, 77.59, SystemClock.elapsedRealtime(), 8f)); delay(1000) } }).collect { p -> _history.update { (it + p).takeLast(100) } } } } }
    fun toggle() { _tracking.value = !_tracking.value }
}
@Composable fun LocationDemo(vm: LocationDemoVM = viewModel()) {
    val tracking by vm.tracking.collectAsStateWithLifecycle(); val history by vm.history.collectAsStateWithLifecycle()
    DemoColumn { Text("Simulated location stream (no device location collected)"); Button(onClick = vm::toggle) { Text(if (tracking) "Stop" else "Start tracking") }; history.asReversed().forEach { Text("${it.latitude}, ${it.longitude} · ${it.accuracyMeters}m") } }
}

// 19. Simulated alarm scheduler; no OS notification is emitted.
class RemindersDemoVM : ViewModel() {
    private val _rows = MutableStateFlow<List<Reminder>>(emptyList()); val rows = _rows.asStateFlow(); private val _fired = MutableStateFlow<List<String>>(emptyList()); val fired = _fired.asStateFlow()
    private var nextId = 1; private val jobs = mutableMapOf<Int, Job>()
    private val repo = ReminderRepository(object : ReminderStore {
        override suspend fun enabled() = _rows.value.filter { it.enabled }
        override suspend fun upsert(reminder: Reminder) { _rows.update { list -> list.filterNot { it.id == reminder.id } + reminder } }
        override suspend fun delete(id: Int) { _rows.update { list -> list.filterNot { it.id == id } } }
    }, object : ReminderScheduler {
        override fun schedule(reminder: Reminder) { jobs[reminder.id] = viewModelScope.launch { delay((reminder.triggerAtEpochMillis - System.currentTimeMillis()).coerceAtLeast(0)); _fired.update { it + reminder.title }; jobs.remove(reminder.id) } }
        override fun cancel(id: Int) { jobs.remove(id)?.cancel() }
    })
    fun save(existing: Reminder?, title: String) { if (title.isNotBlank()) viewModelScope.launch { repo.save(Reminder(existing?.id ?: nextId++, title, System.currentTimeMillis() + 10_000)) } }
    fun delete(reminder: Reminder) { viewModelScope.launch { repo.delete(reminder.id) } }
}
@Composable fun RemindersDemo(vm: RemindersDemoVM = viewModel()) {
    val rows by vm.rows.collectAsStateWithLifecycle(); val fired by vm.fired.collectAsStateWithLifecycle(); var title by rememberSaveable { mutableStateOf("") }; var editing by remember { mutableStateOf<Reminder?>(null) }
    DemoColumn { Text("Simulated reminders: in-app events after 10 seconds, not OS alarms"); OutlinedTextField(title, { title = it }, label = { Text("Reminder") }); Button(onClick = { vm.save(editing, title); title = ""; editing = null }) { Text("Schedule") }; rows.forEach { r -> Text(r.title); Row { TextButton(onClick = { title = r.title; editing = r }) { Text("Edit") }; TextButton(onClick = { vm.delete(r) }) { Text("Delete") } } }; fired.forEach { Text("Fired: $it") } }
}

// 20. Independent mock streams and lifecycle-aware Compose collection.
class RealtimeDemoVM : ViewModel() {
    private val _paused = MutableStateFlow(false); val paused = _paused.asStateFlow()
    private val sources = listOf("CPU", "Memory", "Requests").mapIndexed { index, name -> flow { var tick = 0; while (currentCoroutineContext().isActive) { emit(Metric(name, ((tick++ * 7 + index * 17) % 100).toDouble(), System.currentTimeMillis())); delay(400L + index * 300L) } } }
    val metrics = liveMetrics(sources, paused).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())
    fun toggle() { _paused.value = !_paused.value }
}
@Composable fun RealtimeDemo(vm: RealtimeDemoVM = viewModel()) {
    val paused by vm.paused.collectAsStateWithLifecycle(); val metrics by vm.metrics.collectAsStateWithLifecycle()
    DemoColumn { Text("Simulated real-time metrics"); Button(onClick = vm::toggle) { Text(if (paused) "Resume" else "Pause") }; metrics.values.sortedBy { it.name }.forEach { m -> key(m.name) { Text("${m.name}: ${m.value}"); LinearProgressIndicator(progress = { (m.value / 100).toFloat() }, modifier = Modifier.fillMaxWidth()); Text("Updated ${java.text.DateFormat.getTimeInstance().format(java.util.Date(m.updatedAt))}") } } }
}
