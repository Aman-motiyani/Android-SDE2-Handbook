package handbook.android.assignments.apiintegration.domain

import handbook.android.assignments.apiintegration.data.ProductRepository
import handbook.android.shared.domain.ListState
import handbook.android.shared.domain.Product
import handbook.android.assignments.apiintegration.domain.Resource
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex

/** One active refresh, preserve prior data on failure. The caller owns the job. */
class ProductStore(private val repository: ProductRepository) {
    private val gate = Mutex()
    private val _state = MutableStateFlow(ListState<Product>(loading = true))
    val state = _state.asStateFlow()

    suspend fun refresh() {
        if (!gate.tryLock()) return
        try {
            repository.products().collect { result ->
                _state.value =
                    when (result) {
                        Resource.Loading -> _state.value.copy(loading = true, error = null)
                        is Resource.Success -> ListState(items = result.value)
                        is Resource.Error ->
                            _state.value.copy(loading = false, error = result.message)
                    }
            }
        } finally {
            _state.value = _state.value.copy(loading = false)
            gate.unlock()
        }
    }
}
