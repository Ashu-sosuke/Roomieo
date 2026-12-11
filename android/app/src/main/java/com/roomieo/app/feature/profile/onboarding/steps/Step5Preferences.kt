package com.roomieo.app.feature.profile.onboarding.steps

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoFilterChip
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingUiState

val dehradunAreas = listOf(
    "Rajpur Road", "Jakhan", "Clement Town", "Karanpur",
    "EC Road", "Patel Nagar", "Subhash Nagar", "Dalanwala"
)

val genderOptions = listOf("Same-gender only")
val foodPrefOptions = listOf("No preference", "Veg only", "Non-veg allowed", "Jain food")
val smokingPrefOptions = listOf("No preference", "Non-smoker only", "Smoking okay")
val petPrefOptions = listOf("No preference", "Pet friendly only", "No pets")
val sleepPrefOptions = listOf("No preference", "Early birds", "Night owls")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Step5Preferences(
    uiState: ProfileOnboardingUiState,
    onPreferredGenderChanged: (String) -> Unit,
    onTogglePreferredArea: (String) -> Unit,
    onBudgetRangeChanged: (min: Int, max: Int) -> Unit,
    onPrefFoodChanged: (String) -> Unit,
    onPrefSmokingChanged: (String) -> Unit,
    onPrefPetsChanged: (String) -> Unit,
    onPrefSleepChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencyFormatter = rememberCurrencyFormatter()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        RoomieoSectionHeader(
            title = "Flatmate Preferences",
            subtitle = "Set your ideal roommate filters (optional & customizable)"
        )

        // 1. Same-Gender Matching Eligibility (Mandatory Policy)
        Card(
            shape = RoomieoCardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Same-Gender Roommate Matching",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Roomieo connects male users with male flatmates and female users with female flatmates only.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2. Preferred Areas (Dehradun localities)
        PreferenceCategory(title = "Preferred Localities / Areas") {
            dehradunAreas.forEach { area ->
                val isSelected = uiState.preferredAreas.contains(area)
                RoomieoFilterChip(
                    text = area,
                    selected = isSelected,
                    onSelectedChange = { onTogglePreferredArea(area) }
                )
            }
        }

        // 3. Rent Budget Range
        Card(
            shape = RoomieoCardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Preferred Budget Range",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${currencyFormatter.format(uiState.minBudget.toLong())} – ${currencyFormatter.format(uiState.maxBudget.toLong())}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                RangeSlider(
                    value = uiState.minBudget.toFloat()..uiState.maxBudget.toFloat(),
                    onValueChange = { range ->
                        onBudgetRangeChanged(range.start.toInt(), range.endInclusive.toInt())
                    },
                    valueRange = 3000f..40000f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 4. Food Preference Filter
        PreferenceCategory(title = "Food Preference in Flat") {
            foodPrefOptions.forEach { opt ->
                RoomieoLifestyleChip(
                    text = opt,
                    isSelected = uiState.prefFood == opt,
                    onClick = { onPrefFoodChanged(opt) }
                )
            }
        }

        // 5. Smoking Preference Filter
        PreferenceCategory(title = "Smoking Tolerance") {
            smokingPrefOptions.forEach { opt ->
                RoomieoLifestyleChip(
                    text = opt,
                    isSelected = uiState.prefSmoking == opt,
                    onClick = { onPrefSmokingChanged(opt) }
                )
            }
        }

        // 6. Pets Preference Filter
        PreferenceCategory(title = "Pets Preference") {
            petPrefOptions.forEach { opt ->
                RoomieoLifestyleChip(
                    text = opt,
                    isSelected = uiState.prefPets == opt,
                    onClick = { onPrefPetsChanged(opt) }
                )
            }
        }

        // 7. Sleep Schedule Filter
        PreferenceCategory(title = "Sleep Routine Compatibility") {
            sleepPrefOptions.forEach { opt ->
                RoomieoLifestyleChip(
                    text = opt,
                    isSelected = uiState.prefSleep == opt,
                    onClick = { onPrefSleepChanged(opt) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreferenceCategory(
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

@Preview(name = "Step 5 - Preferences", showBackground = true)
@Preview(name = "Step 5 - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun Step5PreferencesPreview() {
    RoomieoTheme {
        Step5Preferences(
            uiState = ProfileOnboardingUiState(),
            onPreferredGenderChanged = {},
            onTogglePreferredArea = {},
            onBudgetRangeChanged = { _, _ -> },
            onPrefFoodChanged = {},
            onPrefSmokingChanged = {},
            onPrefPetsChanged = {},
            onPrefSleepChanged = {}
        )
    }
}
