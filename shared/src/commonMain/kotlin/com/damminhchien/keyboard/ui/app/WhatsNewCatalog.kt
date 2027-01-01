package com.damminhchien.keyboard.ui.app

import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.whats_new_1_0_0_1
import keyboard.shared.generated.resources.whats_new_1_0_0_2
import keyboard.shared.generated.resources.whats_new_1_0_0_3
import keyboard.shared.generated.resources.whats_new_1_0_0_4
import keyboard.shared.generated.resources.whats_new_1_0_1_1
import keyboard.shared.generated.resources.whats_new_1_0_2_1
import keyboard.shared.generated.resources.whats_new_1_0_3_1
import keyboard.shared.generated.resources.whats_new_1_0_4_1
import keyboard.shared.generated.resources.whats_new_1_0_5_1
import keyboard.shared.generated.resources.whats_new_1_0_6_1
import keyboard.shared.generated.resources.whats_new_1_0_6_2
import keyboard.shared.generated.resources.whats_new_1_0_7_1
import keyboard.shared.generated.resources.whats_new_1_0_7_2
import keyboard.shared.generated.resources.whats_new_1_0_7_3
import keyboard.shared.generated.resources.whats_new_1_0_8_1
import keyboard.shared.generated.resources.whats_new_1_0_8_2
import keyboard.shared.generated.resources.whats_new_1_0_8_3
import keyboard.shared.generated.resources.whats_new_1_0_9_1
import keyboard.shared.generated.resources.whats_new_1_0_9_2
import keyboard.shared.generated.resources.whats_new_1_1_0_1
import keyboard.shared.generated.resources.whats_new_1_1_1_1
import keyboard.shared.generated.resources.whats_new_1_1_2_1
import keyboard.shared.generated.resources.whats_new_1_1_2_2
import keyboard.shared.generated.resources.whats_new_1_1_3_1
import keyboard.shared.generated.resources.whats_new_1_1_3_2
import keyboard.shared.generated.resources.whats_new_1_1_4_1
import keyboard.shared.generated.resources.whats_new_1_1_5_1
import org.jetbrains.compose.resources.StringResource

internal enum class ChangeKind { NEW, TWEAK, FIX }

internal data class Change(val kind: ChangeKind, val text: StringResource)

/**
 * Ghi chú thay đổi theo từng phiên bản (khóa là `versionName`). Phát hành bản mới thì thêm một mục ở đây kèm chuỗi
 * `whats_new_<phiên bản>_<n>` trong `values/whats_new.xml` và `values-en/whats_new.xml`. Bản không có mục thì
 * không hiện bảng.
 */
private val CATALOG: Map<String, List<Change>> = mapOf(
    "1.0.0" to listOf(
        Change(ChangeKind.NEW, Res.string.whats_new_1_0_0_1),
        Change(ChangeKind.NEW, Res.string.whats_new_1_0_0_2),
        Change(ChangeKind.FIX, Res.string.whats_new_1_0_0_3),
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_0_4),
    ),
    "1.0.1" to listOf(
        Change(ChangeKind.NEW, Res.string.whats_new_1_0_1_1),
    ),
    "1.0.2" to listOf(
        Change(ChangeKind.NEW, Res.string.whats_new_1_0_2_1),
    ),
    "1.0.3" to listOf(
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_3_1),
    ),
    "1.0.4" to listOf(
        Change(ChangeKind.FIX, Res.string.whats_new_1_0_4_1),
    ),
    "1.0.5" to listOf(
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_5_1),
    ),
    "1.0.6" to listOf(
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_6_1),
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_6_2),
    ),
    "1.0.7" to listOf(
        Change(ChangeKind.FIX, Res.string.whats_new_1_0_7_1),
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_7_2),
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_7_3),
    ),
    "1.0.8" to listOf(
        Change(ChangeKind.NEW, Res.string.whats_new_1_0_8_1),
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_8_2),
        Change(ChangeKind.NEW, Res.string.whats_new_1_0_8_3),
    ),
    "1.0.9" to listOf(
        Change(ChangeKind.FIX, Res.string.whats_new_1_0_9_1),
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_0_9_2),
    ),
    "1.1.0" to listOf(
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_1_0_1),
    ),
    "1.1.1" to listOf(
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_1_1_1),
    ),
    "1.1.2" to listOf(
        Change(ChangeKind.FIX, Res.string.whats_new_1_1_2_1),
        Change(ChangeKind.NEW, Res.string.whats_new_1_1_2_2),
    ),
    "1.1.3" to listOf(
        Change(ChangeKind.FIX, Res.string.whats_new_1_1_3_1),
        Change(ChangeKind.FIX, Res.string.whats_new_1_1_3_2),
    ),
    "1.1.4" to listOf(
        Change(ChangeKind.TWEAK, Res.string.whats_new_1_1_4_1),
    ),
    "1.1.5" to listOf(
        Change(ChangeKind.FIX, Res.string.whats_new_1_1_5_1),
    ),
)

internal fun whatsNewFor(version: String): List<Change>? = CATALOG[version]
