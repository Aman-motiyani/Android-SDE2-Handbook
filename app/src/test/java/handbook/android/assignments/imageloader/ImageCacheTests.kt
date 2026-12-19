package handbook.android.assignments.imageloader

import handbook.android.assignments.imageloader.data.*
import handbook.android.shared.domain.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class ImageCacheTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun imageLruEvictsOldest() {
        val lru = ByteLru(4)
        lru.put("a", byteArrayOf(1, 2))
        lru.put("b", byteArrayOf(3, 4))
        lru.get("a")
        lru.put("c", byteArrayOf(5, 6))
        assertNull(lru.get("b"))
        assertNotNull(lru.get("a"))
    }
}
