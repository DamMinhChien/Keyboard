#!/usr/bin/env bash
# Phát hành Keyboard: kiểm tra điều kiện, nâng phiên bản, chạy detekt + test + build, commit,
# đẩy dev, fast-forward main, đánh tag vX.Y.Z và đẩy tag (tag kích hoạt workflow release.yml).
#
# Dùng:  bash scripts/release.sh <X.Y.Z> [--dry-run] [--co-author "Tên model"]
#
# Trước khi chạy, ghi chú "Có gì mới" của bản này phải được viết sẵn (chưa commit) ở:
#   shared/src/commonMain/composeResources/values/whats_new.xml
#   shared/src/commonMain/composeResources/values-en/whats_new.xml
#   shared/src/commonMain/kotlin/com/damminhchien/keyboard/ui/app/WhatsNewCatalog.kt
# Script chỉ nâng android-versionName/versionCode trong gradle/libs.versions.toml, không viết ghi chú.
set -euo pipefail
cd "$(dirname "$0")/.."

die() { echo "LỖI: $*" >&2; exit 1; }
say() { echo "==> $*"; }

VERSION=""
DRY_RUN=0
CO_AUTHOR=""
while [ $# -gt 0 ]; do
  case "$1" in
    --dry-run) DRY_RUN=1 ;;
    --co-author) shift; CO_AUTHOR="${1:-}" ;;
    -*) die "Tham số lạ: $1" ;;
    *) [ -z "$VERSION" ] || die "Chỉ nhận một phiên bản"; VERSION="$1" ;;
  esac
  shift
done
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || die "Cần phiên bản dạng X.Y.Z, ví dụ: bash scripts/release.sh 1.0.6"

TAG="v$VERSION"
TOML="gradle/libs.versions.toml"
RES="shared/src/commonMain/composeResources"
CATALOG="shared/src/commonMain/kotlin/com/damminhchien/keyboard/ui/app/WhatsNewCatalog.kt"
ALLOWED=("$TOML" "$RES/values/whats_new.xml" "$RES/values-en/whats_new.xml" "$CATALOG")
KEY="whats_new_${VERSION//./_}_1"

CUR_NAME=$(sed -nE 's/^android-versionName = "([^"]*)".*/\1/p' "$TOML")
CUR_CODE=$(sed -nE 's/^android-versionCode = "([^"]*)".*/\1/p' "$TOML")
[ -n "$CUR_NAME" ] && [ -n "$CUR_CODE" ] || die "Không đọc được phiên bản hiện tại trong $TOML"

say "Kiểm tra điều kiện"
[ "$(git branch --show-current)" = "dev" ] || die "Phải đang ở nhánh dev (hiện tại: $(git branch --show-current))"
[ "$(printf '%s\n%s\n' "$CUR_NAME" "$VERSION" | sort -V | tail -n1)" = "$VERSION" ] && [ "$CUR_NAME" != "$VERSION" ] \
  || die "Phiên bản $VERSION phải lớn hơn bản hiện tại $CUR_NAME"
git rev-parse -q --verify "refs/tags/$TAG" >/dev/null && die "Tag $TAG đã có ở máy này"
git fetch -q origin
[ -z "$(git ls-remote --tags origin "refs/tags/$TAG")" ] || die "Tag $TAG đã có trên GitHub"
[ "$(git rev-list --count dev..origin/dev)" = "0" ] || die "dev ở máy đang thiếu commit của origin/dev, chạy git pull --rebase trước"
git merge-base --is-ancestor origin/main dev || die "main có commit mà dev chưa có, không fast-forward được. Merge main về dev trước"

CHANGED=$(git diff --name-only HEAD)
for f in $CHANGED; do
  ok=0
  for a in "${ALLOWED[@]}"; do [ "$f" = "$a" ] && ok=1; done
  [ "$ok" = 1 ] || die "Có thay đổi chưa commit ngoài danh sách ghi chú phát hành: $f. Commit hoặc bỏ nó trước"
done

grep -q "name=\"$KEY\"" "$RES/values/whats_new.xml" || die "Thiếu chuỗi $KEY trong values/whats_new.xml"
grep -q "name=\"$KEY\"" "$RES/values-en/whats_new.xml" || die "Thiếu chuỗi $KEY trong values-en/whats_new.xml"
grep -q "\"$VERSION\" to listOf" "$CATALOG" || die "Thiếu mục \"$VERSION\" trong WhatsNewCatalog.kt"
grep -q "import keyboard.shared.generated.resources.$KEY" "$CATALOG" || die "Thiếu import $KEY trong WhatsNewCatalog.kt"

NEW_CODE=$((CUR_CODE + 1))
say "Sẵn sàng: $CUR_NAME (code $CUR_CODE) -> $VERSION (code $NEW_CODE), tag $TAG"
if [ "$DRY_RUN" = 1 ]; then say "Chạy thử (--dry-run): dừng ở đây, chưa sửa hay đẩy gì."; exit 0; fi

trap 'git checkout -q dev 2>/dev/null || true' EXIT

say "Nâng phiên bản trong $TOML"
sed -i -E "s/^(android-versionName = \")[^\"]*(\")/\1$VERSION\2/; s/^(android-versionCode = \")[^\"]*(\")/\1$NEW_CODE\2/" "$TOML"

say "Chạy detekt, test, build debug (giống release.yml)"
./gradlew detekt :core:testAndroidHostTest :androidApp:testDebugUnitTest :androidApp:assembleDebug

say "Commit"
MSG=$(mktemp)
{
  echo "chore: nâng phiên bản lên $VERSION và thêm ghi chú Có gì mới"
  if [ -n "$CO_AUTHOR" ]; then echo; echo "Co-Authored-By: $CO_AUTHOR <noreply@anthropic.com>"; fi
} > "$MSG"
git add -- "${ALLOWED[@]}"
git commit -q -F "$MSG"
rm -f "$MSG"

say "Đẩy dev, fast-forward main, đánh tag $TAG"
git push origin dev
git checkout -q main
git merge --ff-only origin/main
git merge --ff-only dev
git push origin main
git tag -a "$TAG" -m "$TAG"
git push origin "$TAG"
git checkout -q dev

say "Xong. dev và main cùng ở $(git rev-parse --short HEAD), tag $TAG đã đẩy."
say "Workflow Release đang chạy: https://github.com/DamMinhChien/Keyboard/actions/workflows/release.yml"
