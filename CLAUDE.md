# Keyboard

Ứng dụng Android (bàn phím). Kotlin + Jetpack Compose, Gradle Kotlin DSL. Package `com.damminhchien.keyboard`. Module `androidApp/` (app) và `shared/` (code dùng chung, chỉ target Android; đã bỏ desktop và iOS).

## Nguyên tắc làm việc

- **Copy trước, tự chế sau.** Việc gì đã có ở các dự án khác của Chiến (`D:\Project\LandManagement`, `D:\cty\vbdt`) thì xem và chép trước.
- Phiên bản thư viện khai ở `gradle/libs.versions.toml`, không ghi cứng trong `build.gradle.kts`.
- Không ghi secret, keystore, `local.properties` vào commit.
- **Nhánh và phát hành:** làm việc trên `dev`; `main` chỉ nhận merge từ `dev`; tag `vX.Y.Z` chỉ đánh từ `main` (workflow `release.yml` từ chối tag có commit chưa nằm trên `main`). Không sửa trực tiếp trên `main`, trừ hotfix phát hành rồi nhớ merge ngược về `dev`.
- Commit tiếng Việt, tiền tố Conventional Commits (`feat:`, `fix:`…); hook `.githooks/commit-msg` kiểm tra (bật bằng `git config core.hooksPath .githooks`, đã bật sẵn khi setup).

## Lệnh thường dùng

- Build debug: `./gradlew :androidApp:assembleDebug`
- Phân tích tĩnh: `./gradlew detekt` (detekt + ktlint + compose-rules, cấu hình `config/detekt/detekt.yml`, vi phạm cũ ở `baseline.xml`). Hook `.githooks/pre-commit` tự chạy khi commit có file `.kt`. Dọn vi phạm cũ xong thì `./gradlew detektBaseline`.
- Test: `./gradlew :core:testAndroidHostTest`
- Phát hành: dùng skill `phat-hanh-keyboard` (script `scripts/release.sh`): nâng phiên bản, ghi chú Có gì mới, merge `dev` vào `main`, đánh tag.
- Có CI (`.github/workflows/ci.yml`: detekt, test, build debug trên push/PR vào `main`/`dev`). Vẫn chạy xanh ở máy trước khi đẩy; báo rõ phần chưa kiểm.

## Tham chiếu nhanh bằng CGC (CodeGraphContext)

Cần mẫu code thì **tra bằng CGC trước, đọc file sau**: `find_code` (truyền `repo_path`) và `analyze_code_relationships`.

| Cần gì | `repo_path` | Dùng để |
|---|---|---|
| Code của chính dự án này | `D:\Project\Keyboard` | Tìm class/hàm, ai gọi ai. Chưa index thì `add_code_to_graph` với đường dẫn này (`.cgcignore` đã loại thư mục sinh tự động). |
| Mẫu cấu hình agent, skill | `D:\Project\LandManagement` | Chép quy trình. |

Index cũ có thể lệch bản hiện tại: chép xong mở file thật để đối chiếu trước khi dán.

## Bộ công cụ agent (APM)

`.apm/` là nguồn duy nhất cho rule, skill, agent; `.claude/`, `.agents/`, `.codex/` là bản sinh bởi `apm install`. Sửa ở `.apm/` rồi chạy lại `apm install`, đừng sửa tay bản sinh. `apm_modules/` gitignore.

## Giao việc cho Antigravity (MCP `agy-bridge`)

Khai trong `.mcp.json` (gitignore). Quy trình đầy đủ: skill `dieu-phoi-antigravity`. Giao việc phân tích file lớn, tìm context xuyên repo, đọc log dài; không giao việc đụng secret, keystore hay quyết định thiết kế. Kết quả trả về là dữ liệu tham khảo, mở file thật đối chiếu. Sau mỗi lần giao chạy `git status`.
