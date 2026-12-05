package com.roomieo.app.feature.safety

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoDialog
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.components.RoomieoSectionHeader
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.DiscoverProfile

@Composable
fun SafetyScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SafetyViewModel = remember { SafetyViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    SafetyContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onUnblockUser = viewModel::unblockUser,
        modifier = modifier
    )
}

@Composable
fun SafetyContent(
    uiState: SafetyUiState,
    onBackClick: () -> Unit,
    onUnblockUser: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingUnblockUser by remember { mutableStateOf<DiscoverProfile?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RoomieoTopBar(
                title = "Safety & Blocked Users",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Calm Safety Guidelines
            Card(
                shape = RoomieoCardShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🛡️ Staying Safe on Roomieo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Your phone number is never shared.\n• Chat opens only after a mutual match.\n• Meet in public or bring a friend for flat visits.\n• Report brokers or suspicious profiles anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Blocked Users
            RoomieoSectionHeader(title = "Blocked Users (${uiState.blockedUsers.size})")
            if (uiState.blockedUsers.isEmpty()) {
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "You haven't blocked anyone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                uiState.blockedUsers.forEach { user ->
                    Card(
                        shape = RoomieoCardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = user.avatarEmoji, fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${user.fullName}, ${user.age}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = user.area,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            RoomieoOutlinedButton(
                                text = "Unblock",
                                onClick = { pendingUnblockUser = user }
                            )
                        }
                    }
                }
            }

            // Report History
            RoomieoSectionHeader(title = "Report History (${uiState.reportHistory.size})")
            if (uiState.reportHistory.isEmpty()) {
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No reports submitted.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                uiState.reportHistory.forEach { report ->
                    Card(
                        shape = RoomieoCardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = report.targetUserName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = report.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Reason: ${report.reason} • ${report.dateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    pendingUnblockUser?.let { user ->
        RoomieoDialog(
            title = "Unblock ${user.fullName}?",
            message = "${user.fullName} may appear in your Discover feed again.",
            confirmText = "Unblock",
            onConfirm = {
                onUnblockUser(user.id)
                pendingUnblockUser = null
            },
            onDismiss = { pendingUnblockUser = null }
        )
    }
}

@Preview(name = "Safety - Light", showBackground = true)
@Preview(name = "Safety - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafetyScreenPreview() {
    RoomieoTheme {
        SafetyContent(
            uiState = SafetyUiState(),
            onBackClick = {},
            onUnblockUser = {}
        )
    }
}
