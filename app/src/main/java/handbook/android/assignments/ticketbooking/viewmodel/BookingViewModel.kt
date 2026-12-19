package handbook.android.assignments.ticketbooking.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.ticketbooking.domain.BookingService
import handbook.android.assignments.ticketbooking.domain.InventorySnapshot
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class BookingViewModel : ViewModel() {
    private val service = BookingService(10)
    private val _snapshot = MutableStateFlow(InventorySnapshot(10, emptyList()))
    val snapshot = _snapshot.asStateFlow()
    private var job: Job? = null

    fun book() {
        if (job?.isActive == true) return
        job =
            viewModelScope.launch {
                coroutineScope {
                    repeat(20) {
                        launch(Dispatchers.Default) {
                            service.book(UUID.randomUUID().toString(), 1)
                        }
                    }
                }
                _snapshot.value = service.snapshot()
            }
    }
}
