package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.keyboard.emoji.EmojiCategory
import com.damminhchien.keyboard.emoji.EmojiData
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.keyboard.KeyAction
import com.damminhchien.keyboard.ui.keyboard.TopRowHeight
import com.damminhchien.keyboard.ui.keyboard.accentColor

/** Ký tự đại diện cho tab (RECENT dùng biểu tượng đồng hồ nên không có ở đây). */
private fun EmojiCategory.tabGlyph(): String = when (this) {
    EmojiCategory.RECENT -> ""
    EmojiCategory.SMILEYS -> "😀"
    EmojiCategory.PEOPLE -> "👋"
    EmojiCategory.NATURE -> "🐻"
    EmojiCategory.FOOD -> "🍔"
    EmojiCategory.TRAVEL -> "🚗"
    EmojiCategory.ACTIVITIES -> "⚽"
    EmojiCategory.OBJECTS -> "💡"
    EmojiCategory.SYMBOLS -> "❤"
    EmojiCategory.FLAGS -> "🏁"
    EmojiCategory.EMOTICONS -> ":-)"
}

/**
 * Bảng emoji thay cho vùng phím: hàng tab danh mục, lưới 7 cột cuộn dọc, thanh dưới có ABC và xóa lùi.
 * [categories] rỗng (chưa nạp xong) thì dùng tạm dữ liệu tĩnh [EmojiData.byCategory].
 * Nền trong suốt, bàn phím vẽ nền theme phía sau.
 */
@Composable
fun EmojiPanel(
    theme: KeyboardTheme,
    categories: Map<EmojiCategory, List<String>>,
    recent: List<String>,
    height: Dp,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
    stickerTab: StickerTab? = null,
    stickers: List<String> = emptyList(),
    notice: String? = null,
) {
    var stickerMode by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    val data = categories.ifEmpty { EmojiData.byCategory }
    if (searching) {
        EmojiSearchView(theme, data.values.flatten(), height, onAction, onExit = { searching = false }, modifier)
        return
    }
    val textColor = Color(theme.keyTextColor)
    val iconColor = Color(theme.toolbarIconColor)
    val accent = theme.accentColor()
    var selected by remember { mutableStateOf(if (recent.isNotEmpty()) EmojiCategory.RECENT else EmojiCategory.SMILEYS) }
    val items = if (selected == EmojiCategory.RECENT) recent else data[selected].orEmpty()
    val isEmoticon = selected == EmojiCategory.EMOTICONS

    Column(modifier.fillMaxWidth().height(height)) {
        EmojiTopRow(
            theme = theme,
            selected = selected,
            stickerMode = stickerMode,
            showStickerTab = stickerTab != null,
            onAction = onAction,
            onSearch = { searching = true },
            onStickers = { stickerMode = true },
            onSelect = {
                selected = it
                stickerMode = false
            },
        )
        // Lưới emoji hoặc sticker của người dùng
        Box(Modifier.fillMaxWidth().weight(1f)) {
            if (stickerMode && stickerTab != null) {
                StickerGrid(theme, stickers, stickerTab, notice)
            } else if (items.isEmpty()) {
                Text(
                    "Emoji bạn dùng gần đây sẽ hiện ở đây",
                    color = textColor.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
                )
            } else {
                EmojiGrid(items, isEmoticon, textColor, onAction)
            }
        }
        EmojiBottomRow(theme, textColor, iconColor, onAction)
    }
}

/** Hàng tab danh mục, nút quay lại ở góc trên trái. */
@Composable
private fun EmojiTopRow(
    theme: KeyboardTheme,
    selected: EmojiCategory,
    stickerMode: Boolean,
    showStickerTab: Boolean,
    onAction: (KeyAction) -> Unit,
    onSearch: () -> Unit,
    onStickers: () -> Unit,
    onSelect: (EmojiCategory) -> Unit,
) {
    val iconColor = Color(theme.toolbarIconColor)
    Row(Modifier.fillMaxWidth().height(TopRowHeight), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(TopRowHeight).clickable { onAction(KeyAction.ClosePanel) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Quay lại", tint = iconColor)
        }
        Box(Modifier.size(TopRowHeight).clickable(onClick = onSearch), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Search, contentDescription = "Tìm emoji", tint = iconColor)
        }
        if (showStickerTab) StickerTabButton(stickerMode, theme, onStickers)
        Row(
            Modifier.weight(1f).height(TopRowHeight).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmojiCategory.entries.forEach { cat ->
                CategoryTab(cat, cat == selected && !stickerMode, theme) { onSelect(cat) }
            }
        }
    }
}

/** Lưới emoji; biểu tượng chữ dài hơn emoji nên dùng ít cột hơn. */
@Composable
private fun EmojiGrid(items: List<String>, isEmoticon: Boolean, textColor: Color, onAction: (KeyAction) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(if (isEmoticon) EMOTICON_COLUMNS else EMOJI_COLUMNS),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(items) { text ->
            Box(
                Modifier
                    .then(if (isEmoticon) Modifier.heightIn(min = 44.dp) else Modifier.aspectRatio(1f))
                    .clickable { onAction(KeyAction.CommitText(text)) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text,
                    fontSize = if (isEmoticon) 15.sp else 26.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            }
        }
    }
}

/** Thanh dưới: ABC và xóa lùi. */
@Composable
private fun EmojiBottomRow(theme: KeyboardTheme, textColor: Color, iconColor: Color, onAction: (KeyAction) -> Unit) {
    Row(Modifier.fillMaxWidth().height(TopRowHeight), verticalAlignment = Alignment.CenterVertically) {
        BottomKey(theme, { onAction(KeyAction.ClosePanel) }, Modifier.padding(start = 6.dp)) {
            Text("ABC", color = textColor, fontSize = 14.sp, maxLines = 1)
        }
        Box(Modifier.weight(1f))
        BottomKey(theme, { onAction(KeyAction.Backspace) }, Modifier.padding(end = 6.dp)) {
            Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Xóa lùi", tint = iconColor)
        }
    }
}

@Composable
private fun BottomKey(
    theme: KeyboardTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .height(34.dp)
            .widthIn(min = 56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(theme.functionKeyColor))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

private const val EMOJI_COLUMNS = 7
private const val EMOTICON_COLUMNS = 3

private const val STICKER_COLUMNS = 4

/** Một tab danh mục; RECENT dùng biểu tượng đồng hồ, còn lại dùng ký tự đại diện. */
@Composable
private fun CategoryTab(cat: EmojiCategory, active: Boolean, theme: KeyboardTheme, onClick: () -> Unit) {
    val accent = theme.accentColor()
    Box(
        Modifier.widthIn(min = 44.dp).height(TopRowHeight).clickable(onClick = onClick).padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (cat == EmojiCategory.RECENT) {
            Icon(
                Icons.Outlined.AccessTime,
                contentDescription = cat.label,
                tint = if (active) accent else Color(theme.toolbarIconColor),
                modifier = Modifier.size(22.dp),
            )
        } else {
            Text(
                cat.tabGlyph(),
                fontSize = 20.sp,
                color = if (active) accent else Color(theme.keyTextColor).copy(alpha = 0.75f),
                maxLines = 1,
            )
        }
        if (active) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(accent))
    }
}

/** Tab "Của tôi": sticker và GIF người dùng tự thêm. */
@Composable
private fun StickerTabButton(active: Boolean, theme: KeyboardTheme, onClick: () -> Unit) {
    val accent = theme.accentColor()
    Box(
        Modifier.width(44.dp).height(TopRowHeight).clickable(onClick = onClick).padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Outlined.Image,
            contentDescription = "Sticker và GIF của tôi",
            tint = if (active) accent else Color(theme.toolbarIconColor),
            modifier = Modifier.size(22.dp),
        )
        if (active) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(accent))
    }
}

/** Lưới sticker/GIF của người dùng: ô đầu để thêm ảnh, chạm ảnh để gửi, chế độ xóa để bỏ bớt. */
@Composable
private fun StickerGrid(theme: KeyboardTheme, names: List<String>, tab: StickerTab, notice: String?) {
    val textColor = Color(theme.keyTextColor)
    var deleting by remember { mutableStateOf(false) }
    // Hết ảnh thì tự thoát chế độ xóa, tránh kẹt ở tiêu đề "Chạm ảnh để xóa".
    if (names.isEmpty() && deleting) deleting = false
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                notice ?: if (deleting) "Chạm ảnh để xóa" else "Chạm ảnh để gửi",
                color = textColor.copy(alpha = 0.7f),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (names.isNotEmpty()) {
                Text(
                    if (deleting) "Xong" else "Xóa",
                    color = if (deleting) theme.accentColor() else textColor,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { deleting = !deleting }.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(STICKER_COLUMNS), modifier = Modifier.fillMaxSize()) {
            item {
                Box(
                    Modifier.aspectRatio(1f).padding(4.dp).clip(RoundedCornerShape(8.dp))
                        .background(Color(theme.functionKeyColor)).clickable(onClick = tab.onAdd),
                    contentAlignment = Alignment.Center,
                ) { Text("+", color = textColor, fontSize = 30.sp) }
            }
            items(names) { name ->
                Box(
                    Modifier.aspectRatio(1f).padding(4.dp).clip(RoundedCornerShape(8.dp))
                        .clickable { if (deleting) tab.onRemove(name) else tab.onSend(name) },
                    contentAlignment = Alignment.Center,
                ) {
                    tab.content(name, Modifier.fillMaxSize())
                    if (deleting) {
                        Box(
                            Modifier.align(Alignment.TopEnd).size(20.dp).clip(RoundedCornerShape(10.dp))
                                .background(Color(DELETE_BADGE)),
                            contentAlignment = Alignment.Center,
                        ) { Text("✕", color = Color.White, fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

private const val DELETE_BADGE = 0xFFE53935
