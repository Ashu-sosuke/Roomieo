package com.roomieo.app.feature.profile

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoAvatarImage
import com.roomieo.app.core.designsystem.components.RoomieoTextButton
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.core.model.VerificationStatus

@Composable
fun ProfileTabScreen(
    viewModel: ProfileTabViewModel,
    onEditProfileClick: () -> Unit,
    onManageListingClick: () -> Unit,
    onFlatmateRequestsClick: () -> Unit,
    onMatchesClick: () -> Unit,
    onVerificationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSafetyClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileTabContent(
        uiState = uiState,
        onSwitchRole = viewModel::switchRole,
        onEditProfileClick = onEditProfileClick,
        onManageListingClick = onManageListingClick,
        onFlatmateRequestsClick = onFlatmateRequestsClick,
        onMatchesClick = onMatchesClick,
        onVerificationClick = onVerificationClick,
        onSettingsClick = onSettingsClick,
        onSafetyClick = onSafetyClick,
        onLogoutClick = onLogoutClick,
        modifier = modifier
    )
}

@Composable
fun ProfileTabContent(
    uiState: ProfileTabUiState,
    onSwitchRole: () -> Unit,
    onEditProfileClick: () -> Unit,
    onManageListingClick: () -> Unit,
    onFlatmateRequestsClick: () -> Unit,
    onMatchesClick: () -> Unit,
    onVerificationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSafetyClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val verificationStatus = uiState.verification.status

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = RoomieoIcons.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. User Header Row (Portrait + Name + Role/Handle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoomieoAvatarImage(
                    photoResId = profile.avatarResId,
                    name = profile.fullName,
                    size = 72.dp,
                    borderColor = MaterialTheme.colorScheme.primary,
                    borderWidth = 2.dp
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${profile.fullName}, ${profile.age}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (verificationStatus == VerificationStatus.VERIFIED) {
                            Spacer(modifier = Modifier.width(6.dp))
                            RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                        }
                    }

                    Text(
                        text = "${profile.role.name} • ${profile.locality}, ${profile.city}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Completion progress bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { uiState.completionPercentage / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            text = "${uiState.completionPercentage}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 2. Prominent Verified User Card (matching brand board)
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoomieoCardShape)
                    .clickable(onClick = onVerificationClick)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RoomieoPurplePrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = RoomieoIcons.VerifiedBadge,
                            contentDescription = null,
                            tint = RoomieoPurplePrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (verificationStatus == VerificationStatus.VERIFIED) "Verified User" else "Verification: ${verificationStatus.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "College ID / Work Email • Tap to manage",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "›",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 3. Role Switcher Pill Card
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (profile.role == UserRole.HOST) "Host Mode (Have a Flat)" else "Seeker Mode (Need a Room)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Same-gender matching applies in both roles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RoomieoTextButton(
                        text = "Switch",
                        onClick = onSwitchRole,
                        color = RoomieoCoralAccent
                    )
                }
            }

            // 4. Clean Account Overview List (matching brand board)
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ProfileMenuItem(
                        icon = RoomieoIcons.Person,
                        title = "My Profile & Preferences",
                        onClick = onEditProfileClick
                    )
                    MenuDivider()
                    ProfileMenuItem(
                        icon = RoomieoIcons.Home,
                        title = if (uiState.listing != null) "My Listing (${uiState.listing.area})" else "Post Room Listing",
                        onClick = onManageListingClick
                    )
                    MenuDivider()
                    ProfileMenuItem(
                        icon = RoomieoIcons.Search,
                        title = "Flatmate Requests",
                        onClick = onFlatmateRequestsClick
                    )
                    MenuDivider()
                    ProfileMenuItem(
                        icon = RoomieoIcons.HeartOutline,
                        title = "My Matches",
                        onClick = onMatchesClick
                    )
                    MenuDivider()
                    ProfileMenuItem(
                        icon = RoomieoIcons.Settings,
                        title = "Settings & Dark Mode",
                        onClick = onSettingsClick
                    )
                    MenuDivider()
                    ProfileMenuItem(
                        icon = RoomieoIcons.Lock,
                        title = "Safety & Privacy",
                        onClick = onSafetyClick
                    )
                    MenuDivider()
                    ProfileMenuItem(
                        icon = RoomieoIcons.Close,
                        title = "Log Out",
                        isDestructive = true,
                        onClick = onLogoutClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = tint,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "›",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        modifier = Modifier.padding(horizontal = 18.dp)
    )
}

@Preview(name = "Profile Tab - Light", showBackground = true)
@Preview(name = "Profile Tab - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileTabScreenPreview() {
    RoomieoTheme {
        ProfileTabContent(
            uiState = ProfileTabUiState(),
            onSwitchRole = {},
            onEditProfileClick = {},
            onManageListingClick = {},
            onFlatmateRequestsClick = {},
            onMatchesClick = {},
            onVerificationClick = {},
            onSettingsClick = {},
            onSafetyClick = {},
            onLogoutClick = {}
        )
    }
}
