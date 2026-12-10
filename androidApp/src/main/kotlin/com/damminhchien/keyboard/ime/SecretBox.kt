package com.damminhchien.keyboard.ime

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Mã hóa AES-256-GCM bằng [key] (khóa thật nằm trong Android Keystore, xem [KeystoreKey]).
 * Mỗi lần mã hóa dùng IV ngẫu nhiên riêng, ghi liền trước phần mã: `IV(12 byte) + ciphertext + tag(16 byte)`.
 * Sửa một byte nào trong phần mã thì giải mã thất bại, không bao giờ trả dữ liệu sai.
 */
class SecretBox(private val key: () -> SecretKey) {

    fun seal(plain: ByteArray): ByteArray {
        val cipher = newEncryptor()
        return cipher.iv + cipher.doFinal(plain)
    }

    /** Giải mã [blob] do [seal] tạo; null nếu bị sửa, sai khóa hoặc quá ngắn. */
    fun open(blob: ByteArray): ByteArray? {
        if (blob.size < IV_BYTES + TAG_BYTES) return null
        return try {
            val cipher = newDecryptor(blob.copyOfRange(0, IV_BYTES))
            cipher.doFinal(blob, IV_BYTES, blob.size - IV_BYTES)
        } catch (e: Exception) {
            null
        }
    }

    /** Luồng ghi: ghi IV rồi mã hóa mọi byte ghi vào. PHẢI đóng luồng để phần tag được ghi. */
    fun encryptTo(out: OutputStream): OutputStream {
        val cipher = newEncryptor()
        out.write(cipher.iv)
        return CipherOutputStream(out, cipher)
    }

    /** Luồng đọc: đọc IV rồi giải mã phần còn lại; null nếu thiếu IV hoặc lấy khóa lỗi. Đọc tới hết luồng mới kiểm được tag. */
    fun decryptFrom(input: InputStream): InputStream? {
        val iv = ByteArray(IV_BYTES)
        var read = 0
        while (read < IV_BYTES) {
            val n = input.read(iv, read, IV_BYTES - read)
            if (n < 0) return null
            read += n
        }
        return try {
            CipherInputStream(input, newDecryptor(iv))
        } catch (e: Exception) {
            null
        }
    }

    private fun newEncryptor(): Cipher =
        Cipher.getInstance(TRANSFORM).also {
            it.init(Cipher.ENCRYPT_MODE, key())
            if (it.iv.size != IV_BYTES) throw IOException("IV không đúng độ dài")
        }

    private fun newDecryptor(iv: ByteArray): Cipher =
        Cipher.getInstance(TRANSFORM).also { it.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BYTES * 8, iv)) }

    private companion object {
        const val TRANSFORM = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BYTES = 16
    }
}
