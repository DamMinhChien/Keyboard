package com.damminhchien.keyboard.clipboard

/** Thời gian giữ mục bảng tạm chưa ghim; mục đã ghim không bao giờ hết hạn. */
enum class ClipRetention(val label: String, val millis: Long) {
    MIN_15("15 phút", 15L * 60 * 1000),
    HOUR_1("1 giờ", 60L * 60 * 1000),
    DAY_1("1 ngày", 24L * 60 * 60 * 1000),
    WEEK_1("1 tuần", 7L * 24 * 60 * 60 * 1000),
    MONTH_1("1 tháng", 30L * 24 * 60 * 60 * 1000),
}
