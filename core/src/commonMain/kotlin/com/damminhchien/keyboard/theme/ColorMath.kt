package com.damminhchien.keyboard.theme

import kotlin.math.abs
import kotlin.math.roundToInt

/** Màu ARGB (0xAARRGGBB) từ HSV: [h] trong 0..360, [s] và [v] trong 0..1; alpha luôn 0xFF. */
fun hsvToArgb(h: Float, s: Float, v: Float): Long {
    val hue = ((h % 360f) + 360f) % 360f
    val sat = s.coerceIn(0f, 1f)
    val value = v.coerceIn(0f, 1f)
    val c = value * sat
    val x = c * (1f - abs((hue / 60f) % 2f - 1f))
    val m = value - c
    val (r, g, b) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    fun ch(f: Float) = ((f + m) * 255f).roundToInt().coerceIn(0, 255).toLong()
    return 0xFF000000L or (ch(r) shl 16) or (ch(g) shl 8) or ch(b)
}

/** HSV (h 0..360, s 0..1, v 0..1) của màu [argb], bỏ qua alpha. */
fun argbToHsv(argb: Long): Triple<Float, Float, Float> {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val d = max - min
    val h = when {
        d == 0f -> 0f
        max == r -> 60f * (((g - b) / d) % 6f)
        max == g -> 60f * ((b - r) / d + 2f)
        else -> 60f * ((r - g) / d + 4f)
    }
    return Triple(if (h < 0f) h + 360f else h, if (max == 0f) 0f else d / max, max)
}

/** Giữ RGB của [argb], đặt alpha theo [percent] (0..100). */
fun withAlphaPercent(argb: Long, percent: Int): Long {
    val a = (percent.coerceIn(0, 100) * 255 / 100).toLong()
    return (a shl 24) or (argb and 0x00FFFFFFL)
}

/** Trộn RGB của [a] và [b] theo [t] (0 là [a], 1 là [b]); alpha kết quả luôn 0xFF. */
fun mixRgb(a: Long, b: Long, t: Float): Long {
    fun ch(shift: Int): Long {
        val x = ((a shr shift) and 0xFF).toFloat()
        val y = ((b shr shift) and 0xFF).toFloat()
        return (x + (y - x) * t.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255).toLong()
    }
    return 0xFF000000L or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
}
