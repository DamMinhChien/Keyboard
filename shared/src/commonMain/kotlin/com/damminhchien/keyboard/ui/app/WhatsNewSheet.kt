package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.whats_new_chip_fix
import keyboard.shared.generated.resources.whats_new_chip_new
import keyboard.shared.generated.resources.whats_new_chip_tweak
import keyboard.shared.generated.resources.whats_new_close
import keyboard.shared.generated.resources.whats_new_eyebrow
import keyboard.shared.generated.resources.whats_new_highlights
import keyboard.shared.generated.resources.whats_new_tag_fix
import keyboard.shared.generated.resources.whats_new_tag_new
import keyboard.shared.generated.resources.whats_new_tag_tweak
import keyboard.shared.generated.resources.whats_new_title
import org.jetbrains.compose.resources.stringResource

/** Hiện ghi chú của [version]; bản không có ghi chú thì tự đóng, không làm phiền người dùng. */
@Composable
internal fun WhatsNew(version: String, onDismiss: () -> Unit) {
    val changes = whatsNewFor(version)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    if (changes == null) {
        LaunchedEffect(version) { currentOnDismiss() }
    } else {
        WhatsNewSheet(version, changes, onDismiss)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION") // rememberModalBottomSheetState cũ ở Material3 1.13; chuyển sang rememberBottomSheetState sau.
@Composable
private fun WhatsNewSheet(version: String, changes: List<Change>, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xxxl)
                .padding(bottom = Spacing.xxxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            Column {
                Text(
                    text = stringResource(Res.string.whats_new_eyebrow),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(Res.string.whats_new_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
            VersionCard(version, changes)
            Text(
                text = stringResource(Res.string.whats_new_highlights),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xl)) {
                changes.forEach { ChangeRow(it) }
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.whats_new_close))
            }
        }
    }
}

@Composable
private fun VersionCard(version: String, changes: List<Change>) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(Corner.xxl),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(Spacing.xxl), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            Text(
                text = "v$version",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                ChangeKind.entries.forEach { kind ->
                    val count = changes.count { it.kind == kind }
                    if (count > 0) CountChip(kindChipLabel(kind, count))
                }
            }
        }
    }
}

@Composable
private fun kindChipLabel(kind: ChangeKind, count: Int): String = when (kind) {
    ChangeKind.NEW -> stringResource(Res.string.whats_new_chip_new, count)
    ChangeKind.TWEAK -> stringResource(Res.string.whats_new_chip_tweak, count)
    ChangeKind.FIX -> stringResource(Res.string.whats_new_chip_fix, count)
}

@Composable
private fun CountChip(label: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = CHIP_ALPHA)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        )
    }
}

@Composable
private fun ChangeRow(change: Change) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg), verticalAlignment = Alignment.Top) {
        KindTag(change.kind)
        Text(
            text = stringResource(change.text),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun KindTag(kind: ChangeKind) {
    val scheme = MaterialTheme.colorScheme
    val (background, foreground) = when (kind) {
        ChangeKind.NEW -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        ChangeKind.TWEAK -> scheme.secondaryContainer to scheme.onSecondaryContainer
        ChangeKind.FIX -> scheme.errorContainer to scheme.onErrorContainer
    }
    Surface(
        color = background,
        contentColor = foreground,
        shape = RoundedCornerShape(Corner.xs),
        modifier = Modifier.width(ControlSize.tagWidth),
    ) {
        Text(
            text = stringResource(
                when (kind) {
                    ChangeKind.NEW -> Res.string.whats_new_tag_new
                    ChangeKind.TWEAK -> Res.string.whats_new_tag_tweak
                    ChangeKind.FIX -> Res.string.whats_new_tag_fix
                },
            ),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = foreground,
            modifier = Modifier.padding(vertical = Spacing.xs),
        )
    }
}

/** Nền chip đếm trên thẻ phiên bản: nhạt hơn nền thẻ một chút để nổi lên. */
private const val CHIP_ALPHA = 0.55f
