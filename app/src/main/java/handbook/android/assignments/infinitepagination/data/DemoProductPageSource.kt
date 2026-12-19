package handbook.android.assignments.infinitepagination.data

import handbook.android.assignments.infinitepagination.domain.ProductPage
import handbook.android.assignments.infinitepagination.domain.ProductPageSource
import handbook.android.shared.domain.Product
import kotlinx.coroutines.delay

/** Deterministic demo adapter. Replace this binding with a real paginated API adapter. */
class DemoProductPageSource : ProductPageSource {
    override suspend fun fetch(offset: Int, limit: Int): ProductPage {
        require(offset >= 0 && limit > 0)
        delay(350)
        val total = 150
        val end = (offset.toLong() + limit).coerceAtMost(total.toLong()).toInt()
        return ProductPage(
            (offset until end).map { index ->
                val id = index + 1
                Product(id, "Product $id", id * 100L)
            },
            total,
        )
    }
}
