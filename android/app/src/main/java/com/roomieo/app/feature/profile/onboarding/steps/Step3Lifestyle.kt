package com.roomieo.app.feature.profile.onboarding.steps

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.CleanlinessLevel
import com.roomieo.app.core.model.CookingPreference
import com.roomieo.app.core.model.DrinkingPreference
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.GuestPolicy
import com.roomieo.app.core.model.PetPreference
import com.roomieo.app.core.model.SleepSchedule
import com.roomieo.app.core.model.SmokingPreference
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Step3Lifestyle(
    uiState: ProfileOnboardingUiState,
    onFoodChanged: (FoodPreference) -> Unit,
    onSmokingChanged: (SmokingPreference) -> Unit,
    onDrinkingChanged: (DrinkingPreference) -> Unit,
    onSleepScheduleChanged: (SleepSchedule) -> Unit,
    onCleanlinessChanged: (CleanlinessLevel) -> Unit,
    onGuestsChanged: (GuestPolicy) -> Unit,
    onPetsChanged: (PetPreference) -> Unit,
    onCookingChanged: (CookingPreference) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        RoomieoSectionHeader(
            title = "Living Habits & Lifestyle",
            subtitle = "Crucial for daily compatibility in Indian homes"
        )

        // 1. Food
        LifestyleCategory(title = "Food Preference *") {
            FoodPreference.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.food == item,
                    onClick = { onFoodChanged(item) }
                )
            }
        }

        // 2. Sleep Schedule
        LifestyleCategory(title = "Sleep Schedule *") {
            SleepSchedule.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.sleepSchedule == item,
                    onClick = { onSleepScheduleChanged(item) }
                )
            }
        }

        // 3. Smoking
        LifestyleCategory(title = "Smoking *") {
            SmokingPreference.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.smoking == item,
                    onClick = { onSmokingChanged(item) }
                )
            }
        }

        // 4. Drinking
        LifestyleCategory(title = "Drinking") {
            DrinkingPreference.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.drinking == item,
                    onClick = { onDrinkingChanged(item) }
                )
            }
        }

        // 5. Cleanliness
        LifestyleCategory(title = "Cleanliness Routine") {
            CleanlinessLevel.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.cleanliness == item,
                    onClick = { onCleanlinessChanged(item) }
                )
            }
        }

        // 6. Guests Policy
        LifestyleCategory(title = "Guest Policy") {
            GuestPolicy.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.guests == item,
                    onClick = { onGuestsChanged(item) }
                )
            }
        }

        // 7. Pets
        LifestyleCategory(title = "Pets Preference") {
            PetPreference.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.pets == item,
                    onClick = { onPetsChanged(item) }
                )
            }
        }

        // 8. Cooking
        LifestyleCategory(title = "Cooking Habits") {
            CookingPreference.entries.forEach { item ->
                RoomieoLifestyleChip(
                    text = item.displayName,
                    emoji = item.emoji,
                    isSelected = uiState.cooking == item,
                    onClick = { onCookingChanged(item) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LifestyleCategory(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

@Preview(name = "Step 3 - Lifestyle", showBackground = true)
@Preview(name = "Step 3 - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun Step3LifestylePreview() {
    RoomieoTheme {
        Step3Lifestyle(
            uiState = ProfileOnboardingUiState(),
            onFoodChanged = {},
            onSmokingChanged = {},
            onDrinkingChanged = {},
            onSleepScheduleChanged = {},
            onCleanlinessChanged = {},
            onGuestsChanged = {},
            onPetsChanged = {},
            onCookingChanged = {}
        )
    }
}
