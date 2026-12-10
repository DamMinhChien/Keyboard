package com.damminhchien.keyboard.ime

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.io.PushbackInputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Định dạng tệp ảnh của bảng tạm: `"KBC"` + 1 byte phiên bản + `IV + ciphertext + tag` ([SecretBox]).
 * Phiên bản 1: ảnh gốc; phiên bản 2: ảnh nén gzip trước khi mã hóa (nén sau khi mã hóa thì không nén được nữa).
 * Tệp không bắt đầu bằng `"KBC"` là ảnh cũ chưa mã hóa, vẫn đọc được và sẽ được mã hóa lại.
 */
private val MAGIC = byteArrayOf('K'.code.toByte(), 'B'.code.toByte(), 'C'.code.toByte())
private const val VERSION_PLAIN = 1
private const val VERSION_GZIP = 2
private const val HEADER_BYTES = 4

/** Chỉ ảnh thô (BMP) mới nén được đáng kể; PNG, JPEG, WebP, GIF đã nén sẵn. */
fun shouldGzipImage(extension: String): Boolean = extension.equals("bmp", ignoreCase = true)

/**
 * Chép [input] vào [output] dưới dạng đã mã hóa (và nén nếu [gzip]), tối đa [limit] byte đầu vào.
 * Đóng [output]. Trả false nếu rỗng hoặc vượt giới hạn (đầu ra khi đó không dùng được).
 */
fun writeEncryptedImage(input: InputStream, output: OutputStream, box: SecretBox, gzip: Boolean, limit: Long): Boolean {
    output.write(MAGIC)
    output.write(if (gzip) VERSION_GZIP else VERSION_PLAIN)
    var stream = box.encryptTo(output)
    if (gzip) stream = GZIPOutputStream(stream)
    return stream.use { copyLimited(input, it, limit) }
}

/** True nếu [header] (4 byte đầu tệp) là tệp ảnh đã mã hóa. */
fun isEncryptedImageHeader(header: ByteArray, length: Int): Boolean =
    length >= HEADER_BYTES && header[0] == MAGIC[0] && header[1] == MAGIC[1] && header[2] == MAGIC[2]

/**
 * Luồng đọc ảnh gốc từ tệp do [writeEncryptedImage] tạo, hoặc từ ảnh cũ chưa mã hóa (trả nguyên). Null nếu không mở được.
 * Đọc hết luồng mới kiểm được tính toàn vẹn: tệp bị sửa sẽ ném [IOException] ở cuối.
 */
fun openStoredImage(input: InputStream, box: SecretBox): InputStream? {
    val pushback = PushbackInputStream(input, HEADER_BYTES)
    val header = ByteArray(HEADER_BYTES)
    var read = 0
    while (read < HEADER_BYTES) {
        val n = pushback.read(header, read, HEADER_BYTES - read)
        if (n < 0) break
        read += n
    }
    if (!isEncryptedImageHeader(header, read)) {
        if (read > 0) pushback.unread(header, 0, read)
        return pushback
    }
    val decrypted = box.decryptFrom(pushback) ?: return null
    return when (header[3].toInt()) {
        VERSION_PLAIN -> decrypted
        VERSION_GZIP -> try {
            GZIPInputStream(decrypted)
        } catch (e: IOException) {
            null
        }
        else -> null
    }
}
