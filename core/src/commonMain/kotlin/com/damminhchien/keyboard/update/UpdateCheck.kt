package com.damminhchien.keyboard.update

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Bản phát hành mới nhất trên GitHub Releases. */
data class ReleaseInfo(
    val tag: String,
    val pageUrl: String,
    /** Liên kết tải APK, null nếu bản phát hành không đính kèm APK. */
    val apkUrl: String?,
    val notes: String,
)

/** Kết quả một lần kiểm tra cập nhật. */
sealed interface UpdateResult {
    data class Available(val release: ReleaseInfo) : UpdateResult
    data object UpToDate : UpdateResult
    data object Failed : UpdateResult
}

/** Tách "v1.2.3-beta" thành các số [1, 2, 3] (bỏ hậu tố); null nếu không phải dạng số phiên bản. */
private fun parseVersion(text: String): List<Int>? {
    val core = text.trim().removePrefix("v").removePrefix("V").substringBefore('-').substringBefore('+')
    return core.split('.').map { it.toIntOrNull() ?: return null }
}

/** true khi các số của [remote] lớn hơn [current] (thiếu thành phần coi là 0); tag không hiểu được thì false. */
fun isNewerVersion(remote: String, current: String): Boolean {
    val r = parseVersion(remote) ?: return false
    val c = parseVersion(current) ?: return false
    for (i in 0 until maxOf(r.size, c.size)) {
        val diff = r.getOrElse(i) { 0 } - c.getOrElse(i) { 0 }
        if (diff != 0) return diff > 0
    }
    // Cùng số thì không mới hơn, kể cả bản tiền phát hành (1.0.0-beta so với 1.0.0).
    return false
}

private val lenientJson = Json { ignoreUnknownKeys = true }

/** Đọc phản hồi `GET /repos/{owner}/{repo}/releases/latest`; null khi JSON hỏng hoặc thiếu `tag_name`. */
fun parseLatestRelease(json: String): ReleaseInfo? = runCatching {
    val root = lenientJson.parseToJsonElement(json).jsonObject
    val tag = root.str("tag_name") ?: return null
    val apk = root["assets"]?.jsonArray
        ?.map { it.jsonObject }
        ?.firstOrNull { it.str("name")?.endsWith(".apk", ignoreCase = true) == true }
        ?.str("browser_download_url")
    ReleaseInfo(tag, root.str("html_url").orEmpty(), apk, cleanReleaseNotes(root.str("body").orEmpty()))
}.getOrNull()

private fun JsonObject.str(key: String): String? = this[key]?.jsonPrimitive?.takeIf { it.isString }?.content
