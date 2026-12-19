package handbook.assignments.a12_multi_screen_application_and_navigation

/** Pass stable IDs, not whole mutable objects. Keep actual back stack in Navigation Compose. */
sealed interface Destination {
    data object Products : Destination

    data object Search : Destination

    data object Wishlist : Destination

    data object Cart : Destination

    data class Details(val productId: Int) : Destination {
        init {
            require(productId > 0)
        }
    }
}

fun Destination.route(): String =
    when (this) {
        Destination.Products -> "products"
        Destination.Search -> "search"
        Destination.Wishlist -> "wishlist"
        Destination.Cart -> "cart"
        is Destination.Details -> "product/$productId"
    }

fun parseProductId(value: String?): Int? = value?.toIntOrNull()?.takeIf { it > 0 }
