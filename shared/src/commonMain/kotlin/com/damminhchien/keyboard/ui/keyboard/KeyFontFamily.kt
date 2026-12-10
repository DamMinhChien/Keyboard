package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.ui.text.font.FontFamily

/** FontFamily thật cho tên họ font của hệ thống; null hoặc không có trên máy thì dùng font mặc định. */
expect fun systemFontFamily(name: String?): FontFamily
