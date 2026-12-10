package com.damminhchien.keyboard.ime

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClipImageStoreTest {
    @Test fun extensionOfKnownMimes() {
        assertEquals("png", imageExtensionForMime("image/png"))
        assertEquals("jpg", imageExtensionForMime("image/jpeg"))
        assertEquals("jpg", imageExtensionForMime("image/jpg"))
        assertEquals("gif", imageExtensionForMime("image/gif"))
        assertEquals("webp", imageExtensionForMime("image/webp"))
    }

    @Test fun extensionIgnoresCaseAndParameters() {
        assertEquals("png", imageExtensionForMime("IMAGE/PNG"))
        assertEquals("jpg", imageExtensionForMime("image/jpeg; charset=binary"))
    }

    @Test fun unknownMimeIsRejected() {
        assertNull(imageExtensionForMime(null))
        assertNull(imageExtensionForMime("text/plain"))
        assertNull(imageExtensionForMime("image/x-weird"))
        assertNull(imageExtensionForMime("image/svg+xml"))
    }

    @Test fun mimeOfExtensionRoundTrips() {
        for (mime in listOf("image/png", "image/jpeg", "image/gif", "image/webp", "image/bmp")) {
            assertEquals(mime, mimeForExtension(imageExtensionForMime(mime)!!))
        }
        assertNull(mimeForExtension("exe"))
    }

    @Test fun fileNameFromValidUri() {
        val name = "123e4567-e89b-12d3-a456-426614174000.png"
        assertEquals(name, clipFileName("file:///data/user/0/com.damminhchien.keyboard/files/clips/$name"))
    }

    @Test fun fileNameRejectsTraversalAndGarbage() {
        assertNull(clipFileName("file:///data/files/clips/../../databases/x.png"))
        assertNull(clipFileName("file:///data/files/clips/secret.txt"))
        assertNull(clipFileName("content://foo/bar"))
        assertNull(clipFileName(""))
    }

    @Test fun copyWithinLimit() {
        val out = ByteArrayOutputStream()
        assertTrue(copyLimited(ByteArrayInputStream(ByteArray(100) { 1 }), out, 100))
        assertEquals(100, out.size())
    }

    @Test fun copyOverLimitFails() {
        val out = ByteArrayOutputStream()
        assertFalse(copyLimited(ByteArrayInputStream(ByteArray(101) { 1 }), out, 100))
    }

    @Test fun copyEmptyFails() {
        assertFalse(copyLimited(ByteArrayInputStream(ByteArray(0)), ByteArrayOutputStream(), 100))
    }

    @Test fun sampleSizeIsPowerOfTwoAndKeepsTarget() {
        assertEquals(1, thumbnailSampleSize(100, 100, 160))
        assertEquals(4, thumbnailSampleSize(1000, 800, 160))
        assertEquals(1, thumbnailSampleSize(300, 300, 160))
        assertEquals(1, thumbnailSampleSize(0, 0, 160))
    }
}
