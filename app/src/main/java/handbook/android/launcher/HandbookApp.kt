package handbook.android.launcher

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import handbook.android.di.ApplicationContainer
import handbook.assignments.a01_api_integration_and_ui_state_management.android.ProductsScreen
import handbook.assignments.a02_search_with_debounce.android.SearchScreen
import handbook.assignments.a03_pagination_and_infinite_scrolling.android.PaginationScreen
import handbook.assignments.a04_offline_first_application.android.OfflineScreen
import handbook.assignments.a05_custom_image_loader.android.ImageLoaderScreen
import handbook.assignments.a06_concurrent_ticket_booking.android.BookingScreen
import handbook.assignments.a07_chat_application.android.ChatScreen
import handbook.assignments.a08_download_manager.android.DownloadScreen
import handbook.assignments.a09_shopping_cart_and_wishlist.android.CartScreen
import handbook.assignments.a10_notes_application.android.NotesScreen
import handbook.assignments.a11_event_logger_and_analytics_sdk.android.AnalyticsScreen
import handbook.assignments.a12_multi_screen_application_and_navigation.android.NavigationScreen
import handbook.assignments.a13_timer_and_stopwatch.android.StopwatchScreen
import handbook.assignments.a14_music_player.android.MusicScreen
import handbook.assignments.a15_location_tracking.android.LocationScreen
import handbook.assignments.a16_file_upload_manager.android.UploadScreen
import handbook.assignments.a17_custom_canvas_and_drawing_component.android.DrawingScreen
import handbook.assignments.a18_multi_source_api_aggregator.android.AggregationScreen
import handbook.assignments.a19_notification_system.android.RemindersScreen
import handbook.assignments.a20_real_time_dashboard.android.RealtimeScreen
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandbookApp(deps: ApplicationContainer) {
    val nav = rememberNavController()
    val routes =
        listOf(
            "API Integration",
            "Search with Debounce",
            "Pagination",
            "Offline First",
            "Custom Image Loader",
            "Booking",
            "Chat",
            "Download Manager",
            "Cart / Wishlist",
            "Notes",
            "Analytics SDK",
            "Multi-screen Navigation",
            "Stopwatch",
            "Music Player",
            "Location Tracking",
            "File Upload Manager",
            "Drawing",
            "API Aggregation",
            "Notification System",
            "Real-time Dashboard",
        )
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Android SDE-2 Handbook") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } },
            )
        }
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                LazyColumn {
                    items(routes.indices.toList()) { index ->
                        TextButton(onClick = { nav.navigate("demo/$index") }) {
                            Text("${index + 1}. ${routes[index]}")
                        }
                    }
                }
            }
            composable("demo/0") { ProductsScreen(deps.source) }
            composable("demo/1") { SearchScreen(deps.source) }
            composable("demo/2") { PaginationScreen() }
            composable("demo/3") { OfflineScreen(deps.offline) }
            composable("demo/4") { ImageLoaderScreen() }
            composable("demo/5") { BookingScreen() }
            composable("demo/6") { ChatScreen() }
            composable("demo/7") { DownloadScreen() }
            composable("demo/8") { CartScreen() }
            composable("demo/9") { NotesScreen() }
            composable("demo/10") { AnalyticsScreen() }
            composable("demo/11") { NavigationScreen() }
            composable("demo/12") { StopwatchScreen() }
            composable("demo/13") { MusicScreen() }
            composable("demo/14") { LocationScreen() }
            composable("demo/15") { UploadScreen() }
            composable("demo/16") { DrawingScreen() }
            composable("demo/17") { AggregationScreen() }
            composable("demo/18") { RemindersScreen() }
            composable("demo/19") { RealtimeScreen() }
        }
    }
}
