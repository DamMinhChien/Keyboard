import XCTest

final class TextRulesTests: XCTestCase {
    func testAutoCapitalize() {
        XCTAssertTrue(shouldAutoCapitalize(""))
        XCTAssertTrue(shouldAutoCapitalize("Xin chào. "))
        XCTAssertFalse(shouldAutoCapitalize("Xin chào."))
        XCTAssertFalse(shouldAutoCapitalize("xin chào"))
        XCTAssertTrue(shouldAutoCapitalize("Gì? "))
        XCTAssertTrue(shouldAutoCapitalize("a\n"))
        XCTAssertFalse(shouldAutoCapitalize("xin "))
    }

    func testDoubleSpace() {
        XCTAssertTrue(shouldReplaceDoubleSpace("xin "))
        XCTAssertTrue(shouldReplaceDoubleSpace("a1 "))
        XCTAssertFalse(shouldReplaceDoubleSpace("xin. "))
        XCTAssertFalse(shouldReplaceDoubleSpace(""))
        XCTAssertFalse(shouldReplaceDoubleSpace(" "))
        XCTAssertFalse(shouldReplaceDoubleSpace("xin  "))
        XCTAssertFalse(shouldReplaceDoubleSpace("xin"))
    }

    func testWordDeleteLength() {
        XCTAssertEqual(wordDeleteLength(""), 0)
        XCTAssertEqual(wordDeleteLength("xin chào"), 4)
        XCTAssertEqual(wordDeleteLength("xin chào  "), 6)
        XCTAssertEqual(wordDeleteLength("xin"), 3)
        XCTAssertEqual(wordDeleteLength("  "), 2)
    }

    func testBackspaceRepeat() {
        XCTAssertEqual(BackspaceRepeat.delay(forRepeat: 0), 0.4)
        XCTAssertEqual(BackspaceRepeat.delay(forRepeat: 1), 0.05)
        XCTAssertEqual(BackspaceRepeat.unit(forRepeat: 9), .char)
        XCTAssertEqual(BackspaceRepeat.unit(forRepeat: 10), .word)
    }
}

final class KeyboardStateTests: XCTestCase {
    func testFirstTapIsOnce() { XCTAssertEqual(KeyboardState().tappingShift(now: 1000).shift, .once) }

    func testSecondTapWithin350IsCaps() {
        XCTAssertEqual(KeyboardState().tappingShift(now: 1000).tappingShift(now: 1300).shift, .caps)
    }

    func testSecondTapAfter350IsOff() {
        XCTAssertEqual(KeyboardState().tappingShift(now: 1000).tappingShift(now: 1400).shift, .off)
    }

    func testTapWhenCapsTurnsOff() {
        let caps = KeyboardState().tappingShift(now: 1000).tappingShift(now: 1200)
        XCTAssertEqual(caps.tappingShift(now: 5000).shift, .off)
    }

    func testTapRightAfterCapsOffGivesOnceNotCaps() {
        let caps = KeyboardState().tappingShift(now: 1000).tappingShift(now: 1200)
        let off = caps.tappingShift(now: 1300)
        XCTAssertEqual(off.shift, .off)
        XCTAssertEqual(off.tappingShift(now: 1400).shift, .once)
    }

    func testAfterLetter() {
        var s = KeyboardState(); s.shift = .once
        XCTAssertEqual(s.afterLetter().shift, .off)
        s.shift = .caps
        XCTAssertEqual(s.afterLetter().shift, .caps)
    }

    func testWithPageKeepsShift() {
        var s = KeyboardState(); s.shift = .caps
        let t = s.withPage(.symbols1)
        XCTAssertEqual(t.page, .symbols1)
        XCTAssertEqual(t.shift, .caps)
    }
}

final class LayoutsTests: XCTestCase {
    private func chars(_ row: [Key]) -> String {
        String(row.compactMap { key -> Character? in
            if case .letter(let c, _) = key { return c }
            return nil
        })
    }

    private func hints(_ row: [Key]) -> String {
        String(row.compactMap { key -> Character? in
            if case .letter(_, let h) = key { return h }
            return nil
        })
    }

    func testEveryLayoutHasFourRowsAndAllLettersOnce() {
        for type in KeyboardLayoutType.allCases {
            let rows = Layouts.letters(type)
            XCTAssertEqual(rows.count, 4, "\(type)")
            let letters = rows.prefix(3).map(chars).joined().filter { $0 >= "a" && $0 <= "z" }
            XCTAssertEqual(letters.count, 26, "\(type)")
            XCTAssertEqual(Set(letters).count, 26, "\(type)")
            XCTAssertEqual(rows[2].first, .shift)
            XCTAssertEqual(rows[2].last, .backspace)
            XCTAssertEqual(hints(rows[0]), "1234567890")
        }
    }

    func testBottomRow() {
        let plain: [Key] = [.symbols, .comma, .language, .space, .period, .enter]
        let withGlobe: [Key] = [.symbols, .nextKeyboard, .comma, .language, .space, .period, .enter]
        XCTAssertEqual(Layouts.letters(.qwerty)[3], plain)
        XCTAssertEqual(Layouts.letters(.dvorak, nextKeyboard: true)[3], withGlobe)
    }

    func testQwertyRows() {
        let rows = Layouts.letters(.qwerty)
        XCTAssertEqual(chars(rows[0]), "qwertyuiop")
        XCTAssertEqual(chars(rows[1]), "asdfghjkl")
        XCTAssertEqual(chars(rows[2]), "zxcvbnm")
        XCTAssertEqual(hints(rows[1]), "@#$%&-+()")
        XCTAssertEqual(hints(rows[2]), "*\"':;!?")
    }

    func testAzertyAndDvorakRows() {
        XCTAssertEqual(chars(Layouts.letters(.azerty)[0]), "azertyuiop")
        XCTAssertEqual(chars(Layouts.letters(.azerty)[1]), "qsdfghjklm")
        XCTAssertEqual(chars(Layouts.letters(.azerty)[2]), "wxcvbn'")
        XCTAssertEqual(chars(Layouts.letters(.dvorak)[0]), "',.pyfgcrl")
        XCTAssertEqual(chars(Layouts.letters(.dvorak)[1]), "aoeuidhtns")
        XCTAssertEqual(chars(Layouts.letters(.dvorak)[2]), "qjkxbmwvz")
    }

    func testNumberRow() { XCTAssertEqual(chars(Layouts.numberRow), "1234567890") }

    func testSymbolPages() {
        let p1 = Layouts.symbols(.symbols1, numberRowShown: true)
        XCTAssertEqual(chars(p1[0]), "~`|•√π÷×¶∆")
        XCTAssertEqual(chars(p1[1]), "@#₫%&-+()")
        XCTAssertEqual(p1[3].first, .letters)
        XCTAssertEqual(chars(Layouts.symbols(.symbols1, numberRowShown: false)[0]), "1234567890")
        let p2 = Layouts.symbols(.symbols2, numberRowShown: true)
        XCTAssertEqual(chars(p2[0]), "£€¥¢^°={}\\")
        XCTAssertEqual(chars(p2[2]), "¿¡«»‰…¬")
        // Số hàng không đổi dù bật/tắt hàng số.
        XCTAssertEqual(Layouts.symbols(.symbols2, numberRowShown: false).count, 4)
    }
}

final class SettingsTests: XCTestCase {
    func testDefaultsRoundTripThroughJson() throws {
        let s = KeyboardSettings()
        let data = try JSONEncoder().encode(s)
        XCTAssertEqual(try JSONDecoder().decode(KeyboardSettings.self, from: data), s)
    }

    func testMissingAndWrongTypeFallBackToDefault() throws {
        let json = #"{"showNumberRow": "yes", "layout": "BOGUS", "keyboardHeightPercent": 999, "themeId": "frost_ice"}"#
        let s = try JSONDecoder().decode(KeyboardSettings.self, from: Data(json.utf8))
        XCTAssertTrue(s.showNumberRow)
        XCTAssertEqual(s.layout, .qwerty)
        XCTAssertEqual(s.keyboardHeightPercent, maxKeyboardHeightPercent)
        XCTAssertEqual(s.themeId, "frost_ice")
    }

    func testVniKeptWhenModeIsVni() throws {
        let s = try JSONDecoder().decode(KeyboardSettings.self, from: Data(#"{"inputMode": "VNI"}"#.utf8))
        XCTAssertEqual(s.vietnameseMethod, .vni)
    }

    func testBothLanguagesOffForcesVietnamese() throws {
        let json = #"{"vietnameseEnabled": false, "englishEnabled": false}"#
        let s = try JSONDecoder().decode(KeyboardSettings.self, from: Data(json.utf8))
        XCTAssertTrue(s.vietnameseEnabled)
    }

    func testToggleLanguage() {
        var s = KeyboardSettings()
        s.vietnameseMethod = .vni; s.inputMode = .vni
        let en = s.toggledLanguage()
        XCTAssertEqual(en?.inputMode, .english)
        XCTAssertEqual(en?.toggledLanguage()?.inputMode, .vni)
        XCTAssertNil(s.withLanguagesEnabled(vietnamese: true, english: false).toggledLanguage())
    }

    func testDisablingCurrentLanguageSwitchesToOther() {
        let s = KeyboardSettings().withLanguagesEnabled(vietnamese: false, english: true)
        XCTAssertEqual(s.inputMode, .english)
        XCTAssertEqual(KeyboardSettings().withLanguagesEnabled(vietnamese: false, english: false), KeyboardSettings())
    }

    func testWithVietnameseMethod() {
        XCTAssertEqual(KeyboardSettings().withVietnameseMethod(.vni).inputMode, .vni)
        var en = KeyboardSettings(); en.inputMode = .english
        let changed = en.withVietnameseMethod(.vni)
        XCTAssertEqual(changed.inputMode, .english)
        XCTAssertEqual(changed.vietnameseMethod, .vni)
        XCTAssertEqual(KeyboardSettings().withVietnameseMethod(.english), KeyboardSettings())
    }

    func testStoreRoundTrip() throws {
        let defaults = try XCTUnwrap(UserDefaults(suiteName: "keyboard.tests.\(UUID().uuidString)"))
        let store = SettingsStore(defaults: defaults)
        XCTAssertEqual(store.load(), KeyboardSettings())
        let next = store.update { var s = $0; s.themeId = "basic_pink"; s.keyboardHeightPercent = 20; return s }
        XCTAssertEqual(next.keyboardHeightPercent, minKeyboardHeightPercent)
        XCTAssertEqual(store.load().themeId, "basic_pink")
    }
}

final class ThemesTests: XCTestCase {
    func testThemeIdsUniqueAndLookup() {
        XCTAssertEqual(Set(Themes.all.map(\.id)).count, Themes.all.count)
        XCTAssertEqual(Themes.all.count, 14)
        XCTAssertEqual(Themes.byId("frost_ice").name, "Frost Ice")
        XCTAssertEqual(Themes.byId("khong-co"), Themes.defaultTheme)
    }

    func testEveryCategoryHasThemes() {
        for c in ThemeCategory.allCases { XCTAssertFalse(Themes.inCategory(c).isEmpty, "\(c)") }
        XCTAssertEqual(Themes.inCategory(.hot).count, Themes.all.count)
    }
}

final class MetricsTests: XCTestCase {
    func testKeyHeight() {
        XCTAssertEqual(KeyboardMetrics.keyHeight(heightPercent: 100, landscape: false), 52, accuracy: 0.001)
        XCTAssertEqual(KeyboardMetrics.keyHeight(heightPercent: 100, landscape: true), 52 * 0.72, accuracy: 0.001)
        XCTAssertEqual(KeyboardMetrics.bodyRowCount(numberRowShown: true), 5)
        XCTAssertEqual(KeyboardMetrics.nextHeightPercent(100), 110)
        XCTAssertEqual(KeyboardMetrics.nextHeightPercent(120), 80)
    }

    func testOneHandedCycle() {
        XCTAssertEqual(OneHandedMode.off.next, .right)
        XCTAssertEqual(OneHandedMode.right.next, .left)
        XCTAssertEqual(OneHandedMode.left.next, .off)
        XCTAssertEqual(OneHandedMode.left.swapped, .right)
        XCTAssertEqual(OneHandedMode.off.swapped, .off)
    }
}

final class ClipboardAndEmojiTests: XCTestCase {
    func testAddMovesToFrontAndDedups() {
        var h = ClipboardHistory()
        h = h.added("a", now: 1).added("b", now: 2).added("a", now: 3)
        XCTAssertEqual(h.items.map(\.text), ["a", "b"])
    }

    func testBlankIgnoredAndLongCut() {
        var h = ClipboardHistory(maxLength: 5)
        h = h.added("   ", now: 1).added("abcdefgh", now: 2)
        XCTAssertEqual(h.items.map(\.text), ["abcde"])
    }

    func testPinnedStayFirstAndSurviveClear() {
        var h = ClipboardHistory()
        h = h.added("a", now: 1).added("b", now: 2).pinned("a")
        XCTAssertEqual(h.items.map(\.text), ["a", "b"])
        h = h.added("c", now: 3)
        XCTAssertEqual(h.items.map(\.text), ["a", "c", "b"])
        XCTAssertEqual(h.cleared().items.map(\.text), ["a"])
    }

    func testMaxUnpinnedKeepsNewest() {
        var h = ClipboardHistory(maxUnpinned: 2)
        h = h.added("a", now: 1).added("b", now: 2).added("c", now: 3)
        XCTAssertEqual(h.items.map(\.text), ["c", "b"])
    }

    func testExpiryKeepsPinned() {
        var h = ClipboardHistory()
        h = h.added("old", now: 0).added("pin", now: 0).pinned("pin").added("new", now: 9_000)
        let e = h.expired(now: 10_000, retentionMillis: 5_000)
        XCTAssertEqual(e.items.map(\.text), ["pin", "new"])
    }

    func testUnpinRestartsClock() {
        let h = ClipboardHistory().added("a", now: 0).pinned("a").unpinned("a", now: 100)
        XCTAssertEqual(h.items.first?.createdAt, 100)
        XCTAssertEqual(h.items.first?.pinned, false)
    }

    func testPushRecent() {
        XCTAssertEqual(pushRecent(["a", "b"], "b"), ["b", "a"])
        XCTAssertEqual(pushRecent(["a", "b", "c"], "d", max: 3), ["d", "a", "b"])
    }

    func testEmojiDataHasNoEmptyCategory() {
        for c in EmojiCategory.allCases where c != .recent {
            XCTAssertFalse(EmojiData.emojis(in: c).isEmpty, "\(c)")
        }
    }
}
