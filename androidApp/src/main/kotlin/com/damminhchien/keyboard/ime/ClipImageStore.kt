package com.damminhchien.keyboard.ime

import android.content.Context
import android.net.Uri
import android.util.Log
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

private const val TAG = "ClipImage"

/** Giữ bản giải mã tạm khi dán ảnh trong 10 phút (app đích có thể đọc chậm). */
private const val PASTE_KEEP_MS = 10L * 60 * 1000

/** Kho tệp ảnh của bảng tạm: `filesDir/clips/<uuid>.<đuôi>`, thư mục riêng của app. */
class ClipImageStore(private val context: Context, private val box: SecretBox) {
    /** Tệp ảnh đã mã hóa, không chia sẻ cho app khác. */
    val dir: File by lazy { File(context.filesDir, "clips").also { it.mkdirs() } }

    /** Bản giải mã tạm để app đích đọc khi dán; tự xoá sau [PASTE_KEEP_MS]. */
    private val pasteDir: File by lazy { File(context.cacheDir, "paste").also { it.mkdirs() } }

    /** Tệp ứng với [fileUri]; null nếu URI không đúng dạng của app. */
    fun fileFor(fileUri: String): File? = clipFileName(fileUri)?.let { File(dir, it) }

    fun exists(fileUri: String): Boolean = fileFor(fileUri)?.isFile == true

    /**
     * Mở luồng đọc ảnh từ [source]. PHẢI gọi ngay trong callback đổi clipboard (luồng chính): quyền đọc URI
     * của clip bị thu hồi khi app nguồn đặt clip khác, luồng đã mở vẫn đọc tiếp được. Null nếu không mở được.
     */
    fun open(source: Uri): InputStream? = try {
        context.contentResolver.openInputStream(source)
    } catch (e: SecurityException) {
        Log.w(TAG, "không mở được ảnh: SecurityException")
        null
    } catch (e: IOException) {
        Log.w(TAG, "không mở được ảnh: IOException")
        null
    } catch (e: RuntimeException) {
        Log.w(TAG, "không mở được ảnh: " + e.javaClass.simpleName)
        null
    }

    /**
     * Chép ảnh từ [input] (đã mở bằng [open]) vào thư mục riêng, trả URI tệp mới; null nếu quá 5 MB,
     * mime lạ hoặc đọc lỗi. Đóng [input]. Chạy việc đọc tệp: gọi ngoài luồng chính.
     */
    fun saveFrom(input: InputStream, mime: String?): String? {
        val ext = imageExtensionForMime(mime)
        if (ext == null) {
            input.close()
            Log.w(TAG, "bỏ ảnh: mime không hỗ trợ ($mime)")
            return null
        }
        val file = File(dir, "${UUID.randomUUID()}.$ext")
        return try {
            val ok = input.use { i ->
                writeEncryptedImage(i, file.outputStream(), box, shouldGzipImage(ext), MAX_CLIP_IMAGE_BYTES)
            }
            if (ok) Uri.fromFile(file).toString() else { file.delete(); null }
        } catch (e: IOException) {
            Log.w(TAG, "không chép được ảnh: IOException")
            file.delete(); null
        } catch (e: RuntimeException) {
            Log.w(TAG, "không chép được ảnh: " + e.javaClass.simpleName)
            file.delete(); null
        }
    }

    /** Nội dung ảnh gốc đã giải mã; null nếu tệp mất, hỏng hoặc không giải mã được. Chạy ngoài luồng chính. */
    fun readBytes(fileUri: String): ByteArray? {
        val file = fileFor(fileUri)?.takeIf { it.isFile } ?: return null
        return try {
            file.inputStream().use { raw ->
                openStoredImage(raw, box)?.use { it.readBytes() }
            }
        } catch (e: IOException) {
            Log.w(TAG, "không giải mã được ảnh: IOException")
            null
        } catch (e: RuntimeException) {
            Log.w(TAG, "không giải mã được ảnh: " + e.javaClass.simpleName)
            null
        }
    }

    /**
     * Giải mã ảnh ra một tệp tạm trong `cache/paste/` để chia sẻ cho app đích qua FileProvider, trả tệp đó.
     * Tên ngẫu nhiên mỗi lần dán (app đích có thể đọc chậm hoặc nhớ URI). Tệp tạm cũ hơn [PASTE_KEEP_MS] bị xoá.
     */
    fun exportForPaste(fileUri: String, now: Long = System.currentTimeMillis()): File? {
        val ext = fileFor(fileUri)?.extension ?: return null
        val bytes = readBytes(fileUri) ?: return null
        purgePasteCache(now)
        val out = File(pasteDir, "${UUID.randomUUID()}.$ext")
        return try {
            out.writeBytes(bytes)
            out
        } catch (e: IOException) {
            out.delete(); null
        }
    }

    /** Xoá tệp tạm dán ảnh đã quá hạn ([olderThanMs] = 0 là xoá hết). */
    fun purgePasteCache(now: Long = System.currentTimeMillis(), olderThanMs: Long = PASTE_KEEP_MS) {
        pasteDir.listFiles()?.forEach { if (now - it.lastModified() >= olderThanMs) it.delete() }
    }

    /** Mã hóa lại các ảnh cũ còn ở dạng chưa mã hóa (từ bản trước). Chạy ngoài luồng chính. */
    fun encryptLegacy() {
        dir.listFiles()?.forEach { file ->
            if (!file.isFile || file.extension == "tmp" || isEncryptedFile(file)) return@forEach
            val tmp = File(dir, file.name + ".tmp")
            try {
                val ok = file.inputStream().use { i ->
                    writeEncryptedImage(i, tmp.outputStream(), box, false, Long.MAX_VALUE)
                }
                if (ok && tmp.renameTo(file)) return@forEach
            } catch (e: IOException) {
                Log.w(TAG, "không mã hóa lại được ảnh cũ: IOException")
            } catch (e: RuntimeException) {
                Log.w(TAG, "không mã hóa lại được ảnh cũ: " + e.javaClass.simpleName)
            }
            tmp.delete()
        }
    }

    private fun isEncryptedFile(file: File): Boolean = try {
        file.inputStream().use { i ->
            val header = ByteArray(4)
            val n = i.read(header)
            isEncryptedImageHeader(header, maxOf(n, 0))
        }
    } catch (e: IOException) {
        true // không đọc được thì để yên, đừng đụng vào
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
