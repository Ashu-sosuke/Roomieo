package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignSystemShowcaseScreen(
    modifier: Modifier = Modifier
) {
    var selectedNav by remember { mutableStateOf(RoomieoNavDestination.Discover) }
    var phoneNumber by remember { mutableStateOf("9876543210") }
    var textValue by remember { mutableStateOf("Aarav Sharma") }
    var vegSelected by remember { mutableStateOf(true) }
    var nightOwlSelected by remember { mutableStateOf(false) }
    var filterSelected by remember { mutableStateOf(true) }
    var step by remember { mutableIntStateOf(2) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            RoomieoTopBar(
                title = "Roomieo Design System",
                actions = {
                    RoomieoVerifiedBadge(
                        size = VerifiedBadgeSize.Medium,
                        showText = true,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        },
        bottomBar = {
            RoomieoBottomNavigation(
                selectedDestination = selectedNav,
                onDestinationClick = { selectedNav = it },
                matchesBadgeCount = 3,
                chatsBadgeCount = 1
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Section 1: Brand & Headings
            Column {
                Text(
                    text = "Find your vibe. Share your space.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Roomieo Component Catalog (Milestone UI-1)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Section 2: Progress Indicator
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RoomieoSectionHeader(
                    title = "Step Progress Indicator",
                    subtitle = "Step $step of 5"
                )
                RoomieoProgressIndicator(currentStep = step, totalSteps = 5)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoomieoTextButton(
                        text = "Prev Step",
                        onClick = { if (step > 1) step-- }
                    )
                    RoomieoTextButton(
                        text = "Next Step",
                        onClick = { if (step < 5) step++ }
                    )
                }
            }

            // Section 3: Buttons
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RoomieoSectionHeader(
                    title = "Buttons & CTAs",
                    subtitle = "48dp touch targets, fully rounded"
                )
                RoomieoButton(
                    text = "Primary Purple Button",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                RoomieoButton(
                    text = "Get Started (Coral CTA)",
                    onClick = {},
                    variant = RoomieoButtonVariant.AccentCoral,
                    modifier = Modifier.fillMaxWidth()
                )
                RoomieoOutlinedButton(
                    text = "Outlined Neutral Button",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoomieoButton(
                        text = "Loading",
                        onClick = {},
                        isLoading = true,
                        modifier = Modifier.weight(1f)
                    )
                    RoomieoButton(
                        text = "Disabled",
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Section 4: Inputs & Phone Field
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RoomieoSectionHeader(
                    title = "Text & Phone Inputs",
                    subtitle = "18dp rounded corners, India +91 badge"
                )
                RoomieoPhoneField(
                    phoneNumber = phoneNumber,
                    onPhoneNumberChange = { phoneNumber = it },
                    modifier = Modifier.fillMaxWidth()
                )
                RoomieoTextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    label = "Full Name",
                    placeholder = "Enter your full name",
                    leadingIcon = RoomieoIcons.Person,
                    showClearButton = true,
                    onClearClick = { textValue = "" },
                    modifier = Modifier.fillMaxWidth()
                )
                RoomieoTextField(
                    value = "",
                    onValueChange = {},
                    label = "College / Workplace",
                    placeholder = "e.g. Graphic Era University",
                    errorText = "This field is required",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 5: Badges & Chips
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RoomieoSectionHeader(
                    title = "Badges & Lifestyle Tags",
                    subtitle = "Verified trust promises & habits"
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small, showText = true)
                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Medium, showText = true)
                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Large, showText = true)
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoomieoLifestyleChip(
                        text = "Vegetarian",
                        emoji = "🥦",
                        isSelected = vegSelected,
                        onClick = { vegSelected = !vegSelected }
                    )
                    RoomieoLifestyleChip(
                        text = "Night Owl",
                        emoji = "🦉",
                        isSelected = nightOwlSelected,
                        onClick = { nightOwlSelected = !nightOwlSelected }
                    )
                    RoomieoLifestyleChip(
                        text = "Non-smoker",
                        emoji = "🚭",
                        isSelected = false
                    )
                    RoomieoLifestyleChip(
                        text = "Pet Friendly",
                        emoji = "🐾",
                        isSelected = true
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoomieoFilterChip(
                        text = "Girls Only",
                        selected = filterSelected,
                        onSelectedChange = { filterSelected = it }
                    )
                    RoomieoFilterChip(
                        text = "Bachelors Allowed",
                        selected = !filterSelected,
                        onSelectedChange = { filterSelected = !it }
                    )
                }
            }

            // Section 6: Cards & Dialog preview
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RoomieoSectionHeader(
                    title = "Cards & Dialogs",
                    subtitle = "24dp radius cards, 28dp radius dialogs"
                )
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Person-First Discovery Card",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cards use 24dp rounded corners with subtle elevation and spacious layout.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        RoomieoButton(
                            text = "Test Dialog",
                            onClick = { showDialog = true },
                            variant = RoomieoButtonVariant.AccentCoral
                        )
                    }
                }
            }

            // Section 7: States Preview Box
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RoomieoSectionHeader(
                    title = "Screen States",
                    subtitle = "Loading, Empty, and Error states"
                )
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RoomieoEmptyState(
                        title = "You're all caught up",
                        description = "Adjust filters to discover more people in Dehradun.",
                        actionText = "Adjust Filters",
                        onActionClick = {},
                        modifier = Modifier.height(280.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (showDialog) {
            RoomieoDialog(
                title = "Block or Report User",
                message = "Are you sure you want to proceed? This will remove this user from your discovery.",
                icon = RoomieoIcons.Warning,
                isDestructive = true,
                confirmText = "Block User",
                onConfirm = { showDialog = false },
                onDismiss = { showDialog = false }
            )
        }
    }
}

@Preview(name = "Showcase - Light", showBackground = true)
@Preview(name = "Showcase - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DesignSystemShowcasePreview() {
    RoomieoTheme {
        DesignSystemShowcaseScreen()
    }
}
