package handbook.android.assignments.infinitepagination.domain

import handbook.android.shared.domain.Product

/** A stable, uniquely identified product snapshot, addressed by zero-based offset. */
data class ProductPage(val products: List<Product>, val totalCount: Int)

fun interface ProductPageSource {
    suspend fun fetch(offset: Int, limit: Int): ProductPage
}
