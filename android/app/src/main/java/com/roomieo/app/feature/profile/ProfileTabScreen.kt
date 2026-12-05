package com.roomieo.app.feature.profile

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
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
    onVerificationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileTabContent(
        uiState = uiState,
        onSwitchRole = viewModel::switchRole,
        onEditProfileClick = onEditProfileClick,
        onManageListingClick = onManageListingClick,
        onVerificationClick = onVerificationClick,
        onSettingsClick = onSettingsClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileTabContent(
    uiState: ProfileTabUiState,
    onSwitchRole: () -> Unit,
    onEditProfileClick: () -> Unit,
    onManageListingClick: () -> Unit,
    onVerificationClick: () -> Unit,
    onSettingsClick: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. User Header Card
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = profile.avatarEmoji, fontSize = 36.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${profile.fullName}, ${profile.age}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (verificationStatus == VerificationStatus.VERIFIED) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                                }
                            }

                            Text(
                                text = "${profile.occupation} • ${profile.locality}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Verification Status Pill
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (verificationStatus == VerificationStatus.VERIFIED) {
                                            RoomieoTheme.customColors.verifiedContainer
                                        } else {
                                            RoomieoCoralAccent.copy(alpha = 0.14f)
                                        }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Verification: ${verificationStatus.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (verificationStatus == VerificationStatus.VERIFIED) {
                                        RoomieoTheme.customColors.verified
                                    } else {
                                        RoomieoCoralAccent
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Profile Completion Progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Profile Completion",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${uiState.completionPercentage}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { uiState.completionPercentage / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RoomieoOutlinedButton(
                            text = "Edit Profile",
                            onClick = onEditProfileClick,
                            modifier = Modifier.weight(1f)
                        )
                        RoomieoButton(
                            text = if (verificationStatus == VerificationStatus.VERIFIED) "Verified" else "Verify Now",
                            onClick = onVerificationClick,
                            variant = RoomieoButtonVariant.PrimaryPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Role Switcher Card
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Current Role: ${profile.role.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (profile.role == UserRole.HOST) {
                                "Finding a flatmate for your room"
                            } else {
                                "Looking for a room & flatmate"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    RoomieoButton(
                        text = if (profile.role == UserRole.HOST) "Switch to Seeker" else "Switch to Host",
                        onClick = onSwitchRole,
                        variant = RoomieoButtonVariant.AccentCoral
                    )
                }
            }

            // 3. Host Listing Card
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoomieoSectionHeader(
                        title = "Your Room Listing",
                        actionText = "Manage",
                        onActionClick = onManageListingClick
                    )
                    val listing = uiState.listing
                    if (listing != null) {
                        Text(
                            text = "${listing.flatType.displayName} • ${listing.roomType.displayName} in ${listing.area}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Rent Share: ₹${listing.rentShare}/mo • Available ${listing.availableDate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Have a spare room? Post your flat details and landlord rules to attract compatible flatmates.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RoomieoOutlinedButton(
                        text = if (listing != null) "Edit & Preview Listing" else "Create Room Listing",
                        onClick = onManageListingClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 4. Lifestyle & Preferences Summary
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoomieoSectionHeader(
                        title = "Lifestyle & Preferences",
                        actionText = "Edit",
                        onActionClick = onEditProfileClick
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        profile.lifestyle.food?.let {
                            RoomieoLifestyleChip(text = it.displayName, emoji = it.emoji, isSelected = true)
                        }
                        profile.lifestyle.sleepSchedule?.let {
                            RoomieoLifestyleChip(text = it.displayName, emoji = it.emoji, isSelected = false)
                        }
                        profile.lifestyle.smoking?.let {
                            RoomieoLifestyleChip(text = "Smoking: ${it.displayName}", emoji = it.emoji)
                        }
                        RoomieoLifestyleChip(
                            text = "Budget: ₹${profile.preferences.minBudget}–₹${profile.preferences.maxBudget}",
                            isSelected = true
                        )
                        RoomieoLifestyleChip(
                            text = "Preferred: ${profile.preferences.preferredGender}",
                            isSelected = false
                        )
                    }
                }
            }

            // 5. Settings & Safety Entry
            RoomieoOutlinedButton(
                text = "Settings, Privacy & Safety",
                onClick = onSettingsClick,
                leadingIcon = RoomieoIcons.Settings,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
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
            onVerificationClick = {},
            onSettingsClick = {}
        )
    }
}
