package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

enum class RoomieoNavDestination(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    Discover(
        title = "Discover",
        icon = RoomieoIcons.Search,
        selectedIcon = RoomieoIcons.Search
    ),
    Matches(
        title = "Matches",
        icon = RoomieoIcons.HeartOutline,
        selectedIcon = RoomieoIcons.Heart
    ),
    Chats(
        title = "Chats",
        icon = RoomieoIcons.Chat,
        selectedIcon = RoomieoIcons.Chat
    ),
    Profile(
        title = "Profile",
        icon = RoomieoIcons.Person,
        selectedIcon = RoomieoIcons.Person
    )
}

@Composable
fun RoomieoBottomNavigation(
    selectedDestination: RoomieoNavDestination,
    onDestinationClick: (RoomieoNavDestination) -> Unit,
    modifier: Modifier = Modifier,
    matchesBadgeCount: Int = 0,
    chatsBadgeCount: Int = 0
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        RoomieoNavDestination.entries.forEach { destination ->
            val isSelected = destination == selectedDestination
            val badgeCount = when (destination) {
                RoomieoNavDestination.Matches -> matchesBadgeCount
                RoomieoNavDestination.Chats -> chatsBadgeCount
                else -> 0
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { onDestinationClick(destination) },
                icon = {
                    if (badgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = RoomieoTheme.customColors.coral
                                ) {
                                    Text(text = badgeCount.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) destination.selectedIcon else destination.icon,
                                contentDescription = destination.title
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) destination.selectedIcon else destination.icon,
                            contentDescription = destination.title
                        )
                    }
                },
                label = {
                    Text(
                        text = destination.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Preview(name = "BottomNav - Discover Selected")
@Preview(name = "BottomNav - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoBottomNavigationPreview() {
    RoomieoTheme {
        RoomieoBottomNavigation(
            selectedDestination = RoomieoNavDestination.Discover,
            onDestinationClick = {},
            matchesBadgeCount = 2,
            chatsBadgeCount = 5
        )
    }
}
