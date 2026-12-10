package com.damminhchien.keyboard.vietime

/*
 * Kiểm tra một chuỗi (đã bỏ dấu) có thể là âm tiết tiếng Việt hay không: âm đầu + vần + âm cuối.
 * Dùng để không biến "android", "text", "window"... thành chữ có dấu bừa bãi.
 * Luật cố ý hơi rộng: chỉ loại những thứ chắc chắn không phải tiếng Việt, và coi chuỗi đang gõ dở là hợp lệ.
 */

private val INITIALS = listOf(
    "b", "c", "ch", "d", "đ", "g", "gh", "gi", "h", "k", "kh", "l", "m", "n", "ng", "ngh", "nh",
    "p", "ph", "q", "qu", "r", "s", "t", "th", "tr", "v", "x",
)

private val FINALS = setOf("", "c", "ch", "m", "n", "ng", "nh", "p", "t")

/** Âm cuối c, ch, p, t chỉ đi với thanh sắc hoặc nặng. */
private val STOP_FINALS = setOf("c", "ch", "p", "t")

private val STOP_TONES = setOf(ToneMark.ACUTE, ToneMark.DOT)

/** Vần theo chữ cái gốc (â, ă -> a; ê -> e; ô, ơ -> o; ư -> u) nên chuỗi chưa gõ dấu như "vie" vẫn hợp lệ. */
private val NUCLEI = setOf(
    "a", "e", "i", "o", "u", "y",
    "ai", "ao", "au", "ay", "eo", "eu", "ia", "ie", "iu", "oa", "oe", "oi", "oo",
    "ua", "ue", "ui", "uo", "uu", "uy", "ye",
    "ieu", "yeu", "oai", "oao", "oay", "oeo", "uay", "uoi", "uou", "uye", "uya", "uyu",
)

private const val VOWEL_LETTERS = "aeiouy"

/** gh và ngh chỉ đứng trước i, e, ê. */
private val FRONT_VOWELS = setOf('e', 'i')

private val GH_INITIALS = setOf("gh", "ngh")

private val PLAIN_VOWEL = mapOf('â' to 'a', 'ă' to 'a', 'ê' to 'e', 'ô' to 'o', 'ơ' to 'o', 'ư' to 'u')

/** Chữ có dấu thanh -> (chữ không dấu thanh, dấu thanh). */
private val TONED: Map<Char, Pair<Char, ToneMark>> by lazy {
    ToneMark.entries.flatMap { tone -> tone.map.entries.map { (base, toned) -> toned to (base to tone) } }.toMap()
}

/** True nếu [word] có thể là âm tiết tiếng Việt (kể cả đang gõ dở). Có ký tự không phải chữ thì bỏ qua kiểm tra. */
fun isPlausibleSyllable(word: String): Boolean {
    val lower = word.lowercase()
    if (lower.any { !it.isLetter() }) return true
    val tones = lower.mapNotNull { TONED[it]?.second }
    if (tones.size > 1) return false
    val plain = lower.map { c -> val base = TONED[c]?.first ?: c; PLAIN_VOWEL[base] ?: base }.joinToString("")
    return fitsStructure(plain, tones.firstOrNull())
}

private fun fitsStructure(s: String, tone: ToneMark?): Boolean {
    val firstVowel = s.indexOfFirst { it in VOWEL_LETTERS }
    if (firstVowel < 0) return INITIALS.any { it.startsWith(s) }
    val (initial, rest) = splitInitial(s.substring(0, firstVowel), s.substring(firstVowel)) ?: return false
    if (initial.isNotEmpty() && initial !in INITIALS) return false
    val nucleus = rest.takeWhile { it in VOWEL_LETTERS }
    val final = rest.drop(nucleus.length)
    val nucleusOk = (nucleus.isEmpty() && final.isEmpty()) || nucleus in NUCLEI
    return nucleusOk &&
        final in FINALS &&
        (initial !in GH_INITIALS || nucleus.firstOrNull() in FRONT_VOWELS) &&
        (final !in STOP_FINALS || tone == null || tone in STOP_TONES)
}

/** Tách âm đầu; "qu" và "gi" có chữ u, i nằm trong dãy nguyên âm nên phải gom lại. Null nếu q không đi với u. */
private fun splitInitial(prefix: String, rest: String): Pair<String, String>? = when {
    prefix == "q" -> if (rest.startsWith('u')) "qu" to rest.drop(1) else null
    prefix == "g" && rest.startsWith('i') && rest.takeWhile { it in VOWEL_LETTERS }.length > 1 -> "gi" to rest.drop(1)
    else -> prefix to rest
}
