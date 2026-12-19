package handbook.android.assignments.drawingcanvas

import handbook.android.assignments.drawingcanvas.domain.*
import handbook.android.shared.domain.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class DrawingTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun undoThenEditClearsRedo() {
        val stroke = Stroke(listOf(Point(1f, 2f)), 0, 1f)
        val drawing = Drawing().add(stroke).undoOnce().add(stroke)
        assertTrue(drawing.redo.isEmpty())
    }
}
