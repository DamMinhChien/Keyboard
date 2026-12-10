package com.damminhchien.keyboard.ime

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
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
import com.damminhchien.keyboard.MainActivity
import com.damminhchien.keyboard.keyboard.KeyboardPage
import com.damminhchien.keyboard.keyboard.ShiftState
import com.damminhchien.keyboard.keyboard.shouldAutoCapitalize
import com.damminhchien.keyboard.keyboard.shouldReplaceDoubleSpace
import com.damminhchien.keyboard.keyboard.KeyboardState
import com.damminhchien.keyboard.settings.SettingsStore
import com.damminhchien.keyboard.theme.Themes
import org.koin.core.context.GlobalContext
import com.damminhchien.keyboard.ui.keyboard.KeyAction
import com.damminhchien.keyboard.ui.keyboard.KeyboardContent

class KeyboardService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private lateinit var store: SettingsStore
    private val composer = Composer(InputMode.TELEX)
    private var keyboardState by mutableStateOf(KeyboardState())
    private var composingAllowed by mutableStateOf(true)
    private var lastShiftTapAt = 0L
    private var lastEditAt = 0L

    override fun onCreate() {
        super.onCreate()
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        store = GlobalContext.get().get()
    }

    override fun onCreateInputView(): View {
        val view = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val settings by store.settings.collectAsState()
                KeyboardContent(
                    theme = Themes.byId(settings.themeId),
                    settings = settings,
                    state = keyboardState,
                    inputMode = effectiveMode(settings.inputMode),
                    onAction = ::handleAction,
                    applyNavigationBarInsets = true,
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

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        // Hạ xuống để hiệu ứng theme dừng chạy khi bàn phím ẩn (đỡ tốn pin).
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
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
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    private fun effectiveMode(wanted: InputMode) = if (composingAllowed) wanted else InputMode.ENGLISH

    private fun handleAction(action: KeyAction) {
        if (action == KeyAction.OpenSettings) {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        }
        val ic = currentInputConnection ?: return
        lastEditAt = System.currentTimeMillis()
        composer.mode = effectiveMode(store.settings.value.inputMode)
        if (action != KeyAction.OpenSettings && action != KeyAction.Shift) feedback(action)
        when (action) {
            is KeyAction.Char -> typeChar(ic, action.c)
            KeyAction.Space -> { commitComposing(ic); typeSpace(ic); autoCapitalizeIfNeeded() }
            KeyAction.Enter -> { commitComposing(ic); sendEnter(ic); autoCapitalizeIfNeeded() }
            KeyAction.Backspace -> backspace(ic)
            KeyAction.Shift -> {
                val now = System.currentTimeMillis()
                keyboardState = keyboardState.tapShift(doubleTap = now - lastShiftTapAt < 350)
                lastShiftTapAt = now
            }
            is KeyAction.GoPage -> { commitComposing(ic); keyboardState = keyboardState.withPage(action.page) }
            KeyAction.ToggleLanguage -> {
                commitComposing(ic)
                store.update { it.copy(inputMode = nextMode(it.inputMode)) }
            }
            KeyAction.OpenSettings -> startActivity(
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            else -> Unit // TODO tạm: các thao tác mới được nối ở bước tích hợp
        }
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

    private fun nextMode(m: InputMode) = when (m) {
        InputMode.TELEX -> InputMode.VNI
        InputMode.VNI -> InputMode.ENGLISH
        InputMode.ENGLISH -> InputMode.TELEX
    }

    private fun typeChar(ic: InputConnection, c: Char) {
        if (composingAllowed && composer.accepts(c)) {
            composer.append(c)
            ic.setComposingText(composer.display, 1)
        } else {
            commitComposing(ic)
            ic.commitText(c.toString(), 1)
        }
        if (c.isLetter()) keyboardState = keyboardState.afterLetter()
    }

    private fun commitComposing(ic: InputConnection) {
        if (composer.isComposing) ic.commitText(composer.take(), 1)
    }

    private fun backspace(ic: InputConnection) {
        if (composer.isComposing) {
            composer.backspace()
            if (composer.isComposing) ic.setComposingText(composer.display, 1) else ic.commitText("", 1)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    private fun sendEnter(ic: InputConnection) {
        val options = currentInputEditorInfo?.imeOptions ?: 0
        val action = options and EditorInfo.IME_MASK_ACTION
        val hasAction = options and EditorInfo.IME_FLAG_NO_ENTER_ACTION == 0 &&
            action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED
        if (hasAction) ic.performEditorAction(action) else sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
    }
}
