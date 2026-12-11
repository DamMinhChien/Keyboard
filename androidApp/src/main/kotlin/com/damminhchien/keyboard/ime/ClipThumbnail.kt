package com.damminhchien.keyboard.ime

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import com.damminhchien.keyboard.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Tổng dung lượng bitmap tối đa được nhớ tạm; đếm theo byte để vài ảnh lớn không chiếm hết RAM của bàn phím. */
private const val THUMBNAIL_CACHE_BYTES = 4 * 1024 * 1024

/** Giải mã ảnh thu nhỏ từ byte do [read] đọc (theo khóa) và nhớ tạm các ảnh gần đây. */
class ThumbnailCache(private val read: (String) -> ByteArray?, private val targetPx: Int = 160) {
    private val cache = object : LruCache<String, Bitmap>(THUMBNAIL_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

    fun cached(uri: String): Bitmap? = cache.get(uri)

    /** Giải mã trên luồng IO; null nếu tệp mất hoặc hỏng. */
    suspend fun load(uri: String): Bitmap? {
        cache.get(uri)?.let { return it }
        val bitmap = withContext(Dispatchers.IO) { decode(uri) } ?: return null
        cache.put(uri, bitmap)
        return bitmap
    }

    private fun decode(uri: String): Bitmap? {
        val bytes = read(uri) ?: return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val options = BitmapFactory.Options().apply {
                inSampleSize = thumbnailSampleSize(bounds.outWidth, bounds.outHeight, targetPx)
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        } catch (e: OutOfMemoryError) {
            null
        }
    }
}

/** Ảnh thu nhỏ cho một dòng ảnh trong bảng tạm; chưa giải mã xong thì chưa vẽ gì. */
@Composable
fun ClipThumbnail(cache: ThumbnailCache, uri: String, modifier: Modifier = Modifier) {
    val bitmap by produceState(initialValue = cache.cached(uri), uri) { value = cache.load(uri) }
    bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = stringResource(R.string.clip_image_description),
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    }
}
