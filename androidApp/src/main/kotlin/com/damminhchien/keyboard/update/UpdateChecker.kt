package com.damminhchien.keyboard.update

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.damminhchien.keyboard.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Hỏi GitHub Releases xem có bản mới không. Chỉ gọi từ màn hình ứng dụng, không bao giờ từ bàn phím;
 * yêu cầu không mang dữ liệu cá nhân nào ngoài địa chỉ IP và User-Agent chung.
 */
class UpdateChecker(context: Context, private val currentVersion: String) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Tự kiểm tra tối đa một lần mỗi [AUTO_CHECK_INTERVAL_MILLIS]. */
    fun isAutoCheckDue(nowMillis: Long): Boolean =
        nowMillis - prefs.getLong(KEY_LAST_CHECK, 0L) >= AUTO_CHECK_INTERVAL_MILLIS

    suspend fun check(nowMillis: Long): UpdateResult = withContext(Dispatchers.IO) {
        val body = try {
            download()
        } catch (e: IOException) {
            Log.w(TAG, "Không kiểm tra được bản mới", e)
            return@withContext UpdateResult.Failed
        }
        val release = parseLatestRelease(body) ?: return@withContext UpdateResult.Failed
        prefs.edit { putLong(KEY_LAST_CHECK, nowMillis) }
        if (isNewerVersion(release.tag, currentVersion)) UpdateResult.Available(release) else UpdateResult.UpToDate
    }

    private fun download(): String {
        val connection = URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", AppInfo.USER_AGENT)
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw IOException("HTTP $code")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TAG = "UpdateChecker"
        const val PREFS = "update_check"
        const val KEY_LAST_CHECK = "last_check_millis"
        const val LATEST_RELEASE_URL = "https://api.github.com/repos/${AppInfo.GITHUB_REPO}/releases/latest"
        const val TIMEOUT_MILLIS = 10_000
        const val AUTO_CHECK_INTERVAL_MILLIS = 24L * 60 * 60 * 1000
    }
}
