package com.damminhchien.keyboard.update

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.damminhchien.keyboard.settings.SettingsStore
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Bật hoặc tắt việc kiểm tra ngầm theo công tắc "Thông báo khi có bản mới", và xin quyền hiện thông báo
 * (Android 13 trở lên) đúng lúc người dùng vừa bật công tắc. Tạo như thuộc tính của Activity để đăng ký
 * hộp xin quyền trước khi Activity bắt đầu.
 */
class UpdateNotificationSync(private val activity: ComponentActivity) {
    private val permission = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    fun start(store: SettingsStore) {
        activity.lifecycleScope.launch {
            var first = true
            store.settings.map { it.notifyUpdate }.distinctUntilChanged().collect { on ->
                if (!on) {
                    UpdateWorker.cancel(activity.applicationContext)
                } else {
                    // Lần đầu chỉ khôi phục lịch; hỏi quyền khi người dùng vừa bật công tắc.
                    if (!first) askPermission()
                    UpdateWorker.schedule(activity.applicationContext)
                }
                first = false
            }
        }
    }

    private fun askPermission() {
        val needed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needed) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
