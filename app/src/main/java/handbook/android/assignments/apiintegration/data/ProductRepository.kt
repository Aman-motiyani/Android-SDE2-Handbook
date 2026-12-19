package handbook.android.assignments.apiintegration.data

import handbook.android.shared.domain.Product
import handbook.android.shared.domain.ProductSource
import handbook.android.assignments.apiintegration.domain.Resource
import handbook.android.shared.domain.attempt
import handbook.android.shared.domain.description
import kotlinx.coroutines.flow.*

class ProductRepository(private val source: ProductSource) {
    fun products(): Flow<Resource<List<Product>>> = flow {
        emit(Resource.Loading)
        val result = attempt { source.fetch() }
        emit(result.fold({ Resource.Success(it) }, { Resource.Error(it.description()) }))
    }
}
