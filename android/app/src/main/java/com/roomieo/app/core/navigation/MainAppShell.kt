package com.roomieo.app.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.roomieo.app.core.designsystem.components.RoomieoBottomNavigation
import com.roomieo.app.core.designsystem.components.RoomieoNavDestination
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.feature.discover.DiscoverScreen
import com.roomieo.app.feature.discover.DiscoverViewModel
import com.roomieo.app.feature.matches.MatchesScreen
import com.roomieo.app.feature.matches.MatchesViewModel
import com.roomieo.app.feature.profile.ProfileTabScreen
import com.roomieo.app.feature.profile.ProfileTabViewModel

@Composable
fun MainAppShell(
    discoverViewModel: DiscoverViewModel,
    matchesViewModel: MatchesViewModel,
    profileTabViewModel: ProfileTabViewModel,
    onOpenProfileDetail: (String) -> Unit,
    onMutualMatch: (DiscoverProfile) -> Unit,
    onOpenChat: (String) -> Unit,
    onEditProfile: () -> Unit,
    onManageListing: () -> Unit,
    onOpenFlatmateRequests: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSafety: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(RoomieoNavDestination.Discover) }
    val matchesState by matchesViewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            RoomieoBottomNavigation(
                selectedDestination = selectedTab,
                onDestinationClick = { selectedTab = it },
                matchesBadgeCount = matchesState.newMatches.size,
                chatsBadgeCount = matchesState.totalUnreadCount
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                RoomieoNavDestination.Discover -> {
                    DiscoverScreen(
                        viewModel = discoverViewModel,
                        onOpenProfileDetail = onOpenProfileDetail,
                        onMutualMatch = onMutualMatch
                    )
                }
                RoomieoNavDestination.Matches -> {
                    MatchesScreen(
                        viewModel = matchesViewModel,
                        chatsOnly = false,
                        onMatchClick = onOpenChat,
                        onGoToDiscover = { selectedTab = RoomieoNavDestination.Discover }
                    )
                }
                RoomieoNavDestination.Chats -> {
                    MatchesScreen(
                        viewModel = matchesViewModel,
                        chatsOnly = true,
                        onMatchClick = onOpenChat,
                        onGoToDiscover = { selectedTab = RoomieoNavDestination.Discover }
                    )
                }
                RoomieoNavDestination.Profile -> {
                    ProfileTabScreen(
                        viewModel = profileTabViewModel,
                        onEditProfileClick = onEditProfile,
                        onManageListingClick = onManageListing,
                        onFlatmateRequestsClick = onOpenFlatmateRequests,
                        onMatchesClick = { selectedTab = RoomieoNavDestination.Matches },
                        onVerificationClick = onEditProfile,
                        onSettingsClick = onOpenSettings,
                        onSafetyClick = onOpenSafety,
                        onLogoutClick = onLogout
                    )
                }
            }
        }
    }
}
