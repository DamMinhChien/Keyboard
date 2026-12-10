import XCTest

/// Port của VietImeTest.kt. Hai file CSV lấy thẳng từ shared/src/androidUnitTest/resources
/// (project.yml nạp chúng làm resource của bundle test).
final class VietImeTests: XCTestCase {
    private func readCsv(_ name: String) throws -> [(String, String)] {
        let bundle = Bundle(for: VietImeTests.self)
        let url = try XCTUnwrap(bundle.url(forResource: name, withExtension: "csv"), "Thiếu \(name).csv trong bundle test")
        let text = try String(contentsOf: url, encoding: .utf8)
        var rows: [(String, String)] = []
        for line in text.components(separatedBy: .newlines) {
            let trimmedStart = line.drop(while: { $0 == " " || $0 == "\t" })
            if trimmedStart.isEmpty || trimmedStart.hasPrefix("#") { continue }
            guard let comma = line.firstIndex(of: ",") else { continue }
            let input = line[..<comma].trimmingCharacters(in: .whitespaces)
            let expected = line[line.index(after: comma)...].trimmingCharacters(in: .whitespaces)
            rows.append((input, expected))
        }
        return rows
    }

    private func check(_ rows: [(String, String)], _ f: (String) -> String, file: StaticString = #filePath, line: UInt = #line) {
        var failures: [String] = []
        for (input, expected) in rows {
            let out = f(input)
            if out != expected { failures.append("<\(input)> mong \(expected), ra \(out)") }
        }
        XCTAssertTrue(
            failures.isEmpty,
            "\(failures.count)/\(rows.count) ca sai, 20 ca đầu:\n" + failures.prefix(20).joined(separator: "\n"),
            file: file, line: line
        )
    }

    func testTelexAllSyllables() throws {
        let rows = try readCsv("telex_all_syllables")
        XCTAssertGreaterThan(rows.count, 20000)
        check(rows, Telex.telexToVietnamese)
    }

    func testVniAllSyllables() throws {
        let rows = try readCsv("VNI_all_syllables")
        XCTAssertGreaterThan(rows.count, 20000)
        check(rows, VNI.vniToVietnamese)
    }

    func testTelexInitial() {
        check([("ddi", "đi"), ("did", "đi"), ("Did", "Đi"), ("daxd", "đã"), ("dadx", "đã"),
               ("dadng", "đang"), ("dandg", "đang")], Telex.telexToVietnamese)
    }

    func testTelexMonophthong() {
        check([("ba", "ba"), ("cas", "cá"), ("khawn", "khăn"), ("mawnj", "mặn"), ("caan", "cân"),
               ("maatj", "mật")], Telex.telexToVietnamese)
    }

    func testTelexTones() {
        check([("gija", "gịa"), ("giaj", "giạ"), ("gyaj", "gỵa"), ("uonwx", "ưỡn"), ("vietej", "việt")],
              Telex.telexToVietnamese)
    }

    func testVniBasics() {
        check([("a1", "á"), ("viet65", "việt"), ("d9i", "đi"), ("gi5a", "gịa"), ("2n", "n")], VNI.vniToVietnamese)
    }

    /// Bản Kotlin có test này: không bao giờ ném lỗi và không cho ra chuỗi rỗng. Ở Swift lỗi là crash nên càng cần.
    func testNeverCrashesOnArbitraryAscii() {
        let alphabet = Array("abcdefghijklmnopqrstuvwxyz0123456789 .,")
        func run(_ s: String) {
            XCTAssertFalse(Telex.telexToVietnamese(s).isEmpty, "Telex rỗng cho <\(s)>")
            XCTAssertFalse(VNI.vniToVietnamese(s).isEmpty, "VNI rỗng cho <\(s)>")
        }
        for a in alphabet {
            run(String(a))
            for b in alphabet {
                run(String([a, b]))
                for c in alphabet { run(String([a, b, c])) }
            }
        }
    }
}
