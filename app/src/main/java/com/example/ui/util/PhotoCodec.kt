package com.example.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object PhotoCodec {

    suspend fun encodeUriToCompactBase64(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = 480,
        quality: Int = 72,
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val origW = boundsOpts.outWidth.coerceAtLeast(1)
            val origH = boundsOpts.outHeight.coerceAtLeast(1)
            var sampleSize = 1
            while ((origW / sampleSize) > maxDimensionPx * 2 || (origH / sampleSize) > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@runCatching null

            scaleAndCompress(decoded, maxDimensionPx, quality)
        }.getOrNull()
    }

    suspend fun encodeBitmapToCompactBase64(
        bitmap: Bitmap,
        rotationDegrees: Int = 0,
        mirrorHorizontal: Boolean = false,
        maxDimensionPx: Int = 480,
        quality: Int = 74,
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val matrix = Matrix().apply {
                if (rotationDegrees != 0) postRotate(rotationDegrees.toFloat())
                if (mirrorHorizontal) postScale(-1f, 1f)
            }
            val oriented = if (rotationDegrees != 0 || mirrorHorizontal) {
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            } else {
                bitmap
            }
            scaleAndCompress(oriented, maxDimensionPx, quality).also {
                if (oriented != bitmap && !oriented.isRecycled) oriented.recycle()
            }
        }.getOrNull()
    }

    private fun scaleAndCompress(
        source: Bitmap,
        maxDimensionPx: Int,
        quality: Int,
    ): String {
        val maxSide = maxOf(source.width, source.height)
        val scaled = if (maxSide > maxDimensionPx && maxSide > 0) {
            val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
            Bitmap.createScaledBitmap(
                source,
                (source.width * scale).toInt().coerceAtLeast(1),
                (source.height * scale).toInt().coerceAtLeast(1),
                true,
            )
        } else {
            source
        }
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        if (scaled != source && !scaled.isRecycled) scaled.recycle()
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}
