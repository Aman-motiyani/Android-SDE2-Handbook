package handbook.android.assignments.uploadmanager.data

import handbook.android.shared.transfers.TransferManager
import kotlinx.coroutines.*

/** Assignment-local simulated transport; shared scheduler handles concurrency. */
class UploadRepository(scope: CoroutineScope) {
    private val manager =
        TransferManager(scope, 2) { _, progress ->
            repeat(40) {
                delay(100)
                progress((it + 1) * 25L, 1000)
            }
        }
    val states = manager.states

    fun start(name: String) = manager.start(name)

    fun stop(name: String, pause: Boolean) = manager.stop(name, pause)
}
