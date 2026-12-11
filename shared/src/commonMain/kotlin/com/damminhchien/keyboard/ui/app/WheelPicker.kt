package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.ui.Corner
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val ItemHeight = 44.dp

/** Số dòng nhìn thấy cùng lúc; dòng giữa là dòng đang chọn. */
private const val VISIBLE_ROWS = 3
private const val PAD_ROWS = VISIBLE_ROWS / 2
private const val FADED_ALPHA = 0.4f
private const val BAND_ALPHA = 0.5f

/**
 * Chọn một mục bằng cuộn dọc kiểu chọn ngày, đặt thẳng trong trang: kéo cho mục muốn chọn dừng vào dải giữa
 * (hoặc chạm thẳng vào mục). [onSelect] được gọi khi cuộn dừng ở một mục khác [selectedIndex].
 */
@Composable
internal fun WheelPicker(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val scope = rememberCoroutineScope()
    val itemPx = with(LocalDensity.current) { ItemHeight.toPx() }
    // Dòng đệm ở đầu và cuối cho phép mục đầu/cuối cuộn tới giữa.
    // Khi dừng, dòng đỉnh có chỉ số k thì dòng giữa là mục k.
    val current by remember {
        derivedStateOf {
            val rounded = state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset >= itemPx / 2) 1 else 0
            rounded.coerceIn(0, labels.lastIndex)
        }
    }
    val currentSelected by rememberUpdatedState(selectedIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress to current }
            .filter { (scrolling, _) -> !scrolling }
            .map { (_, index) -> index }
            .distinctUntilChanged()
            .collect { index -> if (index != currentSelected) currentOnSelect(index) }
    }
    Box(modifier.fillMaxWidth().height(ItemHeight * VISIBLE_ROWS)) {
        Box(
            Modifier.align(Alignment.Center).fillMaxWidth().height(ItemHeight)
                .clip(RoundedCornerShape(Corner.md))
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = BAND_ALPHA)),
        )
        LazyColumn(
            state = state,
            flingBehavior = rememberSnapFlingBehavior(state),
            modifier = Modifier.fillMaxWidth().height(ItemHeight * VISIBLE_ROWS),
        ) {
            items(PAD_ROWS) { Box(Modifier.height(ItemHeight)) }
            itemsIndexed(labels) { index, label ->
                WheelItem(label, index == current) { scope.launch { state.animateScrollToItem(index) } }
            }
            items(PAD_ROWS) { Box(Modifier.height(ItemHeight)) }
        }
    }
}

@Composable
private fun WheelItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(ItemHeight).clickable(onClick = onClick)
            .alpha(if (selected) 1f else FADED_ALPHA),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = if (selected) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
        )
    }
}
