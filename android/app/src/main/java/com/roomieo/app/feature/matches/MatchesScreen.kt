package com.roomieo.app.feature.matches

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoAvatarImage
import com.roomieo.app.core.designsystem.components.RoomieoEmptyState
import com.roomieo.app.core.designsystem.components.RoomieoErrorState
import com.roomieo.app.core.designsystem.components.RoomieoLoadingState
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTextField
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.MatchItem

@Composable
fun MatchesScreen(
    viewModel: MatchesViewModel,
    onMatchClick: (String) -> Unit,
    onGoToDiscover: () -> Unit,
    modifier: Modifier = Modifier,
    chatsOnly: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsState()

    MatchesContent(
        uiState = uiState,
        chatsOnly = chatsOnly,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onMatchClick = onMatchClick,
        onGoToDiscover = onGoToDiscover,
        onRetry = viewModel::refresh,
        modifier = modifier
    )
}

@Composable
fun MatchesContent(
    uiState: MatchesUiState,
    chatsOnly: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onGoToDiscover: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayedConversations = if (chatsOnly) uiState.activeConversations else uiState.activeConversations
    val showEmpty = if (chatsOnly) {
        !uiState.isLoading && uiState.errorMessage == null && displayedConversations.isEmpty()
    } else {
        uiState.isEmpty
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 16.dp)
        ) {
            // Header
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = if (chatsOnly) "Chats" else "Matches",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (chatsOnly) {
                        "Your number stays private in every chat."
                    } else {
                        "People who liked you back."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Search bar
                RoomieoTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = if (chatsOnly) "Search conversations..." else "Search by name or area...",
                    leadingIcon = RoomieoIcons.Search,
                    showClearButton = true,
                    onClearClick = { onSearchQueryChange("") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    RoomieoLoadingState(
                        message = "Loading matches...",
                        modifier = Modifier.weight(1f)
                    )
                }

                uiState.errorMessage != null -> {
                    RoomieoErrorState(
                        title = "Couldn't load matches",
                        description = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.weight(1f)
                    )
                }

                showEmpty -> {
                    RoomieoEmptyState(
                        title = if (chatsOnly) "No active chats yet" else "No matches yet",
                        description = if (uiState.searchQuery.isNotBlank()) {
                            "No results matching \"${uiState.searchQuery}\"."
                        } else if (chatsOnly) {
                            "Say hi to one of your new matches to start a private conversation."
                        } else {
                            "Swipe right on flatmates you vibe with to spark a mutual match."
                        },
                        icon = if (chatsOnly) RoomieoIcons.Chat else RoomieoIcons.Heart,
                        actionText = "Explore Discover",
                        onActionClick = onGoToDiscover,
                        modifier = Modifier.weight(1f)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Section 1: New Matches (only on Matches tab when available)
                        if (!chatsOnly && uiState.newMatches.isNotEmpty()) {
                            item {
                                Column {
                                    RoomieoSectionHeader(
                                        title = "New Matches (${uiState.newMatches.size})",
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(uiState.newMatches, key = { it.id }) { item ->
                                            NewMatchAvatarCard(
                                                item = item,
                                                onClick = { onMatchClick(item.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Section 2: Active Conversations
                        if (displayedConversations.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                RoomieoSectionHeader(
                                    title = "Active Conversations",
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }

                            items(displayedConversations, key = { it.id }) { item ->
                                RoomieoMatchCard(
                                    item = item,
                                    onClick = { onMatchClick(item.id) },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        } else if (!chatsOnly && uiState.newMatches.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Tap any new match above to start chatting!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewMatchAvatarCard(
    item: MatchItem,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(84.dp)
            .clip(RoomieoCardShape)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box {
            RoomieoAvatarImage(
                photoResId = item.profile.avatarResId,
                name = item.profile.fullName,
                size = 70.dp,
                borderColor = RoomieoCoralAccent,
                borderWidth = 2.dp
            )

            if (item.profile.isVerified) {
                Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${item.profile.fullName}, ${item.profile.age}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.profile.area,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RoomieoMatchCard(
    item: MatchItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoomieoCardShape)
            .clickable(onClick = onClick),
        shape = RoomieoCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar + Online Dot
            Box {
                RoomieoAvatarImage(
                    photoResId = item.profile.avatarResId,
                    name = item.profile.fullName,
                    size = 56.dp
                )
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(com.roomieo.app.core.designsystem.theme.RoomieoSuccess)
                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Name, Area & Last Message
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${item.profile.fullName}, ${item.profile.age}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.profile.isVerified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                    }
                }

                Text(
                    text = item.profile.area,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.lastMessage ?: "Say hi to ${item.profile.fullName}!",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (item.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (item.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Timestamp & Unread Badge
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.lastMessageTime ?: item.matchedAtLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (item.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(RoomieoCoralAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Matches - Light", showBackground = true)
@Preview(name = "Matches - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MatchesScreenPreview() {
    val riya = MockDiscoverData.profiles[1]
    val kabir = MockDiscoverData.profiles[2]
    RoomieoTheme {
        MatchesContent(
            uiState = MatchesUiState(
                allMatches = listOf(
                    MatchItem("m1", riya, "Just now"),
                    MatchItem("m2", kabir, "Yesterday", "Hey! Are you still looking around Jakhan?", "10:42 AM", 1)
                )
            ),
            chatsOnly = false,
            onSearchQueryChange = {},
            onMatchClick = {},
            onGoToDiscover = {},
            onRetry = {}
        )
    }
}
