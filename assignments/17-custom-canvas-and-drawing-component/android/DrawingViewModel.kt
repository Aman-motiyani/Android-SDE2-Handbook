package handbook.assignments.a17_custom_canvas_and_drawing_component.android

import androidx.lifecycle.ViewModel
import handbook.assignments.a17_custom_canvas_and_drawing_component.Drawing
import handbook.assignments.a17_custom_canvas_and_drawing_component.Point
import handbook.assignments.a17_custom_canvas_and_drawing_component.Stroke
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DrawingViewModel : ViewModel() {
    private val _drawing = MutableStateFlow(Drawing())
    val drawing = _drawing.asStateFlow()

    fun add(points: List<Point>) {
        _drawing.value = _drawing.value.add(Stroke(points, 0, 8f))
    }

    fun clear() {
        _drawing.value = _drawing.value.clear()
    }

    fun undo() {
        _drawing.value = _drawing.value.undoOnce()
    }

    fun redo() {
        _drawing.value = _drawing.value.redoOnce()
    }
}
