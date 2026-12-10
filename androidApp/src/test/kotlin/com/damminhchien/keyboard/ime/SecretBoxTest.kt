package com.damminhchien.keyboard.ime

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SecretBoxTest {
    private val box = testSecretBox()

    @Test fun sealThenOpen_roundTrips() {
        val plain = "xin chào 123 😀".encodeToByteArray()
        assertContentEquals(plain, box.open(box.seal(plain)))
    }

    @Test fun emptyPlaintextRoundTrips() {
        assertContentEquals(ByteArray(0), box.open(box.seal(ByteArray(0))))
    }

    @Test fun sealTwice_givesDifferentBlobs_becauseIvIsRandom() {
        val plain = "giống nhau".encodeToByteArray()
        assertTrue(!box.seal(plain).contentEquals(box.seal(plain)))
    }

    @Test fun blobDoesNotContainPlaintext() {
        val blob = box.seal("bí-mật-bí-mật-bí-mật".encodeToByteArray())
        assertTrue("bí-mật" !in blob.decodeToString())
    }

    @Test fun tamperedBlob_opensToNull() {
        val blob = box.seal("abc".encodeToByteArray())
        blob[blob.size - 1] = (blob[blob.size - 1].toInt() xor 1).toByte()
        assertNull(box.open(blob))
    }

    @Test fun wrongKey_opensToNull() {
        assertNull(testSecretBox().open(box.seal("abc".encodeToByteArray())))
    }

    @Test fun tooShortBlob_opensToNull() {
        assertNull(box.open(ByteArray(10)))
    }

    @Test fun streamRoundTrips() {
        val plain = ByteArray(100_000) { (it % 251).toByte() }
        val out = ByteArrayOutputStream()
        box.encryptTo(out).use { it.write(plain) }
        val back = assertNotNull(box.decryptFrom(ByteArrayInputStream(out.toByteArray()))).readBytes()
        assertContentEquals(plain, back)
    }

    @Test fun streamTampered_throwsOnRead() {
        val out = ByteArrayOutputStream()
        box.encryptTo(out).use { it.write(ByteArray(1000) { 7 }) }
        val bytes = out.toByteArray()
        bytes[500] = (bytes[500].toInt() xor 1).toByte()
        val stream = assertNotNull(box.decryptFrom(ByteArrayInputStream(bytes)))
        assertFailsWith<IOException> { stream.readBytes() }
    }

    @Test fun streamTooShort_returnsNull() {
        assertNull(box.decryptFrom(ByteArrayInputStream(ByteArray(5))))
        assertEquals(null, box.decryptFrom(ByteArrayInputStream(ByteArray(0))))
    }
}
