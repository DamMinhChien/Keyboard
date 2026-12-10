package com.damminhchien.keyboard.ime

data class ImeStatus(val enabled: Boolean, val selected: Boolean) {
    val ready: Boolean get() = enabled && selected
}

/** Bàn phím của mình đã được bật và đang là bàn phím mặc định chưa. */
fun computeImeStatus(enabledIds: List<String>, defaultId: String?, myId: String): ImeStatus =
    ImeStatus(enabled = myId in enabledIds, selected = defaultId == myId)
