package com.roomieo.app.feature.profile.onboarding.steps

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTextField
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoSuccess
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.VerificationStatus
import com.roomieo.app.core.model.VerificationType
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingUiState

@Composable
fun Step6Verification(
    uiState: ProfileOnboardingUiState,
    onVerificationMethodChanged: (VerificationType) -> Unit,
    onInstitutionNameChanged: (String) -> Unit,
    onWorkEmailChanged: (String) -> Unit,
    onLinkedInUrlChanged: (String) -> Unit,
    onSubmitVerification: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        RoomieoSectionHeader(
            title = "Let's Build Trust",
            subtitle = "Verified profiles get 4x more match responses"
        )

        // Status Card if already submitted or verified
        if (uiState.verificationStatus != VerificationStatus.NOT_VERIFIED) {
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (uiState.verificationStatus == VerificationStatus.VERIFIED) {
                        RoomieoSuccess.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Medium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Status: ${uiState.verificationStatus.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (uiState.verificationStatus == VerificationStatus.VERIFIED) {
                                "Your institutional identity has been successfully verified."
                            } else {
                                "Your documents are securely under review by our community team."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Method Selector Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VerificationType.entries.forEach { method ->
                val isSelected = uiState.verificationMethod == method
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                        .clickable { onVerificationMethodChanged(method) }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = method.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Dynamic Form Based on Selected Method
        Card(
            shape = RoomieoCardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (uiState.verificationMethod) {
                    VerificationType.COLLEGE_ID -> {
                        Text(
                            text = "College Student / Alumni Verification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        RoomieoTextField(
                            value = uiState.institutionName,
                            onValueChange = onInstitutionNameChanged,
                            label = "University / College Name",
                            placeholder = "e.g. Graphic Era University, Dehradun",
                            leadingIcon = RoomieoIcons.Home,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Mock Document Upload Placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = RoomieoIcons.Check,
                                    contentDescription = null,
                                    tint = RoomieoPurplePrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Mock Document Attached: ${uiState.collegeDocPlaceholder}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Simulated college ID card preview",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        RoomieoButton(
                            text = "Submit College ID for Review",
                            onClick = onSubmitVerification,
                            isLoading = uiState.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    VerificationType.WORK_EMAIL -> {
                        Text(
                            text = "Working Professional Verification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        RoomieoTextField(
                            value = uiState.workEmail,
                            onValueChange = onWorkEmailChanged,
                            label = "Work Email Address",
                            placeholder = "e.g. yourname@company.com",
                            leadingIcon = RoomieoIcons.Email,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "We will send a simulated confirmation link to your professional email domain.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        RoomieoButton(
                            text = "Verify Work Email",
                            onClick = onSubmitVerification,
                            isLoading = uiState.isLoading,
                            variant = RoomieoButtonVariant.AccentCoral,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    VerificationType.LINKEDIN -> {
                        Text(
                            text = "LinkedIn Profile Verification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        RoomieoTextField(
                            value = uiState.linkedInUrl,
                            onValueChange = onLinkedInUrlChanged,
                            label = "LinkedIn Profile URL",
                            placeholder = "https://linkedin.com/in/your-profile",
                            leadingIcon = RoomieoIcons.Person,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Our review team will verify your public profile details match your account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        RoomieoButton(
                            text = "Submit LinkedIn Profile",
                            onClick = onSubmitVerification,
                            isLoading = uiState.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Trust Reassurance & DPDP Notice
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🔒 Your Privacy is Protected",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your verification documents are private and are never displayed on your profile. Roomieo never requests, stores, or processes Aadhaar or sensitive national ID numbers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Step 6 - Verification", showBackground = true)
@Preview(name = "Step 6 - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun Step6VerificationPreview() {
    RoomieoTheme {
        Step6Verification(
            uiState = ProfileOnboardingUiState(),
            onVerificationMethodChanged = {},
            onInstitutionNameChanged = {},
            onWorkEmailChanged = {},
            onLinkedInUrlChanged = {},
            onSubmitVerification = {}
        )
    }
}
