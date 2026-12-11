package com.damminhchien.keyboard.ui.keyboard

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.damminhchien.keyboard.theme.isSafeImageName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Giữ vài ảnh nền đã giải mã để bàn phím và xem trước không đọc lại tệp mỗi lần vẽ. */
private val cache = LruCache<String, ImageBitmap>(3)

@Composable
actual fun rememberBackgroundImage(name: String): ImageBitmap? {
    val dir = LocalContext.current.filesDir
    val image by produceState(initialValue = cache.get(name), name) {
        value = cache.get(name) ?: withContext(Dispatchers.IO) {
            if (!isSafeImageName(name)) return@withContext null
            runCatching { BitmapFactory.decodeFile(File(dir, name).path)?.asImageBitmap() }.getOrNull()
        }?.also { cache.put(name, it) }
    }
    return image
}
