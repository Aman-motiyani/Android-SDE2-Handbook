package handbook.android.assignments.offlinecatalog.data

import handbook.android.assignments.offlinecatalog.domain.*
import handbook.android.shared.domain.ProductSource
import handbook.android.shared.domain.attempt
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class OfflineRepository(private val remote: ProductSource, private val cache: ProductCache) {
    private val refreshLock = Mutex()
    val products = cache.observe()

    // Serialized refreshes prevent older responses overwriting newer ones in this process.
    suspend fun refresh(): Result<Unit> =
        refreshLock.withLock { attempt { cache.replace(remote.fetch()) } }
}
