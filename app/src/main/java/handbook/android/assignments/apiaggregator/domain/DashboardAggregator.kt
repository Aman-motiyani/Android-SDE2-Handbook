package handbook.android.assignments.apiaggregator.domain

import handbook.android.shared.domain.description
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

sealed interface Section {
    data object Loading : Section

    data class Data(val value: String) : Section

    data class Error(val reason: String) : Section
}

/** Independent section updates. Cancellation of the outer flow cancels all children. */
@OptIn(ExperimentalCoroutinesApi::class)
fun dashboard(
    sources: Map<String, suspend () -> String>,
    timeoutMs: Long = 5_000,
): Flow<Pair<String, Section>> = channelFlow {
    sources.forEach { (name, fetch) ->
        launch {
            send(name to Section.Loading)
            val result =
                try {
                    Section.Data(withTimeout(timeoutMs) { fetch() })
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Section.Error("Timed out")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Section.Error(e.description())
                }
            send(name to result)
        }
    }
}
