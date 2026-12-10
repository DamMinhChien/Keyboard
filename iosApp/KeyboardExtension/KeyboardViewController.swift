import UIKit
import SwiftUI

/// View gốc của bàn phím: khai báo cho phép phát tiếng click của hệ thống (`playInputClick`).
final class ClickInputView: UIInputView, UIInputViewAudioFeedback {
    var enableInputClicksWhenVisible: Bool { true }
}

/// Nút quả địa cầu của UIKit: Apple chỉ cho `handleInputModeList(from:with:)` chạy với UIEvent của nút thật.
/// Chạm = sang bàn phím kế tiếp, giữ = hiện danh sách bàn phím.
struct GlobeButton: UIViewRepresentable {
    weak var controller: UIInputViewController?

    func makeUIView(context: Context) -> UIButton {
        let button = UIButton(type: .custom)
        button.backgroundColor = .clear
        if let controller = controller {
            button.addTarget(controller, action: #selector(UIInputViewController.handleInputModeList(from:with:)),
                             for: .allTouchEvents)
        }
        button.accessibilityLabel = "Bàn phím kế tiếp"
        return button
    }

    func updateUIView(_ uiView: UIButton, context: Context) {}
}

/// Bàn phím tuỳ chỉnh: nhận KeyAction từ SwiftUI và đổi thành thao tác trên `textDocumentProxy`.
///
/// iOS không có composing text nên với chữ Việt ghép: mỗi lần gõ, ta xoá phần khác nhau giữa chữ cũ
/// và chữ mới trong ô nhập rồi chèn phần còn lại (`syncDisplay`).
final class KeyboardViewController: UIInputViewController {
    private let store = SettingsStore()
    private lazy var clipStore = ClipboardStore(defaults: store.rawDefaults)
    private lazy var emojiStore = RecentEmojiStore(defaults: store.rawDefaults)
    private let composer = ComposerAdapter(mode: .telex)
    private let haptic = UIImpactFeedbackGenerator(style: .light)

    private var model: KeyboardModel!
    private var hosting: UIHostingController<KeyboardRootView>?
    private var heightConstraint: NSLayoutConstraint?

    /// Chữ đang hiển thị trong ô nhập do composer sinh ra (hiện tại và trước đó, để chịu được ngữ cảnh chưa kịp cập nhật).
    private var lastDisplayed = ""
    private var previousDisplayed = ""
    /// Shift một lần do tự viết hoa bật (khác với người dùng chạm Shift).
    private var autoShifted = false
    /// Người dùng vừa tự tắt Shift: đừng bật lại cho tới khi họ gõ tiếp.
    private var suppressAutoShift = false

    private var proxy: UITextDocumentProxy { textDocumentProxy }

    // MARK: - Vòng đời

    override func loadView() {
        let v = ClickInputView(frame: .zero, inputViewStyle: .keyboard)
        v.allowsSelfSizing = true
        view = v
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        model = KeyboardModel(ui: makeUiState())
        let root = KeyboardRootView(
            model: model,
            onAction: { [weak self] in self?.handle($0) },
            onFeedback: { [weak self] in self?.feedback() },
            globe: { [weak self] in AnyView(GlobeButton(controller: self)) }
        )
        let host = UIHostingController(rootView: root)
        hosting = host
        addChild(host)
        host.view.translatesAutoresizingMaskIntoConstraints = false
        host.view.backgroundColor = .clear
        view.addSubview(host.view)
        NSLayoutConstraint.activate([
            host.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            host.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            host.view.topAnchor.constraint(equalTo: view.topAnchor),
            host.view.bottomAnchor.constraint(equalTo: view.bottomAnchor),
        ])
        host.didMove(toParent: self)

        let h = view.heightAnchor.constraint(equalToConstant: model.ui.totalHeight)
        h.priority = UILayoutPriority(999)
        h.isActive = true
        heightConstraint = h
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        // Cài đặt có thể vừa đổi trong app: đọc lại mỗi lần bàn phím hiện.
        store.extensionHasFullAccess = hasFullAccess
        composer.clear()
        lastDisplayed = ""
        previousDisplayed = ""
        model.ui = makeUiState()
        composer.mode = model.ui.settings.inputMode
        haptic.prepare()
        refreshContext()
        updateHeight()
    }

    override func traitCollectionDidChange(_ previousTraitCollection: UITraitCollection?) {
        super.traitCollectionDidChange(previousTraitCollection)
        guard model != nil else { return }
        model.ui.landscape = traitCollection.verticalSizeClass == .compact
        model.ui.needsNextKeyboardKey = needsInputModeSwitchKey
        updateHeight()
    }

    override func viewWillLayoutSubviews() {
        super.viewWillLayoutSubviews()
        if model != nil && model.ui.needsNextKeyboardKey != needsInputModeSwitchKey {
            model.ui.needsNextKeyboardKey = needsInputModeSwitchKey
        }
    }

    // MARK: - Ô nhập đổi

    override func textDidChange(_ textInput: UITextInput?) {
        super.textDidChange(textInput)
        scheduleContextCheck()
    }

    override func selectionDidChange(_ textInput: UITextInput?) {
        super.selectionDidChange(textInput)
        scheduleContextCheck()
    }

    /// Chờ một chút cho `documentContextBeforeInput` kịp cập nhật rồi mới kiểm tra.
    private func scheduleContextCheck() {
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) { [weak self] in
            self?.refreshContext()
        }
    }

    /// Người dùng chạm sang chỗ khác (văn bản trước con trỏ không còn kết thúc bằng chữ đang ghép) thì bỏ trạng thái ghép.
    private func refreshContext() {
        guard model != nil else { return }
        if composer.isComposing {
            let before = proxy.documentContextBeforeInput ?? ""
            if !(before.hasSuffix(lastDisplayed) || before.hasSuffix(previousDisplayed)) {
                resetComposition()
            }
        }
        model.ui.enterKind = Self.enterKind(for: proxy.returnKeyType)
        updateAutoShift()
    }

    private static func enterKind(for type: UIReturnKeyType?) -> EnterKind {
        switch type ?? .default {
        case .go, .join, .route: return .go
        case .search, .google, .yahoo: return .search
        case .send: return .send
        case .next, .continue: return .next
        case .done: return .done
        default: return .newline
        }
    }

    // MARK: - Dựng trạng thái

    private func makeUiState() -> KeyboardUiState {
        let settings = store.load()
        var ui = KeyboardUiState(theme: settings.theme, settings: settings)
        ui.landscape = traitCollection.verticalSizeClass == .compact
        ui.needsNextKeyboardKey = needsInputModeSwitchKey
        ui.recentEmojis = emojiStore.load()
        ui.clipboard = loadClipboard(settings).items
        return ui
    }

    private func loadClipboard(_ settings: KeyboardSettings) -> ClipboardHistory {
        let h = clipStore.load().expired(now: nowMillis(), retentionMillis: settings.clipboardRetention.millis)
        clipStore.save(h)
        return h
    }

    private func updateHeight() {
        guard model != nil else { return }
        heightConstraint?.constant = model.ui.totalHeight
    }

    // MARK: - Phản hồi (rung, tiếng click)

    private func feedback() {
        let s = model.ui.settings
        // Rung cần Full Access; tiếng click theo công tắc "Keyboard Clicks" của hệ thống.
        if s.vibrateOn && hasFullAccess { haptic.impactOccurred() }
        if s.soundOn { UIDevice.current.playInputClick() }
    }

    // MARK: - Xử lý hành động

    private func handle(_ action: KeyAction) {
        switch action {
        case .char, .space, .enter, .backspace, .deleteWord: suppressAutoShift = false
        default: break
        }
        switch action {
        case .char(let c): typeChar(c)
        case .shift: tapShift()
        case .backspace: backspace()
        case .deleteWord: deleteWord()
        case .space: space()
        case .enter:
            resetComposition()
            proxy.insertText("\n")
        case .goPage(let page):
            resetComposition()
            model.ui.keyboardState = model.ui.keyboardState.withPage(page)
        case .toggleLanguage:
            resetComposition()
            if let next = model.ui.settings.toggledLanguage() {
                apply(next)
            } else {
                advanceToNextInputMode()
            }
        case .moveCursor(let delta):
            resetComposition()
            proxy.adjustTextPosition(byCharacterOffset: delta)
        case .commitText(let text):
            resetComposition()
            proxy.insertText(text)
            if model.ui.panel == .emoji { model.ui.recentEmojis = emojiStore.push(text) }
        case .openPanel(let panel):
            resetComposition()
            if panel == .clipboard {
                model.ui.clipboard = loadClipboard(model.ui.settings).items
                model.ui.notice = nil
            }
            model.ui.panel = panel
        case .closePanel:
            model.ui.panel = nil
        case .edit(let command):
            resetComposition()
            edit(command)
        case .clip(let op, let text):
            clip(op, text)
        case .changeSettings(let transform):
            resetComposition()
            apply(store.update(transform))
        }
        updateHeight()
        scheduleAutoShift()
    }

    /// Áp bản cài đặt mới (đã lưu) lên giao diện.
    private func apply(_ settings: KeyboardSettings) {
        store.save(settings)
        model.ui.settings = settings
        model.ui.theme = settings.theme
        composer.mode = settings.inputMode
        if settings.inputMode == .english { resetComposition() }
    }

    // MARK: - Gõ chữ

    /// Có ghép chữ Việt trong ô nhập này không (không ghép ở ô mật khẩu, email, URL, số...).
    private var composingAllowed: Bool {
        if model.ui.settings.inputMode == .english { return false }
        if proxy.isSecureTextEntry == true { return false }
        switch proxy.keyboardType ?? .default {
        case .emailAddress, .URL, .numberPad, .decimalPad, .phonePad, .namePhonePad, .asciiCapableNumberPad:
            return false
        default:
            return true
        }
    }

    private func typeChar(_ c: Character) {
        if composingAllowed && composer.accepts(c) {
            let old = composer.display
            composer.append(c)
            syncDisplay(from: old)
        } else {
            resetComposition()
            proxy.insertText(String(c))
        }
        if c.isLetter { model.ui.keyboardState = model.ui.keyboardState.afterLetter() }
    }

    private func backspace() {
        if composer.isComposing {
            let old = composer.display
            composer.backspace()
            syncDisplay(from: old)
        } else {
            proxy.deleteBackward()
        }
    }

    private func deleteWord() {
        resetComposition()
        let count = wordDeleteLength(proxy.documentContextBeforeInput ?? "")
        for _ in 0..<max(count, 1) { proxy.deleteBackward() }
    }

    private func space() {
        let wasComposing = composer.isComposing
        resetComposition()
        if model.ui.settings.doubleSpacePeriod, !wasComposing,
           let before = proxy.documentContextBeforeInput, shouldReplaceDoubleSpace(before) {
            proxy.deleteBackward()
            proxy.insertText(". ")
            return
        }
        proxy.insertText(" ")
    }

    private func tapShift() {
        let now = Int(ProcessInfo.processInfo.systemUptime * 1000)
        model.ui.keyboardState = model.ui.keyboardState.tappingShift(now: now)
        autoShifted = false
        suppressAutoShift = model.ui.keyboardState.shift == .off
    }

    /// Đưa chữ trong ô nhập từ [old] sang `composer.display`: xoá phần khác nhau rồi chèn phần mới.
    private func syncDisplay(from old: String) {
        let new = composer.display
        let o = Array(old)
        let n = Array(new)
        var common = 0
        while common < o.count && common < n.count && o[common] == n[common] { common += 1 }
        for _ in 0..<(o.count - common) { proxy.deleteBackward() }
        if n.count > common { proxy.insertText(String(n[common...])) }
        previousDisplayed = old
        lastDisplayed = new
    }

    /// Kết thúc từ đang ghép (chữ đã nằm sẵn trong ô nhập).
    private func resetComposition() {
        composer.clear()
        lastDisplayed = ""
        previousDisplayed = ""
    }

    // MARK: - Sửa văn bản

    private func edit(_ command: EditCommand) {
        switch command {
        case .left: proxy.adjustTextPosition(byCharacterOffset: -1)
        case .right: proxy.adjustTextPosition(byCharacterOffset: 1)
        case .home:
            let before = proxy.documentContextBeforeInput ?? ""
            let line = before.split(separator: "\n", omittingEmptySubsequences: false).last ?? ""
            proxy.adjustTextPosition(byCharacterOffset: -line.count)
        case .end:
            let after = proxy.documentContextAfterInput ?? ""
            let line = after.split(separator: "\n", omittingEmptySubsequences: false).first ?? ""
            proxy.adjustTextPosition(byCharacterOffset: line.count)
        case .paste:
            // Đọc clipboard cần Full Access; từ iOS 16 hệ thống còn hỏi "Cho phép dán".
            if hasFullAccess, let text = UIPasteboard.general.string { proxy.insertText(text) }
        case .backspace:
            proxy.deleteBackward()
        }
    }

    // MARK: - Bảng tạm

    private func clip(_ op: ClipOp, _ text: String) {
        let settings = model.ui.settings
        var history = loadClipboard(settings)
        var notice: String? = nil
        switch op {
        case .pin: history = history.pinned(text)
        case .unpin: history = history.unpinned(text, now: nowMillis())
        case .delete: history = history.removed(text)
        case .clear: history = history.cleared()
        case .saveCurrent:
            if !hasFullAccess {
                notice = "Cần bật \"Cho phép truy cập đầy đủ\" cho bàn phím trong Cài đặt iOS."
            } else if let s = UIPasteboard.general.string, !s.isEmpty {
                history = history.added(s, now: nowMillis())
            } else {
                notice = "Clipboard đang trống."
            }
        }
        clipStore.save(history)
        model.ui.clipboard = history.items
        model.ui.notice = notice
    }

    // MARK: - Tự viết hoa

    private func scheduleAutoShift() {
        DispatchQueue.main.async { [weak self] in self?.updateAutoShift() }
    }

    private func updateAutoShift() {
        guard model != nil else { return }
        let state = model.ui.keyboardState
        guard state.page == .letters, state.shift != .caps, !suppressAutoShift else { return }
        let want = wantsAutoCapital()
        if want && state.shift == .off {
            var s = state
            s.shift = .once
            s.lastShiftTapAt = nil
            model.ui.keyboardState = s
            autoShifted = true
        } else if !want && state.shift == .once && autoShifted {
            var s = state
            s.shift = .off
            model.ui.keyboardState = s
            autoShifted = false
        }
    }

    private func wantsAutoCapital() -> Bool {
        guard model.ui.settings.autoCapitalize else { return false }
        let before = proxy.documentContextBeforeInput ?? ""
        switch proxy.autocapitalizationType ?? .sentences {
        case .none: return false
        case .allCharacters: return true
        case .words: return before.isEmpty || (before.last?.isWhitespace ?? false)
        case .sentences: return shouldAutoCapitalize(before)
        @unknown default: return false
        }
    }
}
