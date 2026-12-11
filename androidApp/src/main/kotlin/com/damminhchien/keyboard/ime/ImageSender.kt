package com.damminhchien.keyboard.ime

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import com.damminhchien.keyboard.R
import java.io.File

/** Đưa ảnh (từ bảng tạm) và sticker vào ô nhập; ô không nhận ảnh thì chuyển vào clipboard để dán tay. */
internal class ImageSender(
    private val context: Context,
    private val images: ClipImageStore,
    private val stickers: StickerLibrary,
    private val notice: NoticeBoard,
    private val finishComposing: () -> Unit,
) {
    /** Chạm mục ảnh trong bảng tạm. Tệp lưu đã mã hóa nên giải mã ra bản tạm rồi chia sẻ bản đó. */
    fun pasteImage(fileUri: String, ic: InputConnection?, info: EditorInfo?) {
        val file = images.fileFor(fileUri)?.takeIf { it.isFile }
        val mime = file?.let { mimeForExtension(it.extension) }
        if (file == null || mime == null) {
            notice.show(context.getString(R.string.notice_image_missing))
            return
        }
        val shared = images.exportForPaste(fileUri)
        if (shared == null) {
            notice.show(context.getString(R.string.notice_image_unreadable))
            return
        }
        val contentUri = shareUri(shared) ?: return
        commit(contentUri, mime, ic, info)
    }

    /** Sticker/GIF nằm sẵn trong thư mục FileProvider chia sẻ nên không cần bản tạm. */
    fun sendSticker(name: String, ic: InputConnection?, info: EditorInfo?) {
        val file = stickers.fileFor(name)
        val mime = file?.let { mimeForExtension(it.extension) }
        val uri = file?.let(::shareUri)
        if (uri == null || mime == null) {
            notice.show(context.getString(R.string.notice_sticker_missing))
            stickers.refresh()
        } else {
            commit(uri, mime, ic, info)
        }
    }

    private companion object {
        const val TAG = "ImageSender"
    }

    private fun shareUri(file: File): Uri? = try {
        FileProvider.getUriForFile(context, "${context.packageName}.clips", file)
    } catch (e: IllegalArgumentException) {
        // Tệp nằm ngoài thư mục FileProvider khai báo: coi như không chia sẻ được.
        Log.w(TAG, "Không chia sẻ được ${file.name}", e)
        null
    }

    private fun commit(contentUri: Uri, mime: String, ic: InputConnection?, info: EditorInfo?) {
        finishComposing()
        if (ic != null && info != null && commitToEditor(contentUri, mime, ic, info)) return
        val label = context.getString(R.string.clip_image_label)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newUri(context.contentResolver, label, contentUri))
        notice.show(context.getString(R.string.notice_image_not_accepted))
    }

    private fun commitToEditor(contentUri: Uri, mime: String, ic: InputConnection, info: EditorInfo): Boolean {
        val accepted = EditorInfoCompat.getContentMimeTypes(info).any { ClipDescription.compareMimeTypes(mime, it) }
        if (!accepted) return false
        val description = ClipDescription(context.getString(R.string.clip_image_label), arrayOf(mime))
        val content = InputContentInfoCompat(contentUri, description, null)
        val flags = InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
        return InputConnectionCompat.commitContent(ic, info, content, flags, null)
    }
}
