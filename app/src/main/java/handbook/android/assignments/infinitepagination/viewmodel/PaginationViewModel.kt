package handbook.android.assignments.infinitepagination.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.infinitepagination.domain.Page
import handbook.android.assignments.infinitepagination.domain.Pager
import handbook.android.shared.domain.Product
import handbook.android.shared.id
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
