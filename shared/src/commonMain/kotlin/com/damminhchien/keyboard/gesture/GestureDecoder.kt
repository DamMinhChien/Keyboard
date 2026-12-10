package com.damminhchien.keyboard.gesture

import com.damminhchien.keyboard.suggest.WordEntry
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Giải mã nét vuốt thành từ: so hình dạng nét tay với "đường lý tưởng" qua tâm phím của từng từ,
 * cộng thêm ưu tiên theo tần suất. Logic thuần, không phụ thuộc Android.
 *
 * Điểm (càng thấp càng tốt) = khoảng cách hình dạng + [END_WEIGHT] × lệch hai đầu
 * + [MISS_WEIGHT] × phần nét bỏ xa chữ giữa − [FREQ_WEIGHT] × ln(1 + tần suất).
 * Các hằng số được chỉnh trên bố cục QWERTY giả lập (xem GestureDecoderTest).
 */
class GestureDecoder(entries: List<WordEntry>) {

    /** Một từ đã chuẩn bị sẵn: chữ thường, bỏ nháy đơn, gộp chữ lặp liền nhau. */
    private class Candidate(val word: String, val letters: CharArray, val prior: Float)

    /** Từ điển chia theo chữ cái đầu, để mỗi lần giải mã chỉ xét từ có đầu gần điểm bắt đầu. */
    private val byFirstLetter: Map<Char, List<Candidate>> = entries
        .mapNotNull { entry ->
            val letters = collapse(entry.word)
            if (letters.size < 2) {
                null
            } else {
                val prior = FREQ_WEIGHT * ln(1.0 + max(0, entry.frequency)).toFloat()
                Candidate(entry.word, letters, prior)
            }
        }
        .groupBy { it.letters[0] }

    /**
     * Trả về tối đa [limit] từ khác nhau (giữ nguyên chữ hoa/thường như trong từ điển), tốt nhất trước.
     * [path] và [keyCenters] cùng hệ tọa độ px; [keyCenters] dùng chữ thường làm khóa.
     */
    fun decode(
        path: List<GesturePoint>,
        keyCenters: Map<Char, GesturePoint>,
        keyWidth: Float,
        limit: Int = 3,
    ): List<String> {
        if (keyWidth <= 0f || path.size < 2 || limit <= 0) return emptyList()
        if (pathLength(path) < TAP_MAX_FRACTION * keyWidth) return emptyList()

        val start = path.first()
        val end = path.last()
        val pruneRadius = PRUNE_RADIUS * keyWidth

        // Nét tay: làm mượt nhẹ rồi lấy mẫu lại SAMPLES điểm cách đều theo độ dài.
        val smoothed = smooth(path)
        val userX = FloatArray(SAMPLES)
        val userY = FloatArray(SAMPLES)
        resample(smoothed.x, smoothed.y, smoothed.x.size, userX, userY)

        // Bộ đệm dùng lại cho từng từ ứng viên.
        val idealX = FloatArray(MAX_LETTERS)
        val idealY = FloatArray(MAX_LETTERS)
        val sampleX = FloatArray(SAMPLES)
        val sampleY = FloatArray(SAMPLES)

        val scored = ArrayList<Pair<Float, String>>()
        for ((first, firstCenter) in keyCenters) {
            if (dist(firstCenter, start) > pruneRadius) continue
            val candidates = byFirstLetter[first] ?: continue
            for (c in candidates) {
                val lastCenter = keyCenters[c.letters[c.letters.size - 1]] ?: continue
                if (dist(lastCenter, end) > pruneRadius) continue
                if (c.letters.size > MAX_LETTERS) continue

                // Đường lý tưởng qua tâm phím; bỏ từ có chữ không có trên bố cục.
                var complete = true
                for (i in c.letters.indices) {
                    val center = keyCenters[c.letters[i]]
                    if (center == null) {
                        complete = false
                        break
                    }
                    idealX[i] = center.x
                    idealY[i] = center.y
                }
                if (!complete) continue
                val n = c.letters.size
                resample(idealX, idealY, n, sampleX, sampleY)

                var shape = 0f
                for (k in 0 until SAMPLES) {
                    shape += hypot(userX[k] - sampleX[k], userY[k] - sampleY[k])
                }
                shape /= SAMPLES * keyWidth

                val ends = (dist(firstCenter, start) + dist(lastCenter, end)) / keyWidth

                // Chữ giữa mà nét tay không đi gần: phạt phần vượt ngưỡng.
                var miss = 0f
                for (i in 1 until n - 1) {
                    var nearest = Float.MAX_VALUE
                    for (k in 0 until SAMPLES) {
                        nearest = min(nearest, hypot(userX[k] - idealX[i], userY[k] - idealY[i]))
                    }
                    val over = nearest / keyWidth - MISS_THRESHOLD
                    if (over > 0f) miss += over
                }

                val score = shape + END_WEIGHT * ends + MISS_WEIGHT * miss - c.prior
                scored.add(score to c.word)
            }
        }

        return scored
            .sortedBy { it.first }
            .map { it.second }
            .distinct()
            .take(limit)
    }

    /** Tọa độ dạng mảng, tránh tạo nhiều đối tượng điểm. */
    private class Polyline(val x: FloatArray, val y: FloatArray)

    private companion object {
        /** Số điểm lấy mẫu lại cho cả nét tay và đường lý tưởng. */
        const val SAMPLES = 48

        /** Nét ngắn hơn tỉ lệ này của bề rộng phím coi là chạm, không phải vuốt. */
        const val TAP_MAX_FRACTION = 0.5f

        /** Chữ đầu/cuối của từ phải cách điểm đầu/cuối nét không quá ngần này bề rộng phím. */
        const val PRUNE_RADIUS = 1.5f

        /** Trọng số lệch ở hai đầu nét (đơn vị bề rộng phím): phân biệt "hello" với "help". */
        const val END_WEIGHT = 0.3f

        /** Chữ giữa cách nét tay quá ngưỡng này (bề rộng phím) thì bị phạt. */
        const val MISS_THRESHOLD = 0.6f

        /** Trọng số phạt chữ giữa bị bỏ qua. */
        const val MISS_WEIGHT = 0.5f

        /** Trọng số ưu tiên tần suất: điểm trừ FREQ_WEIGHT × ln(1 + tần suất). */
        const val FREQ_WEIGHT = 0.08f

        /** Bán kính làm mượt (số điểm mỗi bên) để giảm rung tay trước khi lấy mẫu lại. */
        const val SMOOTH_RADIUS = 2

        /** Từ dài hơn (sau khi gộp chữ lặp) bị bỏ qua. */
        const val MAX_LETTERS = 32

        /** Chữ thường, bỏ nháy đơn, gộp chữ lặp liền nhau: "Hello" -> h,e,l,o. */
        fun collapse(word: String): CharArray {
            val out = StringBuilder(word.length)
            for (ch in word.lowercase()) {
                if (ch == '\'') continue
                if (out.isNotEmpty() && out[out.length - 1] == ch) continue
                out.append(ch)
            }
            return out.toString().toCharArray()
        }

        fun hypot(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)

        fun dist(a: GesturePoint, b: GesturePoint): Float = hypot(a.x - b.x, a.y - b.y)

        fun pathLength(path: List<GesturePoint>): Float {
            var total = 0f
            for (i in 1 until path.size) total += dist(path[i - 1], path[i])
            return total
        }

        /** Trung bình trượt bán kính [SMOOTH_RADIUS]; giữ nguyên hai điểm đầu cuối. */
        fun smooth(path: List<GesturePoint>): Polyline {
            val n = path.size
            val x = FloatArray(n)
            val y = FloatArray(n)
            for (i in 0 until n) {
                val lo = max(0, i - SMOOTH_RADIUS)
                val hi = min(n - 1, i + SMOOTH_RADIUS)
                var sx = 0f
                var sy = 0f
                for (j in lo..hi) {
                    sx += path[j].x
                    sy += path[j].y
                }
                val count = (hi - lo + 1).toFloat()
                x[i] = sx / count
                y[i] = sy / count
            }
            x[0] = path[0].x
            y[0] = path[0].y
            x[n - 1] = path[n - 1].x
            y[n - 1] = path[n - 1].y
            return Polyline(x, y)
        }

        /**
         * Lấy mẫu lại [count] điểm đầu của (xs, ys) thành [SAMPLES] điểm cách đều theo độ dài,
         * ghi vào (outX, outY).
         */
        fun resample(xs: FloatArray, ys: FloatArray, count: Int, outX: FloatArray, outY: FloatArray) {
            var total = 0f
            for (i in 1 until count) total += hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1])
            val lastX = xs[count - 1]
            val lastY = ys[count - 1]
            if (total <= 0f) {
                outX.fill(xs[0])
                outY.fill(ys[0])
                return
            }
            val step = total / (SAMPLES - 1)
            outX[0] = xs[0]
            outY[0] = ys[0]
            var k = 1
            var covered = 0f
            for (i in 0 until count - 1) {
                val ax = xs[i]
                val ay = ys[i]
                val bx = xs[i + 1]
                val by = ys[i + 1]
                val seg = hypot(bx - ax, by - ay)
                while (k < SAMPLES - 1 && k * step <= covered + seg) {
                    val t = if (seg > 0f) (k * step - covered) / seg else 0f
                    outX[k] = ax + (bx - ax) * t
                    outY[k] = ay + (by - ay) * t
                    k++
                }
                covered += seg
            }
            while (k < SAMPLES - 1) {
                outX[k] = lastX
                outY[k] = lastY
                k++
            }
            outX[SAMPLES - 1] = lastX
            outY[SAMPLES - 1] = lastY
        }
    }
}
