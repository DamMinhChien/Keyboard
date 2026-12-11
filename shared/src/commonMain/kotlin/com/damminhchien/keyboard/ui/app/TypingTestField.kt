package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.typing_label
import keyboard.shared.generated.resources.typing_placeholder
import org.jetbrains.compose.resources.stringResource

/** Ô gõ thử: chỉnh theme hay cài đặt xong thì chạm vào đây để thấy bàn phím mới ngay trong app. */
@Composable
fun TypingTestField(modifier: Modifier = Modifier) {
    var text by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.xxl),
        shape = RoundedCornerShape(Corner.lg),
        label = { Text(stringResource(Res.string.typing_label)) },
        placeholder = { Text(stringResource(Res.string.typing_placeholder)) },
        minLines = 1,
        maxLines = 3,
        textStyle = MaterialTheme.typography.bodyLarge,
    )
}
