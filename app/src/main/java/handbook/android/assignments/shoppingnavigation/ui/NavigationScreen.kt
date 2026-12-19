package handbook.android.assignments.shoppingnavigation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import handbook.android.assignments.shoppingnavigation.domain.Destination
import handbook.android.assignments.shoppingnavigation.domain.route
import handbook.android.assignments.shoppingnavigation.viewmodel.NavigationViewModel
import handbook.android.shared.DemoColumn
import handbook.android.shared.id
import handbook.android.shared.money
import handbook.android.shared.shopping.CartState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// 12. Separate Compose navigation graph; shared cart VM scoped to the demo destination.
@Composable
fun NavigationScreen(vm: NavigationViewModel = viewModel()) {
    val nav = androidx.navigation.compose.rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        Row {
            TextButton(onClick = { nav.popBackStack() }) { Text("Back") }
            TextButton(onClick = { nav.navigate("cart") }) { Text("Cart") }
            TextButton(onClick = { nav.navigate("wishlist") }) { Text("Wishlist") }
        }
        ShoppingGraph(nav, vm, state)
    }
}

@Composable
private fun ShoppingGraph(nav: NavHostController, vm: NavigationViewModel, state: CartState) {
    NavHost(nav, startDestination = "products") {
        composable("products") {
            var query by rememberSaveable { mutableStateOf("") }
            DemoColumn {
                OutlinedTextField(query, { query = it }, label = { Text("Search products") })
                vm.products
                    .filter { it.title.contains(query, true) }
                    .forEach { p ->
                        TextButton(onClick = { nav.navigate(Destination.Details(p.id).route()) }) {
                            Text(p.title)
                        }
                    }
            }
        }
        composable(
            "product/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.IntType }),
        ) { entry ->
            val p = vm.products.find { it.id == entry.arguments?.getInt("productId") }
            DemoColumn {
                if (p == null) Text("Product missing")
                else {
                    Text(p.title)
                    Button(onClick = { vm.change(p, 1) }) { Text("Add to cart") }
                    TextButton(onClick = { vm.wish(p) }) { Text("Toggle wishlist") }
                }
            }
        }
        composable("cart") {
            DemoColumn {
                state.items.values.forEach { Text("${it.product.title} × ${it.quantity}") }
                Text("Total ${money(state.finalPrice)}")
            }
        }
        composable("wishlist") {
            DemoColumn {
                vm.products
                    .filter { it.id in state.wishlist }
                    .forEach { p ->
                        TextButton(onClick = { nav.navigate(Destination.Details(p.id).route()) }) {
                            Text(p.title)
                        }
                    }
            }
        }
    }
}
