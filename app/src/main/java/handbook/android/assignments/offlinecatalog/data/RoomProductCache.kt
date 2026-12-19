package handbook.android.assignments.offlinecatalog.data

import androidx.room.*
import handbook.android.assignments.offlinecatalog.domain.ProductCache
import handbook.android.shared.domain.Product
import kotlinx.coroutines.flow.map

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val priceCents: Long,
    val category: String,
    val image: String,
) {
    fun domain() = Product(id, title, priceCents, category, image)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id")
    fun observe(): kotlinx.coroutines.flow.Flow<List<ProductEntity>>

    @Query("DELETE FROM products") suspend fun clear()

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(rows: List<ProductEntity>)
}

@Database(entities = [ProductEntity::class], version = 1, exportSchema = false)
abstract class HandbookDb : RoomDatabase() {
    abstract fun products(): ProductDao
}

class RoomProductCache(private val db: HandbookDb) : ProductCache {
    override fun observe() = db.products().observe().map { rows -> rows.map { it.domain() } }

    override suspend fun replace(products: List<Product>) =
        db.withTransaction {
            db.products().clear()
            db.products()
                .insert(
                    products.map {
                        ProductEntity(it.id, it.title, it.priceCents, it.category, it.image)
                    }
                )
        }
}
