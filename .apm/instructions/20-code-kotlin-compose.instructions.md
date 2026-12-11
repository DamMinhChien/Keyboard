---
description: Quy tắc viết Kotlin + Compose cho Keyboard, khớp với detekt (config/detekt/detekt.yml)
applyTo: "**/*.kt"
---

# Viết Kotlin / Compose

Luật máy kiểm là `./gradlew detekt` (detekt + ktlint + compose-rules). Code mới phải xanh; vi phạm cũ nằm ở `config/detekt/baseline.xml`, không thêm vào đó để lách.

## Cấm / tránh
1. **Hard code số.** Số dùng lại hoặc có nghĩa thì đặt `const val` / `private val` có tên. Không rải `4242`, `300` (ms), `0.35f` trong thân hàm. `MagicNumber` bắt.
2. **Hard code kích thước.** Không viết `16.dp`, `14.sp` trong composable; lấy từ `ui/Dimens.kt`: `Spacing` (padding, khoảng hở), `Corner` (bo góc), `IconSize`, `ControlSize` (vùng chạm, ô biểu tượng), `BorderWidth`, `FontSize`. Cần số mới dùng nhiều nơi thì thêm vào `Dimens.kt`; chỉ riêng một màn thì đặt `private val` có tên ở cuối file (`MagicNumber` bắt số trần, cả `.dp`/`.sp`).
3. **Hard code màu và độ trong suốt.** Không viết `Color(0xFF...)`, `Color.White/Black`, `alpha = 0.6f` trong composable. Màu cố định lấy từ `Palette` (`ui/Palette.kt`), độ trong suốt từ `Alpha` (`Alpha.DIM_TEXT`...); màu giao diện app theo `MaterialTheme.colorScheme` (`ui/app/AppColors.kt`), màu bàn phím theo `KeyboardTheme` (`core/theme`). Cần màu hoặc độ trong suốt mới dùng nhiều nơi thì thêm vào `Palette.kt`.
4. **Hard code tên app, repo, User-Agent.** Dùng `AppInfo` (`core`); tên hiển thị launcher ở `strings.xml` (`app_name`). Khóa lưu trữ như alias Keystore, tên file dữ liệu giữ nguyên, không lấy từ `AppInfo`.
5. **Hard code chuỗi hiển thị.** Chuỗi người dùng thấy đặt trong `strings.xml` / resources, không viết thẳng trong `Text("...")`. Android Lint `HardcodedText` áp cho XML; trong Compose tự giữ kỷ luật.
6. **Nuốt exception.** Không `catch (e: Exception) {}` rỗng, không `catch` rồi bỏ `e`. Bắt đúng loại, log hoặc ném lại. `SwallowedException`, `TooGenericExceptionCaught` bắt.
7. **`!!`** chỉ khi có comment nói vì sao an toàn; ưu tiên `?.`, `?:`, `requireNotNull` có thông báo.
8. **Hàm dài, lồng sâu, nhiều return.** Tách hàm khi vượt `LongMethod`, `CyclomaticComplexMethod`; guard clause không tính vào `ReturnCount`.

## Compose
1. `@Composable` trả UI có tham số `modifier: Modifier = Modifier` đứng đầu nhóm tham số mặc định (`ModifierMissing`).
2. Không truyền `State<T>` / `MutableState<T>` làm tham số; truyền giá trị và lambda (`StateParam`).
3. Một composable chỉ phát ra một nút UI gốc (`MultipleEmitters`).
4. Dùng `mutableIntStateOf` / `mutableFloatStateOf` thay `mutableStateOf<Int|Float>` (`MutableStateAutoboxing`).
5. Tên `@Composable` PascalCase; hàm thường camelCase.

## Định dạng
1. **Vừa một dòng thì một dòng.** Không giới hạn độ dài dòng (`max_line_length = 1000`). Chữ ký lớp/hàm viết trên một dòng, ví dụ `class BarcodeAnalyzer(private val onBarcodeDetected: (raw: String, format: String) -> Unit) : ImageAnalysis.Analyzer`, không tách mỗi tham số một dòng. `ClassSignature` và `FunctionSignature` kiểm, `./gradlew detekt --auto-correct` tự sửa.
2. Thân hàm hoặc nhánh đúng một câu thì viết gọn, không thêm khối thừa. Có hàm sẵn thì dùng, không viết lại dài dòng (cùng tinh thần `02-code-gon-de-doc` của LandManagement).

## Khi sửa luật
- Muốn nới luật: sửa `config/detekt/detekt.yml` kèm một dòng lý do, không rải `@Suppress` rộng.
- Dọn xong vi phạm cũ: chạy `./gradlew detektBaseline` để baseline co lại, rồi commit.
- Báo cáo task có sửa `.kt` phải kèm kết quả `./gradlew detekt`.
