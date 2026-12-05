package com.roomieo.app.feature.chat

import android.content.res.Configuration
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoDialog
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoDialogShape
import com.roomieo.app.core.designsystem.theme.RoomieoInputShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.ChatMessage
import com.roomieo.app.core.model.MatchItem

private val chatReportReasons = listOf(
    "Fake profile",
    "Broker",
    "Harassment",
    "Spam",
    "Inappropriate behavior",
    "Other"
)

@Composable
fun ChatScreen(
    matchId: String,
    onBackClick: () -> Unit,
    onOpenProfileDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = remember(matchId) { ChatViewModel(matchId) }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is ChatNavigationEvent.NavigateBack -> onBackClick()
            }
        }
    }

    ChatContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onOpenProfileDetail = onOpenProfileDetail,
        onComposerTextChange = viewModel::onComposerTextChange,
        onSendMessage = viewModel::sendMessage,
        onUnmatch = viewModel::unmatch,
        onBlockUser = { viewModel.blockOrReportUser() },
        onReportUser = { reason -> viewModel.blockOrReportUser(reason) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatContent(
    uiState: ChatUiState,
    onBackClick: () -> Unit,
    onOpenProfileDetail: (String) -> Unit,
    onComposerTextChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onUnmatch: () -> Unit,
    onBlockUser: () -> Unit,
    onReportUser: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.matchItem?.profile
    val listState = rememberLazyListState()

    var showSafetyMenu by remember { mutableStateOf(false) }
    var showUnmatchDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var selectedReportReason by remember { mutableStateOf(chatReportReasons.first()) }

    LaunchedEffect(uiState.messages.size, uiState.isTyping) {
        val totalItems = uiState.messages.size + if (uiState.isTyping) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = RoomieoIcons.Back,
                                contentDescription = "Back"
                            )
                        }
                    },
                    title = {
                        if (profile != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenProfileDetail(profile.id) }
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = profile.avatarEmoji, fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = profile.fullName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (profile.isVerified) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                                        }
                                    }
                                    Text(
                                        text = "${profile.area} • View profile",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showSafetyMenu = true }) {
                                Icon(
                                    imageVector = RoomieoIcons.MoreVert,
                                    contentDescription = "Safety menu"
                                )
                            }
                            DropdownMenu(
                                expanded = showSafetyMenu,
                                onDismissRequest = { showSafetyMenu = false }
                            ) {
                                if (profile != null) {
                                    DropdownMenuItem(
                                        text = { Text("View Profile") },
                                        onClick = {
                                            showSafetyMenu = false
                                            onOpenProfileDetail(profile.id)
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Unmatch") },
                                    onClick = {
                                        showSafetyMenu = false
                                        showUnmatchDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Block User", color = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        showSafetyMenu = false
                                        showBlockDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Report User", color = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        showSafetyMenu = false
                                        showReportDialog = true
                                    }
                                )
                            }
                        }
                    }
                )

                // Visible Privacy Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🔒 Your phone number is private.",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.composerText,
                        onValueChange = onComposerTextChange,
                        placeholder = {
                            Text(
                                text = "Message ${profile?.fullName ?: ""}...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        modifier = Modifier.weight(1f),
                        maxLines = 4,
                        shape = RoomieoInputShape,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSendMessage() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    FilledIconButton(
                        onClick = onSendMessage,
                        enabled = uiState.canSend,
                        modifier = Modifier.size(50.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = RoomieoCoralAccent,
                            contentColor = Color.White,
                            disabledContainerColor = RoomieoCoralAccent.copy(alpha = 0.35f),
                            disabledContentColor = Color.White.copy(alpha = 0.6f)
                        )
                    ) {
                        Icon(
                            imageVector = RoomieoIcons.Send,
                            contentDescription = "Send message"
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.messages.isEmpty() && !uiState.isTyping) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "You matched with ${profile?.fullName ?: "each other"}! Say hello and check if your flat & lifestyle vibes align.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            itemsIndexed(uiState.messages, key = { _, msg -> msg.id }) { index, message ->
                val prevDate = uiState.messages.getOrNull(index - 1)?.dateLabel
                if (prevDate != message.dateLabel) {
                    DateSeparator(label = message.dateLabel)
                    Spacer(modifier = Modifier.height(6.dp))
                }

                RoomieoChatBubble(message = message)
            }

            if (uiState.isTyping) {
                item {
                    TypingIndicatorBubble(name = profile?.fullName ?: "Typing")
                }
            }
        }
    }

    if (showUnmatchDialog) {
        RoomieoDialog(
            title = "Unmatch ${profile?.fullName ?: "User"}?",
            message = "This will close your conversation and remove the match.",
            confirmText = "Unmatch",
            isDestructive = true,
            onConfirm = {
                showUnmatchDialog = false
                onUnmatch()
            },
            onDismiss = { showUnmatchDialog = false }
        )
    }

    if (showBlockDialog) {
        RoomieoDialog(
            title = "Block ${profile?.fullName ?: "User"}?",
            message = "They won't be able to see your profile, match with you, or message you again.",
            icon = RoomieoIcons.Warning,
            confirmText = "Block",
            isDestructive = true,
            onConfirm = {
                showBlockDialog = false
                onBlockUser()
            },
            onDismiss = { showBlockDialog = false }
        )
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            shape = RoomieoDialogShape,
            title = {
                Text(
                    text = "Report ${profile?.fullName ?: "User"}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Select a reason. This will also block and remove the conversation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    chatReportReasons.forEach { reason ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReportReason = reason }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedReportReason == reason,
                                onClick = { selectedReportReason = reason }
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
                        onReportUser(selectedReportReason)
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
private fun DateSeparator(label: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RoomieoChatBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val isOutgoing = message.isFromCurrentUser
    val bubbleShape = if (isOutgoing) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
    }

    val containerColor = if (isOutgoing) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (isOutgoing) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 285.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(bubbleShape)
                    .background(containerColor)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isOutgoing) {
                    Text(
                        text = if (message.isRead) "• Seen" else "• Sent",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun TypingIndicatorBubble(name: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "$name is typing...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Chat - Light", showBackground = true)
@Preview(name = "Chat - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChatScreenPreview() {
    val kabir = MockDiscoverData.profiles[2]
    RoomieoTheme {
        ChatContent(
            uiState = ChatUiState(
                matchItem = MatchItem("match-1", kabir, "Today"),
                messages = listOf(
                    ChatMessage("1", "match-1", "Hey! Are you still looking around Jakhan?", false, "10:42 AM", "Today", true),
                    ChatMessage("2", "match-1", "Yes! Let's catch up about the 2BHK.", true, "10:45 AM", "Today", true)
                ),
                composerText = ""
            ),
            onBackClick = {},
            onOpenProfileDetail = {},
            onComposerTextChange = {},
            onSendMessage = {},
            onUnmatch = {},
            onBlockUser = {},
            onReportUser = {}
        )
    }
}
