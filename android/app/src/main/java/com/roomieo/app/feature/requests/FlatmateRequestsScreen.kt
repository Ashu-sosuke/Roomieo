package com.roomieo.app.feature.requests

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoAvatarImage
import com.roomieo.app.core.designsystem.components.RoomieoBottomSheet
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoEmptyState
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoLoadingState
import com.roomieo.app.core.designsystem.components.RoomieoTextButton
import com.roomieo.app.core.designsystem.components.RoomieoTextField
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.StayDuration
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FlatmateRequestsScreen(
    onBackClick: () -> Unit,
    onOpenProfileDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FlatmateRequestsViewModel = remember { FlatmateRequestsViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    FlatmateRequestsContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onOpenCreateSheet = viewModel::openCreateSheet,
        onOpenProfileDetail = onOpenProfileDetail,
        modifier = modifier
    )

    if (uiState.isCreateSheetOpen) {
        CreateRequestBottomSheet(
            uiState = uiState,
            onAreaChange = viewModel::updateDraftArea,
            onBudgetChange = viewModel::updateDraftBudget,
            onDurationChange = viewModel::updateDraftDuration,
            onRoomTypeChange = viewModel::updateDraftRoomType,
            onNoteChange = viewModel::updateDraftNote,
            onPublish = viewModel::publishRequest,
            onDismiss = viewModel::closeCreateSheet
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlatmateRequestsContent(
    uiState: FlatmateRequestsUiState,
    onBackClick: () -> Unit,
    onOpenCreateSheet: () -> Unit,
    onOpenProfileDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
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
                title = "Flatmate Requests",
                onBackClick = onBackClick,
                actions = {
                    RoomieoTextButton(
                        text = "+ Post",
                        onClick = onOpenCreateSheet
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "Verified same-gender flatmate requests near you",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )

            when {
                uiState.isLoading -> {
                    RoomieoLoadingState(modifier = Modifier.weight(1f))
                }
                uiState.requests.isEmpty() -> {
                    RoomieoEmptyState(
                        title = "No requests yet",
                        description = "Post a flatmate request to let compatible people reach out.",
                        icon = RoomieoIcons.Home,
                        actionText = "Post a Request",
                        onActionClick = onOpenCreateSheet,
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(uiState.requests, key = { it.id }) { req ->
                            Card(
                                shape = RoomieoCardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = req.profileId != null) {
                                        req.profileId?.let(onOpenProfileDetail)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RoomieoAvatarImage(
                                            photoResId = req.avatarResId,
                                            name = req.requesterName,
                                            size = 52.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "${req.requesterName}, ${req.requesterAge}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (req.isVerified) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                                                }
                                            }
                                            Text(
                                                text = req.occupation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${currencyFormatter.format(req.budget)}/mo",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Text(
                                        text = req.note,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RoomieoLifestyleChip(text = "${req.preferredArea}, ${req.city}", isSelected = true)
                                        RoomieoLifestyleChip(text = req.stayDuration.displayName)
                                        RoomieoLifestyleChip(text = req.roomRequirement.displayName)
                                        RoomieoLifestyleChip(text = req.foodPreference.displayName)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateRequestBottomSheet(
    uiState: FlatmateRequestsUiState,
    onAreaChange: (String) -> Unit,
    onBudgetChange: (Int) -> Unit,
    onDurationChange: (StayDuration) -> Unit,
    onRoomTypeChange: (RoomType) -> Unit,
    onNoteChange: (String) -> Unit,
    onPublish: () -> Unit,
    onDismiss: () -> Unit
) {
    RoomieoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Post a Flatmate Request",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            RoomieoTextField(
                value = uiState.draftArea,
                onValueChange = onAreaChange,
                label = "Preferred Area",
                placeholder = "e.g. Rajpur Road, Jakhan"
            )

            Column {
                Text(
                    text = "Monthly Budget: ₹${uiState.draftBudget}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = uiState.draftBudget.toFloat(),
                    onValueChange = { onBudgetChange((it.toInt() / 500) * 500) },
                    valueRange = 4000f..30000f
                )
            }

            Text(text = "Stay Duration", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StayDuration.entries.forEach { dur ->
                    RoomieoLifestyleChip(
                        text = dur.displayName,
                        isSelected = uiState.draftDuration == dur,
                        onClick = { onDurationChange(dur) }
                    )
                }
            }

            Text(text = "Room Requirement", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RoomType.entries.forEach { room ->
                    RoomieoLifestyleChip(
                        text = room.displayName,
                        isSelected = uiState.draftRoomType == room,
                        onClick = { onRoomTypeChange(room) }
                    )
                }
            }

            RoomieoTextField(
                value = uiState.draftNote,
                onValueChange = onNoteChange,
                label = "Note",
                placeholder = "Share your routine or what you're looking for...",
                singleLine = false,
                maxLines = 3
            )

            RoomieoButton(
                text = "Publish Request",
                onClick = onPublish,
                variant = RoomieoButtonVariant.AccentCoral,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Preview(name = "Flatmate Requests", showBackground = true)
@Preview(name = "Flatmate Requests - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FlatmateRequestsPreview() {
    RoomieoTheme {
        FlatmateRequestsContent(
            uiState = FlatmateRequestsUiState(),
            onBackClick = {},
            onOpenCreateSheet = {},
            onOpenProfileDetail = {}
        )
    }
}
