# Tài liệu Kinh nghiệm CI/CD & Swift Bridge (iOS KMP)

> [!NOTE]
> Tài liệu ghi chép lại toàn bộ các vấn đề thực tế nảy sinh khi thiết lập luồng CI/CD đóng gói `.ipa` cho iOS ứng dụng Kotlin Multiplatform (KMP) trên GitHub Actions và cách giải quyết triệt để.

---

## 1. Quyền thực thi Script trên CI (`Permission Denied`)

* **Triệu chứng:** Bước Xcode Build Phase chạy `$SRCROOT/scripts/build-core.sh` bị báo lỗi `Permission denied` trên runner macOS.
* **Nguyên nhân:** File script tạo trên môi trường Windows mặc định không được Git gắn quyền thực thi (`+x`).
* **Cách khắc phục:**
  1. Gán quyền thực thi trực tiếp vào Git index:
     ```bash
     git update-index --chmod=+x iosApp/scripts/build-core.sh
     ```
  2. Đảm bảo workflow `.github/workflows/ios-ci.yml` có bước cấp quyền trước khi build:
     ```yaml
     - name: Make scripts executable
       run: chmod +x iosApp/scripts/build-core.sh
     ```

---

## 2. Build Unsigned iOS App trên CI Runner (Lỗi Exit Code 65)

* **Triệu chứng:** Lệnh `xcodebuild test` hoặc `xcodebuild archive` thất bại ngay lập tức với `Process completed with exit code 65`.
* **Nguyên nhân:** Xcode mặc định yêu cầu tài khoản Apple Developer Team (Code Signing Certificate). Máy chủ CI của GitHub không chứa chứng chỉ cá nhân này.
* **Cách khắc phục:**
  1. Bổ sung các cờ vô hiệu hoá chữ ký số khi gọi `xcodebuild`:
     ```bash
     CODE_SIGN_IDENTITY="" CODE_SIGNING_REQUIRED=NO CODE_SIGNING_ALLOWED=NO
     ```
  2. Tách bạch bước biên dịch và bước chạy test để cô lập lỗi:
     ```bash
     # Bước 1: Build bundle cho testing
     xcodebuild build-for-testing -project iosApp/Keyboard.xcodeproj -scheme Keyboard -destination "id=$DEVICE_ID" CODE_SIGN_IDENTITY="" CODE_SIGNING_REQUIRED=NO CODE_SIGNING_ALLOWED=NO

     # Bước 2: Chạy test trên Simulator đã build xong
     xcodebuild test-without-building -project iosApp/Keyboard.xcodeproj -scheme Keyboard -destination "id=$DEVICE_ID"
     ```

---

## 3. Lệch kiểu dữ liệu Swift & Kotlin/Native Objective-C Header

### A. Lỗi thiếu Symbol Base `_OBJC_CLASS_$_KeyboardCoreNumber`
* **Triệu chứng:** Linker báo lỗi `Undefined symbols for architecture arm64: _OBJC_CLASS_$_KeyboardCoreNumber in Settings.o`.
* **Nguyên nhân:** Trong Swift gọi các lớp wrapper số nội bộ của Kotlin như `KotlinInt(int:)` hay `KotlinBoolean(bool:)`. Khi link tĩnh, lớp cơ sở `KeyboardCoreNumber` không được export làm public symbol.
* **Cách khắc phục:**
  Không dùng các lớp `KotlinInt` / `KotlinBoolean` trong Swift. Dùng kiểu Swift native `Int32` và `Bool` trực tiếp trong từ điển `[String: Any]`. Trình biên dịch Swift/ObjC của Apple sẽ tự động chuyển đổi sang `NSNumber` tương thích 100% với Kotlin `Map<String, Any?>`:
  ```swift
  // ĐÚNG:
  m[key] = intKeys.contains(key) ? n.int32Value : n.boolValue
  ```

### B. Lỗi không tìm thấy Class Helper `LanguageSwitchKt`
* **Triệu chứng:** `error: cannot find 'LanguageSwitchKt' in scope`.
* **Nguyên nhân:** Kotlin/Native khi export top-level extension functions (như `fun KeyboardSettings.toggledLanguage()`) sang ObjC/Swift sẽ tạo ra các phương thức instance trực tiếp trên lớp đó (`core.toggledLanguage()`), chứ không xuất ra class `LanguageSwitchKt`.
* **Cách khắc phục:**
  Gọi phương thức trực tiếp trên biến instance:
  ```swift
  // SAI: LanguageSwitchKt.toggledLanguage(core)
  // ĐÚNG:
  core.toggledLanguage()
  core.spaceLabel()
  ```

### C. Pattern Matching cho Sealed Interface (`Key`)
* **Triệu chứng:** `error: 'Letter' is not a member type of protocol 'KeyboardCore.Key'`.
* **Nguyên nhân:** In KMP, `sealed interface Key` được export sang ObjC làm Protocol (`@protocol KeyboardCoreKey`), còn các phím con (`Letter`, `Shift`, `Backspace`) là các class top-level triển khai protocol đó (`KeyLetter`, `KeyShift`, `KeyBackspace`).
* **Cách khắc phục:** Dùng `switch k` pattern matching theo class top-level:
  ```swift
  switch k {
  case let l as KeyLetter:
      let ch = Character(UnicodeScalar(l.char_) ?? " ")
      ...
  case is KeyShift:
      self = .shift
  case is KeyBackspace:
      self = .backspace
  default:
      self = .space
  }
  ```

---

## 4. Trùng lặp Class Symbol giữa App Host và Test Bundle

* **Triệu chứng:** Lỗi runtime `Class KeyboardCore... is implemented in both Keyboard.app and KeyboardTests.xctest`.
* **Nguyên nhân:** Cấu hình XcodeGen `project.yml` khai báo `KeyboardTests` vừa nạp thư mục `sources: - path: Shared` vừa khai báo `dependencies: - target: Keyboard`. Việc này dẫn đến tất cả class trong `Shared` bị biên dịch 2 lần.
* **Cách khắc phục:**
  Trong `project.yml`, target `KeyboardTests` chỉ khai báo chứa code test (`sources: - path: Tests`) và liên kết với app chủ:
  ```yaml
  KeyboardTests:
    type: bundle.unit-test
    platform: iOS
    sources:
      - path: Tests
    dependencies:
      - target: Keyboard
    settings:
      base:
        PRODUCT_BUNDLE_IDENTIFIER: com.damminhchien.keyboard.Tests
        GENERATE_INFOPLIST_FILE: YES
        BUNDLE_LOADER: "$(TEST_HOST)"
        TEST_HOST: "$(BUILT_PRODUCTS_DIR)/Keyboard.app/Keyboard"
  ```
  Và trong file test `BridgeTests.swift` sử dụng `@testable import Keyboard`.

---

## 5. Giới hạn Kiến trúc khi Archive Simulator (`ARCHS=arm64`)

* **Triệu chứng:** `ld: symbol(s) not found for architecture x86_64 in KeyboardViewController.o` khi chạy lệnh Archive.
* **Nguyên nhân:** Lệnh `xcodebuild archive` cho iOS Simulator mặc định cố build cả 2 kiến trúc `arm64` và `x86_64` (Mac Intel), trong khi lệnh Gradle KMP `:core:linkDebugFrameworkIosSimulatorArm64` chỉ tạo framework cho `arm64` (Apple Silicon Runner).
* **Cách khắc phục:**
  Bổ sung chỉ định kiến trúc `arm64` trong lệnh Archive:
  ```bash
  xcodebuild archive \
    -project iosApp/Keyboard.xcodeproj \
    -scheme Keyboard \
    -archivePath iosApp/build/Keyboard.xcarchive \
    -destination 'generic/platform=iOS Simulator' \
    ARCHS=arm64 \
    ONLY_ACTIVE_ARCH=YES \
    CODE_SIGN_IDENTITY="" \
    CODE_SIGNING_REQUIRED=NO \
    CODE_SIGNING_ALLOWED=NO
  ```

---

## 6. Đồng bộ hóa Assertion Test với Kotlin Core

* **Triệu chứng:** `XCTAssertEqual failed: ("22") is not equal to ("14")` trong `testThemes`.
* **Nguyên nhân:** Bài test Swift cũ kiểm tra cứng `Themes.all.count == 14`, nhưng Kotlin core đã được bổ sung thêm 8 theme mới (tổng là 22).
* **Cách khắc phục:** Cập nhật assertion khớp với danh sách thực tế của Kotlin core (`22`).
