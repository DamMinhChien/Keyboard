package com.damminhchien.keyboard

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.ime.KeyboardService
import com.damminhchien.keyboard.ime.computeImeStatus
import com.damminhchien.keyboard.ui.app.AppActions
import com.damminhchien.keyboard.update.ReleaseInfo
import com.damminhchien.keyboard.update.UpdateChecker
import com.damminhchien.keyboard.update.UpdateNotificationSync
import com.damminhchien.keyboard.update.UpdateResult
import com.damminhchien.keyboard.whatsnew.WhatsNewStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var imeStatus by mutableStateOf(ImeStatus(enabled = false, selected = false))
    private var micGranted by mutableStateOf(false)
    private var mediaGranted by mutableStateOf(false)

    /** Bản mới do lần tự kiểm tra tìm thấy, chờ người dùng xem. */
    private var availableUpdate by mutableStateOf<ReleaseInfo?>(null)
    private val updateChecker by lazy { UpdateChecker(this, appVersion) }
    private val appVersion: String
        get() = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()

    /** Tab bàn phím yêu cầu mở; [tabRequest] tăng mỗi lần có yêu cầu mới để app chuyển tab. */
    private var startTab by mutableStateOf(AppIntents.TAB_HOME)
    private var tabRequest by mutableIntStateOf(0)

    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micGranted = granted
    }

    private val mediaPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        mediaGranted = granted
    }

    private val updateNotifications = UpdateNotificationSync(this)

    /** Phiên bản cần báo "Có gì mới"; tính lại mỗi lần tạo Activity cho tới khi người dùng đóng bảng. */
    private var whatsNewVersion by mutableStateOf<String?>(null)
    private val whatsNewStore by lazy { WhatsNewStore(this) }

    /** Hàm nhận kết quả của lần chọn ảnh nền đang chờ. */
    private var pendingBackgroundPick: ((String?) -> Unit)? = null

    private val pickBackground = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val done = pendingBackgroundPick
        pendingBackgroundPick = null
        if (uri == null) {
            done?.invoke(null)
        } else {
            // Giải mã và thu nhỏ ảnh ngoài luồng chính.
            lifecycleScope.launch {
                val name = withContext(Dispatchers.IO) { BackgroundImageStore(this@MainActivity).importFrom(uri) }
                done?.invoke(name)
            }
        }
    }

    private val myId: String
        get() = ComponentName(this, KeyboardService::class.java).flattenToShortString()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        refreshPermissions()
        whatsNewVersion = appVersion.takeIf { whatsNewStore.shouldShow(it) }
        // Dọn ảnh nền của các lần chọn đã bỏ (không còn được theme tự tạo dùng).
        val inUse = org.koin.core.context.GlobalContext.get().get<com.damminhchien.keyboard.settings.SettingsStore>()
            .settings.value.customTheme?.imageName
        lifecycleScope.launch(Dispatchers.IO) { BackgroundImageStore(this@MainActivity).deleteUnused(inUse) }
        // Chỉ xử lý intent khi mở mới; xoay màn hình không xin quyền lại.
        if (savedInstanceState == null) {
            handleIntent(intent)
            autoCheckUpdate()
        }
        updateNotifications.start(
            org.koin.core.context.GlobalContext.get().get<com.damminhchien.keyboard.settings.SettingsStore>(),
        )
        setContent {
            App(
                imeStatus = imeStatus,
                onOpenImeSettings = { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                onPickIme = { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() },
                startTab = startTab,
                tabRequest = tabRequest,
                appActions = AppActions(
                    micGranted = micGranted,
                    onRequestMic = { requestMic() },
                    mediaGranted = mediaGranted,
                    onRequestMedia = { requestMedia() },
                    pickBackgroundImage = { onPicked ->
                        pendingBackgroundPick = onPicked
                        pickBackground.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    appVersion = appVersion,
                    checkUpdate = { updateChecker.check(System.currentTimeMillis()) },
                    availableUpdate = availableUpdate,
                    onDismissUpdate = { availableUpdate = null },
                    whatsNewVersion = whatsNewVersion,
                    onDismissWhatsNew = {
                        whatsNewVersion?.let(whatsNewStore::markSeen)
                        whatsNewVersion = null
                    },
                    openUrl = { url -> startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) },
                ),
            )
        }
    }

    /** Tự hỏi GitHub nếu người dùng chưa tắt và đã quá một ngày kể từ lần trước. */
    private fun autoCheckUpdate() {
        val store = org.koin.core.context.GlobalContext.get().get<com.damminhchien.keyboard.settings.SettingsStore>()
        if (!store.settings.value.autoCheckUpdate || !updateChecker.isAutoCheckDue(System.currentTimeMillis())) return
        checkUpdateNow()
    }

    private fun checkUpdateNow() {
        lifecycleScope.launch {
            val result = updateChecker.check(System.currentTimeMillis())
            if (result is UpdateResult.Available) {
                availableUpdate = result.release
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        refreshImeStatus()
        refreshPermissions()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) refreshImeStatus() // sau khi đóng hộp chọn bàn phím
    }

    /** Đọc tab cần mở và yêu cầu xin micro mà bàn phím gửi kèm. */
    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val wantsMic = intent.getBooleanExtra(AppIntents.EXTRA_REQUEST_MIC, false)
        startTab = if (wantsMic) AppIntents.TAB_SETTINGS else intent.getStringExtra(AppIntents.EXTRA_TAB) ?: AppIntents.TAB_HOME
        tabRequest++
        if (intent.getBooleanExtra(AppIntents.EXTRA_CHECK_UPDATE, false)) checkUpdateNow()
        if (wantsMic && !micGranted) requestMic()
    }

    private fun requestMic() {
        micPermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun requestMedia() {
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        mediaPermission.launch(perm)
    }

    private fun refreshPermissions() {
        micGranted = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val mediaPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        mediaGranted = checkSelfPermission(mediaPerm) == PackageManager.PERMISSION_GRANTED
    }

    private fun refreshImeStatus() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        // Id có thể ở dạng rút gọn ("pkg/.ime.X", do adb ime set) hoặc đầy đủ; chuẩn hoá để so sánh đúng.
        fun full(id: String?) = id?.let { ComponentName.unflattenFromString(it)?.flattenToString() } ?: id
        val enabled = imm.enabledInputMethodList.map { full(it.id).orEmpty() }
        val default = full(Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD))
        imeStatus = computeImeStatus(enabled, default, full(myId).orEmpty())
    }
}
