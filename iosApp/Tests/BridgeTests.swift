import XCTest

// Kiểm tra lớp cầu nối Swift <-> Kotlin. Logic (Telex/VNI, bố cục, cài đặt...) đã có 284 test ở module core/;
// ở đây chỉ kiểm việc chuyển kiểu qua Kotlin/Native chạy đúng.
final class BridgeTests: XCTestCase {
    func testTelexThroughComposer() {
        let c = ComposerAdapter(mode: .telex)
        for ch in "Vieetj" { c.append(ch) }
        XCTAssertEqual(c.display, "Việt")
        XCTAssertTrue(c.isComposing)
        XCTAssertEqual(c.take(), "Việt")
        XCTAssertFalse(c.isComposing)
    }

    func testVniThroughComposer() {
        let c = ComposerAdapter(mode: .vni)
        for ch in "Vie6t5" { c.append(ch) }
        XCTAssertEqual(c.display, "Việt")
    }

    func testComposerRejectsDigitsInTelex() {
        let c = ComposerAdapter(mode: .telex)
        XCTAssertFalse(c.accepts("1"))
        XCTAssertTrue(c.accepts("a"))
    }

    func testSettingsDefaultsAndRoundTrip() {
        var s = KeyboardSettings()
        XCTAssertEqual(s.inputMode, .telex)
        XCTAssertEqual(s.keyboardHeightPercent, 100)
        s.keyboardHeightPercent = 110
        s.layout = .dvorak
        s.soundOn = true
        let back = KeyboardSettings(core: s.core)
        XCTAssertEqual(back.keyboardHeightPercent, 110)
        XCTAssertEqual(back.layout, .dvorak)
        XCTAssertTrue(back.soundOn)
    }

    func testSettingsStoreSurvivesPropertyList() {
        let defaults = UserDefaults(suiteName: "BridgeTests-\(UUID().uuidString)")!
        let store = SettingsStore(defaults: defaults)
        var s = KeyboardSettings()
        s.keyboardHeightPercent = 90
        s.vietnameseMethod = .vni
        s.inputMode = .vni
        store.save(s)
        let loaded = store.load()
        XCTAssertEqual(loaded.keyboardHeightPercent, 90)
        XCTAssertEqual(loaded.inputMode, .vni)
    }

    func testBothLanguagesCannotBeDisabled() {
        let s = KeyboardSettings().withLanguagesEnabled(vietnamese: false, english: false)
        XCTAssertTrue(s.vietnameseEnabled || s.englishEnabled)
    }

    func testToggleLanguage() {
        let s = KeyboardSettings()
        XCTAssertEqual(s.toggledLanguage()?.inputMode, .english)
    }

    func testQuickTileLabelsReflectCurrentSettings() {
        var settings = KeyboardSettings()
        settings.layout = .azerty
        settings.inputMode = .english
        settings.oneHandedMode = .right
        settings.keyboardHeightPercent = 110

        XCTAssertEqual(QuickTileLabels.label(for: "THEME", settings: settings), "Chủ đề")
        XCTAssertEqual(QuickTileLabels.label(for: "LAYOUT", settings: settings), "Bố cục: AZERTY")
        XCTAssertEqual(QuickTileLabels.label(for: "LANGUAGE", settings: settings), "Ngôn ngữ: English")
        XCTAssertEqual(QuickTileLabels.label(for: "ONE_HANDED", settings: settings), "Một tay: Phải")
        XCTAssertEqual(QuickTileLabels.label(for: "HEIGHT", settings: settings), "Chiều cao: 110%")
        XCTAssertNil(QuickTileLabels.label(for: "MORE", settings: settings))
    }

    func testLayoutsLetterRowsAndGlobe() {
        let rows = Layouts.letters(.qwerty, nextKeyboard: true)
        XCTAssertEqual(rows.count, 4)
        XCTAssertEqual(rows[0].first, .letter("q", hint: "1"))
        XCTAssertEqual(rows[3][0], .symbols)
        XCTAssertEqual(rows[3][1], .nextKeyboard)
        XCTAssertFalse(Layouts.letters(.qwerty)[3].contains(.nextKeyboard))
    }

    func testShiftDoubleTapBecomesCaps() {
        let s = KeyboardState().tappingShift(now: 1000).tappingShift(now: 1200)
        XCTAssertEqual(s.shift, .caps)
        XCTAssertEqual(KeyboardState().tappingShift(now: 1000).tappingShift(now: 2000).shift, .off)
    }

    func testThemes() {
        XCTAssertEqual(Themes.all.count, 14)
        XCTAssertEqual(Themes.byId("khong-co").id, Themes.defaultTheme.id)
        XCTAssertFalse(Themes.inCategory(.hot).isEmpty)
    }

    func testClipboardPinAndExpire() {
        var h = ClipboardHistory().added("a", now: 0).added("b", now: 10)
        h = h.pinned("a")
        XCTAssertEqual(h.items.first?.text, "a")
        let e = h.expired(now: 1_000_000, retentionMillis: 1000)
        XCTAssertEqual(e.items.map { $0.text }, ["a"])
        XCTAssertEqual(ClipboardHistory(encoded: e.encoded).items.map { $0.text }, ["a"])
    }

    func testTextRules() {
        XCTAssertTrue(shouldAutoCapitalize(""))
        XCTAssertTrue(shouldAutoCapitalize("Xin chào. "))
        XCTAssertFalse(shouldAutoCapitalize("xin "))
        XCTAssertTrue(shouldReplaceDoubleSpace("xin "))
        XCTAssertEqual(wordDeleteLength("xin chào"), 4)
    }
}
