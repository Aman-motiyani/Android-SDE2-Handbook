package handbook.android

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import handbook.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID

class BookingVM : ViewModel() {
    private val service = BookingService(10)
    private val _snapshot = MutableStateFlow(InventorySnapshot(10, emptyList()))
    val snapshot = _snapshot.asStateFlow()
    private var job: Job? = null
    fun book() { if (job?.isActive == true) return; job = viewModelScope.launch {
        coroutineScope { repeat(20) { launch(Dispatchers.Default) { service.book(UUID.randomUUID().toString(), 1) } } }
        _snapshot.value = service.snapshot()
    } }
}
@Composable fun BookingDemo(vm: BookingVM = viewModel()) {
    val s by vm.snapshot.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) { Text("Remaining: ${s.available}"); Text("Confirmed: ${s.bookings.size}"); Button(onClick = vm::book) { Text("Launch 20 concurrent booking attempts") } }
}
class StopwatchVM : ViewModel() {
    val stopwatch = Stopwatch { SystemClock.elapsedRealtime() }
    private val _display = MutableStateFlow(0L); val display = _display.asStateFlow()
    private val _laps = MutableStateFlow(emptyList<Long>()); val laps = _laps.asStateFlow()
    init { viewModelScope.launch { while (isActive) { _display.value = stopwatch.elapsed(); delay(100) } } }
    fun start() = stopwatch.start()
    fun pause() = stopwatch.pause()
    fun reset() { stopwatch.reset(); _laps.value = emptyList() }
    fun lap() { stopwatch.lap()?.let { _laps.value = _laps.value + it } }
}
@Composable fun StopwatchDemo(vm: StopwatchVM = viewModel()) {
    val ms by vm.display.collectAsStateWithLifecycle(); val laps by vm.laps.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) { Text("${ms / 1000}.${(ms % 1000)/100} seconds", style = MaterialTheme.typography.headlineMedium); Row { TextButton(onClick = vm::start) { Text("Start") }; TextButton(onClick = vm::pause) { Text("Pause") }; TextButton(onClick = vm::reset) { Text("Reset") }; TextButton(onClick = vm::lap) { Text("Lap") } }; laps.forEachIndexed { i, v -> Text("Lap ${i+1}: $v ms") } }
}
class DrawingVM : ViewModel() {
    private val _drawing = MutableStateFlow(Drawing()); val drawing = _drawing.asStateFlow()
    fun add(points: List<Point>) { _drawing.value = _drawing.value.add(Stroke(points, 0, 8f)) }
    fun clear() { _drawing.value = _drawing.value.clear() }
    fun undo() { _drawing.value = _drawing.value.undoOnce() }
    fun redo() { _drawing.value = _drawing.value.redoOnce() }
}
@Composable fun DrawingDemo(vm: DrawingVM = viewModel()) {
    val drawing by vm.drawing.collectAsStateWithLifecycle(); var active by remember { mutableStateOf(emptyList<Point>()) }
    Column { Row { TextButton(onClick = vm::undo) { Text("Undo") }; TextButton(onClick = vm::redo) { Text("Redo") }; TextButton(onClick = vm::clear) { Text("Clear") } }
        Canvas(Modifier.fillMaxWidth().weight(1f).pointerInput(vm) { detectDragGestures(onDragStart = { active = listOf(Point(it.x,it.y)) }, onDragEnd = { vm.add(active); active = emptyList() }, onDragCancel = { active = emptyList() }) { change, _ -> change.consume(); active = active + Point(change.position.x, change.position.y) } }) {
            (drawing.strokes.map { it.points } + listOf(active)).forEach { pts -> pts.zipWithNext().forEach { (a,b) -> drawLine(Color.Black, Offset(a.x,a.y), Offset(b.x,b.y), 8f, StrokeCap.Round) } }
        }
    }
}
class AggregationVM : ViewModel() {
    private val _states = MutableStateFlow<Map<String, Section>>(emptyMap()); val states = _states.asStateFlow()
    private var job: Job? = null
    private val sources: Map<String, suspend () -> String> = mapOf("Weather" to { delay(350); "26 C" }, "News" to { delay(800); error("Simulated unavailable") }, "Rates" to { delay(1200); "Mock exchange rate" })
    init { refresh() }
    fun refresh() { job?.cancel(); job = viewModelScope.launch { dashboard(sources).collect { (name, state) -> _states.value = _states.value + (name to state) } } }
}
@Composable fun AggregationDemo(vm: AggregationVM = viewModel()) {
    val states by vm.states.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) { Button(onClick = vm::refresh) { Text("Refresh all") }; states.forEach { (name,s) -> Text("$name: $s", Modifier.padding(8.dp)) } }
}
