package com.damminhchien.keyboard.ime

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StickerStoreTest {
    @Test fun nhanGifPngJpegWebp() {
        assertEquals("gif", stickerExtension("image/gif"))
        assertEquals("png", stickerExtension("image/png"))
        assertEquals("jpg", stickerExtension("image/jpeg"))
        assertEquals("webp", stickerExtension("image/webp"))
    }

    @Test fun tuChoiLoaiKhac() {
        assertNull(stickerExtension("image/svg+xml"))
        assertNull(stickerExtension("video/mp4"))
        assertNull(stickerExtension(null))
    }

    @Test fun tenHopLeDoAppTao() {
        assertTrue(isSafeStickerName("123e4567-e89b-12d3-a456-426614174000.gif"))
    }

    @Test fun tenCoDuongDanBiChan() {
        assertFalse(isSafeStickerName("../clips/a.gif"))
        assertFalse(isSafeStickerName("123e4567-e89b-12d3-a456-426614174000/../x.gif"))
        assertFalse(isSafeStickerName("abc.gif"))
        assertFalse(isSafeStickerName(""))
    }

    @Test fun duoiLaBiChan() {
        assertFalse(isSafeStickerName("123e4567-e89b-12d3-a456-426614174000.exe"))
    }
}
