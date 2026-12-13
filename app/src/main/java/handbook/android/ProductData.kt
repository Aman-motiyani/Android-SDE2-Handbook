package handbook.android

import android.content.Context
import androidx.room.*
import handbook.*
import kotlinx.coroutines.flow.map
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.math.BigDecimal
import java.math.RoundingMode

data class ProductDTO(val id: Int, val title: String, val price: BigDecimal, val category: String, val image: String) {
    fun domain() = Product(id, title, price.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact(), category, image)
}
interface ProductApi { @GET("products") suspend fun products(): List<ProductDTO> }
@Entity(tableName = "products")
data class ProductEntity(@PrimaryKey val id: Int, val title: String, val priceCents: Long, val category: String, val image: String) {
    fun domain() = Product(id, title, priceCents, category, image)
}
@Dao interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id") fun observe(): kotlinx.coroutines.flow.Flow<List<ProductEntity>>
    @Query("DELETE FROM products") suspend fun clear()
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(rows: List<ProductEntity>)
}
@Database(entities = [ProductEntity::class], version = 1, exportSchema = false)
abstract class HandbookDb : RoomDatabase() { abstract fun products(): ProductDao }
class RoomProductCache(private val db: HandbookDb): ProductCache {
    override fun observe() = db.products().observe().map { rows -> rows.map { it.domain() } }
    override suspend fun replace(products: List<Product>) = db.withTransaction {
        db.products().clear(); db.products().insert(products.map { ProductEntity(it.id,it.title,it.priceCents,it.category,it.image) })
    }
}
class Dependencies(context: Context) {
    private val api = Retrofit.Builder().baseUrl("https://fakestoreapi.com/").addConverterFactory(GsonConverterFactory.create()).build().create(ProductApi::class.java)
    val source = ProductSource { api.products().map { it.domain() } }
    val db = Room.databaseBuilder(context.applicationContext, HandbookDb::class.java, "handbook.db").build()
    val offline = OfflineRepository(source, RoomProductCache(db))
    companion object {
        @Volatile private var instance: Dependencies? = null
        fun get(context: Context) = instance ?: synchronized(this) { instance ?: Dependencies(context.applicationContext).also { instance = it } }
    }
}
