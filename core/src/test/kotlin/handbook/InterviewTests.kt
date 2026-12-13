package handbook

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class InterviewTests {
    private val product = Product(1, "Test", 100)
    @Test fun refreshRetainsDataOnError() = runTest {
        var fail = false; val store = ProductStore(ProductRepository { if (fail) error("network") else listOf(product) })
        store.refresh(); fail = true; store.refresh()
        assertEquals(listOf(product), store.state.value.items); assertNotNull(store.state.value.error); assertFalse(store.state.value.loading)
    }
    @Test fun duplicateRefreshSkipped() = runTest {
        var calls = 0; val store = ProductStore(ProductRepository { calls++; delay(500); listOf(product) })
        val first = launch { store.refresh() }; runCurrent(); store.refresh(); first.join(); assertEquals(1, calls)
    }
    @Test fun searchCancelsPreviousImmediately() = runTest {
        val queries = MutableStateFlow(""); val started = mutableListOf<String>(); val completed = mutableListOf<String>()
        val job = launch { searchStates(queries, { q -> started.add(q); delay(1000); completed.add(q); listOf(product.copy(title = q)) }).collect() }
        runCurrent(); queries.value = "first"; advanceTimeBy(400); runCurrent(); assertEquals(listOf("first"), started)
        queries.value = "second"; advanceTimeBy(1401); runCurrent(); assertEquals(listOf("second"), completed); job.cancel()
    }
    @Test fun refreshRejectsStalePage() = runTest {
        var count = 0; val pager = Pager { count++; if (count == 1) { delay(500); Page(listOf(product), 2) } else Page(listOf(product.copy(id = 2)), 1) }
        val stale = launch { pager.load() }; runCurrent(); pager.load(refresh = true); stale.join(); assertEquals(listOf(2), pager.state.value.products.map { it.id })
    }
    @Test fun bookingIsAtomicAndIdempotent() = runTest {
        val service = BookingService(10); val results = (1..100).map { async(Dispatchers.Default) { service.book("$it", 1) } }.awaitAll()
        assertEquals(10, results.count { it is BookingResult.Confirmed }); val booked = service.snapshot().bookings.first(); assertEquals(booked, service.book(booked.id, 1)); assertEquals(0, service.snapshot().available)
    }
    @Test fun cartUpdatesAreSerialized() = runTest {
        val cart = CartStore(CartState(), object : CartPersistence { override suspend fun save(state: CartState) { delay(1) } }); (1..25).map { launch { cart.change(product, 1) } }.joinAll(); assertEquals(25, cart.state.value.items[1]?.quantity); assertEquals(2500L, cart.state.value.finalPrice)
    }
    @Test fun stopwatchDoesNotCountPausedTime() { var now = 1L; val timer = Stopwatch { now }; timer.start(); now = 101; timer.pause(); now = 1000; timer.start(); now = 1050; assertEquals(150L, timer.elapsed()) }
    @Test fun dashboardContainsPartialFailure() = runTest { val result = dashboard(mapOf("a" to { "good" }, "b" to { error("bad") })).toList(); assertTrue(result.any { it.second == Section.Data("good") }); assertTrue(result.any { it.second is Section.Error }) }
    @Test fun imageLruEvictsOldest() { val lru = ByteLru(4); lru.put("a", byteArrayOf(1,2)); lru.put("b", byteArrayOf(3,4)); lru.get("a"); lru.put("c", byteArrayOf(5,6)); assertNull(lru.get("b")); assertNotNull(lru.get("a")) }
    @Test fun undoThenEditClearsRedo() { val stroke = Stroke(listOf(Point(1f,2f)),0,1f); val drawing = Drawing().add(stroke).undoOnce().add(stroke); assertTrue(drawing.redo.isEmpty()) }
}
