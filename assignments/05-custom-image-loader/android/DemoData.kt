package handbook.assignments.a05_custom_image_loader.android

import android.content.Context
import handbook.assignments.a05_custom_image_loader.DiskImages
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// 05. Real HTTP encoded-byte cache. This deliberately does not use Coil.
internal class ImageDisk(context: Context) : DiskImages {
    private val dir = File(context.cacheDir, "handbook-images").apply { mkdirs() }

    private fun file(key: String) =
        File(
            dir,
            MessageDigest.getInstance("SHA-256").digest(key.toByteArray()).joinToString("") {
                "%02x".format(it.toInt() and 255)
            },
        )

    override suspend fun read(key: String): ByteArray? =
        withContext(Dispatchers.IO) {
            file(key).takeIf { it.isFile && it.length() <= 4_000_000 }?.readBytes()
        }

    override suspend fun write(key: String, bytes: ByteArray) =
        withContext(Dispatchers.IO) {
            val target = file(key)
            val temp = File.createTempFile("image-", ".tmp", dir)
            try {
                temp.writeBytes(bytes)
                if (!temp.renameTo(target)) throw java.io.IOException("Cache rename failed")
            } finally {
                temp.delete()
            }
            Unit
        }
}
