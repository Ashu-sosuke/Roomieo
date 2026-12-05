package com.roomieo.app.feature.settings

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoDialog
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoDialogShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onOpenSafety: () -> Unit,
    onOpenPreferences: () -> Unit,
    onAccountDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = remember { SettingsViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is SettingsNavigationEvent.AccountDeletedNavigateToLogin -> onAccountDeleted()
            }
        }
    }

    SettingsContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onOpenSafety = onOpenSafety,
        onOpenPreferences = onOpenPreferences,
        onToggleNotifications = viewModel::toggleNotifications,
        onToggleGirlsOnly = viewModel::toggleGirlsOnlyMode,
        onToggleDarkMode = viewModel::toggleDarkMode,
        onSwitchRole = viewModel::switchRole,
        onCheckBackendHealth = viewModel::checkBackendHealth,
        onDeleteAccount = viewModel::deleteAccountMock,
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    onBackClick: () -> Unit,
    onOpenSafety: () -> Unit,
    onOpenPreferences: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleGirlsOnly: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSwitchRole: () -> Unit,
    onCheckBackendHealth: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RoomieoTopBar(
                title = "Settings",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Account Section
            RoomieoSectionHeader(title = "Account")
            SettingsCard {
                SettingsValueRow(
                    title = "Phone Number",
                    subtitle = "${uiState.maskedPhone} (Never shared publicly)"
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "Privacy",
                    subtitle = "Number-hidden chat & private verification docs",
                    onClick = {
                        infoDialogTitle = "Privacy Promise"
                        infoDialogBody = "Your phone number, email, exact address, and verification documents are never exposed to other users. Chat opens only after a mutual match."
                    }
                )
                SettingsDivider()
                SettingsSwitchRow(
                    title = "Push Notifications",
                    subtitle = "New matches, messages, and verification updates",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = onToggleNotifications
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "Delete Account",
                    subtitle = "Permanently remove profile and mock session data",
                    isDestructive = true,
                    onClick = { showDeleteDialog = true }
                )
            }

            // 2. Discovery Section
            RoomieoSectionHeader(title = "Discovery")
            SettingsCard {
                SettingsActionRow(
                    title = "Roommate Preferences",
                    subtitle = "Edit budget, food, and lifestyle defaults",
                    onClick = onOpenPreferences
                )
                SettingsDivider()
                SettingsSwitchRow(
                    title = "Girls-Only Mode",
                    subtitle = "Show only verified female profiles & girls-only flats",
                    checked = uiState.girlsOnlyMode,
                    onCheckedChange = onToggleGirlsOnly
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "Switch Role",
                    subtitle = "Currently ${uiState.currentRole.name} (Tap to switch)",
                    onClick = onSwitchRole
                )
            }

            // 3. Safety Section
            RoomieoSectionHeader(title = "Safety")
            SettingsCard {
                SettingsActionRow(
                    title = "Blocked Users",
                    subtitle = "${uiState.blockedCount} blocked",
                    onClick = onOpenSafety
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "Report History",
                    subtitle = "${uiState.reportCount} submitted reports",
                    onClick = onOpenSafety
                )
            }

            // 4. App Section
            RoomieoSectionHeader(title = "App")
            SettingsCard {
                SettingsSwitchRow(
                    title = "Dark Mode",
                    subtitle = "Use Roomieo dark purple theme",
                    checked = uiState.isDarkMode,
                    onCheckedChange = onToggleDarkMode
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "Backend Connection",
                    subtitle = buildString {
                        append(if (uiState.isLiveBackend) "Live Mode" else "Demo Mode (Offline)")
                        append(" • ")
                        append(uiState.apiBaseUrl)
                        uiState.backendHealthStatus?.let { append("\nStatus: $it") }
                    },
                    onClick = onCheckBackendHealth
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "Help & Support",
                    subtitle = "FAQs and community guidelines",
                    onClick = {
                        infoDialogTitle = "Help & Support"
                        infoDialogBody = "Need assistance? In Phase A, all interactions use local mock data. Report suspicious profiles directly from Discover or Chat."
                    }
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "About Roomieo",
                    subtitle = "Version 1.0.0 (Phase A MVP)",
                    onClick = {
                        infoDialogTitle = "About Roomieo"
                        infoDialogBody = "Roomieo — Find your vibe. Share your space.\nMore than just a room. Built for Indian students and young professionals."
                    }
                )
                SettingsDivider()
                SettingsActionRow(
                    title = "Terms & Privacy Policy",
                    subtitle = "DPDP Act compliant data practices",
                    onClick = {
                        infoDialogTitle = "Terms & Privacy Policy"
                        infoDialogBody = "Roomieo is strictly 18+. Aadhaar numbers are never collected or stored. Verification documents are restricted to review only."
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDeleteDialog) {
        RoomieoDialog(
            title = "Delete Account?",
            message = "This will sign you out and clear your local mock session. Are you sure?",
            icon = RoomieoIcons.Warning,
            confirmText = "Delete Account",
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (infoDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            shape = RoomieoDialogShape,
            title = { Text(text = infoDialogTitle!!, fontWeight = FontWeight.Bold) },
            text = { Text(text = infoDialogBody, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                RoomieoButton(text = "Close", onClick = { infoDialogTitle = null })
            }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        shape = RoomieoCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SettingsValueRow(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = RoomieoCoralAccent)
        )
    }
}

@Preview(name = "Settings - Light", showBackground = true)
@Preview(name = "Settings - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenPreview() {
    RoomieoTheme {
        SettingsContent(
            uiState = SettingsUiState(),
            onBackClick = {},
            onOpenSafety = {},
            onOpenPreferences = {},
            onToggleNotifications = {},
            onToggleGirlsOnly = {},
            onToggleDarkMode = {},
            onSwitchRole = {},
            onCheckBackendHealth = {},
            onDeleteAccount = {}
        )
    }
}
