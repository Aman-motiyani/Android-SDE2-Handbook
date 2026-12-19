package handbook.assignments.a03_pagination_and_infinite_scrolling.android

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.shared.id
import handbook.assignments.a03_pagination_and_infinite_scrolling.Page
import handbook.assignments.a03_pagination_and_infinite_scrolling.Pager
import handbook.shared.Product
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class PaginationViewModel : ViewModel() {
    private val pager = Pager { page ->
        delay(350)
        Page(
            (1..15).map { n ->
                val id = (page - 1) * 15 + n
                Product(id, "Product $id", id * 100L)
            },
            5,
        )
    }
    val state = pager.state

    init {
        next()
    }

    fun next() {
        viewModelScope.launch { pager.load() }
    }

    fun refresh() {
        viewModelScope.launch { pager.load(refresh = true) }
    }
}
