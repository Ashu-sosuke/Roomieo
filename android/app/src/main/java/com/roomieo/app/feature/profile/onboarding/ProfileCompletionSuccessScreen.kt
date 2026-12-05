package com.roomieo.app.feature.profile.onboarding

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoSuccess
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.core.model.VerificationStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCompletionSuccessScreen(
    profile: UserProfile,
    onExploreRoomieo: () -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completionPercentage = profile.calculateCompletionPercentage().coerceAtLeast(85)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success icon with animated celebration glow
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(RoomieoSuccess.copy(alpha = 0.15f))
                    .border(2.dp, RoomieoSuccess, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RoomieoIcons.Check,
                    contentDescription = null,
                    tint = RoomieoSuccess,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "You're All Set!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Your Roomieo profile is ready for discovery.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Percentage badge & Role pill
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(RoomieoPurplePrimary)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$completionPercentage% Profile Complete",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(RoomieoCoralAccent.copy(alpha = 0.15f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Role: ${profile.role.name}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = RoomieoCoralAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Profile Preview Card
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = profile.avatarEmoji, fontSize = 34.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${profile.fullName}, ${profile.age}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (profile.verification.status != VerificationStatus.NOT_VERIFIED) {
                                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                                }
                            }

                            Text(
                                text = "${profile.locality}, ${profile.city}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (profile.collegeOrWorkplace.isNotBlank()) {
                                Text(
                                    text = profile.collegeOrWorkplace,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (profile.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "\"${profile.bio}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Key lifestyle chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        profile.lifestyle.food?.let {
                            RoomieoLifestyleChip(text = it.displayName, emoji = it.emoji, isSelected = true)
                        }
                        profile.lifestyle.sleepSchedule?.let {
                            RoomieoLifestyleChip(text = it.displayName, emoji = it.emoji, isSelected = false)
                        }
                        profile.lifestyle.smoking?.let {
                            RoomieoLifestyleChip(text = it.displayName, emoji = it.emoji, isSelected = false)
                        }
                        RoomieoLifestyleChip(
                            text = "Budget: ₹${profile.stayDetails.monthlyBudget}/mo",
                            isSelected = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Explore CTA
            RoomieoButton(
                text = "Explore Roomieo",
                onClick = onExploreRoomieo,
                variant = RoomieoButtonVariant.AccentCoral,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            RoomieoOutlinedButton(
                text = "Edit Profile Details",
                onClick = onEditProfile,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Completion - Success Light", showBackground = true)
@Preview(name = "Completion - Success Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileCompletionSuccessScreenPreview() {
    RoomieoTheme {
        ProfileCompletionSuccessScreen(
            profile = UserProfile(
                id = "demo-1",
                fullName = "Aarav Sharma",
                age = 22,
                gender = Gender.MALE,
                collegeOrWorkplace = "Graphic Era University",
                occupation = "Software Engineer",
                locality = "Rajpur Road",
                bio = "Passionate about building cool products, hiking in Mussoorie and peaceful living.",
                role = UserRole.SEEKER
            ),
            onExploreRoomieo = {},
            onEditProfile = {}
        )
    }
}
