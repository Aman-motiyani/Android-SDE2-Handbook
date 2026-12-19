package handbook.android.assignments.drawingcanvas.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.drawingcanvas.domain.Point
import handbook.android.assignments.drawingcanvas.viewmodel.DrawingViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun DrawingScreen(vm: DrawingViewModel = viewModel()) {
    val drawing by vm.drawing.collectAsStateWithLifecycle()
    var active by remember { mutableStateOf(emptyList<Point>()) }
    Column {
        Row {
            TextButton(onClick = vm::undo) { Text("Undo") }
            TextButton(onClick = vm::redo) { Text("Redo") }
            TextButton(onClick = vm::clear) { Text("Clear") }
        }
        Canvas(
            Modifier.fillMaxWidth().weight(1f).pointerInput(vm) {
                detectDragGestures(
                    onDragStart = { active = listOf(Point(it.x, it.y)) },
                    onDragEnd = {
                        vm.add(active)
                        active = emptyList()
                    },
                    onDragCancel = { active = emptyList() },
                ) { change, _ ->
                    change.consume()
                    active = active + Point(change.position.x, change.position.y)
                }
            }
        ) {
            (drawing.strokes.map { it.points } + listOf(active)).forEach { pts ->
                pts.zipWithNext().forEach { (a, b) ->
                    drawLine(Color.Black, Offset(a.x, a.y), Offset(b.x, b.y), 8f, StrokeCap.Round)
                }
            }
        }
    }
}
