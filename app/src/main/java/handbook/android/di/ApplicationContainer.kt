package handbook.android.di

import android.content.Context
import androidx.room.*
import handbook.android.assignments.apiintegration.data.ProductApi
import handbook.android.assignments.infinitepagination.data.DemoProductPageSource
import handbook.android.assignments.infinitepagination.data.PaginationRepository
import handbook.android.assignments.offlinecatalog.data.HandbookDb
import handbook.android.assignments.offlinecatalog.data.OfflineRepository
import handbook.android.assignments.offlinecatalog.data.RoomProductCache
import handbook.android.shared.domain.ProductSource
import kotlinx.coroutines.flow.map
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApplicationContainer(context: Context) {
    private val api =
        Retrofit.Builder()
            .baseUrl("https://fakestoreapi.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductApi::class.java)
    val pagination = PaginationRepository(DemoProductPageSource())
    val source = ProductSource { api.products().map { it.domain() } }
    val db =
        Room.databaseBuilder(context.applicationContext, HandbookDb::class.java, "handbook.db")
            .build()
    val offline = OfflineRepository(source, RoomProductCache(db))

    companion object {
        @Volatile private var instance: ApplicationContainer? = null

        fun get(context: Context) =
            instance
                ?: synchronized(this) {
                    instance
                        ?: ApplicationContainer(context.applicationContext).also { instance = it }
                }
    }
}
