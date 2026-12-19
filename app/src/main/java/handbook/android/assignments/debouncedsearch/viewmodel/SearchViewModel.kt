package handbook.android.assignments.debouncedsearch.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.assignments.apiintegration.ProductSource
import handbook.assignments.debouncedsearch.SearchState
import handbook.assignments.debouncedsearch.searchStates
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class SearchViewModel(private val saved: SavedStateHandle, source: ProductSource) : ViewModel() {
    val query = saved.getStateFlow("query", "")
    // FakeStore has no search endpoint: this adapter filters the remote list, not a true server
    // query.
    val state =
        searchStates(query, { term -> source.fetch().filter { it.title.contains(term, true) } })
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchState())

    fun query(value: String) {
        saved["query"] = value
    }
}
