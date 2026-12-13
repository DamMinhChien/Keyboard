package com.damminhchien.keyboard.whatsnew

import android.content.Context
import androidx.core.content.edit

/** Nhớ phiên bản đã báo "Có gì mới" để mỗi bản chỉ hiện một lần. */
class WhatsNewStore(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun shouldShow(current: String): Boolean {
        val lastSeen = prefs.getString(KEY_LAST_SEEN, null)
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        val upgraded = info.lastUpdateTime > info.firstInstallTime
        if (lastSeen == null && !upgraded) {
            // Cài mới: ghi luôn để lần cài đè cùng bản sau này không bị tính là cập nhật.
            markSeen(current)
            return false
        }
        return shouldShowWhatsNew(lastSeen, current, upgraded)
    }

    fun markSeen(version: String) {
        prefs.edit { putString(KEY_LAST_SEEN, version) }
    }

    private companion object {
        const val PREFS = "whats_new"
        const val KEY_LAST_SEEN = "last_seen_version"
    }
}
