package handbook.android.assignments.shoppingcart.ui

import handbook.android.assignments.shoppingcart.viewmodel.CartViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.shared.DemoColumn
import handbook.android.shared.id
import handbook.android.shared.money
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun CartScreen(vm: CartViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    DemoColumn {
        Text("Cart and wishlist (in-memory demo)")
        vm.products.forEach { p ->
            Text("${p.title}: ${money(p.priceCents)}")
            Row {
                TextButton(onClick = { vm.change(p, -1) }) { Text("−") }
                Text("${state.items[p.id]?.quantity ?: 0}", Modifier.padding(12.dp))
                TextButton(onClick = { vm.change(p, 1) }) { Text("+") }
                TextButton(onClick = { vm.wish(p) }) {
                    Text(if (p.id in state.wishlist) "Unwish" else "Wish")
                }
            }
        }
        Text("Subtotal ${money(state.subtotal)} · Discount ${money(state.discount)}")
        Text("Total ${money(state.finalPrice)}")
        Row {
            Checkbox(state.coupon != null, { vm.coupon(it) })
            Text("SAVE10", Modifier.padding(12.dp))
        }
    }
}
