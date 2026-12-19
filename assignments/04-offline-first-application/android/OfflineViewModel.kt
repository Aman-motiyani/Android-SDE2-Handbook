package handbook.assignments.a04_offline_first_application.android

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.assignments.a04_offline_first_application.OfflineRepository
import handbook.shared.ListState
import handbook.shared.Product
import handbook.shared.description
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class OfflineViewModel(private val repo: OfflineRepository) : ViewModel() {
    val products =
        repo.products.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _status = MutableStateFlow(ListState<Product>())
    val status = _status.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (_status.value.loading) return
        _status.value = ListState(loading = true)
        viewModelScope.launch {
            try {
                _status.value = ListState(error = repo.refresh().exceptionOrNull()?.description())
            } finally {
                _status.value = _status.value.copy(loading = false)
            }
        }
    }
}
