package handbook.android.shared.transfers

import handbook.android.shared.domain.description
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

enum class TransferStatus {
    QUEUED,
    RUNNING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
}

data class Transfer(
    val id: String,
    val bytes: Long = 0,
    val total: Long? = null,
    val status: TransferStatus = TransferStatus.QUEUED,
    val error: String? = null,
)

/** In-memory scheduler; adapter owns partial files and durable metadata. */
class TransferManager(
    private val scope: CoroutineScope,
    limit: Int,
    private val transfer: suspend (String, suspend (Long, Long?) -> Unit) -> Unit,
) {
    private val semaphore = Semaphore(limit)
    private val lock = Any()
    private val jobs = mutableMapOf<String, Job>()
    private val _states = MutableStateFlow<Map<String, Transfer>>(emptyMap())
    val states = _states.asStateFlow()

    private fun change(id: String, transform: (Transfer) -> Transfer) =
        synchronized(lock) {
            _states.value = _states.value + (id to transform(_states.value[id] ?: Transfer(id)))
        }

    fun start(id: String) =
        synchronized(lock) {
            if (
                jobs[id]?.isCompleted == false ||
                    _states.value[id]?.status == TransferStatus.COMPLETED
            )
                return@synchronized
            change(id) { Transfer(id) }
            val job =
                scope.launch(start = CoroutineStart.LAZY) {
                    try {
                        semaphore.withPermit {
                            change(id) { it.copy(status = TransferStatus.RUNNING) }
                            transfer(id) { bytes, total ->
                                change(id) { it.copy(bytes = bytes, total = total) }
                            }
                            change(id) {
                                if (it.status == TransferStatus.RUNNING)
                                    it.copy(status = TransferStatus.COMPLETED)
                                else it
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        change(id) {
                            if (it.status == TransferStatus.RUNNING)
                                it.copy(status = TransferStatus.FAILED, error = e.description())
                            else it
                        }
                    }
                }
            jobs[id] = job
            job.invokeOnCompletion { cause ->
                synchronized(lock) {
                    if (jobs[id] === job) {
                        jobs.remove(id)
                        if (cause is CancellationException)
                            change(id) {
                                if (
                                    it.status in
                                        setOf(TransferStatus.QUEUED, TransferStatus.RUNNING)
                                )
                                    it.copy(status = TransferStatus.CANCELLED)
                                else it
                            }
                    }
                }
            }
            job.start()
        }

    fun stop(id: String, pause: Boolean = false) =
        synchronized(lock) {
            val job = jobs[id] ?: return@synchronized
            change(id) {
                if (it.status == TransferStatus.COMPLETED) it
                else
                    it.copy(status = if (pause) TransferStatus.PAUSED else TransferStatus.CANCELLED)
            }
            job.cancel()
        }
}
