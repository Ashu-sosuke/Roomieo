package com.roomieo.app.feature.profile.onboarding.steps

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTextField
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingUiState

val allInterests = listOf(
    "Gaming", "Fitness", "Movies", "Music", "Reading", "Travel",
    "Cooking", "Photography", "Sports", "Tech", "Art", "Socializing"
)

val allLookingForVibes = listOf(
    "Friendly flatmate",
    "Peaceful environment",
    "Shared activities",
    "Long-term friendship",
    "Privacy and independence"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Step2AboutMe(
    uiState: ProfileOnboardingUiState,
    onBioChanged: (String) -> Unit,
    onToggleInterest: (String) -> Unit,
    onToggleLookingForVibe: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        RoomieoSectionHeader(
            title = "About Yourself",
            subtitle = "Help flatmates understand your personality"
        )

        // Bio section
        Column {
            RoomieoTextField(
                value = uiState.bio,
                onValueChange = onBioChanged,
                label = "About Me (Bio) *",
                placeholder = "Write a few lines about your routine, hobbies, and what you're like to live with...",
                singleLine = false,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (uiState.bio.isBlank()) "Bio is required" else "Be genuine and friendly",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uiState.bio.isBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${uiState.bio.length}/250",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uiState.bio.length >= 240) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Interests Section
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Your Interests (Select at least 1) *",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allInterests.forEach { interest ->
                    val isSelected = uiState.selectedInterests.contains(interest)
                    RoomieoLifestyleChip(
                        text = interest,
                        isSelected = isSelected,
                        onClick = { onToggleInterest(interest) }
                    )
                }
            }
        }

        // What I'm Looking For Section
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "What You're Looking For in a Flatmate",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allLookingForVibes.forEach { vibe ->
                    val isSelected = uiState.selectedLookingForVibe.contains(vibe)
                    RoomieoLifestyleChip(
                        text = vibe,
                        isSelected = isSelected,
                        onClick = { onToggleLookingForVibe(vibe) }
                    )
                }
            }
        }
    }
}

@Preview(name = "Step 2 - About Me", showBackground = true)
@Preview(name = "Step 2 - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun Step2AboutMePreview() {
    RoomieoTheme {
        Step2AboutMe(
            uiState = ProfileOnboardingUiState(),
            onBioChanged = {},
            onToggleInterest = {},
            onToggleLookingForVibe = {}
        )
    }
}
