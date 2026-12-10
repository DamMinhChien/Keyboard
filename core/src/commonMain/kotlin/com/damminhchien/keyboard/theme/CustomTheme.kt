package com.damminhchien.keyboard.theme

/** Id của theme tự tạo; chỉ có một theme như vậy. */
const val CUSTOM_THEME_ID = "custom"

const val MIN_KEY_OPACITY = 30
const val MAX_IMAGE_DIM = 70

enum class CustomBackground { SOLID, GRADIENT, IMAGE }

/**
 * Theme do người dùng tự chọn màu hoặc ảnh nền. [imageName] là tên tệp ảnh đã chép vào bộ nhớ riêng của app
 * (không phải đường dẫn); ảnh thiếu thì nền rơi về [color1].
 */
data class CustomTheme(
    val background: CustomBackground = CustomBackground.SOLID,
    val color1: Long = 0xFF2B2B2B,
    val color2: Long = 0xFF6A3DE8,
    val imageName: String? = null,
    /** Độ tối phủ lên ảnh nền, 0..[MAX_IMAGE_DIM] (%), để chữ trên phím dễ đọc. */
    val imageDim: Int = 30,
    val keyColor: Long = 0xFF3F3F3F,
    val keyTextColor: Long = 0xFFFFFFFF,
    /** Độ đặc của phím, [MIN_KEY_OPACITY]..100 (%); thấp thì thấy ảnh nền qua phím. */
    val keyOpacity: Int = 100,
)

/** Chuyển thành [KeyboardTheme] để vẽ; màu phím phụ và phím nhấn được tính từ màu người dùng chọn. */
fun CustomTheme.toTheme(): KeyboardTheme {
    val useImage = background == CustomBackground.IMAGE && imageName != null
    val backgrounds = when {
        background == CustomBackground.GRADIENT -> listOf(color1, color2)
        useImage -> listOf(0xFF000000L)
        else -> listOf(color1)
    }
    val opacity = keyOpacity.coerceIn(MIN_KEY_OPACITY, 100)
    val base = backgrounds.first()
    return KeyboardTheme(
        id = CUSTOM_THEME_ID,
        name = "Của tôi",
        categories = emptySet(),
        backgroundColors = backgrounds,
        keyColor = withAlphaPercent(keyColor, opacity),
        keyPressedColor = withAlphaPercent(mixRgb(keyColor, keyTextColor, 0.3f), minOf(100, opacity + 25)),
        keyTextColor = keyTextColor or 0xFF000000L,
        functionKeyColor = withAlphaPercent(mixRgb(keyColor, base, 0.4f), opacity),
        toolbarIconColor = withAlphaPercent(keyTextColor, 70),
        keyShape = KeyShape.ROUNDED,
        effect = KeyEffect.NONE,
        backgroundImage = if (useImage) imageName else null,
        backgroundDim = if (useImage) imageDim.coerceIn(0, MAX_IMAGE_DIM) / 100f else 0f,
    )
}

private fun Long.hex8(): String = toString(16).padStart(8, '0')

/** Chuỗi để lưu: `NỀN,màu1,màu2,tênẢnh,độTối,màuPhím,màuChữ,độĐặc` (màu dạng hex 8 chữ số). */
fun CustomTheme.encode(): String = listOf(
    background.name, color1.hex8(), color2.hex8(), imageName.orEmpty(), imageDim.toString(),
    keyColor.hex8(), keyTextColor.hex8(), keyOpacity.toString(),
).joinToString(",")

/** Đọc lại chuỗi do [encode] tạo; null nếu hỏng. Số nằm ngoài khoảng cho phép được kéo về trong khoảng. */
fun decodeCustomTheme(text: String?): CustomTheme? {
    val p = text?.split(",") ?: return null
    if (p.size != 8) return null
    val background = CustomBackground.entries.firstOrNull { it.name == p[0] } ?: return null
    fun color(s: String): Long? = s.takeIf { it.length == 8 }?.toLongOrNull(16)
    val c1 = color(p[1]) ?: return null
    val c2 = color(p[2]) ?: return null
    val key = color(p[5]) ?: return null
    val keyText = color(p[6]) ?: return null
    val dim = p[4].toIntOrNull() ?: return null
    val opacity = p[7].toIntOrNull() ?: return null
    val image = p[3].takeIf { it.isNotEmpty() && isSafeImageName(it) }
    return CustomTheme(
        background = background, color1 = c1, color2 = c2, imageName = image,
        imageDim = dim.coerceIn(0, MAX_IMAGE_DIM), keyColor = key, keyTextColor = keyText,
        keyOpacity = opacity.coerceIn(MIN_KEY_OPACITY, 100),
    )
}

/** Tên tệp ảnh nền hợp lệ: chỉ chữ, số, `_`, `-`, `.`, không có dấu gạch chéo (không thoát ra ngoài thư mục riêng). */
fun isSafeImageName(name: String): Boolean =
    name.isNotEmpty() && name.length <= 64 && name != "." && name != ".." && name.all { it.isLetterOrDigit() || it in "_-." }
