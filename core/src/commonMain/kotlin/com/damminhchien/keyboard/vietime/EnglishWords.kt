package com.damminhchien.keyboard.vietime

/**
 * Từ tiếng Anh thông dụng mà Telex biến thành chữ không phải âm tiết tiếng Việt ("more" -> "moẻ",
 * "class" -> "clas"), nên giữ nguyên chữ đã gõ. Từ ra âm tiết có thật ("of" -> "ò", "this" -> "thí") không nằm ở đây.
 * Lọc từ 2.000 từ phổ biến nhất của wordfreq (CC BY-SA 4.0), xem `EnglishWordsTelexTest`.
 */
internal val ENGLISH_KEPT_AS_TYPED: Set<String> = """
    arrived assistant associated association basic basis before boss carried carry chief choose
    coffee correct costs current currently data deep died difference different difficult during
    effect effective effects effort efforts gets guess harry issue issued issues keep less lies life
    losing lower marriage married mass massive meet message miss missed missing mission music
    necessary offer offered offers office officer officers official pass passed performance person
    photo piece possible possibly power powers rise russia russian session sorry terrible therefore
    things tomorrow traffic users uses using yes
""".split(Regex("\\s+")).filter { it.isNotEmpty() }.toSet()
