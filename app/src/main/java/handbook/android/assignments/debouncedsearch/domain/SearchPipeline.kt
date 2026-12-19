package handbook.android.assignments.debouncedsearch.domain

import handbook.android.shared.domain.ListState
import handbook.android.shared.domain.Product
import handbook.android.shared.domain.attempt
import handbook.android.shared.domain.description
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class SearchState(val query: String = "", val result: ListState<Product> = ListState())

/** Debounce inside flatMapLatest: a new query cancels immediately, not 400ms later. */
@OptIn(ExperimentalCoroutinesApi::class)
fun searchStates(
    queries: Flow<String>,
    search: suspend (String) -> List<Product>,
    waitMs: Long = 400,
): Flow<SearchState> =
    queries
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            flow {
                if (query.isBlank()) {
                    emit(SearchState())
                    return@flow
                }
                emit(SearchState(query, ListState(loading = true)))
                delay(waitMs)
                val result = attempt { search(query) }
                emit(
                    SearchState(
                        query,
                        result.fold(
                            { ListState(items = it) },
                            { ListState(error = it.description()) },
                        ),
                    )
                )
            }
        }
        .buffer(0)
