package handbook.android.assignments.drawingcanvas.viewmodel

import androidx.lifecycle.ViewModel
import handbook.android.assignments.drawingcanvas.domain.Drawing
import handbook.android.assignments.drawingcanvas.domain.Point
import handbook.android.assignments.drawingcanvas.domain.Stroke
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
