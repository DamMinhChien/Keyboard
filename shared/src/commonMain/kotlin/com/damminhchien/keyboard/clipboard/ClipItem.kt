package com.damminhchien.keyboard.clipboard

/**
 * Một mục bảng tạm.
 * - Mục chữ: [imageUri] = null, nội dung ở [text].
 * - Mục ảnh: [imageUri] là URI tệp ảnh trong thư mục riêng của app, [text] để trống.
 * [createdAt] là thời điểm (mili giây) mục được thêm hoặc đưa lại lên đầu, dùng để tính hết hạn.
 */
data class ClipItem(
    val text: String,
    val pinned: Boolean = false,
    val imageUri: String? = null,
    val createdAt: Long = 0L,
) {
    val isImage: Boolean get() = imageUri != null

    /** Danh tính mục: chữ cho mục chữ, URI cho mục ảnh. Cũng là giá trị truyền trong KeyAction.Clip. */
    val key: String get() = imageUri ?: text
}
