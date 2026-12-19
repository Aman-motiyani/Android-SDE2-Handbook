package handbook.android.assignments.musicplayer.ui

import android.content.ComponentName
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import handbook.android.assignments.musicplayer.playback.PlaybackService
import handbook.android.shared.DemoColumn
import handbook.android.shared.domain.description
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// 14. Service-backed MediaController; user chooses an actual local audio file.
@Composable
fun MusicScreen() {
    val context = LocalContext.current
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var position by remember { mutableLongStateOf(0) }
    var duration by remember { mutableLongStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val future =
            MediaController.Builder(
                    context,
                    SessionToken(context, ComponentName(context, PlaybackService::class.java)),
                )
                .buildAsync()
        var active = true
        future.addListener(
            {
                if (active) {
                    try {
                        controller = future.get()
                    } catch (e: Exception) {
                        error = e.description()
                    }
                }
            },
            context.mainExecutor,
        )
        onDispose {
            active = false
            controller = null
            MediaController.releaseFuture(future)
        }
    }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isNotEmpty())
                controller?.apply {
                    setMediaItems(uris.map { MediaItem.fromUri(it) })
                    prepare()
                    play()
                }
        }
    LaunchedEffect(controller) {
        while (isActive) {
            controller?.let {
                position = it.currentPosition.coerceAtLeast(0)
                duration = it.duration.coerceAtLeast(0)
                playing = it.isPlaying
            }
            delay(200)
        }
    }
    DemoColumn {
        Text(
            "Media3 playback; select local audio files. URI grants are not persisted across process death."
        )
        error?.let { Text(it) }
        Button(onClick = { picker.launch(arrayOf("audio/*")) }, enabled = controller != null) {
            Text("Select audio")
        }
        Row {
            TextButton(
                onClick = { controller?.seekToPreviousMediaItem() },
                enabled = controller != null,
            ) {
                Text("Prev")
            }
            Button(
                onClick = { controller?.let { if (it.isPlaying) it.pause() else it.play() } },
                enabled = controller != null,
            ) {
                Text(if (playing) "Pause" else "Play")
            }
            TextButton(
                onClick = { controller?.seekToNextMediaItem() },
                enabled = controller != null,
            ) {
                Text("Next")
            }
        }
        Slider(
            value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
            onValueChange = { controller?.seekTo((it * duration).toLong()) },
            enabled = duration > 0,
        )
        Text("${position / 1000}s / ${duration / 1000}s")
    }
}
