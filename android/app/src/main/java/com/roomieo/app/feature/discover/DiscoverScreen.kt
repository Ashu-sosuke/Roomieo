package com.roomieo.app.feature.discover

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoEmptyState
import com.roomieo.app.core.designsystem.components.RoomieoErrorState
import com.roomieo.app.core.designsystem.components.RoomieoLoadingState
import com.roomieo.app.core.designsystem.components.RoomieoLogoMark
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoDialogShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.SwipeDirection
import com.roomieo.app.feature.filters.DiscoveryFiltersSheet

@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel,
    onOpenProfileDetail: (String) -> Unit,
    onMutualMatch: (DiscoverProfile) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        uiState.statusBannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(uiState.matchedProfile) {
        uiState.matchedProfile?.let { matched ->
            viewModel.dismissMatchModal()
            onMutualMatch(matched)
        }
    }

    DiscoverContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onSwipe = viewModel::swipeCurrentProfile,
        onOpenProfileDetail = onOpenProfileDetail,
        onOpenFilters = viewModel::openFilterSheet,
        onOpenNotifications = viewModel::openNotificationsSheet,
        onTryAgain = viewModel::tryAgainResetDeck,
        onRetryLoad = { viewModel.loadProfiles(showLoadingIndicator = true) },
        modifier = modifier
    )

    if (uiState.isFilterSheetOpen) {
        DiscoveryFiltersSheet(
            initialFilters = uiState.filters,
            onApplyFilters = viewModel::applyFilters,
            onResetFilters = viewModel::resetFilters,
            onDismiss = viewModel::closeFilterSheet
        )
    }

    if (uiState.isNotificationsSheetOpen) {
        AlertDialog(
            onDismissRequest = viewModel::closeNotificationsSheet,
            shape = RoomieoDialogShape,
            title = {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NotificationPreviewItem(
                        title = "Welcome to Roomieo!",
                        subtitle = "Complete verification to boost your profile visibility."
                    )
                    NotificationPreviewItem(
                        title = "New people in Dehradun",
                        subtitle = "22 verified flatmates are active near Rajpur Road & Clement Town."
                    )
                }
            },
            confirmButton = {
                RoomieoButton(
                    text = "Got it",
                    onClick = viewModel::closeNotificationsSheet
                )
            }
        )
    }
}

@Composable
fun DiscoverContent(
    uiState: DiscoverUiState,
    snackbarHostState: SnackbarHostState,
    onSwipe: (SwipeDirection) -> Unit,
    onOpenProfileDetail: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenNotifications: () -> Unit,
    onTryAgain: () -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand Logo + Wordmark
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoomieoLogoMark(size = 28.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Roomieo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // City / Area Pill
                val areaLabel = when {
                    uiState.filters.selectedAreas.isEmpty() -> "${uiState.filters.city} • All"
                    uiState.filters.selectedAreas.size == 1 -> uiState.filters.selectedAreas.first()
                    else -> "${uiState.filters.city} • ${uiState.filters.selectedAreas.size} areas"
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                        .clickable(onClick = onOpenFilters)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "📍 $areaLabel",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Filter & Notifications
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenFilters) {
                        if (uiState.activeFilterCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = RoomieoCoralAccent) {
                                        Text(text = uiState.activeFilterCount.toString())
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = RoomieoIcons.Filter,
                                    contentDescription = "Filters",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            Icon(
                                imageVector = RoomieoIcons.Filter,
                                contentDescription = "Filters",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    IconButton(onClick = onOpenNotifications) {
                        Icon(
                            imageVector = RoomieoIcons.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface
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
                .padding(horizontal = 16.dp)
        ) {
            // Section Title & Subtitle
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = "Discover",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Find someone you'll love living with.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading -> {
                    RoomieoLoadingState(
                        message = "Finding compatible flatmates in ${uiState.filters.city}...",
                        modifier = Modifier.weight(1f)
                    )
                }

                uiState.errorMessage != null -> {
                    RoomieoErrorState(
                        title = "Couldn't load profiles",
                        description = uiState.errorMessage,
                        onRetry = onRetryLoad,
                        modifier = Modifier.weight(1f)
                    )
                }

                uiState.isEmpty -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        RoomieoEmptyState(
                            title = "You're all caught up.",
                            description = "Adjust your filters or reset your swipe deck to explore more people in ${uiState.filters.city}.",
                            actionText = "Adjust Filters",
                            onActionClick = onOpenFilters,
                            modifier = Modifier.weight(1f)
                        )
                        RoomieoOutlinedButton(
                            text = "Try Again",
                            onClick = onTryAgain,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 16.dp)
                        )
                    }
                }

                else -> {
                    // Card Stack
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        uiState.nextProfile?.let { next ->
                            DiscoverSwipeCard(
                                profile = next,
                                isTopCard = false,
                                onSwipe = {},
                                onCardClick = {}
                            )
                        }

                        uiState.currentProfile?.let { current ->
                            DiscoverSwipeCard(
                                profile = current,
                                isTopCard = true,
                                onSwipe = onSwipe,
                                onCardClick = { onOpenProfileDetail(current.id) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val haptic = LocalHapticFeedback.current
                    // Bottom Action Buttons: SKIP / DETAILS / LIKE with haptic feedback
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // SKIP
                        OutlinedIconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSwipe(SwipeDirection.SKIP)
                            },
                            modifier = Modifier.size(60.dp),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = RoomieoIcons.Close,
                                contentDescription = "Skip profile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // DETAILS
                        RoomieoOutlinedButton(
                            text = "Details",
                            onClick = {
                                uiState.currentProfile?.let { onOpenProfileDetail(it.id) }
                            },
                            modifier = Modifier.defaultMinSize(minWidth = 112.dp)
                        )

                        // LIKE (Coral CTA)
                        FilledIconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwipe(SwipeDirection.LIKE)
                            },
                            modifier = Modifier.size(60.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = RoomieoCoralAccent,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = RoomieoIcons.Heart,
                                contentDescription = "Like profile",
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationPreviewItem(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(name = "Discover - Loaded Light", showBackground = true)
@Preview(name = "Discover - Loaded Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DiscoverScreenPreview() {
    RoomieoTheme {
        DiscoverContent(
            uiState = DiscoverUiState(profiles = MockDiscoverData.profiles.take(3)),
            snackbarHostState = SnackbarHostState(),
            onSwipe = {},
            onOpenProfileDetail = {},
            onOpenFilters = {},
            onOpenNotifications = {},
            onTryAgain = {},
            onRetryLoad = {}
        )
    }
}
