package com.roomieo.app.feature.auth

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.components.RoomieoPhoneField
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun LoginScreen(
    onNavigateToOtp: (String) -> Unit,
    onNavigateToDemoMode: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = remember { LoginViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is LoginNavigationEvent.NavigateToOtp -> onNavigateToOtp(event.phoneNumber)
                is LoginNavigationEvent.NavigateToDemoMode -> onNavigateToDemoMode()
            }
        }
    }

    LoginContent(
        uiState = uiState,
        onPhoneNumberChange = viewModel::onPhoneNumberChange,
        onSubmitPhone = viewModel::submitPhone,
        onEnterDemoMode = viewModel::onEnterDemoMode,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onPhoneNumberChange: (String) -> Unit,
    onSubmitPhone: () -> Unit,
    onEnterDemoMode: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RoomieoTopBar(
                title = "",
                onBackClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Branded mini emblem
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(RoomieoPurplePrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RoomieoIcons.Phone,
                    contentDescription = null,
                    tint = RoomieoPurplePrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Heading & Subtitle
            Text(
                text = "Welcome to Roomieo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Let's find your next roommate.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Phone Field
            RoomieoPhoneField(
                phoneNumber = uiState.phoneNumber,
                onPhoneNumberChange = onPhoneNumberChange,
                errorText = uiState.errorMessage,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Continue Button
            RoomieoButton(
                text = stringResource(R.string.action_continue),
                onClick = onSubmitPhone,
                enabled = uiState.canSubmit,
                isLoading = uiState.isLoading,
                variant = RoomieoButtonVariant.PrimaryPurple,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Privacy & Terms Consent
            Text(
                text = "By continuing, you agree to Roomieo's Terms of Service and Privacy Policy. Your number is never shared with other users.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(36.dp))

            // OR Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Text(
                    text = "OR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Demo Mode Entry (User requested: "developer demo mode so the user can bypass onboarding and explore the application")
            RoomieoOutlinedButton(
                text = "Explore in Demo Mode",
                onClick = onEnterDemoMode,
                leadingIcon = RoomieoIcons.VerifiedBadge,
                contentColor = RoomieoCoralAccent,
                borderColor = RoomieoCoralAccent.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Demo mode bypasses phone OTP using mock synthetic profiles.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Login - Default")
@Preview(name = "Login - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginScreenPreview() {
    RoomieoTheme {
        LoginContent(
            uiState = LoginUiState(phoneNumber = "9876543210"),
            onPhoneNumberChange = {},
            onSubmitPhone = {},
            onEnterDemoMode = {},
            onNavigateBack = {}
        )
    }
}
