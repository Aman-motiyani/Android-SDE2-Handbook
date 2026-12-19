package handbook.android.assignments.infinitepagination.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import handbook.android.assignments.infinitepagination.domain.ProductPageSource
import handbook.android.shared.domain.Product
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class ProductPagingSource(private val source: ProductPageSource) : PagingSource<Int, Product>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        // Prepend keys are exclusive end offsets; append/refresh keys are start offsets.
        // This handles a larger initial load without overlapping subsequent pages.
        val boundary = params.key ?: 0
        val offset =
            if (params is LoadParams.Prepend) (boundary - params.loadSize).coerceAtLeast(0)
            else boundary
        val limit = if (params is LoadParams.Prepend) boundary - offset else params.loadSize
        return try {
            val page = source.fetch(offset, limit)
            val nextOffset = offset + page.products.size
            LoadResult.Page(
                data = page.products,
                prevKey = offset.takeIf { it > 0 },
                nextKey = nextOffset.takeIf { page.products.isNotEmpty() && it < page.totalCount },
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: IOException) {
            LoadResult.Error(failure)
        } catch (failure: HttpException) {
            LoadResult.Error(failure)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? {
        val anchor = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchor) ?: return null
        // prevKey is this page's start offset. Refresh keeps the anchored page in view.
        return page.prevKey ?: 0
    }
}
