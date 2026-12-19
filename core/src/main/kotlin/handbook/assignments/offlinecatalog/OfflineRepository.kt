package handbook.assignments.offlinecatalog

import handbook.assignments.apiintegration.ProductSource
import handbook.shared.Product
import handbook.shared.attempt
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface ProductCache {
    fun observe(): Flow<List<Product>>

    /** Implement as a single database transaction. */
    suspend fun replace(products: List<Product>)
}

class OfflineRepository(private val remote: ProductSource, private val cache: ProductCache) {
    private val refreshLock = Mutex()
    val products = cache.observe()

    // Serialized refreshes prevent older responses overwriting newer ones in this process.
    suspend fun refresh(): Result<Unit> =
        refreshLock.withLock { attempt { cache.replace(remote.fetch()) } }
}
