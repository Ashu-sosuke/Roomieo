package com.roomieo.app.feature.discover

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.components.RoomieoPhotoCarousel
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoDialogShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverProfile
import java.text.NumberFormat
import java.util.Locale

private val reportReasons = listOf(
    "Fake profile",
    "Broker",
    "Harassment",
    "Spam",
    "Inappropriate behavior",
    "Other"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileDetailScreen(
    profile: DiscoverProfile,
    onBackClick: () -> Unit,
    onLikeClick: () -> Unit,
    onSkipClick: () -> Unit,
    onReportConfirm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showReportDialog by remember { mutableStateOf(false) }
    var selectedReason by remember { mutableStateOf(reportReasons.first()) }

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RoomieoTopBar(
                title = "${profile.fullName}, ${profile.age}",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = { showReportDialog = true }) {
                        Icon(
                            imageVector = RoomieoIcons.Warning,
                            contentDescription = "Report user",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🔒 Chat opens after a mutual match.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoomieoOutlinedButton(
                            text = "Skip",
                            onClick = onSkipClick,
                            leadingIcon = RoomieoIcons.Close,
                            modifier = Modifier.weight(1f)
                        )
                        RoomieoButton(
                            text = "Like",
                            onClick = onLikeClick,
                            leadingIcon = RoomieoIcons.Heart,
                            variant = RoomieoButtonVariant.AccentCoral,
                            modifier = Modifier.weight(1.4f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Photos Carousel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoomieoCardShape)
            ) {
                RoomieoPhotoCarousel(
                    slides = profile.photoSlides,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 2, 3, 4: Name + Age + Verified + College/Work
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${profile.fullName}, ${profile.age}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (profile.isVerified) {
                            Spacer(modifier = Modifier.width(10.dp))
                            RoomieoVerifiedBadge(size = VerifiedBadgeSize.Medium, showText = true)
                        }
                    }

                    Text(
                        text = "${profile.occupation} • ${profile.collegeOrWorkplace}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${profile.area}, ${profile.city} (${profile.distanceKm} km away)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // 5. About Me
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoomieoSectionHeader(title = "About Me")
                        Text(
                            text = profile.aboutMe,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 6. Interests
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoomieoSectionHeader(title = "Interests")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        profile.interests.forEach { interest ->
                            RoomieoLifestyleChip(text = interest, isSelected = true)
                        }
                    }
                }

                // 7, 8, 9: Lifestyle, Food Preferences & Habits
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoomieoSectionHeader(title = "Lifestyle & Habits")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoomieoLifestyleChip(
                                text = "Food: ${profile.foodPreference.displayName}",
                                emoji = profile.foodPreference.emoji,
                                isSelected = true
                            )
                            RoomieoLifestyleChip(
                                text = profile.sleepSchedule.displayName,
                                emoji = profile.sleepSchedule.emoji
                            )
                            RoomieoLifestyleChip(
                                text = "Smoking: ${profile.smoking.displayName}",
                                emoji = profile.smoking.emoji
                            )
                            RoomieoLifestyleChip(
                                text = "Drinking: ${profile.drinking.displayName}",
                                emoji = profile.drinking.emoji
                            )
                            RoomieoLifestyleChip(
                                text = profile.cleanliness.displayName,
                                emoji = profile.cleanliness.emoji
                            )
                            RoomieoLifestyleChip(
                                text = "Guests: ${profile.guests.displayName}",
                                emoji = profile.guests.emoji
                            )
                            RoomieoLifestyleChip(
                                text = profile.pets.displayName,
                                emoji = profile.pets.emoji
                            )
                            RoomieoLifestyleChip(
                                text = profile.cooking.displayName,
                                emoji = profile.cooking.emoji
                            )
                        }
                    }
                }

                // 10. Looking For
                if (profile.lookingFor.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        RoomieoSectionHeader(title = "Looking For")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            profile.lookingFor.forEach { vibe ->
                                RoomieoLifestyleChip(text = vibe, isSelected = false)
                            }
                        }
                    }
                }

                // 11–18: Flat & Stay Information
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
                            title = if (profile.flatDetails != null) "Flat & Room Details" else "Stay Details"
                        )

                        val flat = profile.flatDetails
                        DetailRow(
                            label = if (flat != null) "Rent Share" else "Monthly Budget",
                            value = "${currencyFormatter.format(flat?.rentShare ?: profile.monthlyBudget)}/month"
                        )
                        if (flat != null) {
                            DetailRow(label = "Security Deposit", value = currencyFormatter.format(flat.deposit))
                            DetailRow(label = "Flat & Room Type", value = "${flat.flatType} • ${flat.roomType.displayName}")
                            DetailRow(label = "Furnished Status", value = flat.furnishedStatus)
                            DetailRow(label = "Bathroom", value = flat.bathrooms)
                        }
                        DetailRow(label = "Area", value = "${profile.area}, ${profile.city}")
                        DetailRow(label = "Move-in Date", value = flat?.availableFrom ?: profile.moveInDate)
                        DetailRow(label = "Stay Duration", value = "${profile.stayDuration.displayName} (${profile.stayType.displayName})")

                        if (flat != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            DetailRow(label = "Landlord Rules", value = flat.landlordRules)
                            DetailRow(label = "Society Restrictions", value = flat.societyRestrictions)

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoomieoLifestyleChip(
                                    text = if (flat.bachelorsAllowed) "Bachelors Allowed" else "No Bachelors",
                                    isSelected = flat.bachelorsAllowed
                                )
                                RoomieoLifestyleChip(
                                    text = if (flat.nonVegCookingAllowed) "Non-veg Cooking OK" else "Veg-only Cooking",
                                    isSelected = flat.nonVegCookingAllowed
                                )
                                RoomieoLifestyleChip(
                                    text = if (flat.petsAllowed) "Pets Allowed" else "No Pets",
                                    isSelected = flat.petsAllowed
                                )
                            }
                        }
                    }
                }

                // Report Action Card
                TextButton(
                    onClick = { showReportDialog = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = RoomieoIcons.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Report ${profile.fullName}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            shape = RoomieoDialogShape,
            title = {
                Text(
                    text = "Report ${profile.fullName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Select a reason. This profile will be hidden from your Discover feed immediately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    reportReasons.forEach { reason ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReason = reason }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = reason, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                RoomieoButton(
                    text = "Submit Report",
                    onClick = {
                        showReportDialog = false
                        onReportConfirm(selectedReason)
                    },
                    variant = RoomieoButtonVariant.AccentCoral
                )
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Preview(name = "Profile Detail - Light", showBackground = true)
@Preview(name = "Profile Detail - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileDetailScreenPreview() {
    RoomieoTheme {
        ProfileDetailScreen(
            profile = MockDiscoverData.profiles.first(),
            onBackClick = {},
            onLikeClick = {},
            onSkipClick = {},
            onReportConfirm = {}
        )
    }
}
