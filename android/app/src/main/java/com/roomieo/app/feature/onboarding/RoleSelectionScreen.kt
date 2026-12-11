package com.roomieo.app.feature.onboarding

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.UserRole

@Composable
fun RoleSelectionScreen(
    onNavigateToProfileOnboarding: (UserRole) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RoleSelectionViewModel = remember { RoleSelectionViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is RoleSelectionNavigationEvent.NavigateToProfileOnboarding -> {
                    onNavigateToProfileOnboarding(event.role)
                }
            }
        }
    }

    RoleSelectionContent(
        uiState = uiState,
        onSelectRole = viewModel::onSelectRole,
        onSubmitRole = viewModel::submitRole,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

@Composable
fun RoleSelectionContent(
    uiState: RoleSelectionUiState,
    onSelectRole: (UserRole) -> Unit,
    onSubmitRole: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RoomieoTopBar(
                title = "",
                onBackClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "What brings you to Roomieo?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Choose your starting role. You can switch between Host and Seeker anytime. Roomieo supports same-gender roommate discovery only.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // CARD 1: FIND A FLATMATE (HOST)
            RoleOptionCard(
                title = "Find a Flatmate",
                roleBadge = "Host",
                description = "I have a room and want someone to share it.",
                icon = RoomieoIcons.Home,
                accentColor = RoomieoPurplePrimary,
                isSelected = uiState.selectedRole == UserRole.HOST,
                onClick = { onSelectRole(UserRole.HOST) },
                benefits = listOf(
                    "Post your flat & room details",
                    "Specify rent share and landlord rules",
                    "Browse verified people looking for rooms"
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // CARD 2: FIND A ROOM (SEEKER)
            RoleOptionCard(
                title = "Find a Room",
                roleBadge = "Seeker",
                description = "I'm looking for a place and a flatmate.",
                icon = RoomieoIcons.Heart,
                accentColor = RoomieoCoralAccent,
                isSelected = uiState.selectedRole == UserRole.SEEKER,
                onClick = { onSelectRole(UserRole.SEEKER) },
                benefits = listOf(
                    "Discover people first, property second",
                    "Filter by lifestyle, budget & habits",
                    "Match and chat securely after mutual like"
                )
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Continue Button
            RoomieoButton(
                text = stringResource(R.string.action_continue),
                onClick = onSubmitRole,
                enabled = uiState.canProceed,
                isLoading = uiState.isLoading,
                variant = RoomieoButtonVariant.PrimaryPurple,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun RoleOptionCard(
    title: String,
    roleBadge: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    benefits: List<String>,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoomieoCardShape)
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoomieoCardShape
            ),
        shape = RoomieoCardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = roleBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Radio selection indicator
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = RoomieoIcons.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            benefits.forEach { benefit ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = RoomieoIcons.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = benefit,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(name = "Role Selection - Default")
@Preview(name = "Role Selection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoleSelectionScreenPreview() {
    RoomieoTheme {
        RoleSelectionContent(
            uiState = RoleSelectionUiState(selectedRole = UserRole.SEEKER),
            onSelectRole = {},
            onSubmitRole = {},
            onNavigateBack = {}
        )
    }
}
