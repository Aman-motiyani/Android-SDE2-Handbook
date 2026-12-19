package handbook.android.shared

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import handbook.assignments.a08_download_manager.Transfer
import handbook.assignments.a08_download_manager.TransferStatus
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun TransferContent(
    upload: Boolean,
    states: Map<String, Transfer>,
    start: (String) -> Unit,
    stop: (String, Boolean) -> Unit,
) {
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { start(it.toString()) }
        }
    DemoColumn {
        Text(
            if (upload) "Simulated upload: document picker selects a URI; no bytes sent."
            else "Simulated download: two concurrent transfers, no files written."
        )
        if (upload) Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Select file") }
        Button(
            onClick = { repeat(3) { start("${if (upload) "Upload" else "File"}-${id().take(5)}") } }
        ) {
            Text("Queue three tasks")
        }
        states.values.forEach { s ->
            key(s.id) {
                Text("${s.id}: ${s.status}")
                LinearProgressIndicator(
                    progress = { (s.bytes.toFloat() / (s.total ?: 1000L)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row {
                    if (s.status in setOf(TransferStatus.QUEUED, TransferStatus.RUNNING)) {
                        TextButton(onClick = { stop(s.id, true) }) { Text("Pause") }
                        TextButton(onClick = { stop(s.id, false) }) { Text("Cancel") }
                    }
                    if (
                        s.status in
                            setOf(
                                TransferStatus.PAUSED,
                                TransferStatus.CANCELLED,
                                TransferStatus.FAILED,
                            )
                    )
                        TextButton(onClick = { start(s.id) }) { Text("Restart") }
                }
            }
        }
    }
}
