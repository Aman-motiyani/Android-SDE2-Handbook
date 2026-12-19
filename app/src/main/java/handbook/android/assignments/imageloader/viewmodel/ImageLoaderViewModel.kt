package handbook.android.assignments.imageloader.viewmodel

import android.content.Context
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import handbook.android.assignments.imageloader.data.ByteLru
import handbook.android.assignments.imageloader.data.ImageBytesLoader
import handbook.android.assignments.imageloader.data.ImageDisk
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import okhttp3.OkHttpClient
import okhttp3.Request

class ImageLoaderViewModel(context: Context) : ViewModel() {
    private val client = OkHttpClient()
    private val loader =
        ImageBytesLoader(viewModelScope, ByteLru(8_000_000), ImageDisk(context)) { url ->
            require(url.startsWith("https://")) { "HTTPS required" }
            suspendCancellableCoroutine { cont ->
                val call = client.newCall(Request.Builder().url(url).build())
                cont.invokeOnCancellation { call.cancel() }
                call.enqueue(
                    object : okhttp3.Callback {
                        override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                            if (cont.isActive) cont.resumeWithException(e)
                        }

                        override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                            try {
                                val bytes =
                                    response.use { r ->
                                        check(r.isSuccessful) { "HTTP ${r.code}" }
                                        val body = checkNotNull(r.body)
                                        val buffer = java.io.ByteArrayOutputStream()
                                        val chunk = ByteArray(8192)
                                        body.byteStream().use { input ->
                                            while (true) {
                                                val n = input.read(chunk)
                                                if (n < 0) break
                                                check(buffer.size() + n <= 4_000_000) {
                                                    "Image too large"
                                                }
                                                buffer.write(chunk, 0, n)
                                            }
                                        }
                                        buffer.toByteArray()
                                    }
                                if (cont.isActive) cont.resume(bytes)
                            } catch (e: Exception) {
                                if (cont.isActive) cont.resumeWithException(e)
                            }
                        }
                    }
                )
            }
        }

    suspend fun bitmap(url: String) =
        withContext(Dispatchers.Default) {
            val bytes = loader.load(url)
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            require(options.outWidth > 0 && options.outHeight > 0) { "Invalid image" }
            var sample = 1
            while (options.outWidth / sample > 1024 || options.outHeight / sample > 1024) sample *=
                2
            options.inJustDecodeBounds = false
            options.inSampleSize = sample
            checkNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)) {
                "Decode failed"
            }
        }
}
