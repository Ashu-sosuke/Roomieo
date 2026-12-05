package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoButtonShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

enum class RoomieoButtonVariant {
    PrimaryPurple,
    AccentCoral
}

@Composable
fun RoomieoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: RoomieoButtonVariant = RoomieoButtonVariant.PrimaryPurple,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
) {
    val containerColor = when (variant) {
        RoomieoButtonVariant.PrimaryPurple -> MaterialTheme.colorScheme.primary
        RoomieoButtonVariant.AccentCoral -> RoomieoTheme.customColors.coral
    }
    val contentColor = Color.White

    Button(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .height(RoomieoTheme.spacing.buttonHeight)
            .semantics {
                if (isLoading) {
                    contentDescription = "Loading, please wait"
                }
            },
        enabled = enabled && !isLoading,
        shape = RoomieoButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = contentColor.copy(alpha = 0.6f)
        ),
        contentPadding = contentPadding
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    androidx.compose.material3.Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.material3.Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Purple Button - Normal")
@Preview(name = "Purple Button - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoButtonPrimaryPreview() {
    RoomieoTheme {
        Box(modifier = Modifier.fillMaxWidth()) {
            RoomieoButton(
                text = "Continue",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Coral Button - CTA")
@Composable
private fun RoomieoButtonCoralPreview() {
    RoomieoTheme {
        RoomieoButton(
            text = "Get Started",
            onClick = {},
            variant = RoomieoButtonVariant.AccentCoral,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "Button - Loading")
@Composable
private fun RoomieoButtonLoadingPreview() {
    RoomieoTheme {
        RoomieoButton(
            text = "Continue",
            onClick = {},
            isLoading = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "Button - Disabled")
@Composable
private fun RoomieoButtonDisabledPreview() {
    RoomieoTheme {
        RoomieoButton(
            text = "Continue",
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
