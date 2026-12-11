package com.damminhchien.keyboard.clipboard

/** Thời gian giữ mục bảng tạm chưa ghim; mục đã ghim không bao giờ hết hạn. */
enum class ClipRetention(val millis: Long) {
    MIN_15(15L * 60 * 1000),
    HOUR_1(60L * 60 * 1000),
    DAY_1(24L * 60 * 60 * 1000),
    WEEK_1(7L * 24 * 60 * 60 * 1000),
    MONTH_1(30L * 24 * 60 * 60 * 1000),
}
