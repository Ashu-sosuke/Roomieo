package com.roomieo.app.feature.profile.onboarding.steps

import android.content.res.Configuration
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.StayDuration
import com.roomieo.app.core.model.StayType
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingUiState
import java.text.NumberFormat
import java.util.Locale

val moveInOptions = listOf("Immediate", "Within 15 days", "Next month", "Flexible")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Step4StayDetails(
    uiState: ProfileOnboardingUiState,
    onMoveInDateChanged: (String) -> Unit,
    onStayDurationChanged: (StayDuration) -> Unit,
    onMonthlyBudgetChanged: (Int) -> Unit,
    onLookingForRoomChanged: (RoomType) -> Unit,
    onStayTypeChanged: (StayType) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencyFormatter = rememberCurrencyFormatter()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        RoomieoSectionHeader(
            title = "Stay Details & Budget",
            subtitle = "Match with flatmates whose timeline and budget align"
        )

        // 1. Monthly Budget Slider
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
                        text = "Monthly Rent Budget",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = currencyFormatter.format(uiState.monthlyBudget.toLong()),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Slider(
                    value = uiState.monthlyBudget.toFloat(),
                    onValueChange = { onMonthlyBudgetChanged(it.toInt()) },
                    valueRange = 3000f..40000f,
                    steps = 36, // ~1000 increment
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "₹3,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "₹20,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "₹40,000+", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 2. Room Type
        StayDetailCategory(title = "Room Preference") {
            RoomType.entries.forEach { type ->
                RoomieoLifestyleChip(
                    text = type.displayName,
                    isSelected = uiState.lookingForRoom == type,
                    onClick = { onLookingForRoomChanged(type) }
                )
            }
        }

        // 3. Stay Duration
        StayDetailCategory(title = "Expected Stay Duration") {
            StayDuration.entries.forEach { duration ->
                RoomieoLifestyleChip(
                    text = duration.displayName,
                    isSelected = uiState.stayDuration == duration,
                    onClick = { onStayDurationChanged(duration) }
                )
            }
        }

        // 4. Stay Type
        StayDetailCategory(title = "Stay Commitment") {
            StayType.entries.forEach { type ->
                RoomieoLifestyleChip(
                    text = type.displayName,
                    isSelected = uiState.stayType == type,
                    onClick = { onStayTypeChanged(type) }
                )
            }
        }

        // 5. Move-in Date
        StayDetailCategory(title = "Move-in Timeline") {
            moveInOptions.forEach { opt ->
                RoomieoLifestyleChip(
                    text = opt,
                    isSelected = uiState.moveInDate == opt,
                    onClick = { onMoveInDateChanged(opt) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StayDetailCategory(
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

@Composable
fun rememberCurrencyFormatter(): NumberFormat {
    return NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }
}

@Preview(name = "Step 4 - Stay Details", showBackground = true)
@Preview(name = "Step 4 - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun Step4StayDetailsPreview() {
    RoomieoTheme {
        Step4StayDetails(
            uiState = ProfileOnboardingUiState(),
            onMoveInDateChanged = {},
            onStayDurationChanged = {},
            onMonthlyBudgetChanged = {},
            onLookingForRoomChanged = {},
            onStayTypeChanged = {}
        )
    }
}
