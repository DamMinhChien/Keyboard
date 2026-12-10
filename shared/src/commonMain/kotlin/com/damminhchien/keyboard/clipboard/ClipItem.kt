package com.damminhchien.keyboard.clipboard

/** Một mục bảng tạm. Mục đã ghim được lưu lại; mục thường chỉ sống trong bộ nhớ. */
data class ClipItem(val text: String, val pinned: Boolean = false)
