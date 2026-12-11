package com.damminhchien.keyboard.ui

import androidx.compose.ui.graphics.Color

/**
 * Màu dùng chung ngoài bảng màu Material của app (`ui/app/AppColors.kt`) và ngoài màu theme bàn phím
 * (`core/theme`). Màu cố định của một chỗ vẽ thì đặt ở đây, không viết `Color(0x...)` trong composable.
 */
object Palette {
    /** Nền nút xóa nhỏ trên ô emoji gần đây, chữ trên đó dùng [onDanger]. */
    val danger = Color(0xFFE53935)
    val onDanger = Color.White

    /** Lớp phủ tối (làm mờ ảnh nền, mép dưới phím cơ); độ trong suốt lấy từ [Alpha]. */
    val scrim = Color.Black

    /** Nền sáng của thanh điều hướng khi app ở chế độ sáng, để gò nổi lên khỏi nền. */
    val navSurfaceLight = Color.White

    /** Vòng sáng quanh nút đang chọn ở thanh điều hướng, khép kín (đầu = cuối). */
    val brandRing = listOf(
        Color(0xFF00E5FF),
        Color(0xFFBF5AF2),
        Color(0xFFFF2DAA),
        Color(0xFFFFD60A),
        Color(0xFF00E5FF),
    )

    /** Nền tối của khung bàn phím minh họa ở màn Thiết lập. */
    val heroGradient = listOf(Color(0xFF1B1C2B), Color(0xFF0C0D14))

    /** Bảng màu gợi ý khi chọn màu nền, phím, chữ trong trình sửa theme (ARGB). */
    val swatches = listOf(
        0xFF000000L, 0xFF2B2B2B, 0xFF616161, 0xFFFFFFFF, 0xFFF2F2F2, 0xFFE53935, 0xFFFF7043, 0xFFFFB300,
        0xFF43A047, 0xFF00ACC1, 0xFF1E88E5, 0xFF3949AB, 0xFF8E24AA, 0xFFD81B60, 0xFF6D4C41, 0xFFF8BBD0,
    )
}

/** Độ trong suốt dùng lại: đặt tên theo vai trò, không theo con số. */
object Alpha {
    /** Viền, đường kẻ nổi bật. */
    const val EMPHASIS = 0.9f

    /** Chữ phụ cần đọc rõ (nhãn ô cài đặt nhanh, chữ nút không hoạt động). */
    const val SECONDARY_TEXT = 0.75f

    /** Chữ và biểu tượng phụ trên bàn phím. */
    const val DIM_TEXT = 0.7f

    /** Đường kẻ, chữ mờ hơn. */
    const val MUTED_TEXT = 0.6f

    /** Chữ gợi ý trong ô nhập. */
    const val PLACEHOLDER = 0.55f

    /** Vùng chọn, đổ sáng quanh phím, bóng mép dưới. */
    const val GLOW = 0.35f

    /** Nền nhấn nhẹ của ô đang bật. */
    const val TINT = 0.28f

    /** Quầng sáng mờ quanh biểu tượng. */
    const val HALO = 0.25f
}
