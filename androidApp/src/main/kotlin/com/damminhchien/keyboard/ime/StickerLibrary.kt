package com.damminhchien.keyboard.ime

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Danh sách sticker hiển thị trên bàn phím; I/O chạy tuần tự ở [io], kết quả gán lại trên luồng của [scope]. */
internal class StickerLibrary(
    private val store: StickerStore,
    private val scope: CoroutineScope,
    @OptIn(ExperimentalCoroutinesApi::class)
    private val io: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1),
) {
    var names by mutableStateOf<List<String>>(emptyList())
        private set

    fun fileFor(name: String): File? = store.fileFor(name)

    fun remove(name: String) = refresh { store.remove(name) }

    /** Đọc danh sách trên luồng nền (liệt kê và sắp xếp theo ngày sửa tốn I/O). */
    fun refresh(beforeList: () -> Unit = {}) {
        scope.launch {
            names = withContext(io) {
                beforeList()
                store.list()
            }
        }
    }
}
