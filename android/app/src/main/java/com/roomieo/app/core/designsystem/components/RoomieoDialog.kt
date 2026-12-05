package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoDialogShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun RoomieoDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = stringResource(R.string.action_confirm),
    dismissText: String = stringResource(R.string.action_cancel),
    icon: ImageVector? = null,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            RoomieoButton(
                text = confirmText,
                onClick = onConfirm,
                variant = if (isDestructive) RoomieoButtonVariant.AccentCoral else RoomieoButtonVariant.PrimaryPurple
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        modifier = modifier,
        icon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        shape = RoomieoDialogShape,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    )
}

@Preview(name = "Dialog - Confirmation")
@Preview(name = "Dialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoDialogPreview() {
    RoomieoTheme {
        RoomieoDialog(
            title = "Block User?",
            message = "They won't be able to see your profile or message you. This cannot be undone from discover.",
            icon = RoomieoIcons.Warning,
            isDestructive = true,
            confirmText = "Block",
            onConfirm = {},
            onDismiss = {}
        )
    }
}
