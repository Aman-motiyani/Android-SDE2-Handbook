package handbook.android.di

import android.content.Context
import androidx.room.*
import handbook.assignments.a01_api_integration_and_ui_state_management.ProductSource
import handbook.assignments.a01_api_integration_and_ui_state_management.android.ProductApi
import handbook.assignments.a04_offline_first_application.OfflineRepository
import handbook.assignments.a04_offline_first_application.android.HandbookDb
import handbook.assignments.a04_offline_first_application.android.RoomProductCache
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
