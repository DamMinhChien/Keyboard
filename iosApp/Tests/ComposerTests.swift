import XCTest

final class ComposerTests: XCTestCase {
    private func type(_ mode: InputMode, _ text: String) -> Composer {
        let c = Composer(mode: mode)
        for ch in text { c.append(ch) }
        return c
    }

    func testTelexCas() { XCTAssertEqual(type(.telex, "cas").display, "cá") }
    func testTelexDidCapital() { XCTAssertEqual(type(.telex, "Did").display, "Đi") }

    func testBackspaceOfCaAcuteLeavesC() {
        let c = type(.telex, "cas")
        XCTAssertTrue(c.backspace())
        XCTAssertEqual(c.display, "c")
    }

    func testBackspaceOfCaanLeavesCircumflexCa() {
        let c = type(.telex, "caan")
        XCTAssertTrue(c.backspace())
        XCTAssertEqual(c.display, "câ")
    }

    func testBackspaceOfToansKeepsAcute() {
        let c = type(.telex, "toans")
        XCTAssertTrue(c.backspace())
        XCTAssertEqual(c.display, "toá")
    }

    func testBackspaceOfVietejKeepsMarks() {
        let c = type(.telex, "vietej")
        XCTAssertTrue(c.backspace())
        XCTAssertEqual(c.display, "việ")
    }

    func testBackspaceOnEmptyReturnsFalse() { XCTAssertFalse(Composer(mode: .telex).backspace()) }

    func testBackspaceUntilEmptyEndsComposing() {
        let c = type(.telex, "ba")
        c.backspace(); c.backspace()
        XCTAssertFalse(c.isComposing)
        XCTAssertEqual(c.display, "")
    }

    func testEnglishAcceptsLettersAndInnerApostrophe() {
        let c = Composer(mode: .english)
        XCTAssertTrue(c.accepts("a"))
        XCTAssertFalse(c.accepts("1"))
        XCTAssertFalse(c.accepts("'"), "chưa có chữ thì dấu nháy là dấu câu")
        for ch in "don" { c.append(ch) }
        XCTAssertTrue(c.accepts("'"))
        c.append("'"); c.append("t")
        XCTAssertEqual(c.display, "don't")
    }

    func testSetTextReplacesWord() {
        let c = type(.english, "helo")
        c.setText("hello")
        XCTAssertEqual(c.display, "hello")
        XCTAssertTrue(c.backspace())
        XCTAssertEqual(c.display, "hell")
    }

    func testTelexAcceptsLettersOnly() {
        let c = Composer(mode: .telex)
        XCTAssertTrue(c.accepts("a"))
        XCTAssertFalse(c.accepts("1"))
        XCTAssertFalse(c.accepts("."))
        XCTAssertFalse(c.accepts(" "))
    }

    func testVniDigits() {
        XCTAssertFalse(Composer(mode: .vni).accepts("1"))
        XCTAssertTrue(type(.vni, "a").accepts("1"))
        XCTAssertEqual(type(.vni, "a1").display, "á")
    }

    func testTakeReturnsDisplayAndClears() {
        let c = type(.telex, "cas")
        XCTAssertEqual(c.take(), "cá")
        XCTAssertFalse(c.isComposing)
    }

    func testNonVietnameseWordsAreKept() {
        XCTAssertEqual(type(.telex, "chew").display, "chew")
        XCTAssertEqual(type(.telex, "cfrs").display, "cfrs")
    }

    func testNeverEmptyForNonEmptyRaw() {
        let alphabet = Array("abcdefghijklmnopqrstuvwxyz0123456789")
        for mode in [InputMode.telex, .vni] {
            for a in alphabet { for b in alphabet { for x in alphabet {
                let c = Composer(mode: mode)
                for ch in [a, b, x] where c.accepts(ch) { c.append(ch) }
                if c.isComposing { XCTAssertFalse(c.display.isEmpty, "rỗng cho <\(a)\(b)\(x)> \(mode)") }
            } } }
        }
    }
}
