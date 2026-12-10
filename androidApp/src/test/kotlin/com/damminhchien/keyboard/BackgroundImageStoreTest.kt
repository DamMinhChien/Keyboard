package com.damminhchien.keyboard

import kotlin.test.Test
import kotlin.test.assertEquals

class BackgroundImageStoreTest {
    @Test fun smallImage_keepsSize() = assertEquals(800 to 600, scaledSize(800, 600, 1280))

    @Test fun landscape_scalesLongEdgeToMax() = assertEquals(1280 to 720, scaledSize(4000, 2250, 1280))

    @Test fun portrait_scalesLongEdgeToMax() = assertEquals(720 to 1280, scaledSize(2250, 4000, 1280))

    @Test fun extremeAspect_neverReachesZero() = assertEquals(1280 to 1, scaledSize(100_000, 10, 1280))
}
