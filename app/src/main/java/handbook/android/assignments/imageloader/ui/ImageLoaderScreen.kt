package handbook.android.assignments.imageloader.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import handbook.android.assignments.imageloader.viewmodel.ImageLoaderViewModel
import handbook.android.shared.DemoColumn
import handbook.android.shared.domain.attempt
import handbook.android.shared.domain.description
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun ImageLoaderScreen() {
    val context = LocalContext.current.applicationContext
    val vm: ImageLoaderViewModel =
        viewModel(factory = viewModelFactory { initializer { ImageLoaderViewModel(context) } })
    var draft by rememberSaveable { mutableStateOf("https://picsum.photos/400/300") }
    var url by rememberSaveable { mutableStateOf("") }
    var generation by rememberSaveable { mutableIntStateOf(0) }
    DemoColumn {
        Text("Custom image loader (encoded-byte cache; disk eviction not implemented)")
        OutlinedTextField(
            draft,
            { draft = it },
            label = { Text("HTTPS image URL") },
            modifier = Modifier.fillMaxWidth(),
        )
        Row {
            Button(
                onClick = {
                    url = draft.trim()
                    generation++
                }
            ) {
                Text("Load twice")
            }
            TextButton(onClick = { url = "" }) { Text("Cancel") }
        }
        if (url.isNotBlank())
            repeat(2) { index ->
                key(index, url, generation) {
                    val result by
                        produceState<Result<android.graphics.Bitmap>?>(null, url, generation) {
                            value = attempt { vm.bitmap(url) }
                        }
                    val image = result?.getOrNull()
                    if (image != null)
                        Image(
                            image.asImageBitmap(),
                            "Downloaded image ${index + 1}",
                            Modifier.fillMaxWidth().height(180.dp),
                        )
                    else Text(result?.exceptionOrNull()?.description() ?: "Loading image...")
                }
            }
    }
}
