package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.clipboard.ClipItem
import com.damminhchien.keyboard.clipboard.ClipboardHistory
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PanelDataStoreTest {
    @Test fun lastClipTimestamp_defaultsToZeroAndRoundTrips() {
        val store = PanelDataStore(MapSettings())
        assertEquals(0L, store.loadLastClipTimestamp())
        store.saveLastClipTimestamp(1_700_000_000_123L)
        assertEquals(1_700_000_000_123L, store.loadLastClipTimestamp())
    }

    @Test fun emptyByDefault() {
        val store = PanelDataStore(MapSettings())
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
        PanelDataStore(backing).saveClipboard(history)
        assertEquals(history, PanelDataStore(backing).loadClipboard())
    }

    @Test fun corruptClipboardGivesEmpty() {
        val backing = MapSettings()
        backing.putString("clipboard_history_v2", "!!rác")
        assertTrue(PanelDataStore(backing).loadClipboard().items.isEmpty())
    }

    @Test fun recentEmojisRoundTrip() {
        val backing = MapSettings()
        PanelDataStore(backing).saveRecentEmojis(listOf("😀", "👍", "a:b"))
        assertEquals(listOf("😀", "👍", "a:b"), PanelDataStore(backing).loadRecentEmojis())
    }

    @Test fun migrate_movesPanelDataToNewStoreAndLeavesSettings() {
        val old = MapSettings()
        PanelDataStore(old).saveRecentEmojis(listOf("😀"))
        PanelDataStore(old).saveLastClipTimestamp(42L)
        old.putString("themeId", "dark")
        val fresh = MapSettings()
        PanelDataStore.migrate(old, fresh)
        assertEquals(listOf("😀"), PanelDataStore(fresh).loadRecentEmojis())
        assertEquals(42L, PanelDataStore(fresh).loadLastClipTimestamp())
        assertTrue(PanelDataStore(old).loadRecentEmojis().isEmpty())
        assertEquals("dark", old.getStringOrNull("themeId"))
    }

    @Test fun migrate_neverOverwritesNewerData() {
        val old = MapSettings()
        PanelDataStore(old).saveRecentEmojis(listOf("old"))
        val fresh = MapSettings()
        PanelDataStore(fresh).saveRecentEmojis(listOf("new"))
        PanelDataStore.migrate(old, fresh)
        assertEquals(listOf("new"), PanelDataStore(fresh).loadRecentEmojis())
    }
}
