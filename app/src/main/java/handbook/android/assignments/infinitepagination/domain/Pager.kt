package handbook.android.assignments.infinitepagination.domain

import handbook.android.shared.domain.Product
import handbook.android.shared.domain.attempt
import handbook.android.shared.domain.description
import kotlinx.coroutines.flow.*

data class Page(val products: List<Product>, val totalPages: Int)

data class PageState(
    val products: List<Product> = emptyList(),
    val next: Int = 1,
    val busy: Boolean = false,
    val end: Boolean = false,
    val error: String? = null,
)

/** Serializes state changes, not network IO. Generation invalidates pre-refresh results. */
class Pager(private val fetch: suspend (Int) -> Page) {
    private val lock = Any()
    private var generation = 0L
    private val _state = MutableStateFlow(PageState())
    val state = _state.asStateFlow()

    private data class Request(val generation: Long, val page: Int)

    suspend fun load(refresh: Boolean = false) {
        val request =
            synchronized(lock) {
                if (refresh) {
                    generation++
                    _state.value = PageState()
                }
                val current = _state.value
                if (current.busy || current.end) return
                _state.value = current.copy(busy = true, error = null)
                Request(generation, current.next)
            }
        var completed = false
        try {
            val result = attempt { fetch(request.page) }
            synchronized(lock) {
                if (generation != request.generation) return@synchronized
                val old = _state.value
                _state.value =
                    result.fold(
                        { page ->
                            PageState(
                                (old.products + page.products).distinctBy { it.id },
                                request.page + 1,
                                end = request.page >= page.totalPages,
                            )
                        },
                        { old.copy(busy = false, error = it.description()) },
                    )
                completed = true
            }
        } finally {
            synchronized(lock) {
                if (
                    !completed &&
                        generation == request.generation &&
                        _state.value.next == request.page
                )
                    _state.value = _state.value.copy(busy = false)
            }
        }
    }
}
