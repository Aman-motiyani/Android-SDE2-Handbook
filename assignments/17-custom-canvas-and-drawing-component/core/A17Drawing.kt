package handbook.assignments.a17_custom_canvas_and_drawing_component

data class Point(val x: Float, val y: Float)

data class Stroke(val points: List<Point>, val color: Long, val width: Float)

/** Immutable committed strokes. In-progress stroke can be tracked separately by Compose. */
data class Drawing(
    val strokes: List<Stroke> = emptyList(),
    val undo: List<List<Stroke>> = emptyList(),
    val redo: List<List<Stroke>> = emptyList(),
) {
    private fun commit(next: List<Stroke>): Drawing =
        if (next == strokes) this
        else Drawing(next, (undo + listOf(strokes)).takeLast(50), emptyList())

    fun add(stroke: Stroke) =
        if (stroke.points.isEmpty() || stroke.width <= 0f) this
        else commit(strokes + stroke.copy(points = stroke.points.toList()))

    fun erase(index: Int) = commit(strokes.filterIndexed { i, _ -> i != index })

    fun clear() = commit(emptyList())

    fun undoOnce() =
        if (undo.isEmpty()) this else Drawing(undo.last(), undo.dropLast(1), redo + listOf(strokes))

    fun redoOnce() =
        if (redo.isEmpty()) this
        else Drawing(redo.last(), (undo + listOf(strokes)).takeLast(50), redo.dropLast(1))
}
