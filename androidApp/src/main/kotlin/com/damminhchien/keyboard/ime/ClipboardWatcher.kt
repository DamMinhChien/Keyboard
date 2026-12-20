package com.damminhchien.keyboard.ime

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.damminhchien.keyboard.clipboard.ClipItem
import com.damminhchien.keyboard.clipboard.ClipboardHistory
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.time.Duration.Companion.minutes

/**
 * Theo dõi clipboard hệ thống và giữ lịch sử bảng tạm (chữ và ảnh).
 * Mọi hàm công khai gọi trên luồng chính. Dữ liệu có thể nhạy cảm: chỉ lưu trong thư mục riêng của app,
 * tuyệt đối không ghi log nội dung.
 */
class ClipboardWatcher(
    private val context: Context,
    private val store: SettingsStore,
    private val panelData: PanelDataStore,
    private val images: ClipImageStore,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    /** Mọi I/O ảnh chạy tuần tự trên một luồng nền, giữ thứ tự như hàng đợi một luồng trước đây. */
    private val io = Dispatchers.IO.limitedParallelism(1)
    private var sweepJob: Job? = null
    private val ownAuthority = "${context.packageName}.clips"

    /** Nguồn ảnh vừa chép gần nhất, để một lần sao chép mà listener báo hai lần không thành hai mục. */
    private var lastImageSource: String? = null

    private var history by mutableStateOf(panelData.loadClipboard())

    /** Các mục để vẽ trong bảng tạm. */
    val items: List<ClipItem> get() = history.items

    private val listener = ClipboardManager.OnPrimaryClipChangedListener { onClipChanged() }

    init {
        // Dọn tệp ảnh mồ côi và mục ảnh mất tệp (bộ nhớ app bị xoá một phần).
        val alive = history.items.filter { !it.isImage || images.exists(it.imageUri!!) }
        if (alive.size != history.items.size) history = history.copy(items = alive)
        val aliveUris = alive.mapNotNull { it.imageUri }
        scope.launch(io) {
            images.encryptLegacy()
            images.retainOnly(aliveUris)
        }
    }

    fun start() {
        clipboard.addPrimaryClipChangedListener(listener)
        registerScreenshotObserver()
    }

    fun stop() {
        clipboard.removePrimaryClipChangedListener(listener)
        unregisterScreenshotObserver()
        sweepJob?.cancel()
    }

    /** Bàn phím hiện: dọn ngay rồi mỗi phút dọn một lần. */
    fun startSweeping() {
        sweepJob?.cancel()
        sweepJob = scope.launch {
            while (isActive) {
                sweep()
                delay(SWEEP_INTERVAL)
            }
        }
    }

    fun stopSweeping() {
        sweepJob?.cancel()
    }

    /** Xoá mục hết hạn và những mục không còn được phép lưu theo cài đặt hiện tại. */
    fun sweep() {
        val s = store.settings.value
        var next = history
        if (!s.clipboardHistory) {
            next = next.cleared()
        } else {
            if (!s.clipboardImages) {
                next = next.items.filter { it.isImage && !it.pinned }.fold(next) { h, item -> h.removed(item.key) }
            }
            next = next.expired(clock(), s.clipboardRetention.millis)
        }
        commit(next)
    }

    fun pin(key: String) = commit(history.pinned(key))

    fun unpin(key: String) = commit(history.unpinned(key, clock()))

    fun remove(key: String) = commit(history.removed(key))

    fun clear() = commit(history.cleared())

    /** Đặt lịch sử mới, lưu lại và xoá tệp ảnh vừa bị loại khỏi lịch sử. */
    private fun commit(next: ClipboardHistory) {
        if (next == history) return
        val lost = history.imageUrisNotIn(next)
        history = next
        panelData.saveClipboard(next)
        if (lost.isNotEmpty()) scope.launch(io) { lost.forEach(images::delete) }
    }

    /**
     * Bàn phím hiện: bắt kịp clip được chép lúc tiến trình bàn phím chưa chạy (listener không báo được).
     * Chỉ nhận clip mới hơn clip đã xử lý lần trước, để mở bàn phím nhiều lần không làm mục cũ "mới" lại.
     */
    fun catchUp() {
        checkRecentScreenshot()
        val clip = runCatching { clipboard.primaryClip }.getOrNull() ?: return
        if (clip.itemCount == 0) return
        if (clip.description.timestamp <= panelData.loadLastClipTimestamp()) return
        onClipChanged()
    }

    private fun processClipItem(item: ClipData.Item, description: ClipDescription, s: KeyboardSettings): Boolean {
        val uri = item.uri ?: item.text?.toString()?.takeIf { it.startsWith("content://") || it.startsWith("file://") }?.let(Uri::parse) ?: return false
        val imageMime = description.filterMimeTypes("image/*")?.firstOrNull() ?: "image/png"
        val strUri = uri.toString()
        val isImage = description.hasMimeType("image/*") || "image" in strUri || "media" in strUri
        if (isImage) {
            if (uri.authority == ownAuthority) return true
            if (s.clipboardImages) copyImage(uri, imageMime)
            return true
        }
        return false
    }

    private fun onClipChanged() {
        val s = store.settings.value
        val clip = runCatching { clipboard.primaryClip }.getOrNull() ?: return
        if (clip.itemCount == 0) return
        panelData.saveLastClipTimestamp(clip.description.timestamp)
        if (!s.clipboardHistory) return
        val description = clip.description
        // Nguồn đánh dấu nhạy cảm (mật khẩu, mã OTP của trình quản lý mật khẩu...): không lưu.
        if (description.extras?.getBoolean(EXTRA_IS_SENSITIVE, false) == true) return
        for (i in 0 until clip.itemCount) {
            if (processClipItem(clip.getItemAt(i), description, s)) return
        }
        val text = clip.getItemAt(0).text?.toString() ?: return
        commit(history.added(text, clock()))
    }

    private var screenshotObserver: ContentObserver? = null

    private fun registerScreenshotObserver() {
        if (screenshotObserver != null) return
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                if (uri != null) {
                    processDirectUri(uri)
                }
                checkRecentScreenshot()
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                true,
                observer,
            )
            screenshotObserver = observer
        } catch (_: Exception) {
            // Thiết bị không hỗ trợ hoặc từ chối ContentObserver
        }
    }

    private fun processDirectUri(uri: Uri) {
        val s = store.settings.value
        if (!s.clipboardHistory || !s.clipboardImages) return
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATA,
            "relative_path",
        )
        try {
            val cursor = context.contentResolver.query(uri, projection, null, null, null) ?: return
            cursor.use(::processScreenshotCursor)
        } catch (_: Exception) {
            // Lỗi khi truy vấn URI trực tiếp
        }
    }

    private fun unregisterScreenshotObserver() {
        screenshotObserver?.let {
            try {
                context.contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
                // Bỏ qua nếu đã bị unregister
            }
            screenshotObserver = null
        }
    }

    private fun checkRecentScreenshot() {
        val s = store.settings.value
        if (!s.clipboardHistory || !s.clipboardImages) return
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATA,
            "relative_path",
        )
        try {
            val cursor = context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC",
            ) ?: return
            cursor.use(::processScreenshotCursor)
        } catch (_: Exception) {
            // Bỏ qua nếu không có quyền đọc MediaStore
        }
    }

    private fun isScreenshot(name: String, path: String, rel: String): Boolean {
        val n = name.lowercase(Locale.ROOT)
        val p = path.lowercase(Locale.ROOT)
        val r = rel.lowercase(Locale.ROOT)
        return "screenshot" in n || "screenshot" in p || "screenshot" in r ||
            "screenshots" in r || "screencapture" in r || "screen_capture" in r ||
            "screen" in n || "screen" in r || "anh_man_hinh" in n || "anhmanhinh" in n
    }

    private fun getEffectiveDateSec(cursor: android.database.Cursor, dateIdx: Int, takenIdx: Int): Long {
        val dateAddedSec = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
        val dateTakenSec = if (takenIdx >= 0) cursor.getLong(takenIdx) / 1000 else 0L
        return if (dateAddedSec > 0) dateAddedSec else dateTakenSec
    }

    private fun processScreenshotCursor(cursor: android.database.Cursor) {
        if (!cursor.moveToFirst()) return
        val idIdx = cursor.getColumnIndex(MediaStore.Images.Media._ID)
        val dateIdx = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
        val takenIdx = cursor.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN)
        if (idIdx < 0) return

        val mimeIdx = cursor.getColumnIndex(MediaStore.Images.Media.MIME_TYPE)
        val nameIdx = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
        val pathIdx = cursor.getColumnIndex(MediaStore.Images.Media.DATA)
        val relIdx = cursor.getColumnIndex("relative_path")

        val id = cursor.getLong(idIdx)
        val effectiveDateSec = getEffectiveDateSec(cursor, dateIdx, takenIdx)

        val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "image/png" else "image/png"
        val displayName = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
        val dataPath = if (pathIdx >= 0) cursor.getString(pathIdx) ?: "" else ""
        val relativePath = if (relIdx >= 0) cursor.getString(relIdx) ?: "" else ""

        val nowSec = clock() / 1000
        val ageSec = if (effectiveDateSec > 0) abs(nowSec - effectiveDateSec) else 0L

        if (ageSec <= MAX_SCREENSHOT_AGE_SEC && isScreenshot(displayName, dataPath, relativePath)) {
            val contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
            copyImage(contentUri, mime)
        }
    }

    private fun copyImage(source: Uri, mime: String) {
        val key = source.toString()
        if (key == lastImageSource) return
        lastImageSource = key
        // Mở luồng đọc NGAY (luồng chính): app nguồn hay đặt clip khác liền sau, lúc đó quyền đọc URI bị thu hồi.
        val input = images.open(source) ?: return
        scope.launch {
            val saved = withContext(io) { images.saveFrom(input, mime) } ?: return@launch
            onImageSaved(saved, store.settings.value)
        }
    }

    private fun onImageSaved(fileUri: String, s: KeyboardSettings) {
        if (!s.clipboardHistory || !s.clipboardImages) {
            scope.launch(io) { images.delete(fileUri) }
            return
        }
        commit(history.addedImage(fileUri, clock()))
    }

    private companion object {
        val SWEEP_INTERVAL = 1.minutes
        const val MAX_SCREENSHOT_AGE_SEC = 600L

        /** Giá trị của `ClipDescription.EXTRA_IS_SENSITIVE` (API 33), dùng chuỗi để chạy được mọi phiên bản. */
        const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"
    }
}
