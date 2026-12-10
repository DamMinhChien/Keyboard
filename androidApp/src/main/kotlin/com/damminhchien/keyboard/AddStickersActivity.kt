package com.damminhchien.keyboard

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.damminhchien.keyboard.ime.StickerStore

private const val MAX_PICK = 20

/** Màn trong suốt chỉ để mở bộ chọn ảnh hệ thống và chép ảnh/GIF được chọn vào kho sticker. */
class AddStickersActivity : ComponentActivity() {
    private val picker = registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_PICK)) { uris ->
        if (uris.isEmpty()) {
            finish()
        } else {
            Thread {
                val store = StickerStore(this)
                val added = uris.count { store.importFrom(it) != null }
                runOnUiThread {
                    Toast.makeText(this, message(added, uris.size), Toast.LENGTH_LONG).show()
                    finish()
                }
            }.start()
        }
    }

    private fun message(added: Int, total: Int): String = when {
        added == 0 -> "Không thêm được ảnh nào (chỉ nhận GIF, PNG, JPG, WebP dưới 8 MB)"
        added < total -> "Đã thêm $added/$total ảnh, các ảnh còn lại không hợp lệ"
        else -> "Đã thêm $added ảnh"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }
}
