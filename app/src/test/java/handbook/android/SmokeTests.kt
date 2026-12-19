package handbook.android

import androidx.paging.PagingSource
import handbook.android.assignments.analyticssdk.data.*
import handbook.android.assignments.analyticssdk.domain.*
import handbook.android.assignments.apiaggregator.domain.*
import handbook.android.assignments.apiintegration.data.*
import handbook.android.assignments.apiintegration.domain.*
import handbook.android.assignments.chat.data.*
import handbook.android.assignments.chat.domain.*
import handbook.android.assignments.debouncedsearch.domain.*
import handbook.android.assignments.drawingcanvas.domain.*
import handbook.android.assignments.imageloader.data.*
import handbook.android.assignments.infinitepagination.data.ProductPagingSource
import handbook.android.assignments.infinitepagination.domain.*
import handbook.android.assignments.locationtracking.domain.*
import handbook.android.assignments.musicplayer.domain.*
import handbook.android.assignments.notes.data.*
import handbook.android.assignments.notes.domain.*
import handbook.android.assignments.notifications.data.*
import handbook.android.assignments.notifications.domain.*
import handbook.android.assignments.offlinecatalog.data.*
import handbook.android.assignments.offlinecatalog.domain.*
import handbook.android.assignments.realtimedashboard.domain.*
import handbook.android.assignments.shoppingnavigation.domain.*
import handbook.android.assignments.stopwatch.domain.*
import handbook.android.assignments.ticketbooking.domain.*
import handbook.android.assignments.uploadmanager.domain.*
import handbook.android.shared.domain.*
import handbook.android.shared.shopping.*
import handbook.android.shared.transfers.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Test

class SmokeTests {
    @Test
    fun allAssignments() = runBlocking {
        val p = Product(1, "Test", 100)
        val store = ProductStore(ProductRepository { listOf(p) })
        store.refresh()
        check(store.state.value.items == listOf(p))
        val states = searchStates(flowOf("old", "new"), { listOf(p.copy(title = it)) }, 5).toList()
        check(states.last().result.items.single().title == "new")
        val paging = ProductPagingSource { _, _ -> ProductPage(listOf(p), 1) }
        val page = paging.load(PagingSource.LoadParams.Refresh(null, 20, false))
        check(
            page is PagingSource.LoadResult.Page && page.data == listOf(p) && page.nextKey == null
        )
        val cache = MutableStateFlow(listOf(p))
        val offline =
            OfflineRepository(
                { error("offline") },
                object : ProductCache {
                    override fun observe() = cache

                    override suspend fun replace(products: List<Product>) {
                        cache.value = products
                    }
                },
            )
        check(offline.refresh().isFailure && cache.value == listOf(p))
        val lru = ByteLru(3)
        lru.put("a", byteArrayOf(1, 2))
        lru.put("b", byteArrayOf(3, 4))
        check(lru.get("a") == null)
        val bookings = BookingService(20)
        val outcomes = coroutineScope {
            (1..100).map { async(Dispatchers.Default) { bookings.book("$it", 1) } }.awaitAll()
        }
        check(outcomes.count { it is BookingResult.Confirmed } == 20)
        check(bookings.snapshot().available == 0)
        val cart = CartStore(CartState(), CartPersistenceFake())
        cart.change(p, 2)
        cart.coupon("SAVE10")
        check(cart.state.value.finalPrice == 180L)
        var now = 10L
        val watch = Stopwatch { now }
        watch.start()
        now = 100L
        watch.pause()
        now = 1000
        check(watch.elapsed() == 90L)
        val stroke = Stroke(listOf(Point(1f, 2f)), 0, 2f)
        val drawing = Drawing().add(stroke).clear().undoOnce()
        check(drawing.strokes == listOf(stroke))
        check(drawing.redoOnce().strokes.isEmpty())
        val dashboard = dashboard(mapOf("ok" to { "good" }, "bad" to { error("fail") })).toList()
        check(
            dashboard.any { it.second is Section.Data } &&
                dashboard.any { it.second is Section.Error }
        )
        check(parseProductId("-1") == null && Destination.Details(1).route() == "product/1")
        check(Progress(5, 10).fraction == 0.5 && Progress(5, null).fraction == null)
        check(playerState(null, false, 20, 10).position == 10L)
        val messages = MutableStateFlow<Map<String, Message>>(emptyMap())
        val chat =
            ChatRepository(
                object : MessageStore {
                    override fun observe() = messages.map { it.values.toList() }

                    override suspend fun get(id: String) = messages.value[id]

                    override suspend fun upsert(message: Message) {
                        messages.value = messages.value + (message.clientId to message)
                    }
                }
            ) {
                "server-id"
            }
        chat.send(Message("m", "hello", 1L, Delivery.SENDING))
        check(messages.value.getValue("m").delivery == Delivery.SENT)
        chat.receive(Message("m", "hello", 1L, Delivery.SENT, "server-id"))
        check(messages.value.size == 1)
        val transfers = TransferManager(this, 2) { _, progress -> progress(100, 100) }
        transfers.start("file")
        withTimeout(1000) {
            transfers.states.first { it["file"]?.status == TransferStatus.COMPLETED }
        }
        check(transfers.states.value.getValue("file").bytes == 100L)
        val notes = MutableStateFlow<Map<String, Note>>(emptyMap())
        val noteRepo =
            NotesRepository(
                object : NotesStore {
                    override fun observe() = notes.map { it.values.toList() }

                    override suspend fun upsert(note: Note) {
                        notes.value = notes.value + (note.id to note)
                    }

                    override suspend fun delete(id: String) {
                        notes.value = notes.value - id
                    }

                    override suspend fun insertIfAbsent(note: Note): Boolean {
                        if (note.id in notes.value) return false
                        upsert(note)
                        return true
                    }
                }
            )
        val n = Note("n", "Test", "Body", 0, 0)
        noteRepo.save(n)
        noteRepo.delete(n)
        check(noteRepo.undo(n) && !noteRepo.undo(n))
        check(noteRepo.search(flowOf("test"), flowOf(true)).first() == listOf(n))
        val events = mutableListOf<Event>()
        val analytics =
            AnalyticsClient(
                object : EventQueue {
                    override suspend fun insert(event: Event) {
                        events.add(event)
                    }

                    override suspend fun oldest(limit: Int) = events.take(limit)

                    override suspend fun delete(ids: Set<String>) {
                        events.removeAll { it.id in ids }
                    }
                },
                { batch -> setOf(batch.first().id) },
                2,
            )
        analytics.logEvent(Event("a", "click", emptyMap(), 1))
        analytics.logEvent(Event("b", "view", emptyMap(), 2))
        check(analytics.flush().getOrThrow() == 1 && events.single().id == "b")
        val valid = LocationPoint(10.0, 20.0, 1, 5f)
        check(
            filteredLocations(flowOf(valid, valid, valid.copy(accuracyMeters = 99f))).toList() ==
                listOf(valid)
        )
        val reminders = mutableMapOf<Int, Reminder>()
        val scheduled = mutableSetOf<Int>()
        val reminderRepo =
            ReminderRepository(
                object : ReminderStore {
                    override suspend fun enabled() = reminders.values.filter { it.enabled }

                    override suspend fun upsert(reminder: Reminder) {
                        reminders[reminder.id] = reminder
                    }

                    override suspend fun delete(id: Int) {
                        reminders.remove(id)
                    }
                },
                object : ReminderScheduler {
                    override fun schedule(reminder: Reminder) {
                        scheduled.add(reminder.id)
                    }

                    override fun cancel(id: Int) {
                        scheduled.remove(id)
                    }
                },
            )
        reminderRepo.save(Reminder(1, "test", 100))
        check(1 in scheduled)
        reminderRepo.delete(1)
        check(scheduled.isEmpty() && reminders.isEmpty())
        val metrics =
            liveMetrics(listOf(flowOf(Metric("cpu", 2.0, 2), Metric("cpu", 1.0, 1))), flowOf(false))
                .toList()
        check(metrics.last().getValue("cpu").value == 2.0)
        println("PASS: 20 smoke scenarios; one per assignment (JVM logic only)")
    }

    class CartPersistenceFake : CartPersistence {
        override suspend fun save(state: CartState) {}
    }
}
