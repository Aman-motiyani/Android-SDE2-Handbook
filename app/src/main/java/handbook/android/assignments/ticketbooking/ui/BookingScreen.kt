package handbook.android.assignments.ticketbooking.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.ticketbooking.viewmodel.BookingViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun BookingScreen(vm: BookingViewModel = viewModel()) {
    val s by vm.snapshot.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp)) {
        Text("Remaining: ${s.available}")
        Text("Confirmed: ${s.bookings.size}")
        Button(onClick = vm::book) { Text("Launch 20 concurrent booking attempts") }
    }
}
