package handbook.android.assignments.infinitepagination.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import handbook.android.assignments.infinitepagination.domain.ProductPageSource
import handbook.android.shared.domain.Product
import kotlinx.coroutines.flow.Flow

class PaginationRepository(private val source: ProductPageSource) {
    fun products(): Flow<PagingData<Product>> =
        Pager(
                config =
                    PagingConfig(
                        pageSize = 20,
                        initialLoadSize = 40,
                        prefetchDistance = 5,
                        enablePlaceholders = false,
                        maxSize = 120,
                    ),
                pagingSourceFactory = { ProductPagingSource(source) },
            )
            .flow
}
