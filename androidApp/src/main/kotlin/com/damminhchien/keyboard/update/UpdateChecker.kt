package com.damminhchien.keyboard.update

import android.util.Log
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
class UpdateChecker(private val currentVersion: String) {
    suspend fun check(): UpdateResult = withContext(Dispatchers.IO) {
        val body = try {
            download()
        } catch (e: IOException) {
            Log.w(TAG, "Không kiểm tra được bản mới", e)
            return@withContext UpdateResult.Failed
        }
        val release = parseLatestRelease(body) ?: return@withContext UpdateResult.Failed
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
        const val LATEST_RELEASE_URL = "https://api.github.com/repos/${AppInfo.GITHUB_REPO}/releases/latest"
        const val TIMEOUT_MILLIS = 10_000
    }
}
