package handbook.assignments.a01_api_integration_and_ui_state_management.android

import androidx.room.*
import handbook.shared.Product
import java.math.BigDecimal
import java.math.RoundingMode
import retrofit2.http.GET

data class ProductDTO(
    val id: Int,
    val title: String,
    val price: BigDecimal,
    val category: String,
    val image: String,
) {
    fun domain() =
        Product(
            id,
            title,
            price.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact(),
            category,
            image,
        )
}

interface ProductApi {
    @GET("products") suspend fun products(): List<ProductDTO>
}
