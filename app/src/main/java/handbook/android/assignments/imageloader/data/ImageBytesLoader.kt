package handbook.android.assignments.imageloader.data

import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Byte-bounded access-order LRU. Values are immutable by convention; callers must not mutate. */
class ByteLru(private val maxBytes: Long) {
    init {
        require(maxBytes >= 0)
    }

    private val values = LinkedHashMap<String, ByteArray>(16, .75f, true)
    private var bytes = 0L

    @Synchronized fun get(key: String): ByteArray? = values[key]

    @Synchronized
    fun put(key: String, value: ByteArray) {
        values.remove(key)?.let { bytes -= it.size }
        if (value.size > maxBytes) return
        values[key] = value
        bytes += value.size
        while (bytes > maxBytes) {
            val first = values.entries.iterator()
            val entry = first.next()
            bytes -= entry.value.size
            first.remove()
        }
    }
}

interface DiskImages {
    suspend fun read(key: String): ByteArray?

    suspend fun write(key: String, bytes: ByteArray)
}

/** A loader-owned scope outlives an individual consumer. Last consumer cancels shared work. */
class ImageBytesLoader(
    private val scope: CoroutineScope,
    private val memory: ByteLru,
    private val disk: DiskImages,
    private val fetch: suspend (String) -> ByteArray,
) {
    private data class Flight(val result: Deferred<ByteArray>, var consumers: Int)

    private val lock = Mutex()
    private val flights = mutableMapOf<String, Flight>()

    suspend fun load(key: String): ByteArray {
        memory.get(key)?.let {
            return it
        }
        val flight =
            lock.withLock {
                memory.get(key)?.let {
                    return it
                }
                flights[key]?.also { it.consumers++ }
                    ?: Flight(
                            scope.async(start = CoroutineStart.LAZY) {
                                val data = disk.read(key) ?: fetch(key).also { disk.write(key, it) }
                                memory.put(key, data)
                                data
                            },
                            1,
                        )
                        .also {
                            flights[key] = it
                            it.result.start()
                        }
            }
        try {
            return flight.result.await()
        } finally {
            withContext(NonCancellable) {
                lock.withLock {
                    flight.consumers--
                    if (flight.consumers == 0 && flights[key] === flight) {
                        flights.remove(key)
                        flight.result.cancel()
                    }
                }
            }
        }
    }
}
