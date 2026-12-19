package handbook.android.launcher

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import handbook.android.assignments.analyticssdk.ui.AnalyticsScreen
import handbook.android.assignments.apiaggregator.ui.AggregationScreen
import handbook.android.assignments.apiintegration.ui.ProductsScreen
import handbook.android.assignments.chat.ui.ChatScreen
import handbook.android.assignments.debouncedsearch.ui.SearchScreen
import handbook.android.assignments.downloadmanager.ui.DownloadScreen
import handbook.android.assignments.drawingcanvas.ui.DrawingScreen
import handbook.android.assignments.imageloader.ui.ImageLoaderScreen
import handbook.android.assignments.infinitepagination.ui.PaginationScreen
import handbook.android.assignments.locationtracking.ui.LocationScreen
import handbook.android.assignments.musicplayer.ui.MusicScreen
import handbook.android.assignments.notes.ui.NotesScreen
import handbook.android.assignments.notifications.ui.RemindersScreen
import handbook.android.assignments.offlinecatalog.ui.OfflineScreen
import handbook.android.assignments.realtimedashboard.ui.RealtimeScreen
import handbook.android.assignments.shoppingcart.ui.CartScreen
import handbook.android.assignments.shoppingnavigation.ui.NavigationScreen
import handbook.android.assignments.stopwatch.ui.StopwatchScreen
import handbook.android.assignments.ticketbooking.ui.BookingScreen
import handbook.android.assignments.uploadmanager.ui.UploadScreen
import handbook.android.di.ApplicationContainer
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
    val featureRoutes =
        listOf(
            "apiintegration",
            "debouncedsearch",
            "infinitepagination",
            "offlinecatalog",
            "imageloader",
            "ticketbooking",
            "chat",
            "downloadmanager",
            "shoppingcart",
            "notes",
            "analyticssdk",
            "shoppingnavigation",
            "stopwatch",
            "musicplayer",
            "locationtracking",
            "uploadmanager",
            "drawingcanvas",
            "apiaggregator",
            "notifications",
            "realtimedashboard",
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
                        TextButton(
                            onClick = { nav.navigate("assignments/${featureRoutes[index]}") }
                        ) {
                            Text(routes[index])
                        }
                    }
                }
            }
            composable("assignments/apiintegration") { ProductsScreen(deps.source) }
            composable("assignments/debouncedsearch") { SearchScreen(deps.source) }
            composable("assignments/infinitepagination") { PaginationScreen(deps.pagination) }
            composable("assignments/offlinecatalog") { OfflineScreen(deps.offline) }
            composable("assignments/imageloader") { ImageLoaderScreen() }
            composable("assignments/ticketbooking") { BookingScreen() }
            composable("assignments/chat") { ChatScreen() }
            composable("assignments/downloadmanager") { DownloadScreen() }
            composable("assignments/shoppingcart") { CartScreen() }
            composable("assignments/notes") { NotesScreen() }
            composable("assignments/analyticssdk") { AnalyticsScreen() }
            composable("assignments/shoppingnavigation") { NavigationScreen() }
            composable("assignments/stopwatch") { StopwatchScreen() }
            composable("assignments/musicplayer") { MusicScreen() }
            composable("assignments/locationtracking") { LocationScreen() }
            composable("assignments/uploadmanager") { UploadScreen() }
            composable("assignments/drawingcanvas") { DrawingScreen() }
            composable("assignments/apiaggregator") { AggregationScreen() }
            composable("assignments/notifications") { RemindersScreen() }
            composable("assignments/realtimedashboard") { RealtimeScreen() }
        }
    }
}
