package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Safely copies a photo selected via Android Photo Picker into app-private storage
 * so character portraits stay available 100% offline with zero storage permissions.
 */
object CharacterPhotoStorage {
    private const val FOLDER_NAME = "character_photos"
    private const val MAX_DIMENSION_PX = 640

    private fun photoDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, FOLDER_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun copyFromUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeScaledBitmap(context, uri) ?: return@withContext null
            val file = File(photoDir(context), "char_${UUID.randomUUID()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            bitmap.recycle()
            file.absolutePath
        }.getOrNull()
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val maxSide = max(info.size.width, info.size.height)
                if (maxSide > MAX_DIMENSION_PX) {
                    val ratio = maxSide.toFloat() / MAX_DIMENSION_PX
                    decoder.setTargetSize(
                        (info.size.width / ratio).roundToInt().coerceAtLeast(1),
                        (info.size.height / ratio).roundToInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val maxSide = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxSide / sampleSize > MAX_DIMENSION_PX * 2) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return null
            val currentMax = max(decoded.width, decoded.height)
            if (currentMax > MAX_DIMENSION_PX) {
                val scale = MAX_DIMENSION_PX.toFloat() / currentMax
                val scaled = Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).roundToInt().coerceAtLeast(1),
                    (decoded.height * scale).roundToInt().coerceAtLeast(1),
                    true
                )
                if (scaled != decoded) decoded.recycle()
                scaled
            } else {
                decoded
            }
        }
    }

    fun deleteIfOwned(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val dir = photoDir(context).canonicalFile
            val target = File(path).canonicalFile
            if (target.parentFile == dir && target.exists()) {
                target.delete()
            }
        }
    }
}
