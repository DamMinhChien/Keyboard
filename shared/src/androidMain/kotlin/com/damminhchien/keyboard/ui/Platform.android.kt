package com.damminhchien.keyboard.ui

import android.os.Build

internal actual val uiLanguageSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
