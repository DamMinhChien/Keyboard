package com.damminhchien.keyboard.presentation

import com.damminhchien.keyboard.settings.OneHandedMode

/** Số đo thuần của bàn phím (đơn vị dp, dùng Float để test không cần Compose). */
object KeyboardMetrics {
    const val BASE_KEY_HEIGHT_DP = 52f
    const val LANDSCAPE_FACTOR = 0.72f

    /** Chế độ một tay: vùng phím chiếm phần này của bề rộng, phần còn lại là cột nút. */
    const val ONE_HANDED_KEY_FRACTION = 0.82f

    /** Kéo ngang trên phím cách: mỗi bấy nhiêu dp thì dời con trỏ một ký tự. */
    const val CURSOR_STEP_DP = 10f

    /** Bong bóng phóng to phím so với phím. */
    const val PREVIEW_SCALE = 1.6f

    /** Chiều cao một phím: 52dp x phần trăm chiều cao, ngang thì x 0.72. */
    fun keyHeightDp(heightPercent: Int, landscape: Boolean): Float =
        BASE_KEY_HEIGHT_DP * heightPercent / 100f * (if (landscape) LANDSCAPE_FACTOR else 1f)

    /** Số hàng phím của thân: 4 hàng chính cộng hàng số (nếu bật). */
    fun bodyRowCount(numberRowShown: Boolean): Int = if (numberRowShown) 5 else 4

    fun bodyHeightDp(heightPercent: Int, landscape: Boolean, numberRowShown: Boolean): Float =
        bodyRowCount(numberRowShown) * keyHeightDp(heightPercent, landscape)
}

/** Nút một tay trên thanh công cụ: OFF thành RIGHT, RIGHT thành LEFT, LEFT thành OFF. */
fun nextOneHanded(mode: OneHandedMode): OneHandedMode = when (mode) {
    OneHandedMode.OFF -> OneHandedMode.RIGHT
    OneHandedMode.RIGHT -> OneHandedMode.LEFT
    OneHandedMode.LEFT -> OneHandedMode.OFF
}

/** Nút đổi bên trong chế độ một tay; OFF giữ nguyên. */
fun swappedOneHanded(mode: OneHandedMode): OneHandedMode = when (mode) {
    OneHandedMode.OFF -> OneHandedMode.OFF
    OneHandedMode.LEFT -> OneHandedMode.RIGHT
    OneHandedMode.RIGHT -> OneHandedMode.LEFT
}
