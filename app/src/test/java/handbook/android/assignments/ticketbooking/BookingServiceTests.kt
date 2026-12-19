package handbook.android.assignments.ticketbooking

import handbook.android.assignments.ticketbooking.domain.*
import handbook.android.shared.domain.Product
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class BookingServiceTests {
    private val product = Product(1, "Test", 100)

    @Test
    fun bookingIsAtomicAndIdempotent() = runTest {
        val service = BookingService(10)
        val results =
            (1..100).map { async(Dispatchers.Default) { service.book("$it", 1) } }.awaitAll()
        assertEquals(10, results.count { it is BookingResult.Confirmed })
        val booked = service.snapshot().bookings.first()
        assertEquals(booked, service.book(booked.id, 1))
        assertEquals(0, service.snapshot().available)
    }
}
