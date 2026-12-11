package com.damminhchien.keyboard.ime

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.damminhchien.keyboard.clipboard.ClipItem
import com.damminhchien.keyboard.clipboard.ClipboardHistory
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    @OptIn(ExperimentalCoroutinesApi::class)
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
    }

    fun stop() {
        clipboard.removePrimaryClipChangedListener(listener)
        sweepJob?.cancel()
    }

    /** Bàn phím hiện: dọn ngay rồi mỗi phút dọn một lần. */
    fun startSweeping() {
        sweepJob?.cancel()
        sweepJob = scope.launch {
            while (isActive) {
                sweep()
                delay(SWEEP_INTERVAL_MS)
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
        val clip = runCatching { clipboard.primaryClip }.getOrNull() ?: return
        if (clip.itemCount == 0) return
        if (clip.description.timestamp <= panelData.loadLastClipTimestamp()) return
        onClipChanged()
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
        val item = clip.getItemAt(0)
        val uri = item.uri
        val imageMime = description.filterMimeTypes("image/*")?.firstOrNull()
        if (uri != null && imageMime != null) {
            // Ảnh do chính bàn phím vừa đặt vào clipboard (đường dán thủ công) thì không lưu lại.
            if (uri.authority == ownAuthority) return
            if (s.clipboardImages) copyImage(uri, imageMime)
            return
        }
        val text = item.text?.toString() ?: return
        commit(history.added(text, clock()))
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
        const val SWEEP_INTERVAL_MS = 60_000L

        /** Giá trị của `ClipDescription.EXTRA_IS_SENSITIVE` (API 33), dùng chuỗi để chạy được mọi phiên bản. */
        const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"
    }
}
