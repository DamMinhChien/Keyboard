---
description: Khi nào tự dùng MCP nào, không cần người dùng nhắc tên
---

# Dùng MCP đúng lúc, không chờ nhắc tên

Gặp tình huống dưới đây thì **tự gọi** MCP tương ứng (tool deferred thì `ToolSearch` nạp trước).

- **context7**: trước khi viết hoặc sửa code dùng thư viện/API có phiên bản (Jetpack Compose, Material3, Room, Ktor, Koin, Voyager, AGP/Gradle, `InputMethodService`...), hoặc khi gặp lỗi build do đổi API. Tra doc đúng phiên bản trong `gradle/libs.versions.toml`, không trả lời từ trí nhớ.
- **mobile-mcp**: khi cần xem app chạy thật: chụp màn hình, bấm, gõ thử trên emulator/thiết bị, kiểm tra UI sau khi sửa. Đã sửa UI hoặc bàn phím thì tự cài bản debug và kiểm trên máy ảo trước khi báo xong; không có thiết bị thì nói rõ là chưa kiểm.
- **codegraphcontext**: tìm class/hàm, ai gọi ai, trước khi đọc file (`repo_path` = `D:\Project\Keyboard`).
- **github**: PR, issue, review, đọc repo `DamMinhChien/Keyboard`. Không tự tạo/đóng PR hay issue khi người dùng chưa yêu cầu.
- **agy-bridge**: phân tích file lớn, đào log/git dài, theo skill `dieu-phoi-antigravity`.
