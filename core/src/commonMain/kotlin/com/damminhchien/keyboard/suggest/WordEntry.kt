package com.damminhchien.keyboard.suggest

/** Một từ trong từ điển; [frequency] càng lớn càng hay dùng. */
data class WordEntry(val word: String, val frequency: Int)
