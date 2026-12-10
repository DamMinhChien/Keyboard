package com.damminhchien.keyboard.keyboard

/** Chạm cách lần hai thì đổi "x␣" thành "x.␣": đúng khi trước con trỏ là chữ/số rồi đúng một dấu cách. */
fun shouldReplaceDoubleSpace(textBeforeCursor: String): Boolean {
    if (textBeforeCursor.length < 2 || textBeforeCursor.last() != ' ') return false
    return textBeforeCursor[textBeforeCursor.length - 2].isLetterOrDigit()
}
