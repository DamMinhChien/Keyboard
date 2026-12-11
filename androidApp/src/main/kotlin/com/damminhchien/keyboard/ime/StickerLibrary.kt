package com.damminhchien.keyboard.ime

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.util.concurrent.Executor

/** Danh sách sticker hiển thị trên bàn phím; I/O chạy ở [io], kết quả đẩy về luồng chính. */
internal class StickerLibrary(
    private val store: StickerStore,
    private val io: Executor,
) {
    var names by mutableStateOf<List<String>>(emptyList())
        private set

    private val main = Handler(Looper.getMainLooper())

    fun fileFor(name: String): File? = store.fileFor(name)

    fun remove(name: String) = refresh { store.remove(name) }

    /** Đọc danh sách trên luồng nền (liệt kê và sắp xếp theo ngày sửa tốn I/O). */
    fun refresh(beforeList: () -> Unit = {}) {
        io.execute {
            beforeList()
            val listed = store.list()
            main.post { names = listed }
        }
    }
}
