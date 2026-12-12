package com.damminhchien.keyboard.ime

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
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
import com.damminhchien.keyboard.keyboard.KeyboardPage
import com.damminhchien.keyboard.keyboard.KeyboardState
import com.damminhchien.keyboard.keyboard.ShiftState
import com.damminhchien.keyboard.keyboard.shouldAutoCapitalize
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class KeyboardService :
    InputMethodService(),
    LifecycleOwner,
    SavedStateRegistryOwner {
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
    private lateinit var stickerLibrary: StickerLibrary
    private lateinit var imageSender: ImageSender
    private lateinit var editor: TextEditor
    private lateinit var feedback: KeyFeedback
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val notice = NoticeBoard(scope)

    private val composer = Composer(InputMode.TELEX)
    private var keyboardState by mutableStateOf(KeyboardState())
    private var composingAllowed by mutableStateOf(true)
    private var panel by mutableStateOf<KeyboardPanel?>(null)
    private var selecting by mutableStateOf(false)
    private var voiceState by mutableStateOf<VoiceUiState>(VoiceUiState.Idle)
    private var currentEnterKind by mutableStateOf(EnterKind.NEWLINE)
    private var landscape by mutableStateOf(false)
    private var lastEditAt = 0L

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
        scope.launch(Dispatchers.IO) { images.purgePasteCache(olderThanMs = 0L) }
        thumbnails = ThumbnailCache(images::readBytes)
        stickers = StickerStore(this)
        stickerThumbs = ThumbnailCache({ name -> stickers.fileFor(name)?.readBytes() })
        stickerLibrary = StickerLibrary(stickers, scope).also { it.refresh() }
        imageSender = ImageSender(this, images, stickerLibrary, notice, ::commitComposingNow)
        editor = TextEditor(composer, { store.settings.value }, ::sendDownUpKeyEvents)
        feedback = KeyFeedback(this) { store.settings.value }
        watcher = ClipboardWatcher(this, store, panelData, images, scope).also { it.start() }
        emoji = EmojiSupport(panelData, scope).also { it.loadAsync() }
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
                    notice = notice.text,
                    stickers = stickerLibrary.names,
                )
                KeyboardContent(
                    uiState = uiState,
                    onAction = ::handleAction,
                    applyNavigationBarInsets = true,
                    imageContent = { uri, modifier -> ClipThumbnail(thumbnails, uri, modifier) },
                    onPasteImage = { imageSender.pasteImage(it, currentInputConnection, currentInputEditorInfo) },
                    stickerTab = StickerTab(
                        content = { name, modifier -> ClipThumbnail(stickerThumbs, name, modifier) },
                        onSend = { imageSender.sendSticker(it, currentInputConnection, currentInputEditorInfo) },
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
        // TẠM THỜI để điều tra lỗi Shopee: xóa trước khi commit.
        android.util.Log.d(
            "KbDiag",
            "onStartInput pkg=${attribute?.packageName} inputType=0x${Integer.toHexString(inputType)} " +
                "imeOptions=0x${Integer.toHexString(attribute?.imeOptions ?: 0)} " +
                "privateIme=${attribute?.privateImeOptions} restarting=$restarting composing=$composingAllowed",
        )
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
        stickerLibrary.refresh()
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
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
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
        voiceInput.destroy()
        notice.clear()
        scope.cancel()
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    private fun effectiveMode(wanted: InputMode) = if (composingAllowed) wanted else InputMode.ENGLISH

    private fun handleAction(action: KeyAction) {
        feedback.onAction(action)
        when (action) {
            is KeyAction.Char -> withInput {
                if (editor.typeChar(it, action.c, composingAllowed)) keyboardState = keyboardState.afterLetter()
            }
            KeyAction.Space -> withInput {
                editor.commitComposing(it)
                editor.typeSpace(it, composingAllowed)
                autoCapitalizeIfNeeded()
            }
            KeyAction.Enter -> withInput {
                editor.commitComposing(it)
                editor.sendEnter(it, currentInputEditorInfo)
                autoCapitalizeIfNeeded()
            }
            KeyAction.Backspace -> withInput { editor.backspace(it) }
            KeyAction.DeleteWord -> withInput { editor.deleteWord(it) }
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
                editor.commitComposing(it)
                it.commitText(action.text, 1)
                if (panel == KeyboardPanel.EMOJI) emoji.used(action.text)
            }
            is KeyAction.MoveCursor -> withInput { editor.moveCursor(it, action.delta) }
            is KeyAction.OpenPanel -> openPanel(action.panel)
            KeyAction.ClosePanel -> closePanel()
            is KeyAction.Edit -> editCommand(action.command)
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

    private fun editCommand(command: EditCommand) {
        if (command == EditCommand.SELECT) {
            selecting = !selecting
            return
        }
        withInput { editor.edit(it, command, extend = selecting) }
    }

    private fun commitComposingNow() {
        val ic = currentInputConnection
        if (ic != null) editor.commitComposing(ic) else composer.clear()
    }

    private fun openApp(tab: String? = null, requestMic: Boolean = false) {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (tab != null) intent.putExtra(AppIntents.EXTRA_TAB, tab)
        if (requestMic) intent.putExtra(AppIntents.EXTRA_REQUEST_MIC, true)
        startActivity(intent)
    }

    private fun removeSticker(name: String) = stickerLibrary.remove(name)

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

    /** Mở màn chọn ảnh để thêm sticker; bàn phím tự cập nhật danh sách khi quay lại ô nhập. */
    private fun openAddStickers() {
        val intent = Intent(this, AddStickersActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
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
}
