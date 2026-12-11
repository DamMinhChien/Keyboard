package com.damminhchien.keyboard.presentation

/** Đổi quãng kéo tích luỹ [accumulated] (px) thành số bước ký tự (cắt về 0) và phần dư. */
fun dragSteps(accumulated: Float, stepPx: Float): Pair<Int, Float> {
    if (stepPx <= 0f) return 0 to accumulated
    val steps = (accumulated / stepPx).toInt()
    return steps to (accumulated - steps * stepPx)
}
