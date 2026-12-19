package handbook.assignments.a06_concurrent_ticket_booking

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface BookingResult {
    data class Confirmed(val id: String, val count: Int) : BookingResult

    data object SoldOut : BookingResult

    data object Invalid : BookingResult

    data object ConflictingId : BookingResult
}

data class InventorySnapshot(val available: Int, val bookings: List<BookingResult.Confirmed>)

class BookingService(initial: Int) {
    init {
        require(initial >= 0)
    }

    private val mutex = Mutex()
    private var available = initial
    private val booked = linkedMapOf<String, BookingResult.Confirmed>()

    suspend fun book(id: String, count: Int): BookingResult =
        mutex.withLock {
            if (id.isBlank() || count <= 0) return@withLock BookingResult.Invalid
            booked[id]?.let {
                return@withLock if (it.count == count) it else BookingResult.ConflictingId
            }
            if (available < count) return@withLock BookingResult.SoldOut
            // Commit has no suspension point. A cancelled caller may need to query by id.
            available -= count
            BookingResult.Confirmed(id, count).also { booked[id] = it }
        }

    suspend fun snapshot() = mutex.withLock { InventorySnapshot(available, booked.values.toList()) }
}
