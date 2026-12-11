package com.roomieo.app.feature.filters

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoBottomSheet
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoFilterChip
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.model.CookingRuleFilter
import com.roomieo.app.core.model.DiscoverFilters
import com.roomieo.app.core.model.DrinkingPreference
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.GuestPolicy
import com.roomieo.app.core.model.PetPreference
import com.roomieo.app.core.model.SleepSchedule
import com.roomieo.app.core.model.SmokingPreference
import com.roomieo.app.core.model.StayType
import java.text.NumberFormat
import java.util.Locale

private val filterAreas = listOf(
    "Rajpur Road", "Jakhan", "Clement Town", "Karanpur",
    "EC Road", "Patel Nagar", "Dalanwala", "Ballupur", "Subhash Nagar", "Prem Nagar"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoveryFiltersSheet(
    initialFilters: DiscoverFilters,
    onApplyFilters: (DiscoverFilters) -> Unit,
    onResetFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(initialFilters) { mutableStateOf(initialFilters) }
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }
    val activeCount = draft.activeFilterCount()

    RoomieoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Discovery Filters",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (activeCount == 0) "Showing all profiles in ${draft.city}" else "$activeCount active filter${if (activeCount > 1) "s" else ""} selected",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            // Scrollable filter options
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Girls-only Mode Safety Toggle
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (draft.girlsOnlyMode) {
                            RoomieoCoralAccent.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Girls-Only Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Show only verified female flatmates & girls-only rooms",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = draft.girlsOnlyMode,
                            onCheckedChange = { draft = draft.copy(girlsOnlyMode = it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = RoomieoCoralAccent
                            )
                        )
                    }
                }

                // 2. Location (City & Areas)
                FilterSection(title = "Location • ${draft.city}") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filterAreas.forEach { area ->
                            val selected = area in draft.selectedAreas
                            RoomieoFilterChip(
                                text = area,
                                selected = selected,
                                onSelectedChange = {
                                    val updated = draft.selectedAreas.toMutableSet()
                                    if (selected) updated.remove(area) else updated.add(area)
                                    draft = draft.copy(selectedAreas = updated)
                                }
                            )
                        }
                    }
                }

                // 3. Budget Range
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly Budget",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${currencyFormatter.format(draft.minBudget)} – ${currencyFormatter.format(draft.maxBudget)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        RangeSlider(
                            value = draft.minBudget.toFloat()..draft.maxBudget.toFloat(),
                            onValueChange = { range ->
                                draft = draft.copy(
                                    minBudget = (range.start.toInt() / 500) * 500,
                                    maxBudget = (range.endInclusive.toInt() / 500) * 500
                                )
                            },
                            valueRange = 3000f..35000f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                // 4. Same-Gender Matching Policy Notice (No cross-gender filter exposed)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Same-Gender Matching Active",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Discovery automatically shows verified same-gender flatmates only.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 5. Food Preference
                FilterSection(title = "Food Preference") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            FoodPreference.VEGETARIAN,
                            FoodPreference.NON_VEGETARIAN,
                            FoodPreference.JAIN,
                            FoodPreference.EGGETARIAN
                        ).forEach { food ->
                            val selected = food in draft.foodPreferences
                            RoomieoLifestyleChip(
                                text = food.displayName,
                                emoji = food.emoji,
                                isSelected = selected,
                                onClick = {
                                    val updated = draft.foodPreferences.toMutableSet()
                                    if (selected) updated.remove(food) else updated.add(food)
                                    draft = draft.copy(foodPreferences = updated)
                                }
                            )
                        }
                    }
                }

                // 6. Cooking Rules
                FilterSection(title = "Cooking Rules") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CookingRuleFilter.entries.forEach { rule ->
                            RoomieoFilterChip(
                                text = rule.displayName,
                                selected = draft.cookingRule == rule,
                                onSelectedChange = { draft = draft.copy(cookingRule = rule) }
                            )
                        }
                    }
                }

                // 7. Lifestyle: Smoking, Drinking, Sleep, Pets, Guests
                FilterSection(title = "Smoking") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmokingPreference.entries.forEach { item ->
                            val selected = item in draft.smokingPreferences
                            RoomieoLifestyleChip(
                                text = item.displayName,
                                emoji = item.emoji,
                                isSelected = selected,
                                onClick = {
                                    val updated = draft.smokingPreferences.toMutableSet()
                                    if (selected) updated.remove(item) else updated.add(item)
                                    draft = draft.copy(smokingPreferences = updated)
                                }
                            )
                        }
                    }
                }

                FilterSection(title = "Drinking") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DrinkingPreference.entries.forEach { item ->
                            val selected = item in draft.drinkingPreferences
                            RoomieoLifestyleChip(
                                text = item.displayName,
                                emoji = item.emoji,
                                isSelected = selected,
                                onClick = {
                                    val updated = draft.drinkingPreferences.toMutableSet()
                                    if (selected) updated.remove(item) else updated.add(item)
                                    draft = draft.copy(drinkingPreferences = updated)
                                }
                            )
                        }
                    }
                }

                FilterSection(title = "Sleep Schedule") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SleepSchedule.entries.forEach { item ->
                            val selected = item in draft.sleepSchedules
                            RoomieoLifestyleChip(
                                text = item.displayName,
                                emoji = item.emoji,
                                isSelected = selected,
                                onClick = {
                                    val updated = draft.sleepSchedules.toMutableSet()
                                    if (selected) updated.remove(item) else updated.add(item)
                                    draft = draft.copy(sleepSchedules = updated)
                                }
                            )
                        }
                    }
                }

                FilterSection(title = "Pets") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PetPreference.entries.forEach { item ->
                            val selected = item in draft.petPreferences
                            RoomieoLifestyleChip(
                                text = item.displayName,
                                emoji = item.emoji,
                                isSelected = selected,
                                onClick = {
                                    val updated = draft.petPreferences.toMutableSet()
                                    if (selected) updated.remove(item) else updated.add(item)
                                    draft = draft.copy(petPreferences = updated)
                                }
                            )
                        }
                    }
                }

                FilterSection(title = "Guests") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GuestPolicy.entries.forEach { item ->
                            val selected = item in draft.guestPolicies
                            RoomieoLifestyleChip(
                                text = item.displayName,
                                emoji = item.emoji,
                                isSelected = selected,
                                onClick = {
                                    val updated = draft.guestPolicies.toMutableSet()
                                    if (selected) updated.remove(item) else updated.add(item)
                                    draft = draft.copy(guestPolicies = updated)
                                }
                            )
                        }
                    }
                }

                // 8. Stay Duration
                FilterSection(title = "Stay Duration") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(StayType.LONG_TERM, StayType.TEMPORARY, StayType.FLEXIBLE).forEach { type ->
                            val selected = type in draft.stayTypes
                            RoomieoFilterChip(
                                text = type.displayName,
                                selected = selected,
                                onSelectedChange = {
                                    val updated = draft.stayTypes.toMutableSet()
                                    if (selected) updated.remove(type) else updated.add(type)
                                    draft = draft.copy(stayTypes = updated)
                                }
                            )
                        }
                    }
                }

                // 9. Flat Rules
                FilterSection(title = "Flat & Society Rules") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoomieoFilterChip(
                            text = "Bachelors allowed",
                            selected = draft.bachelorsAllowedOnly,
                            onSelectedChange = { draft = draft.copy(bachelorsAllowedOnly = it) }
                        )
                        RoomieoFilterChip(
                            text = "Flexible landlord rules",
                            selected = draft.noStrictLandlordRules,
                            onSelectedChange = { draft = draft.copy(noStrictLandlordRules = it) }
                        )
                        RoomieoFilterChip(
                            text = "No society curfew",
                            selected = draft.noSocietyRestrictions,
                            onSelectedChange = { draft = draft.copy(noSocietyRestrictions = it) }
                        )
                    }
                }
            }

            // Sticky Bottom Action Bar
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoomieoOutlinedButton(
                    text = "Reset",
                    onClick = {
                        draft = DiscoverFilters()
                        onResetFilters()
                    },
                    modifier = Modifier.weight(1f)
                )
                RoomieoButton(
                    text = if (activeCount > 0) "Apply ($activeCount)" else "Apply Filters",
                    onClick = { onApplyFilters(draft) },
                    variant = RoomieoButtonVariant.PrimaryPurple,
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}

@Composable
private fun FilterSection(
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
        content()
    }
}
