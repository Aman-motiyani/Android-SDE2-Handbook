package handbook.android.assignments.uploadmanager.domain

/**
 * Do not resolve a content URI into a filesystem path. Persist URI grant or copy into app storage.
 */
data class UploadRequest(
    val id: String,
    val uri: String,
    val contentType: String,
    val displayName: String,
)

data class Progress(val sent: Long, val total: Long?) {
    val fraction: Double?
        get() = total?.takeIf { it > 0 }?.let { (sent.toDouble() / it).coerceIn(0.0, 1.0) }
}

interface UploadTransport {
    suspend fun upload(request: UploadRequest, onProgress: suspend (Progress) -> Unit)
}
