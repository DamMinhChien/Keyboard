package com.damminhchien.keyboard.presentation

/** Bảy ô của thanh công cụ, theo thứ tự từ trái sang phải. */
enum class ToolbarItem { SETTINGS, EDIT, CLIPBOARD, ONE_HANDED, VOICE, EMOJI, THEMES }

fun toolbarAction(item: ToolbarItem): KeyAction = when (item) {
    ToolbarItem.SETTINGS -> KeyAction.OpenPanel(KeyboardPanel.SETTINGS)
    ToolbarItem.EDIT -> KeyAction.OpenPanel(KeyboardPanel.EDIT)
    ToolbarItem.CLIPBOARD -> KeyAction.OpenPanel(KeyboardPanel.CLIPBOARD)
    ToolbarItem.ONE_HANDED -> KeyAction.ChangeSettings { it.copy(oneHandedMode = nextOneHanded(it.oneHandedMode)) }
    ToolbarItem.VOICE -> KeyAction.OpenPanel(KeyboardPanel.VOICE)
    ToolbarItem.EMOJI -> KeyAction.OpenPanel(KeyboardPanel.EMOJI)
    ToolbarItem.THEMES -> KeyAction.OpenThemes
}
