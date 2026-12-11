package com.roomieo.app.feature.listing

import android.content.res.Configuration
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoPhotoCarousel
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTextButton
import com.roomieo.app.core.designsystem.components.RoomieoTextField
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.BathroomType
import com.roomieo.app.core.model.FlatType
import com.roomieo.app.core.model.FurnishedStatus
import com.roomieo.app.core.model.HostListing
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.StayDuration
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HostListingScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HostListingViewModel = remember { HostListingViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is HostListingNavigationEvent.SavedAndNavigateBack -> onBackClick()
            }
        }
    }

    HostListingContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onTogglePreview = viewModel::togglePreviewMode,
        onSaveListing = viewModel::saveListing,
        viewModel = viewModel,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HostListingContent(
    uiState: HostListingUiState,
    onBackClick: () -> Unit,
    onTogglePreview: () -> Unit,
    onSaveListing: () -> Unit,
    viewModel: HostListingViewModel?,
    modifier: Modifier = Modifier
) {
    val listing = uiState.listing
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
                title = if (uiState.isPreviewMode) "Listing Preview" else "Manage Room Listing",
                onBackClick = onBackClick,
                actions = {
                    RoomieoTextButton(
                        text = if (uiState.isPreviewMode) "Edit" else "Preview",
                        onClick = onTogglePreview
                    )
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
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    RoomieoButton(
                        text = if (uiState.isPreviewMode) "Save & Publish Listing" else "Save Listing",
                        onClick = onSaveListing,
                        enabled = uiState.isValid && !uiState.isSaving,
                        isLoading = uiState.isSaving,
                        variant = RoomieoButtonVariant.AccentCoral,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) { innerPadding ->
        if (uiState.isPreviewMode) {
            HostListingPreviewBody(
                listing = listing,
                currencyFormatter = currencyFormatter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Property Photos Mock Carousel
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoomieoSectionHeader(
                        title = "Property Photos",
                        subtitle = "Simulated room & common area gallery"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoomieoCardShape)
                    ) {
                        RoomieoPhotoCarousel(
                            slides = listing.propertyPhotos,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Location & Privacy Notice
                RoomieoSectionHeader(title = "Location")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoomieoTextField(
                        value = listing.city,
                        onValueChange = { viewModel?.updateCity(it) },
                        label = "City *",
                        modifier = Modifier.weight(1f)
                    )
                    RoomieoTextField(
                        value = listing.area,
                        onValueChange = { viewModel?.updateArea(it) },
                        label = "Area / Locality *",
                        modifier = Modifier.weight(1f)
                    )
                }

                RoomieoTextField(
                    value = listing.addressApproximation,
                    onValueChange = { viewModel?.updateAddressApprox(it) },
                    label = "Approximate Landmark *",
                    placeholder = "e.g. Near Pacific Mall, Rajpur Road",
                    helperText = "🔒 Exact address is never exposed publicly.",
                    modifier = Modifier.fillMaxWidth()
                )

                // Rent & Deposit
                RoomieoSectionHeader(title = "Rent & Deposit (₹)")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoomieoTextField(
                        value = if (listing.totalRent == 0) "" else listing.totalRent.toString(),
                        onValueChange = { viewModel?.updateTotalRent(it) },
                        label = "Total Rent",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    RoomieoTextField(
                        value = if (listing.rentShare == 0) "" else listing.rentShare.toString(),
                        onValueChange = { viewModel?.updateRentShare(it) },
                        label = "Rent Share *",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    RoomieoTextField(
                        value = if (listing.deposit == 0) "" else listing.deposit.toString(),
                        onValueChange = { viewModel?.updateDeposit(it) },
                        label = "Deposit",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Availability & Duration
                RoomieoTextField(
                    value = listing.availableDate,
                    onValueChange = { viewModel?.updateAvailableDate(it) },
                    label = "Available From",
                    placeholder = "e.g. Immediate / 1st Next Month",
                    modifier = Modifier.fillMaxWidth()
                )

                ChipGroupSection("Stay Duration") {
                    StayDuration.entries.forEach { dur ->
                        RoomieoLifestyleChip(
                            text = dur.displayName,
                            isSelected = listing.stayDuration == dur,
                            onClick = { viewModel?.updateStayDuration(dur) }
                        )
                    }
                }

                // Flat & Room Specs
                ChipGroupSection("Flat Type") {
                    FlatType.entries.forEach { ft ->
                        RoomieoLifestyleChip(
                            text = ft.displayName,
                            isSelected = listing.flatType == ft,
                            onClick = { viewModel?.updateFlatType(ft) }
                        )
                    }
                }

                ChipGroupSection("Room Type") {
                    listOf(RoomType.PRIVATE, RoomType.SHARED).forEach { rt ->
                        RoomieoLifestyleChip(
                            text = rt.displayName,
                            isSelected = listing.roomType == rt,
                            onClick = { viewModel?.updateRoomType(rt) }
                        )
                    }
                }

                ChipGroupSection("Total Flatmates") {
                    (1..5).forEach { count ->
                        RoomieoLifestyleChip(
                            text = "$count",
                            isSelected = listing.numberOfFlatmates == count,
                            onClick = { viewModel?.updateNumberOfFlatmates(count) }
                        )
                    }
                }

                ChipGroupSection("Furnished Status") {
                    FurnishedStatus.entries.forEach { fs ->
                        RoomieoLifestyleChip(
                            text = fs.displayName,
                            isSelected = listing.furnishedStatus == fs,
                            onClick = { viewModel?.updateFurnishedStatus(fs) }
                        )
                    }
                }

                ChipGroupSection("Bathrooms") {
                    BathroomType.entries.forEach { bt ->
                        RoomieoLifestyleChip(
                            text = bt.displayName,
                            isSelected = listing.bathrooms == bt,
                            onClick = { viewModel?.updateBathrooms(bt) }
                        )
                    }
                }

                // Rules & Restrictions
                RoomieoSectionHeader(title = "Landlord & Society Rules")
                RoomieoTextField(
                    value = listing.landlordRules,
                    onValueChange = { viewModel?.updateLandlordRules(it) },
                    label = "Landlord Rules",
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                RoomieoTextField(
                    value = listing.societyRestrictions,
                    onValueChange = { viewModel?.updateSocietyRestrictions(it) },
                    label = "Society Restrictions",
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Same-Gender Flatmate Policy Card (No opposite-gender option)
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Same-Gender Flatmate Only",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Your listing is automatically shown only to verified same-gender flatmates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Boolean Rule Toggles
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        RuleToggleRow("Bachelors allowed", listing.bachelorsAllowed) {
                            viewModel?.updateBachelorsAllowed(it)
                        }
                        RuleToggleRow("Non-veg allowed", listing.nonVegAllowed) {
                            viewModel?.updateNonVegAllowed(it)
                        }
                        RuleToggleRow("Non-veg cooking allowed", listing.nonVegCookingAllowed) {
                            viewModel?.updateNonVegCookingAllowed(it)
                        }
                        RuleToggleRow("Pets allowed", listing.petsAllowed) {
                            viewModel?.updatePetsAllowed(it)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HostListingPreviewBody(
    listing: HostListing,
    currencyFormatter: NumberFormat,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoomieoCardShape)
        ) {
            RoomieoPhotoCarousel(
                slides = listing.propertyPhotos,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${listing.flatType.displayName} • ${listing.roomType.displayName}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${listing.addressApproximation}, ${listing.city}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Card(
            shape = RoomieoCardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PreviewRow("Rent Share", "${currencyFormatter.format(listing.rentShare)}/month")
                PreviewRow("Total Flat Rent", "${currencyFormatter.format(listing.totalRent)}/month")
                PreviewRow("Deposit", currencyFormatter.format(listing.deposit))
                PreviewRow("Available From", listing.availableDate)
                PreviewRow("Stay Duration", listing.stayDuration.displayName)
                PreviewRow("Furnished", listing.furnishedStatus.displayName)
                PreviewRow("Bathroom", listing.bathrooms.displayName)
                PreviewRow("Flatmates", "${listing.numberOfFlatmates} people")
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                PreviewRow("Landlord Rules", listing.landlordRules)
                PreviewRow("Society Rules", listing.societyRestrictions)
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoomieoLifestyleChip(
                text = if (listing.bachelorsAllowed) "Bachelors Allowed" else "No Bachelors",
                isSelected = listing.bachelorsAllowed
            )
            RoomieoLifestyleChip(
                text = "Same-Gender Only",
                isSelected = true
            )
            RoomieoLifestyleChip(
                text = if (listing.nonVegCookingAllowed) "Non-veg Cooking OK" else "Veg-only Cooking",
                isSelected = listing.nonVegCookingAllowed
            )
            RoomieoLifestyleChip(
                text = if (listing.petsAllowed) "Pets Allowed" else "No Pets",
                isSelected = listing.petsAllowed
            )
        }
    }
}

@Composable
private fun PreviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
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
            modifier = Modifier.weight(0.58f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipGroupSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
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
private fun RuleToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = RoomieoCoralAccent)
        )
    }
}

@Preview(name = "Host Listing - Edit", showBackground = true)
@Preview(name = "Host Listing - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HostListingScreenPreview() {
    RoomieoTheme {
        HostListingContent(
            uiState = HostListingUiState(),
            onBackClick = {},
            onTogglePreview = {},
            onSaveListing = {},
            viewModel = null
        )
    }
}
