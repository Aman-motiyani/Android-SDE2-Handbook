package handbook.android.assignments.offlinecatalog.domain

import handbook.android.shared.domain.Product
import kotlinx.coroutines.flow.*

interface ProductCache {
    fun observe(): Flow<List<Product>>

    /** Implement as a single database transaction. */
    suspend fun replace(products: List<Product>)
}
