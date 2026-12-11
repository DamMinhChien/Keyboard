package com.damminhchien.keyboard.ui

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.keyboard.ui.FontSize

/*
 * Kích thước dùng chung cho mọi màn và bàn phím. Cần số mới thì thêm vào đây, không viết thẳng `N.dp` / `N.sp`
 * trong composable, để đổi một chỗ là đồng bộ cả app.
 */

/** Khoảng cách: padding, khoảng hở giữa các phần tử (lưới 4 dp, thêm bậc 2 và 6 cho bàn phím chật). */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 6.dp
    val md = 8.dp
    val lg = 12.dp
    val xl = 16.dp
    val xxl = 20.dp
    val xxxl = 24.dp
    val huge = 32.dp
}

/** Bo góc của thẻ, nút, ô. */
object Corner {
    val xxs = 2.dp
    val xs = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 18.dp
    val xxl = 24.dp
    val xxxl = 28.dp
}

/** Cỡ biểu tượng. */
object IconSize {
    val sm = 14.dp
    val md = 16.dp
    val lg = 22.dp
    val xl = 24.dp
    val xxl = 28.dp
}

/** Kích thước vùng chạm và ô biểu tượng. */
object ControlSize {
    val touchTarget = 48.dp
    val touchTargetCompact = 44.dp
    val iconBox = 40.dp
    val chipHeight = 34.dp
    val badgeLarge = 30.dp
    val badgeSmall = 26.dp

    /** Rộng cố định của nhãn MỚI / CHỈNH / SỬA để chữ các dòng thẳng cột. */
    val tagWidth = 60.dp
}

/** Độ dày viền: thường và nổi bật (mục đang chọn). */
object BorderWidth {
    val thin = 1.dp
    val medium = 1.5.dp
    val thick = 3.dp
}

/** Cỡ chữ cố định (bàn phím không co theo cỡ chữ hệ thống). */
object FontSize {
    val xxs = 10.sp
    val xs = 11.sp
    val sm = 12.sp
    val md = 13.sp
    val lg = 14.sp
    val xl = 15.sp
    val xxl = 16.sp
    val title = 18.sp
    val heading = 20.sp
    val emoji = 26.sp
    val emojiLarge = 28.sp
    val display = 30.sp
}
