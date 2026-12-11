package com.damminhchien.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import com.damminhchien.keyboard.ime.thumbnailSampleSize
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

private const val TAG = "BackgroundImage"
private const val PREFIX = "custom_bg_"
private const val MAX_EDGE = 1280
private const val JPEG_QUALITY = 88

/** Kích thước sau khi thu nhỏ để cạnh dài không quá [maxEdge]; ảnh nhỏ hơn giữ nguyên. */
fun scaledSize(width: Int, height: Int, maxEdge: Int): Pair<Int, Int> {
    val longest = maxOf(width, height)
    if (longest <= maxEdge) return width to height
    val f = maxEdge.toFloat() / longest
    return maxOf(1, (width * f).roundToInt()) to maxOf(1, (height * f).roundToInt())
}

/** Ảnh nền của theme tự tạo: chép ảnh người dùng chọn vào bộ nhớ riêng, thu nhỏ và xoay đúng chiều. */
class BackgroundImageStore(private val context: Context) {

    /** Đọc ảnh từ [source], lưu bản đã thu nhỏ; trả tên tệp mới, null nếu không đọc được. Chạy ngoài luồng chính. */
    fun importFrom(source: Uri): String? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            null
        } else {
            val options = BitmapFactory.Options().apply {
                inSampleSize = thumbnailSampleSize(bounds.outWidth, bounds.outHeight, MAX_EDGE / 2)
            }
            val decoded = context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, options) }
            decoded?.let { save(orient(source, shrink(it))) }
        }
    } catch (e: IOException) {
        Log.w(TAG, "không đọc được ảnh: IOException"); null
    } catch (e: SecurityException) {
        Log.w(TAG, "không đọc được ảnh: SecurityException"); null
    } catch (e: OutOfMemoryError) {
        Log.w(TAG, "ảnh quá lớn"); null
    }

    /** Xoá mọi ảnh nền cũ trừ [keep] (ảnh đang dùng). */
    fun deleteUnused(keep: String?) {
        context.filesDir.listFiles()?.forEach { if (it.name.startsWith(PREFIX) && it.name != keep) it.delete() }
    }

    private fun shrink(bitmap: Bitmap): Bitmap {
        val (w, h) = scaledSize(bitmap.width, bitmap.height, MAX_EDGE)
        return if (w == bitmap.width && h == bitmap.height) bitmap else Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    /** Ảnh chụp bằng máy ảnh hay lưu kèm hướng xoay trong EXIF mà bộ giải mã không áp dụng. */
    private fun orient(source: Uri, bitmap: Bitmap): Bitmap {
        val orientation = try {
            context.contentResolver.openInputStream(source)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: IOException) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(degrees) }, true)
    }

    private fun save(bitmap: Bitmap): String? {
        val name = "$PREFIX${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, name)
        return try {
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
            name
        } catch (e: IOException) {
            file.delete(); null
        }
    }
}
