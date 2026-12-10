package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.clipboard.ClipItem
import com.damminhchien.keyboard.clipboard.ClipboardHistory
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PanelDataStoreTest {
    private val testBox = testSecretBox()

    @Test fun clipboard_isStoredEncrypted_noPlaintextInPrefs() {
        val backing = MapSettings()
        PanelDataStore(backing, testBox).saveClipboard(
            ClipboardHistory(items = listOf(ClipItem("mật khẩu-bí-mật-123", createdAt = 1))),
        )
        val raw = backing.getString("clipboard_history_v2", "")
        assertTrue(raw.startsWith("enc1:"))
        assertTrue("bí-mật" !in raw)
    }

    @Test fun clipboard_legacyPlaintextIsReadAndRewrittenEncrypted() {
        val backing = MapSettings()
        val history = ClipboardHistory(items = listOf(ClipItem("cũ chưa mã hóa", createdAt = 3)))
        backing.putString("clipboard_history_v2", com.damminhchien.keyboard.clipboard.ClipboardCodec.encode(history))
        assertEquals(history, PanelDataStore(backing, testBox).loadClipboard())
        val raw = backing.getString("clipboard_history_v2", "")
        assertTrue(raw.startsWith("enc1:"))
        assertEquals(history, PanelDataStore(backing, testBox).loadClipboard())
    }

    @Test fun clipboard_wrongKeyGivesEmpty_andNextSaveRecovers() {
        val backing = MapSettings()
        PanelDataStore(backing, testBox).saveClipboard(ClipboardHistory(items = listOf(ClipItem("a", createdAt = 1))))
        val other = PanelDataStore(backing, testSecretBox())
        assertTrue(other.loadClipboard().items.isEmpty())
        val fresh = ClipboardHistory(items = listOf(ClipItem("b", createdAt = 2)))
        other.saveClipboard(fresh)
        assertEquals(fresh, other.loadClipboard())
    }

    @Test fun clipboard_tamperedValueGivesEmpty() {
        val backing = MapSettings()
        PanelDataStore(backing, testBox).saveClipboard(ClipboardHistory(items = listOf(ClipItem("a", createdAt = 1))))
        val raw = backing.getString("clipboard_history_v2", "")
        backing.putString("clipboard_history_v2", raw.dropLast(6) + "AAAAA=")
        assertTrue(PanelDataStore(backing, testBox).loadClipboard().items.isEmpty())
    }

    @Test fun clipboard_keystoreFailureDoesNotWritePlaintext() {
        val backing = MapSettings()
        val broken = SecretBox { throw java.security.KeyStoreException("hỏng") }
        PanelDataStore(backing, broken).saveClipboard(ClipboardHistory(items = listOf(ClipItem("x", createdAt = 1))))
        assertTrue(!backing.hasKey("clipboard_history_v2"))
    }
    @Test fun lastClipTimestamp_defaultsToZeroAndRoundTrips() {
        val store = PanelDataStore(MapSettings(), testBox)
        assertEquals(0L, store.loadLastClipTimestamp())
        store.saveLastClipTimestamp(1_700_000_000_123L)
        assertEquals(1_700_000_000_123L, store.loadLastClipTimestamp())
    }

    @Test fun emptyByDefault() {
        val store = PanelDataStore(MapSettings(), testBox)
        assertTrue(store.loadClipboard().items.isEmpty())
        assertTrue(store.loadRecentEmojis().isEmpty())
    }

    @Test fun clipboardRoundTrips() {
        val backing = MapSettings()
        val history = ClipboardHistory(
            items = listOf(
                ClipItem("ghim: có dấu hai chấm", pinned = true, createdAt = 5),
                ClipItem("", imageUri = "file:///x/123e4567-e89b-12d3-a456-426614174000.png", createdAt = 9),
                ClipItem("thường", createdAt = 7),
            ),
        )
        PanelDataStore(backing, testBox).saveClipboard(history)
        assertEquals(history, PanelDataStore(backing, testBox).loadClipboard())
    }

    @Test fun corruptClipboardGivesEmpty() {
        val backing = MapSettings()
        backing.putString("clipboard_history_v2", "!!rác")
        assertTrue(PanelDataStore(backing, testBox).loadClipboard().items.isEmpty())
    }

    @Test fun recentEmojisRoundTrip() {
        val backing = MapSettings()
        PanelDataStore(backing, testBox).saveRecentEmojis(listOf("😀", "👍", "a:b"))
        assertEquals(listOf("😀", "👍", "a:b"), PanelDataStore(backing, testBox).loadRecentEmojis())
    }

    @Test fun migrate_movesPanelDataToNewStoreAndLeavesSettings() {
        val old = MapSettings()
        PanelDataStore(old, testBox).saveRecentEmojis(listOf("😀"))
        PanelDataStore(old, testBox).saveLastClipTimestamp(42L)
        old.putString("themeId", "dark")
        val fresh = MapSettings()
        PanelDataStore.migrate(old, fresh)
        assertEquals(listOf("😀"), PanelDataStore(fresh, testBox).loadRecentEmojis())
        assertEquals(42L, PanelDataStore(fresh, testBox).loadLastClipTimestamp())
        assertTrue(PanelDataStore(old, testBox).loadRecentEmojis().isEmpty())
        assertEquals("dark", old.getStringOrNull("themeId"))
    }

    @Test fun migrate_neverOverwritesNewerData() {
        val old = MapSettings()
        PanelDataStore(old, testBox).saveRecentEmojis(listOf("old"))
        val fresh = MapSettings()
        PanelDataStore(fresh, testBox).saveRecentEmojis(listOf("new"))
        PanelDataStore.migrate(old, fresh)
        assertEquals(listOf("new"), PanelDataStore(fresh, testBox).loadRecentEmojis())
    }
}
