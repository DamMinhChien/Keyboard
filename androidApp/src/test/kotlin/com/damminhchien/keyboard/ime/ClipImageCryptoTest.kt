package com.damminhchien.keyboard.ime

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ClipImageCryptoTest {
    private val box = testSecretBox()

    private fun store(data: ByteArray, gzip: Boolean, limit: Long = Long.MAX_VALUE): Pair<Boolean, ByteArray> {
        val out = ByteArrayOutputStream()
        val ok = writeEncryptedImage(ByteArrayInputStream(data), out, box, gzip, limit)
        return ok to out.toByteArray()
    }

    @Test fun plainImage_roundTrips_andIsNotReadableInFile() {
        val png = byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte()) + ByteArray(5000) { (it % 200).toByte() }
        val (ok, file) = store(png, gzip = false)
        assertTrue(ok)
        assertTrue(isEncryptedImageHeader(file.copyOf(4), 4))
        assertTrue("PNG" !in file.decodeToString())
        assertContentEquals(png, assertNotNull(openStoredImage(ByteArrayInputStream(file), box)).readBytes())
    }

    @Test fun gzipImage_roundTrips_andShrinksRawData() {
        val bmp = ByteArray(200_000) // ảnh thô toàn số 0, nén rất tốt
        val (ok, file) = store(bmp, gzip = true)
        assertTrue(ok)
        assertTrue(file.size < 5_000, "gzip phải làm tệp nhỏ đi, thực tế ${file.size}")
        assertContentEquals(bmp, assertNotNull(openStoredImage(ByteArrayInputStream(file), box)).readBytes())
    }

    @Test fun onlyBmpIsGzipped() {
        assertTrue(shouldGzipImage("bmp"))
        assertTrue(shouldGzipImage("BMP"))
        for (ext in listOf("png", "jpg", "gif", "webp")) assertFalse(shouldGzipImage(ext))
    }

    @Test fun legacyPlainFile_isReturnedAsIs() {
        val legacy = ByteArray(300) { (it + 1).toByte() }
        val stream = assertNotNull(openStoredImage(ByteArrayInputStream(legacy), box))
        assertContentEquals(legacy, stream.readBytes())
        assertFalse(isEncryptedImageHeader(legacy, legacy.size))
    }

    @Test fun tinyLegacyFile_isReturnedAsIs() {
        val tiny = byteArrayOf(1, 2)
        assertContentEquals(tiny, assertNotNull(openStoredImage(ByteArrayInputStream(tiny), box)).readBytes())
    }

    @Test fun overLimit_returnsFalse() {
        val (ok, _) = store(ByteArray(1000), gzip = false, limit = 500)
        assertFalse(ok)
    }

    @Test fun emptyInput_returnsFalse() {
        val (ok, _) = store(ByteArray(0), gzip = false)
        assertFalse(ok)
    }

    @Test fun tamperedFile_throwsOnRead() {
        val (_, file) = store(ByteArray(2000) { 9 }, gzip = false)
        file[300] = (file[300].toInt() xor 1).toByte()
        val stream = assertNotNull(openStoredImage(ByteArrayInputStream(file), box))
        assertFailsWith<IOException> { stream.readBytes() }
    }

    @Test fun wrongKey_throwsOnRead() {
        val (_, file) = store(ByteArray(2000) { 9 }, gzip = false)
        val stream = assertNotNull(openStoredImage(ByteArrayInputStream(file), testSecretBox()))
        assertFailsWith<IOException> { stream.readBytes() }
    }

    @Test fun unknownVersion_returnsNull() {
        val (_, file) = store(ByteArray(100) { 1 }, gzip = false)
        file[3] = 9
        assertEquals(null, openStoredImage(ByteArrayInputStream(file), box))
    }
}
