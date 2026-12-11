## Thay đổi gì và vì sao

<!-- Mô tả ngắn. Có issue liên quan thì ghi "Closes #123". -->

## Cách kiểm tra

- [ ] `./gradlew :androidApp:assembleDebug`
- [ ] `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest`
- [ ] `./gradlew detekt`
- [ ] Đã thử trên máy ảo hoặc máy thật (ghi rõ nếu chưa)

## Lưu ý

- [ ] PR nhắm vào nhánh `dev` (chỉ `dev` mới được merge vào `main`)
- [ ] Commit theo Conventional Commits, mô tả tiếng Việt (`feat:`, `fix:`...)
- [ ] Không có secret, keystore, `.env`
