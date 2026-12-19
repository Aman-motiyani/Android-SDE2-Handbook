package handbook.android.shared.domain

/** Product fetching contract reused by API, search, and offline catalog. */
fun interface ProductSource {
    suspend fun fetch(): List<Product>
}
