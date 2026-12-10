package com.damminhchien.keyboard.ime

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.Locale
import java.util.UUID

/** Ảnh lớn hơn mức này (byte) thì không lưu. */
const val MAX_CLIP_IMAGE_BYTES = 5L * 1024 * 1024

/** Đuôi tệp cho mime ảnh được hỗ trợ; null nếu không hỗ trợ (không lưu). */
fun imageExtensionForMime(mime: String?): String? {
    val base = mime?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) ?: return null
    return when (base) {
        "image/png" -> "png"
        "image/jpeg", "image/jpg" -> "jpg"
        "image/gif" -> "gif"
        "image/webp" -> "webp"
        "image/bmp" -> "bmp"
        else -> null
    }
}

/** Mime ứng với đuôi tệp do [imageExtensionForMime] tạo; null nếu lạ. */
fun mimeForExtension(ext: String): String? = when (ext.lowercase(Locale.ROOT)) {
    "png" -> "image/png"
    "jpg" -> "image/jpeg"
    "gif" -> "image/gif"
    "webp" -> "image/webp"
    "bmp" -> "image/bmp"
    else -> null
}

private val CLIP_FILE_NAME = Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.(png|jpg|gif|webp|bmp)")

/**
 * Tên tệp trong URI ảnh của app, hoặc null nếu không đúng dạng `<uuid>.<đuôi>`.
 * Chỉ nhận tên do chính app tạo nên dữ liệu lưu hỏng cũng không trỏ ra ngoài thư mục ảnh.
 */
fun clipFileName(uri: String): String? =
    uri.substringAfterLast('/').takeIf { CLIP_FILE_NAME.matches(it) }

/** Chép [input] sang [output], tối đa [limit] byte. Trả false nếu rỗng hoặc vượt giới hạn (đầu ra khi đó không dùng được). */
fun copyLimited(input: InputStream, output: OutputStream, limit: Long): Boolean {
    val buffer = ByteArray(8 * 1024)
    var total = 0L
    while (true) {
        val n = input.read(buffer)
        if (n < 0) break
        total += n
        if (total > limit) return false
        output.write(buffer, 0, n)
    }
    return total > 0
}

/** Hệ số `inSampleSize` (lũy thừa của 2) lớn nhất mà cạnh ngắn vẫn không nhỏ hơn [target] px. */
fun thumbnailSampleSize(width: Int, height: Int, target: Int): Int {
    val shortSide = minOf(width, height)
    var sample = 1
    while (shortSide / (sample * 2) >= target) sample *= 2
    return sample
}

/** Kho tệp ảnh của bảng tạm: `filesDir/clips/<uuid>.<đuôi>`, thư mục riêng của app. */
class ClipImageStore(private val context: Context) {
    val dir: File by lazy { File(context.filesDir, "clips").also { it.mkdirs() } }

    /** Tệp ứng với [fileUri]; null nếu URI không đúng dạng của app. */
    fun fileFor(fileUri: String): File? = clipFileName(fileUri)?.let { File(dir, it) }

    fun exists(fileUri: String): Boolean = fileFor(fileUri)?.isFile == true

    /**
     * Chép ảnh từ [source] vào thư mục riêng, trả URI tệp mới; null nếu không đọc được, quá 5 MB hoặc mime lạ.
     * Chạy việc đọc tệp: gọi ngoài luồng chính.
     */
    fun save(source: Uri, mime: String?): String? {
        val ext = imageExtensionForMime(mime) ?: return null
        val file = File(dir, "${UUID.randomUUID()}.$ext")
        return try {
            val input = context.contentResolver.openInputStream(source) ?: return null
            val ok = input.use { i -> file.outputStream().use { o -> copyLimited(i, o, MAX_CLIP_IMAGE_BYTES) } }
            if (ok) Uri.fromFile(file).toString() else { file.delete(); null }
        } catch (e: SecurityException) {
            file.delete(); null
        } catch (e: IOException) {
            file.delete(); null
        } catch (e: RuntimeException) {
            // Nguồn clip là app khác, lỗi lạ cũng chỉ bỏ ảnh này.
            file.delete(); null
        }
    }

    fun delete(fileUri: String) {
        fileFor(fileUri)?.delete()
    }

    /** Xoá mọi tệp không nằm trong [keep] (tệp mồ côi sau khi app chết giữa chừng). */
    fun retainOnly(keep: Collection<String>) {
        val names = keep.mapNotNull(::clipFileName).toSet()
        dir.listFiles()?.forEach { if (it.name !in names) it.delete() }
    }
}
