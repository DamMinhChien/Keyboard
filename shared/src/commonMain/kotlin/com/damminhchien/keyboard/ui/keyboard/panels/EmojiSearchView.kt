package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.emoji.searchEmoji
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.TopRowHeight
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.common_backspace
import keyboard.shared.generated.resources.common_done
import keyboard.shared.generated.resources.emoji_search_exit
import keyboard.shared.generated.resources.emoji_search_hint
import keyboard.shared.generated.resources.emoji_search_none
import keyboard.shared.generated.resources.emoji_search_prompt
import keyboard.shared.generated.resources.emoji_space_key
import org.jetbrains.compose.resources.stringResource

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
        Modifier.weight(weight).fillMaxSize().padding(Spacing.xxs).clip(RoundedCornerShape(Corner.xs))
            .background(Color(fill)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun RowScope.SearchLabelKey(label: String, weight: Float, fill: Long, textColor: Color, onClick: () -> Unit) {
    SearchKey(weight, fill, onClick) { Text(label, color = textColor, fontSize = FontSize.title, maxLines = 1) }
}

@Composable
private fun SearchHint(text: String, color: Color) {
    Text(text, color = color.copy(alpha = HINT_ALPHA), fontSize = FontSize.lg)
}

/** Chế độ tìm emoji: ô gõ, một hàng kết quả cuộn ngang và bàn phím chữ nhỏ bên dưới. */
@Composable
internal fun EmojiSearchView(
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
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(Res.string.emoji_search_exit),
                    tint = iconColor,
                )
            }
            Box(
                Modifier.weight(1f).height(ControlSize.chipHeight).padding(end = Spacing.md)
                    .clip(RoundedCornerShape(ControlSize.chipHeight / 2))
                    .background(Color(theme.functionKeyColor)).padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    query.ifEmpty { stringResource(Res.string.emoji_search_hint) },
                    color = if (query.isEmpty()) textColor.copy(alpha = Alpha.PLACEHOLDER) else textColor,
                    fontSize = FontSize.xl,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            when {
                query.isBlank() -> SearchHint(stringResource(Res.string.emoji_search_prompt), textColor)
                results.isEmpty() -> SearchHint(stringResource(Res.string.emoji_search_none), textColor)
                else -> LazyRow(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    items(results) { e ->
                        Box(
                            Modifier.widthIn(min = ControlSize.touchTarget).fillMaxHeight()
                                .clickable { onAction(KeyAction.CommitText(e)) },
                            contentAlignment = Alignment.Center,
                        ) { Text(e, fontSize = FontSize.emojiLarge, color = textColor, maxLines = 1) }
                    }
                }
            }
        }
        SearchRows.forEachIndexed { i, row ->
            val middle = i == 1
            Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = Spacing.xxs)) {
                if (middle) Box(Modifier.weight(HALF_KEY))
                row.forEach { c -> SearchLabelKey(c.toString(), 1f, theme.keyColor, textColor) { query += c } }
                if (middle) Box(Modifier.weight(HALF_KEY))
                if (i == SearchRows.lastIndex) {
                    SearchKey(WIDE_KEY, theme.functionKeyColor, { query = query.dropLast(1) }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.Backspace,
                            contentDescription = stringResource(Res.string.common_backspace),
                            tint = iconColor,
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = Spacing.xxs)) {
            SearchLabelKey(stringResource(Res.string.common_done), DONE_KEY, theme.functionKeyColor, textColor, onExit)
            SearchLabelKey(stringResource(Res.string.emoji_space_key), SPACE_KEY, theme.keyColor, textColor) {
                if (query.isNotEmpty() && !query.endsWith(" ")) query += " "
            }
        }
    }
}
