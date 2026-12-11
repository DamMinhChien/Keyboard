package com.damminhchien.keyboard.whatsnew

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WhatsNewPolicyTest {
    @Test fun capNhatTuBanDaXemThiHien() = assertTrue(shouldShowWhatsNew("1.0.0", "1.1.0", upgraded = true))

    @Test fun daXemBanNayRoiThiKhongHien() = assertFalse(shouldShowWhatsNew("1.1.0", "1.1.0", upgraded = true))

    @Test fun caiMoiHoanToanThiKhongHien() = assertFalse(shouldShowWhatsNew(null, "1.0.0", upgraded = false))

    /** Người đang dùng bản cũ chưa có tính năng này: chưa ghi gì nhưng máy đã có app từ trước. */
    @Test fun capNhatLanDauKhiChuaTungGhiThiHien() = assertTrue(shouldShowWhatsNew(null, "1.1.0", upgraded = true))

    @Test fun khongBietPhienBanThiKhongHien() = assertFalse(shouldShowWhatsNew("1.0.0", "", upgraded = true))

    @Test fun haXuongBanCuCungHienDeKhongBoSotGhiChu() = assertTrue(shouldShowWhatsNew("1.2.0", "1.1.0", upgraded = true))
}
