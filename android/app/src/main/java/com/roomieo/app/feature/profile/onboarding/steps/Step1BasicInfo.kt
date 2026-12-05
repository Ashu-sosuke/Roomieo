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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTextField
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.Gender
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingUiState

val avatarOptions = listOf("👨‍💻", "👩‍💻", "👨‍🎓", "👩‍🎓", "🧑‍🎨", "👤", "🚀", "🎸")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Step1BasicInfo(
    uiState: ProfileOnboardingUiState,
    onAvatarChanged: (String) -> Unit,
    onFullNameChanged: (String) -> Unit,
    onAgeChanged: (String) -> Unit,
    onGenderChanged: (Gender) -> Unit,
    onCollegeOrWorkplaceChanged: (String) -> Unit,
    onOccupationChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onLocalityChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAvatarPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        RoomieoSectionHeader(
            title = "Basic Information",
            subtitle = "Tell potential flatmates who you are"
        )

        // Photo / Avatar Placeholder
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable { showAvatarPicker = !showAvatarPicker },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.avatarEmoji,
                        fontSize = 44.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (showAvatarPicker) "Close Avatar Selector" else "Tap to Change Avatar",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { showAvatarPicker = !showAvatarPicker }
                )

                // Avatar Options Grid
                if (showAvatarPicker) {
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoomieoCardShape
                            )
                            .padding(12.dp)
                    ) {
                        avatarOptions.forEach { emoji ->
                            val isSelected = emoji == uiState.avatarEmoji
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        onAvatarChanged(emoji)
                                        showAvatarPicker = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }
        }

        // Full Name
        RoomieoTextField(
            value = uiState.fullName,
            onValueChange = onFullNameChanged,
            label = "Full Name *",
            placeholder = "e.g. Aarav Sharma",
            leadingIcon = RoomieoIcons.Person,
            errorText = if (uiState.fullName.isBlank()) "Full name is required" else null,
            modifier = Modifier.fillMaxWidth()
        )

        // Age & Gender Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomieoTextField(
                value = uiState.age,
                onValueChange = onAgeChanged,
                label = "Age (18+) *",
                placeholder = "22",
                modifier = Modifier.weight(1f),
                errorText = if ((uiState.age.toIntOrNull() ?: 0) < 18) "Must be 18+" else null
            )

            Column(modifier = Modifier.weight(2f)) {
                Text(
                    text = "Gender *",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Gender.entries.forEach { g ->
                        val isSelected = uiState.gender == g
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable { onGenderChanged(g) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = g.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // College or Workplace
        RoomieoTextField(
            value = uiState.collegeOrWorkplace,
            onValueChange = onCollegeOrWorkplaceChanged,
            label = "College or Workplace",
            placeholder = "e.g. Graphic Era / Infosys",
            leadingIcon = RoomieoIcons.Home,
            modifier = Modifier.fillMaxWidth()
        )

        // Occupation
        RoomieoTextField(
            value = uiState.occupation,
            onValueChange = onOccupationChanged,
            label = "Occupation / Course",
            placeholder = "e.g. B.Tech CSE / Software Developer",
            modifier = Modifier.fillMaxWidth()
        )

        // City & Locality
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomieoTextField(
                value = uiState.city,
                onValueChange = onCityChanged,
                label = "City *",
                placeholder = "Dehradun",
                modifier = Modifier.weight(1f)
            )

            RoomieoTextField(
                value = uiState.locality,
                onValueChange = onLocalityChanged,
                label = "Locality / Area *",
                placeholder = "Rajpur Road",
                modifier = Modifier.weight(1f),
                errorText = if (uiState.locality.isBlank()) "Area is required" else null
            )
        }
    }
}

@Preview(name = "Step 1 - Basic Info", showBackground = true)
@Preview(name = "Step 1 - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun Step1BasicInfoPreview() {
    RoomieoTheme {
        Step1BasicInfo(
            uiState = ProfileOnboardingUiState(),
            onAvatarChanged = {},
            onFullNameChanged = {},
            onAgeChanged = {},
            onGenderChanged = {},
            onCollegeOrWorkplaceChanged = {},
            onOccupationChanged = {},
            onCityChanged = {},
            onLocalityChanged = {}
        )
    }
}
