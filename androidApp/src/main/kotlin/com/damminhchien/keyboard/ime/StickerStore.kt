package com.damminhchien.keyboard.ime

import android.content.Context
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.IOException
import java.util.UUID

private const val TAG = "StickerStore"
private const val MAX_BYTES = 8L * 1024 * 1024
private const val MAX_COUNT = 300
private const val BUFFER = 16 * 1024
private val SAFE_NAME = Regex("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(gif|png|jpg|webp)$")

/** Đuôi tệp cho loại ảnh được nhận làm sticker; null nếu không nhận. */
fun stickerExtension(mime: String?): String? = when (mime) {
    "image/gif" -> "gif"
    "image/png" -> "png"
    "image/jpeg" -> "jpg"
    "image/webp" -> "webp"
    else -> null
}

/** Tên tệp sticker hợp lệ: chỉ do app tạo, không chứa đường dẫn. */
fun isSafeStickerName(name: String): Boolean = SAFE_NAME.matches(name)

/**
 * Sticker và GIF do người dùng tự thêm, lưu nguyên bản trong `files/stickers`.
 * Không mã hóa vì là ảnh người dùng chủ động chọn để gửi; thư mục này được FileProvider chia sẻ khi chèn.
 */
class StickerStore(private val context: Context) {
    private val dir: File get() = File(context.filesDir, "stickers")

    /** Tên các sticker, mới thêm xếp trước. */
    fun list(): List<String> = dir.listFiles().orEmpty()
        .filter { it.isFile && isSafeStickerName(it.name) }
        .sortedByDescending { it.lastModified() }
        .map { it.name }

    fun fileFor(name: String): File? = if (isSafeStickerName(name)) File(dir, name).takeIf { it.isFile } else null

    fun remove(name: String) {
        fileFor(name)?.delete()
    }

    /** Chép ảnh từ [source]; trả tên mới, null nếu loại ảnh không nhận, quá lớn, đầy kho hoặc không đọc được. */
    fun importFrom(source: Uri): String? {
        val ext = stickerExtension(context.contentResolver.getType(source))
        return if (ext == null || list().size >= MAX_COUNT) null else copy(source, ext)
    }

    private fun copy(source: Uri, ext: String): String? {
        dir.mkdirs()
        val file = File(dir, "${UUID.randomUUID()}.$ext")
        val ok = try {
            context.contentResolver.openInputStream(source)?.use { input ->
                file.outputStream().use { out -> copyLimited(input, out) }
            } ?: false
        } catch (e: IOException) {
            Log.w(TAG, "không chép được ảnh", e)
            false
        } catch (e: SecurityException) {
            Log.w(TAG, "không chép được ảnh", e)
            false
        }
        if (!ok) file.delete()
        return if (ok) file.name else null
    }

    private fun copyLimited(input: java.io.InputStream, out: java.io.OutputStream): Boolean {
        val buf = ByteArray(BUFFER)
        var total = 0L
        var n = input.read(buf)
        while (n >= 0 && total <= MAX_BYTES) {
            out.write(buf, 0, n)
            total += n
            n = input.read(buf)
        }
        return total in 1..MAX_BYTES
    }
}
