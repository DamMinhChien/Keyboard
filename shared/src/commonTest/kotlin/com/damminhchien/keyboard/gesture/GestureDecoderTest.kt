package com.damminhchien.keyboard.gesture

import com.damminhchien.keyboard.suggest.WordEntry
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GestureDecoderTest {
    private val keyWidth = 100f

    /** Bố cục QWERTY giả lập: phím rộng 100 px, hàng cao 100 px. */
    private val centers: Map<Char, GesturePoint> = buildMap {
        "qwertyuiop".forEachIndexed { i, c -> put(c, GesturePoint((i + 0.5f) * 100f, 50f)) }
        "asdfghjkl".forEachIndexed { i, c -> put(c, GesturePoint((i + 1.0f) * 100f, 150f)) }
        "zxcvbnm".forEachIndexed { i, c -> put(c, GesturePoint((i + 2.0f) * 100f, 250f)) }
    }

    private val dictionary = listOf(
        "the" to 5000, "tie" to 300, "tee" to 50, "toe" to 80, "to" to 10000, "too" to 2000,
        "hello" to 400, "help" to 600, "hell" to 100, "jello" to 10, "yellow" to 150,
        "world" to 500, "word" to 450, "would" to 900, "keyboard" to 60, "key" to 300,
        "quick" to 200, "quit" to 120, "quiet" to 110, "typing" to 40, "trying" to 220,
        "great" to 700, "greet" to 60, "good" to 1500, "food" to 400, "mood" to 90,
        "test" to 300, "text" to 250, "best" to 400, "rest" to 200, "swipe" to 30,
        "wipe" to 40, "snipe" to 5, "zoo" to 50, "I" to 9000, "a" to 20000,
    ).map { (w, f) -> WordEntry(w, f) }

    private val decoder = GestureDecoder(dictionary)

    private val testWords = listOf("hello", "world", "keyboard", "quick", "typing", "great", "test", "swipe", "the")

    /** Chuỗi chữ của từ, bỏ chữ lặp liền nhau. */
    private fun collapsed(word: String): List<Char> {
        val out = mutableListOf<Char>()
        for (c in word.lowercase()) if (out.lastOrNull() != c) out.add(c)
        return out
    }

    /** Đường gấp khúc qua tâm các phím của từ, lấy mẫu mỗi 10 px. */
    private fun perfectPath(word: String): List<GesturePoint> {
        val pts = collapsed(word).map { centers.getValue(it) }
        val out = mutableListOf(pts.first())
        for (i in 0 until pts.size - 1) {
            val a = pts[i]
            val b = pts[i + 1]
            val dx = (b.x - a.x).toDouble()
            val dy = (b.y - a.y).toDouble()
            val n = maxOf(1, ceil(sqrt(dx * dx + dy * dy) / 10.0).toInt())
            for (j in 1..n) {
                val t = j.toDouble() / n
                out.add(GesturePoint((a.x + dx * t).toFloat(), (a.y + dy * t).toFloat()))
            }
        }
        return out
    }

    /** Như [perfectPath] nhưng lệch tất định từng điểm (tối đa 20 px mỗi trục). */
    private fun noisyPath(word: String): List<GesturePoint> =
        perfectPath(word).mapIndexed { k, p ->
            GesturePoint(
                (p.x + 20.0 * sin(k * 0.7)).toFloat(),
                (p.y + 20.0 * cos(k * 1.3)).toFloat(),
            )
        }

    private fun decode(path: List<GesturePoint>, limit: Int = 3, keys: Map<Char, GesturePoint> = centers) =
        decoder.decode(path, keys, keyWidth, limit)

    @Test fun perfectPath_isTop1() {
        for (w in testWords) {
            assertEquals(w, decode(perfectPath(w)).firstOrNull(), "vuốt chuẩn '$w'")
        }
    }

    @Test fun noisyPath_isInTop3() {
        for (w in testWords) {
            assertTrue(w in decode(noisyPath(w)), "vuốt lệch '$w' phải nằm trong 3 từ đầu")
        }
    }

    @Test fun noisyPath_isTop1_forHelloWorldKeyboard() {
        for (w in listOf("hello", "world", "keyboard")) {
            assertEquals(w, decode(noisyPath(w)).firstOrNull(), "vuốt lệch '$w'")
        }
    }

    @Test fun to_ranksBefore_too() {
        val result = decode(perfectPath("to"))
        assertEquals(listOf("to", "too"), result.take(2))
    }

    @Test fun singleLetterWords_neverReturned() {
        val aToS = listOf(centers.getValue('a'), centers.getValue('s'))
        val paths = testWords.map { perfectPath(it) } + listOf(aToS, perfectPath("to"))
        for (p in paths) {
            val result = decode(p, limit = 50)
            assertFalse("a" in result)
            assertFalse("I" in result)
        }
    }

    @Test fun tap_shortTwoPointPath_returnsEmpty() {
        val path = listOf(GesturePoint(100f, 150f), GesturePoint(105f, 150f))
        assertEquals(emptyList<String>(), decode(path))
    }

    @Test fun missingLetterInLayout_wordNeverReturned() {
        val noZ = centers - 'z'
        val paths = listOf(perfectPath("zoo"), noisyPath("zoo")) + testWords.map { perfectPath(it) }
        for (p in paths) assertFalse("zoo" in decode(p, limit = 50, keys = noZ))
    }

    @Test fun zoo_found_whenLayoutHasZ() {
        assertEquals("zoo", decode(perfectPath("zoo")).firstOrNull())
    }

    @Test fun results_respectLimit_andAreDistinct() {
        assertEquals(listOf("hello", "help"), decode(perfectPath("hello"), limit = 2))
        assertEquals(1, decode(perfectPath("hello"), limit = 1).size)
        assertEquals(emptyList<String>(), decode(perfectPath("hello"), limit = 0))

        val dup = GestureDecoder(dictionary + WordEntry("hello", 5) + WordEntry("hello'", 1))
        val result = dup.decode(perfectPath("hello"), centers, keyWidth, limit = 10)
        assertEquals(result.distinct(), result)
        assertEquals("hello", result.first())
    }

    @Test fun emptyOrSinglePointPath_returnsEmpty() {
        assertEquals(emptyList<String>(), decode(emptyList()))
        assertEquals(emptyList<String>(), decode(listOf(GesturePoint(450f, 50f))))
    }

    @Test fun nonPositiveKeyWidth_returnsEmpty() {
        assertEquals(emptyList<String>(), decoder.decode(perfectPath("hello"), centers, 0f))
        assertEquals(emptyList<String>(), decoder.decode(perfectPath("hello"), centers, -5f))
    }
}
