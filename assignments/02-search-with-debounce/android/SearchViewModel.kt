package handbook.assignments.a02_search_with_debounce.android

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.assignments.a01_api_integration_and_ui_state_management.ProductSource
import handbook.assignments.a02_search_with_debounce.SearchState
import handbook.assignments.a02_search_with_debounce.searchStates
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
