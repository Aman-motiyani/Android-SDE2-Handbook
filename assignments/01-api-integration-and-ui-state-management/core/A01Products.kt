package handbook.assignments.a01_api_integration_and_ui_state_management

import handbook.shared.ListState
import handbook.shared.Product
import handbook.shared.Resource
import handbook.shared.attempt
import handbook.shared.description
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex

fun interface ProductSource {
    suspend fun fetch(): List<Product>
}

class ProductRepository(private val source: ProductSource) {
    fun products(): Flow<Resource<List<Product>>> = flow {
        emit(Resource.Loading)
        val result = attempt { source.fetch() }
        emit(result.fold({ Resource.Success(it) }, { Resource.Error(it.description()) }))
    }
}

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
