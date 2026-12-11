package com.damminhchien.keyboard

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.damminhchien.keyboard.R
import com.damminhchien.keyboard.ime.StickerStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_PICK = 20

/** Màn trong suốt chỉ để mở bộ chọn ảnh hệ thống và chép ảnh/GIF được chọn vào kho sticker. */
class AddStickersActivity : ComponentActivity() {
    private val picker = registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_PICK)) { uris ->
        if (uris.isEmpty()) {
            finish()
        } else {
            lifecycleScope.launch {
                val added = withContext(Dispatchers.IO) {
                    val store = StickerStore(this@AddStickersActivity)
                    uris.count { store.importFrom(it) != null }
                }
                Toast.makeText(this@AddStickersActivity, message(added, uris.size), Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    private fun message(added: Int, total: Int): String = when {
        added == 0 -> getString(R.string.sticker_none_added)
        added < total -> getString(R.string.sticker_added_partial, added, total)
        else -> getString(R.string.sticker_added, added)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }
}
