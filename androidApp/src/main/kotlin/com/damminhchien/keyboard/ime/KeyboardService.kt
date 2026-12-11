package com.damminhchien.keyboard.ime

import android.content.ClipData
import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.damminhchien.keyboard.AddStickersActivity
import com.damminhchien.keyboard.AppIntents
import com.damminhchien.keyboard.MainActivity
import com.damminhchien.keyboard.R
import com.damminhchien.keyboard.font.TextFonts
import com.damminhchien.keyboard.keyboard.KeyboardPage
import com.damminhchien.keyboard.keyboard.KeyboardState
import com.damminhchien.keyboard.keyboard.ShiftState
import com.damminhchien.keyboard.keyboard.shouldAutoCapitalize
import com.damminhchien.keyboard.keyboard.shouldReplaceDoubleSpace
import com.damminhchien.keyboard.presentation.ClipOp
import com.damminhchien.keyboard.presentation.EditCommand
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.presentation.KeyboardPanel
import com.damminhchien.keyboard.presentation.KeyboardUiState
import com.damminhchien.keyboard.presentation.VoiceUiState
import com.damminhchien.keyboard.settings.SettingsStore
import com.damminhchien.keyboard.settings.activeTheme
import com.damminhchien.keyboard.settings.toggledLanguage
import com.damminhchien.keyboard.ui.keyboard.KeyboardContent
import com.damminhchien.keyboard.ui.keyboard.panels.StickerTab
import com.russhwolf.settings.Settings
import org.koin.core.context.GlobalContext
import java.util.concurrent.Executors
import kotlin.math.abs

class KeyboardService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private lateinit var store: SettingsStore
    private lateinit var watcher: ClipboardWatcher
    private lateinit var emoji: EmojiSupport
    private lateinit var images: ClipImageStore
    private lateinit var thumbnails: ThumbnailCache
    private lateinit var stickers: StickerStore
    private lateinit var stickerThumbs: ThumbnailCache
    private lateinit var voiceInput: VoiceInput

    private val composer = Composer(InputMode.TELEX)
    private var keyboardState by mutableStateOf(KeyboardState())
    private var composingAllowed by mutableStateOf(true)
    private var panel by mutableStateOf<KeyboardPanel?>(null)
    private var selecting by mutableStateOf(false)
    private var voiceState by mutableStateOf<VoiceUiState>(VoiceUiState.Idle)
    private var currentEnterKind by mutableStateOf(EnterKind.NEWLINE)
    private var landscape by mutableStateOf(false)
    private var notice by mutableStateOf<String?>(null)
    private var stickerNames by mutableStateOf<List<String>>(emptyList())
    private val noticeHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private var lastEditAt = 0L
    private var lastBackspaceFeedbackAt = 0L

    override fun onCreate() {
        super.onCreate()
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        val koin = GlobalContext.get()
        store = koin.get<SettingsStore>()
        val box = SecretBox(KeystoreKey::get)
        val panelData = PanelDataStore(
            koin.get<Settings>(org.koin.core.qualifier.named(com.damminhchien.keyboard.KeyboardApplication.PANEL_STORE)),
            box,
        )
        images = ClipImageStore(this, box)
        ioExecutor.execute { images.purgePasteCache(olderThanMs = 0L) }
        thumbnails = ThumbnailCache(images::readBytes)
        stickers = StickerStore(this)
        stickerThumbs = ThumbnailCache({ name -> stickers.fileFor(name)?.readBytes() })
        refreshStickers()
        watcher = ClipboardWatcher(this, store, panelData, images).also { it.start() }
        emoji = EmojiSupport(panelData).also { it.loadAsync() }
        voiceInput = VoiceInput(this, onState = { voiceState = it }, onResult = ::onVoiceResult)
        landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    override fun onCreateInputView(): View {
        val view = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val settings by store.settings.collectAsState()
                // Đổi thời gian lưu, tắt lịch sử hoặc tắt lưu ảnh thì dọn bảng tạm ngay.
                LaunchedEffect(settings.clipboardHistory, settings.clipboardRetention, settings.clipboardImages) {
                    watcher.sweep()
                }
                val uiState = KeyboardUiState(
                    theme = settings.activeTheme(),
                    settings = settings,
                    keyboardState = keyboardState,
                    inputMode = effectiveMode(settings.inputMode),
                    panel = panel,
                    clipboard = watcher.items,
                    emojiCategories = emoji.categories,
                    recentEmojis = emoji.recent,
                    voice = voiceState,
                    selecting = selecting,
                    landscape = landscape,
                    enterKind = currentEnterKind,
                    notice = notice,
                    stickers = stickerNames,
                )
                KeyboardContent(
                    uiState = uiState,
                    onAction = ::handleAction,
                    applyNavigationBarInsets = true,
                    imageContent = { uri, modifier -> ClipThumbnail(thumbnails, uri, modifier) },
                    onPasteImage = ::pasteImage,
                    stickerTab = StickerTab(
                        content = { name, modifier -> ClipThumbnail(stickerThumbs, name, modifier) },
                        onSend = ::sendSticker,
                        onAdd = ::openAddStickers,
                        onRemove = ::removeSticker,
                    ),
                )
            }
        }
        window.window?.decorView?.let {
            it.setViewTreeLifecycleOwner(this)
            it.setViewTreeSavedStateRegistryOwner(this)
        }
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        return view
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        landscape = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        // Khởi động lại trong cùng ô nhập: chốt chữ đang gõ dở để editor và composer không lệch nhau.
        if (composer.isComposing) currentInputConnection?.finishComposingText()
        composer.clear()
        val inputType = attribute?.inputType ?: 0
        composingAllowed = isTextInputWithComposition(inputType)
        if (!restarting) {
            val cls = inputType and InputType.TYPE_MASK_CLASS
            keyboardState = KeyboardState(
                page = if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) {
                    KeyboardPage.SYMBOLS1
                } else {
                    KeyboardPage.LETTERS
                },
            )
        }
        autoCapitalizeIfNeeded()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        refreshStickers()
        currentEnterKind = enterKind(info?.imeOptions ?: 0, info?.inputType ?: 0)
        landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (!restarting) {
            // Sang ô nhập khác: đóng bảng đang mở và ngừng nghe.
            cancelVoice()
            panel = null
            selecting = false
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        watcher.catchUp()
        watcher.startSweeping()
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        // Hạ xuống để hiệu ứng theme dừng chạy khi bàn phím ẩn (đỡ tốn pin).
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        watcher.stopSweeping()
        cancelVoice()
    }

    override fun onFinishInput() {
        currentInputConnection?.finishComposingText()
        composer.clear()
        super.onFinishInput()
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        // Con trỏ bị dời ra khỏi từ đang gõ: bỏ composing để không chèn chữ sai chỗ.
        // Thông báo đến muộn ngay sau thao tác của chính mình thì bỏ qua, tránh chốt nhầm chữ đang gõ.
        if (System.currentTimeMillis() - lastEditAt < 150) return
        if (composer.isComposing && (newSelStart != candidatesEnd || newSelEnd != candidatesEnd)) {
            composer.clear()
            currentInputConnection?.finishComposingText()
        }
    }

    override fun onDestroy() {
        watcher.stop()
        ioExecutor.shutdown()
        voiceInput.destroy()
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    private fun effectiveMode(wanted: InputMode) = if (composingAllowed) wanted else InputMode.ENGLISH

    private fun handleAction(action: KeyAction) {
        feedback(action)
        when (action) {
            is KeyAction.Char -> withInput { typeChar(it, action.c) }
            KeyAction.Space -> withInput { commitComposing(it); typeSpace(it); autoCapitalizeIfNeeded() }
            KeyAction.Enter -> withInput { commitComposing(it); sendEnter(it); autoCapitalizeIfNeeded() }
            KeyAction.Backspace -> withInput { backspace(it) }
            KeyAction.DeleteWord -> withInput { deleteWord(it) }
            KeyAction.Shift -> keyboardState = keyboardState.tapShift(SystemClock.uptimeMillis())
            is KeyAction.GoPage -> {
                commitComposingNow()
                keyboardState = keyboardState.withPage(action.page)
            }
            KeyAction.ToggleLanguage -> toggleLanguage()
            KeyAction.ShowImePicker -> showImePicker()
            KeyAction.OpenSettings -> openApp(tab = AppIntents.TAB_SETTINGS)
            KeyAction.OpenThemes -> openApp(tab = AppIntents.TAB_HOME)
            is KeyAction.CommitText -> withInput {
                commitComposing(it)
                it.commitText(action.text, 1)
                if (panel == KeyboardPanel.EMOJI) emoji.used(action.text)
            }
            is KeyAction.MoveCursor -> withInput { moveCursor(it, action.delta) }
            is KeyAction.OpenPanel -> openPanel(action.panel)
            KeyAction.ClosePanel -> closePanel()
            is KeyAction.Edit -> withInput { edit(it, action.command) }
            is KeyAction.Clip -> clipOperation(action)
            is KeyAction.ChangeSettings -> store.update(action.transform)
            KeyAction.StartVoice -> startVoice()
            KeyAction.StopVoice -> voiceInput.stop()
            KeyAction.CancelVoice -> { cancelVoice(); panel = null }
            KeyAction.RequestMicPermission -> openApp(requestMic = true)
            // Gợi ý và gõ vuốt đã hoãn: giao diện chưa phát ra hai thao tác này.
            is KeyAction.PickSuggestion, is KeyAction.Gesture -> Unit
        }
    }

    /** Chạy [block] với kết nối nhập liệu hiện tại; không có kết nối thì bỏ qua. */
    private inline fun withInput(block: (InputConnection) -> Unit) {
        val ic = currentInputConnection ?: return
        lastEditAt = System.currentTimeMillis()
        composer.mode = effectiveMode(store.settings.value.inputMode)
        composer.strict = store.settings.value.vietnameseSpellCheck
        block(ic)
    }

    private fun commitComposingNow() {
        val ic = currentInputConnection
        if (ic != null) commitComposing(ic) else composer.clear()
    }

    private fun openApp(tab: String? = null, requestMic: Boolean = false) {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (tab != null) intent.putExtra(AppIntents.EXTRA_TAB, tab)
        if (requestMic) intent.putExtra(AppIntents.EXTRA_REQUEST_MIC, true)
        startActivity(intent)
    }

    private fun showImePicker() {
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
    }

    /** Địa cầu: đổi Việt/Anh; chỉ bật một ngôn ngữ thì sang bàn phím kế tiếp của hệ thống. */
    @Suppress("DEPRECATION")
    private fun toggleLanguage() {
        commitComposingNow()
        if (store.settings.value.toggledLanguage() != null) {
            store.update { it.toggledLanguage() ?: it }
        } else if (!switchToNextInputMethod(false)) {
            showImePicker()
        }
    }

    private fun openPanel(target: KeyboardPanel) {
        commitComposingNow()
        if (target != KeyboardPanel.VOICE) cancelVoice()
        if (target != KeyboardPanel.EDIT) selecting = false
        panel = target
        if (target == KeyboardPanel.CLIPBOARD) watcher.sweep()
        if (target == KeyboardPanel.VOICE) startVoice()
    }

    private fun closePanel() {
        cancelVoice()
        selecting = false
        panel = null
    }

    private fun clipOperation(action: KeyAction.Clip) {
        when (action.op) {
            ClipOp.PIN -> watcher.pin(action.text)
            ClipOp.UNPIN -> watcher.unpin(action.text)
            ClipOp.DELETE -> watcher.remove(action.text)
            ClipOp.CLEAR -> watcher.clear()
        }
    }

    private fun startVoice() {
        val tag = if (store.settings.value.inputMode == InputMode.ENGLISH) "en-US" else "vi-VN"
        voiceInput.start(tag)
    }

    private fun cancelVoice() {
        if (voiceState != VoiceUiState.Idle) voiceInput.cancel()
    }

    private fun onVoiceResult(text: String) {
        currentInputConnection?.commitText(text, 1)
        panel = null
    }

    /**
     * Dời con trỏ bằng phím mũi tên (ổn định ở mọi loại ô nhập, kể cả WebView),
     * số bước bị giới hạn bởi lượng chữ còn lại hai bên để không nhảy sang ô khác.
     */
    private fun moveCursor(ic: InputConnection, delta: Int) {
        commitComposing(ic)
        val wanted = delta.coerceIn(-MAX_CURSOR_STEPS, MAX_CURSOR_STEPS)
        if (wanted == 0) return
        val before = if (wanted < 0) ic.getTextBeforeCursor(-wanted, 0)?.length ?: 0 else 0
        val after = if (wanted > 0) ic.getTextAfterCursor(wanted, 0)?.length ?: 0 else 0
        val steps = clampCursorDelta(wanted, before, after)
        val key = if (steps < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        repeat(abs(steps)) { sendKey(ic, key) }
    }

    private fun edit(ic: InputConnection, command: EditCommand) {
        commitComposing(ic)
        when (command) {
            EditCommand.LEFT -> sendKey(ic, KeyEvent.KEYCODE_DPAD_LEFT, extend = selecting)
            EditCommand.RIGHT -> sendKey(ic, KeyEvent.KEYCODE_DPAD_RIGHT, extend = selecting)
            EditCommand.UP -> sendKey(ic, KeyEvent.KEYCODE_DPAD_UP, extend = selecting)
            EditCommand.DOWN -> sendKey(ic, KeyEvent.KEYCODE_DPAD_DOWN, extend = selecting)
            EditCommand.HOME -> sendKey(ic, KeyEvent.KEYCODE_MOVE_HOME, extend = selecting)
            EditCommand.END -> sendKey(ic, KeyEvent.KEYCODE_MOVE_END, extend = selecting)
            EditCommand.SELECT -> selecting = !selecting
            EditCommand.SELECT_ALL -> ic.performContextMenuAction(android.R.id.selectAll)
            EditCommand.COPY -> ic.performContextMenuAction(android.R.id.copy)
            EditCommand.CUT -> ic.performContextMenuAction(android.R.id.cut)
            EditCommand.PASTE -> ic.performContextMenuAction(android.R.id.paste)
            EditCommand.BACKSPACE -> backspace(ic)
        }
    }

    /** Gửi một phím; [extend] giữ Shift để mở rộng vùng chọn. */
    private fun sendKey(ic: InputConnection, keyCode: Int, extend: Boolean = false) {
        val t = SystemClock.uptimeMillis()
        val meta = if (extend) KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON else 0
        if (extend) ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, 0, meta))
        ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, keyCode, 0, meta))
        ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_UP, keyCode, 0, meta))
        if (extend) ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, 0, 0))
    }

    /** Giữ Backspace lâu: xoá cả từ trước con trỏ (hoặc vùng đang chọn). */
    private fun deleteWord(ic: InputConnection) {
        if (composer.isComposing) {
            // Đang ghép từ: từ đó chính là thứ cần xoá.
            composer.clear()
            ic.commitText("", 1)
            return
        }
        if (!ic.getSelectedText(0).isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }
        val before = ic.getTextBeforeCursor(WORD_LOOKBEHIND, 0)?.toString().orEmpty()
        val n = wordDeleteLength(before)
        if (n > 0) ic.deleteSurroundingText(n, 0) else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
    }

    /** Hiện thông báo ngắn trong bảng đang mở rồi tự tắt sau 4 giây. */
    private fun showNotice(text: String) {
        notice = text
        noticeHandler.removeCallbacksAndMessages(null)
        noticeHandler.postDelayed({ notice = null }, 4000L)
    }

    /** Chạm mục ảnh trong bảng tạm: chèn thẳng vào ô nhập nếu nhận ảnh, không thì đưa vào clipboard. */
    private fun pasteImage(fileUri: String) {
        val file = images.fileFor(fileUri)?.takeIf { it.isFile }
        val mime = file?.let { mimeForExtension(it.extension) }
        if (file == null || mime == null) {
            showNotice(getString(R.string.notice_image_missing))
            return
        }
        // Tệp lưu đã mã hóa nên không chia sẻ trực tiếp: giải mã ra bản tạm rồi chia sẻ bản đó.
        val shared = images.exportForPaste(fileUri)
        if (shared == null) {
            showNotice(getString(R.string.notice_image_unreadable))
            return
        }
        val contentUri = try {
            FileProvider.getUriForFile(this, "$packageName.clips", shared)
        } catch (e: IllegalArgumentException) {
            return
        }
        commitImage(contentUri, mime)
    }

    /** Chèn sticker/GIF của người dùng; tệp nằm sẵn trong thư mục FileProvider chia sẻ nên không cần bản tạm. */
    private fun sendSticker(name: String) {
        val file = stickers.fileFor(name)
        val mime = file?.let { mimeForExtension(it.extension) }
        val uri = file?.let {
            try {
                FileProvider.getUriForFile(this, "$packageName.clips", it)
            } catch (e: IllegalArgumentException) {
                null
            }
        }
        if (uri == null || mime == null) {
            showNotice(getString(R.string.notice_sticker_missing))
            refreshStickers()
        } else {
            commitImage(uri, mime)
        }
    }

    /** Mở màn chọn ảnh để thêm sticker; bàn phím tự cập nhật danh sách khi quay lại ô nhập. */
    private fun openAddStickers() {
        val intent = Intent(this, AddStickersActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun removeSticker(name: String) = refreshStickers { stickers.remove(name) }

    /** Đọc danh sách sticker trên luồng nền (liệt kê và sắp xếp theo ngày sửa tốn I/O), xong đẩy về luồng chính. */
    private fun refreshStickers(beforeList: () -> Unit = {}) {
        ioExecutor.execute {
            beforeList()
            val names = stickers.list()
            noticeHandler.post { stickerNames = names }
        }
    }

    /** Chèn ảnh vào ô nhập nếu nhận ảnh loại [mime]; không thì đưa vào clipboard để dán thủ công. */
    private fun commitImage(contentUri: android.net.Uri, mime: String) {
        commitComposingNow()
        val ic = currentInputConnection
        val info = currentInputEditorInfo
        if (ic != null && info != null) {
            val accepted = EditorInfoCompat.getContentMimeTypes(info).any { ClipDescription.compareMimeTypes(mime, it) }
            if (accepted) {
                val description = ClipDescription(getString(R.string.clip_image_label), arrayOf(mime))
                val content = InputContentInfoCompat(contentUri, description, null)
                val flags = InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
                if (InputConnectionCompat.commitContent(ic, info, content, flags, null)) return
            }
        }
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        cm.setPrimaryClip(ClipData.newUri(contentResolver, getString(R.string.clip_image_label), contentUri))
        showNotice(getString(R.string.notice_image_not_accepted))
    }

    private fun typeSpace(ic: InputConnection) {
        val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
        if (store.settings.value.doubleSpacePeriod && composingAllowed && shouldReplaceDoubleSpace(before)) {
            ic.beginBatchEdit()
            ic.deleteSurroundingText(1, 0)
            ic.commitText(". ", 1)
            ic.endBatchEdit()
        } else {
            ic.commitText(" ", 1)
        }
    }

    /** Đầu ô nhập hoặc sau dấu kết câu thì bật Shift một lần (chỉ khi đang ở trang chữ và đang OFF). */
    private fun autoCapitalizeIfNeeded() {
        if (!store.settings.value.autoCapitalize || !composingAllowed) return
        if (keyboardState.shift != ShiftState.OFF || keyboardState.page != KeyboardPage.LETTERS) return
        val inputType = currentInputEditorInfo?.inputType ?: 0
        // Tôn trọng editor: ô không xin viết hoa (không có cờ CAP) thì không tự bật Shift.
        if (currentInputConnection?.getCursorCapsMode(inputType) == 0) return
        val before = currentInputConnection?.getTextBeforeCursor(10, 0)?.toString() ?: return
        if (shouldAutoCapitalize(before)) keyboardState = keyboardState.copy(shift = ShiftState.ONCE)
    }

    private fun feedback(action: KeyAction) {
        val audible = action is KeyAction.Char || action == KeyAction.Space || action == KeyAction.Enter ||
            action == KeyAction.Backspace || action is KeyAction.GoPage || action == KeyAction.ToggleLanguage
        if (!audible) return
        if (action == KeyAction.Backspace) {
            // Giữ Backspace gửi liên tục: chỉ rung/kêu thưa ra.
            val now = SystemClock.uptimeMillis()
            if (now - lastBackspaceFeedbackAt < 150) return
            lastBackspaceFeedbackAt = now
        }
        val s = store.settings.value
        if (s.soundOn) {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.playSoundEffect(if (action == KeyAction.Space) AudioManager.FX_KEYPRESS_SPACEBAR else AudioManager.FX_KEYPRESS_STANDARD)
        }
        if (s.vibrateOn) {
            @Suppress("DEPRECATION")
            val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            v?.vibrate(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    /**
     * Con trỏ nằm ngay sau một từ đã có sẵn (không có chữ chọn, sau con trỏ không dính chữ) và [c] là phím bỏ dấu:
     * nhặt lại từ đó thành từ đang soạn để "chao" + f ra "chào" thay vì chèn chữ f rời. True nếu đã xử lý.
     */
    private fun resumeWordBeforeCursor(ic: InputConnection, c: Char): Boolean {
        if (!composingAllowed || composer.isComposing || composer.mode == InputMode.ENGLISH) return false
        if (!ic.getSelectedText(0).isNullOrEmpty()) return false
        if (ic.getTextAfterCursor(1, 0)?.firstOrNull()?.isLetter() == true) return false
        val before = ic.getTextBeforeCursor(WORD_LOOKBEHIND, 0)?.toString().orEmpty()
        val word = before.takeLastWhile { it.isLetter() }
        // Từ dài hơn vùng đọc được thì có thể bị cắt đầu: bỏ qua cho chắc.
        if (word.isEmpty() || word.length >= WORD_LOOKBEHIND) return false
        // setComposingRegion nhận vị trí tuyệt đối: lấy vị trí con trỏ; ô nhập không cho biết thì thôi.
        val cursor = ic.getExtractedText(ExtractedTextRequest(), 0)?.let { it.startOffset + it.selectionStart } ?: return false
        if (cursor < word.length) return false
        if (!composer.resume(word, c)) return false
        ic.beginBatchEdit()
        ic.setComposingRegion(cursor - word.length, cursor)
        ic.setComposingText(styled(composer.display), 1)
        ic.endBatchEdit()
        return true
    }

    private fun typeChar(ic: InputConnection, c: Char) {
        if (resumeWordBeforeCursor(ic, c)) {
            keyboardState = keyboardState.afterLetter()
            return
        }
        if (composingAllowed && composer.accepts(c)) {
            composer.append(c)
            ic.setComposingText(styled(composer.display), 1)
        } else {
            commitComposing(ic)
            ic.commitText(styled(c.toString()), 1)
        }
        if (c.isLetter()) keyboardState = keyboardState.afterLetter()
    }

    private fun commitComposing(ic: InputConnection) {
        if (composer.isComposing) ic.commitText(styled(composer.take()), 1)
    }

    /** Áp phông chữ Unicode người dùng chọn (mặc định không đổi) cho chữ sắp đưa vào ô nhập. */
    private fun styled(text: String): String = TextFonts.byId(store.settings.value.fontId).apply(text)

    private fun backspace(ic: InputConnection) {
        if (composer.isComposing) {
            composer.backspace()
            if (composer.isComposing) ic.setComposingText(styled(composer.display), 1) else ic.commitText("", 1)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    /** Enter theo ô nhập: có hành động (Tìm kiếm, Gửi, Đi...) thì thực hiện hành động, không thì xuống dòng. */
    private fun sendEnter(ic: InputConnection) {
        val info = currentInputEditorInfo
        val options = info?.imeOptions ?: 0
        if (enterKind(options, info?.inputType ?: 0) == EnterKind.NEWLINE) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        } else {
            ic.performEditorAction(options and EditorInfo.IME_MASK_ACTION)
        }
    }

    private companion object {
        /** Mỗi lần kéo phím cách dời tối đa bấy nhiêu ký tự. */
        const val MAX_CURSOR_STEPS = 40

        /** Số ký tự đọc lùi để tìm từ cần xoá. */
        const val WORD_LOOKBEHIND = 50
    }
}
