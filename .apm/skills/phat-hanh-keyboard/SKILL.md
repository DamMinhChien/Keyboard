---
name: phat-hanh-keyboard
description: Dùng khi Chiến nói "đánh tag", "phát hành", "release", "ra bản mới", "deploy bản vX.Y.Z" hoặc muốn đưa một phiên bản Keyboard lên GitHub Release. Chạy quy trình nâng phiên bản, ghi chú Có gì mới, kiểm tra, merge dev vào main và đẩy tag bằng scripts/release.sh.
---

# Phát hành Keyboard

Tag `vX.Y.Z` kích hoạt `release.yml`: ký APK và tạo GitHub Release công khai. Chỉ làm khi Chiến yêu cầu phát hành. Mọi bước cơ học nằm trong `scripts/release.sh`; phần của Claude là chọn số phiên bản và viết ghi chú.

## 1. Chốt số phiên bản

Lấy bản hiện tại: `android-versionName` trong `gradle/libs.versions.toml`, và tag gần nhất: `git tag --sort=-creatordate | head -1`. Chiến đã nói số thì dùng số đó. Chưa nói thì đề xuất tăng số cuối (patch) và hỏi lại, không tự quyết số minor hay major.

## 2. Viết ghi chú "Có gì mới" (chưa commit)

1. Liệt kê thay đổi từ tag trước: `git log <tag-trước>..HEAD --oneline`.
2. Giữ lại những thay đổi **người dùng app thấy được** (tính năng, sửa lỗi, đổi hành vi, app nhẹ hơn). Bỏ qua landing page, CI, docs, refactor. Không có gì để ghi thì hỏi Chiến, đừng bịa.
3. Mỗi ý là một chuỗi `whats_new_<X_Y_Z>_<n>`, một câu ngắn, thêm ở **ba nơi** (mẫu: mục 1.0.4 và 1.0.5 đang có sẵn):
   - `shared/src/commonMain/composeResources/values/whats_new.xml` (tiếng Việt)
   - `shared/src/commonMain/composeResources/values-en/whats_new.xml` (tiếng Anh)
   - `shared/src/commonMain/kotlin/com/damminhchien/keyboard/ui/app/WhatsNewCatalog.kt`: thêm `import ...whats_new_<X_Y_Z>_<n>` (giữ đúng thứ tự bảng chữ cái, ktlint kiểm) và mục `"X.Y.Z" to listOf(Change(ChangeKind.NEW|TWEAK|FIX, Res.string....))`.
4. `NEW` là tính năng mới, `TWEAK` là cải thiện/chỉnh, `FIX` là sửa lỗi.

Đừng sửa `libs.versions.toml`; script tự nâng `versionName` và `versionCode`.

## 3. Chạy script

Chạy qua Terminal của ứng dụng (`run_in_terminal`), không chạy bằng Bash của Claude: Gradle trong sandbox của Claude không kết nối được daemon, và hook pre-commit cũng gọi Gradle.

Dùng bash của Git for Windows (trên máy này: `D:\Apps\Git\bin\bash.exe`), cwd là gốc repo:

```powershell
& "D:\Apps\Git\bin\bash.exe" scripts/release.sh 1.0.6 --dry-run
& "D:\Apps\Git\bin\bash.exe" scripts/release.sh 1.0.6 --co-author "Claude Sonnet 5.5"
```

Chạy `--dry-run` trước: chỉ kiểm điều kiện, không sửa gì. Qua rồi mới chạy thật (bỏ `--dry-run`). `--co-author` lấy đúng tên model theo dòng Co-Authored-By trong chỉ dẫn đính kèm của phiên.

Script dừng ngay khi:
- không ở nhánh `dev`, `dev` thiếu commit của `origin/dev`, hoặc `main` có commit mà `dev` chưa có;
- còn thay đổi chưa commit ngoài 4 file ghi chú và phiên bản (hỏi Chiến, đừng tự commit hộ);
- tag đã tồn tại, hoặc thiếu chuỗi / mục catalog cho phiên bản này;
- detekt, test hoặc build debug đỏ (sửa lỗi thật rồi chạy lại, không bỏ qua hook, không `--no-verify`).

Chạy thật xong, script đã: commit, đẩy `dev`, fast-forward `main`, đánh tag có chú thích, đẩy tag, quay về `dev`.

## 4. Báo kết quả

Báo số phiên bản, commit, và rằng workflow Release đang chạy (link nằm cuối output của script). Chưa xem workflow xong thì nói rõ là chưa xem. Nếu Chiến gửi log đỏ: lỗi HTTP 429 từ Maven Central là tạm thời, `release.yml` đã tự thử lại 3 lần; chạy lại job lỗi trên GitHub.

Tag đã đẩy thì không xóa hay dời. Cần sửa gì thì phát hành số phiên bản kế tiếp.
