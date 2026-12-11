package com.damminhchien.keyboard.presentation

import com.damminhchien.keyboard.settings.OneHandedMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KeyboardMetricsTest {
    @Test fun keyHeight_defaultIs52() = assertEquals(52f, KeyboardMetrics.keyHeightDp(100, false), 0.001f)

    @Test fun keyHeight_scalesByPercent() {
        assertEquals(62.4f, KeyboardMetrics.keyHeightDp(120, false), 0.001f)
        assertEquals(36.4f, KeyboardMetrics.keyHeightDp(70, false), 0.001f)
    }

    @Test fun keyHeight_landscapeIs72PercentOfPortrait() =
        assertEquals(52f * 0.72f, KeyboardMetrics.keyHeightDp(100, true), 0.001f)

    @Test fun keyHeight_landscapeAndPercentCombine() =
        assertEquals(52f * 1.1f * 0.72f, KeyboardMetrics.keyHeightDp(110, true), 0.001f)

    @Test fun bodyRows_withAndWithoutNumberRow() {
        assertEquals(5, KeyboardMetrics.bodyRowCount(true))
        assertEquals(4, KeyboardMetrics.bodyRowCount(false))
    }

    @Test fun bodyHeight_isRowsTimesKeyHeight() =
        assertEquals(5 * 52f, KeyboardMetrics.bodyHeightDp(100, false, true), 0.001f)

    @Test fun oneHanded_keyAreaIs82Percent() {
        assertEquals(0.82f, KeyboardMetrics.ONE_HANDED_KEY_FRACTION, 0.0001f)
    }

    @Test fun nextOneHanded_cyclesOffRightLeftOff() {
        assertEquals(OneHandedMode.RIGHT, nextOneHanded(OneHandedMode.OFF))
        assertEquals(OneHandedMode.LEFT, nextOneHanded(OneHandedMode.RIGHT))
        assertEquals(OneHandedMode.OFF, nextOneHanded(OneHandedMode.LEFT))
    }

    @Test fun swappedOneHanded_flipsSide() {
        assertEquals(OneHandedMode.LEFT, swappedOneHanded(OneHandedMode.RIGHT))
        assertEquals(OneHandedMode.RIGHT, swappedOneHanded(OneHandedMode.LEFT))
        assertEquals(OneHandedMode.OFF, swappedOneHanded(OneHandedMode.OFF))
    }

    @Test fun dragSteps_truncatesTowardZeroAndKeepsRemainder() {
        assertEquals(0 to 5f, dragSteps(5f, 10f))
        val (steps, rest) = dragSteps(25f, 10f)
        assertEquals(2, steps)
        assertEquals(5f, rest, 0.001f)
        val (neg, negRest) = dragSteps(-25f, 10f)
        assertEquals(-2, neg)
        assertEquals(-5f, negRest, 0.001f)
    }

    @Test fun dragSteps_zeroStepIsSafe() = assertEquals(0 to 7f, dragSteps(7f, 0f))

    @Test fun previewRect_isScaledAndAboveKey() {
        val r = previewRect(keyLeft = 100f, keyTop = 200f, keyWidth = 40f, keyHeight = 50f, containerWidth = 400f)
        assertEquals(64f, r.width, 0.001f)
        assertEquals(80f, r.height, 0.001f)
        assertEquals(120f - 32f, r.left, 0.001f) // căn giữa theo phím
        assertEquals(120f, r.top, 0.001f) // đáy bong bóng chạm đỉnh phím
    }

    @Test fun previewRect_clampedInsideContainerWidth() {
        val left = previewRect(0f, 200f, 40f, 50f, 400f)
        assertEquals(0f, left.left, 0.001f)
        val right = previewRect(360f, 200f, 40f, 50f, 400f)
        assertEquals(400f - 64f, right.left, 0.001f)
    }

    @Test fun previewRect_topNeverNegative() {
        assertTrue(previewRect(10f, 20f, 40f, 50f, 400f).top >= 0f)
    }
}
