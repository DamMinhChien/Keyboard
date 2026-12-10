package com.damminhchien.keyboard.suggest

/**
 * Từ điển tra nhanh theo tiền tố.
 *
 * Từ trùng nhau khi bỏ qua hoa/thường chỉ giữ một mục (tần suất cao nhất; bằng nhau thì giữ mục đầu).
 * Tra tiền tố dùng mảng khoá chữ thường đã sắp xếp và tìm nhị phân, không duyệt cả từ điển mỗi lần gõ.
 */
class WordDictionary(entries: List<WordEntry>) {

    /** Các mục đã bỏ trùng, sắp theo tần suất giảm dần rồi theo từ tăng dần. */
    val entries: List<WordEntry>

    val size: Int get() = entries.size

    /** Khoá chữ thường đã sắp xếp tăng dần; [rankByKey] cùng chỉ số cho biết vị trí mục trong [entries]. */
    private val sortedKeys: Array<String>
    private val rankByKey: IntArray
    private val byLowercase: Map<String, WordEntry>

    init {
        val best = LinkedHashMap<String, WordEntry>()
        for (entry in entries) {
            val key = entry.word.lowercase()
            val current = best[key]
            if (current == null || entry.frequency > current.frequency) best[key] = entry
        }
        this.entries = best.values.sortedWith(RANK_ORDER)
        byLowercase = this.entries.associateBy { it.word.lowercase() }

        val ranked = this.entries.mapIndexed { rank, entry -> entry.word.lowercase() to rank }
            .sortedBy { it.first }
        sortedKeys = Array(ranked.size) { ranked[it].first }
        rankByKey = IntArray(ranked.size) { ranked[it].second }
    }

    fun contains(word: String): Boolean = byLowercase.containsKey(word.lowercase())

    fun frequency(word: String): Int = byLowercase[word.lowercase()]?.frequency ?: 0

    /**
     * Các từ bắt đầu bằng [prefix] (bỏ qua hoa/thường, gồm cả từ khớp chính xác),
     * tối đa [limit] mục, theo tần suất giảm dần rồi theo từ.
     */
    fun completions(prefix: String, limit: Int): List<WordEntry> {
        if (prefix.isBlank() || limit <= 0) return emptyList()
        val key = prefix.lowercase()
        val start = lowerBound(key)
        var end = start
        while (end < sortedKeys.size && sortedKeys[end].startsWith(key)) end++
        if (start == end) return emptyList()
        // Thứ hạng nhỏ hơn = đứng trước trong entries, nên sắp thứ hạng là ra đúng thứ tự.
        val ranks = rankByKey.copyOfRange(start, end)
        ranks.sort()
        val count = minOf(limit, ranks.size)
        return List(count) { entries[ranks[it]] }
    }

    /** Chỉ số đầu tiên có khoá >= [key]. */
    private fun lowerBound(key: String): Int {
        var low = 0
        var high = sortedKeys.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (sortedKeys[mid] < key) low = mid + 1 else high = mid
        }
        return low
    }

    private companion object {
        val RANK_ORDER: Comparator<WordEntry> =
            compareByDescending<WordEntry> { it.frequency }.thenBy { it.word }
    }
}
