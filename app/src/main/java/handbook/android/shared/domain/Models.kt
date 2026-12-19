package handbook.android.shared.domain

import kotlinx.coroutines.CancellationException

data class Product(
    val id: Int,
    val title: String,
    val priceCents: Long,
    val category: String = "",
    val image: String = "",
) {
    init {
        require(priceCents >= 0)
    }
}

data class ListState<T>(
    val items: List<T> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

suspend fun <T> attempt(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

fun Throwable.description() = message ?: javaClass.simpleName
