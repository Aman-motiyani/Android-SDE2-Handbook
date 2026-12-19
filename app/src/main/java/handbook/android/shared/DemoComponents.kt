package handbook.android.shared

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import handbook.android.shared.domain.Product
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun DemoColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

fun id() = UUID.randomUUID().toString()

fun demoProducts() = (1..4).map { Product(it, "Product $it", it * 499L) }

fun money(cents: Long) = "%d.%02d".format(cents / 100, cents % 100)
