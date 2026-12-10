package com.damminhchien.keyboard.clipboard

import kotlin.test.Test
import kotlin.test.assertEquals

class ClipRetentionTest {
    @Test
    fun giaTri() {
        assertEquals(15 * 60_000L, ClipRetention.MIN_15.millis)
        assertEquals(3_600_000L, ClipRetention.HOUR_1.millis)
        assertEquals(86_400_000L, ClipRetention.DAY_1.millis)
        assertEquals(604_800_000L, ClipRetention.WEEK_1.millis)
        assertEquals(2_592_000_000L, ClipRetention.MONTH_1.millis)
        assertEquals(listOf("15 phút", "1 giờ", "1 ngày", "1 tuần", "1 tháng"), ClipRetention.entries.map { it.label })
    }
}
