package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.theme.RoomieoInputShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun RoomieoPhoneField(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.phone_number_label),
    errorText: String? = null,
    enabled: Boolean = true,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val isError = errorText != null

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
        )

        val borderColor = when {
            isError -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(RoomieoTheme.spacing.inputHeight)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    shape = RoomieoInputShape
                )
                .border(
                    width = if (isError) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = RoomieoInputShape
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // India Country Code Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(
                    text = "🇮🇳",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.country_code_india),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Vertical divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Phone Number Input (max 10 digits)
            BasicTextField(
                value = phoneNumber,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(10)
                    onPhoneNumberChange(filtered)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                enabled = enabled,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                keyboardActions = keyboardActions,
                singleLine = true,
                decorationBox = { innerTextField ->
                    if (phoneNumber.isEmpty()) {
                        Text(
                            text = stringResource(R.string.phone_number_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                    innerTextField()
                }
            )
        }

        if (errorText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Preview(name = "PhoneField - Default")
@Preview(name = "PhoneField - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoPhoneFieldDefaultPreview() {
    RoomieoTheme {
        RoomieoPhoneField(
            phoneNumber = "9876543210",
            onPhoneNumberChange = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "PhoneField - Empty")
@Composable
private fun RoomieoPhoneFieldEmptyPreview() {
    RoomieoTheme {
        RoomieoPhoneField(
            phoneNumber = "",
            onPhoneNumberChange = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "PhoneField - Error")
@Composable
private fun RoomieoPhoneFieldErrorPreview() {
    RoomieoTheme {
        RoomieoPhoneField(
            phoneNumber = "12345",
            onPhoneNumberChange = {},
            errorText = "Enter a valid 10-digit mobile number",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
