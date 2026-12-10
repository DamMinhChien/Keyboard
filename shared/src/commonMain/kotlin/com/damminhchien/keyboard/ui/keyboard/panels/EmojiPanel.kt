package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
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
import com.damminhchien.keyboard.emoji.searchEmoji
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
) {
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
        // Hàng tab danh mục, nút quay lại ở góc trên trái
        Row(Modifier.fillMaxWidth().height(TopRowHeight), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(TopRowHeight).clickable { onAction(KeyAction.ClosePanel) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Quay lại", tint = iconColor)
            }
            Box(
                Modifier.size(TopRowHeight).clickable { searching = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Search, contentDescription = "Tìm emoji", tint = iconColor)
            }
            Row(
                Modifier.weight(1f).height(TopRowHeight).horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
            EmojiCategory.entries.forEach { cat ->
                val active = cat == selected
                Box(
                    Modifier
                        .widthIn(min = 44.dp)
                        .height(TopRowHeight)
                        .clickable { selected = cat }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (cat == EmojiCategory.RECENT) {
                        Icon(
                            Icons.Outlined.AccessTime,
                            contentDescription = cat.label,
                            tint = if (active) accent else iconColor,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Text(
                            cat.tabGlyph(),
                            fontSize = 20.sp,
                            color = if (active) accent else textColor.copy(alpha = 0.75f),
                            maxLines = 1,
                        )
                    }
                    if (active) {
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(accent),
                        )
                    }
                }
            }
            }
        }
        // Lưới emoji
        Box(Modifier.fillMaxWidth().weight(1f)) {
            if (items.isEmpty()) {
                Text(
                    "Emoji bạn dùng gần đây sẽ hiện ở đây",
                    color = textColor.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
                )
            } else {
                // Biểu tượng chữ dài hơn emoji nên dùng ít cột hơn.
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isEmoticon) 3 else 7),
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
        }
        // Thanh dưới: ABC và xóa lùi
        Row(Modifier.fillMaxWidth().height(TopRowHeight), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .padding(start = 6.dp)
                    .height(34.dp)
                    .widthIn(min = 56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(theme.functionKeyColor))
                    .clickable { onAction(KeyAction.ClosePanel) },
                contentAlignment = Alignment.Center,
            ) {
                Text("ABC", color = textColor, fontSize = 14.sp, maxLines = 1)
            }
            Box(Modifier.weight(1f))
            Box(
                Modifier
                    .padding(end = 6.dp)
                    .height(34.dp)
                    .widthIn(min = 56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(theme.functionKeyColor))
                    .clickable { onAction(KeyAction.Backspace) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Xóa lùi", tint = iconColor)
            }
        }
    }
}

private val SearchRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
private const val HALF_KEY = 0.5f
private const val WIDE_KEY = 1.5f
private const val DONE_KEY = 2f
private const val SPACE_KEY = 6f
private const val HINT_ALPHA = 0.7f

@Composable
private fun RowScope.SearchKey(
    weight: Float,
    fill: Long,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier.weight(weight).fillMaxSize().padding(2.dp).clip(RoundedCornerShape(6.dp))
            .background(Color(fill)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun RowScope.SearchLabelKey(label: String, weight: Float, fill: Long, textColor: Color, onClick: () -> Unit) {
    SearchKey(weight, fill, onClick) { Text(label, color = textColor, fontSize = 18.sp, maxLines = 1) }
}

@Composable
private fun SearchHint(text: String, color: Color) {
    Text(text, color = color.copy(alpha = HINT_ALPHA), fontSize = 14.sp)
}

/** Chế độ tìm emoji: ô gõ, một hàng kết quả cuộn ngang và bàn phím chữ nhỏ bên dưới. */
@Composable
private fun EmojiSearchView(
    theme: KeyboardTheme,
    candidates: List<String>,
    height: Dp,
    onAction: (KeyAction) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = Color(theme.keyTextColor)
    val iconColor = Color(theme.toolbarIconColor)
    var query by remember { mutableStateOf("") }
    val results = remember(query, candidates) { searchEmoji(query, candidates) }

    Column(modifier.fillMaxWidth().height(height)) {
        Row(Modifier.fillMaxWidth().height(TopRowHeight), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(TopRowHeight).clickable(onClick = onExit), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Thoát tìm kiếm", tint = iconColor)
            }
            Box(
                Modifier.weight(1f).height(34.dp).padding(end = 8.dp).clip(RoundedCornerShape(17.dp))
                    .background(Color(theme.functionKeyColor)).padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    query.ifEmpty { "Tìm emoji (gõ không dấu cũng được)" },
                    color = if (query.isEmpty()) textColor.copy(alpha = 0.55f) else textColor,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            when {
                query.isBlank() -> SearchHint("Gõ từ khóa, ví dụ: cười, tim, pizza", textColor)
                results.isEmpty() -> SearchHint("Không thấy emoji nào", textColor)
                else -> LazyRow(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    items(results) { e ->
                        Box(
                            Modifier.widthIn(min = 48.dp).fillMaxHeight()
                                .clickable { onAction(KeyAction.CommitText(e)) },
                            contentAlignment = Alignment.Center,
                        ) { Text(e, fontSize = 28.sp, color = textColor, maxLines = 1) }
                    }
                }
            }
        }
        SearchRows.forEachIndexed { i, row ->
            val middle = i == 1
            Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 2.dp)) {
                if (middle) Box(Modifier.weight(HALF_KEY))
                row.forEach { c -> SearchLabelKey(c.toString(), 1f, theme.keyColor, textColor) { query += c } }
                if (middle) Box(Modifier.weight(HALF_KEY))
                if (i == SearchRows.lastIndex) {
                    SearchKey(WIDE_KEY, theme.functionKeyColor, { query = query.dropLast(1) }) {
                        Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Xóa lùi", tint = iconColor)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 2.dp)) {
            SearchLabelKey("Xong", DONE_KEY, theme.functionKeyColor, textColor, onExit)
            SearchLabelKey("dấu cách", SPACE_KEY, theme.keyColor, textColor) {
                if (query.isNotEmpty() && !query.endsWith(" ")) query += " "
            }
        }
    }
}
