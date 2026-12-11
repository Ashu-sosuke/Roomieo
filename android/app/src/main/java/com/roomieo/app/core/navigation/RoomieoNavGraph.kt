package com.roomieo.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.roomieo.app.core.data.repository.MockMatchRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.designsystem.components.DesignSystemShowcaseScreen
import com.roomieo.app.core.di.AppContainer
import com.roomieo.app.core.model.SwipeDirection
import com.roomieo.app.feature.auth.LoginScreen
import com.roomieo.app.feature.auth.OtpVerificationScreen
import com.roomieo.app.feature.chat.ChatScreen
import com.roomieo.app.feature.discover.DiscoverViewModel
import com.roomieo.app.feature.discover.ProfileDetailScreen
import com.roomieo.app.feature.listing.HostListingScreen
import com.roomieo.app.feature.matches.MatchCelebrationScreen
import com.roomieo.app.feature.matches.MatchesViewModel
import com.roomieo.app.feature.onboarding.AgeConfirmationScreen
import com.roomieo.app.feature.onboarding.OnboardingScreen
import com.roomieo.app.feature.onboarding.RoleSelectionScreen
import com.roomieo.app.feature.profile.ProfileTabViewModel
import com.roomieo.app.feature.profile.onboarding.ProfileCompletionSuccessScreen
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingScreen
import com.roomieo.app.feature.requests.FlatmateRequestsScreen
import com.roomieo.app.feature.safety.SafetyScreen
import com.roomieo.app.feature.settings.SettingsScreen
import com.roomieo.app.feature.splash.SplashNavigationEvent
import com.roomieo.app.feature.splash.SplashScreen

@Composable
fun RoomieoNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route
) {
    val discoverViewModel = remember {
        DiscoverViewModel(
            discoverRepository = AppContainer.discoverRepository,
            swipeRepository = AppContainer.swipeRepository,
            matchRepository = AppContainer.matchRepository
        )
    }
    val matchesViewModel = remember {
        MatchesViewModel(matchRepository = AppContainer.matchRepository)
    }
    val profileTabViewModel = remember {
        ProfileTabViewModel(
            profileRepository = AppContainer.profileRepository,
            listingRepository = AppContainer.listingRepository,
            verificationRepository = AppContainer.verificationRepository,
            authRepository = AppContainer.authRepository
        )
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // 1. Splash Screen
        composable(route = Screen.Splash.route) {
            SplashScreen(
                onNavigateNext = { event ->
                    when (event) {
                        is SplashNavigationEvent.NavigateToOnboarding -> {
                            navController.navigate(Screen.Onboarding.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                        is SplashNavigationEvent.NavigateToRoleSelection -> {
                            navController.navigate(Screen.RoleSelection.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                        is SplashNavigationEvent.NavigateToMain -> {
                            navController.navigate(Screen.MainApp.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        // 2. Onboarding Carousel Screen
        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        // 3. Phone Login Screen
        composable(route = Screen.Login.route) {
            LoginScreen(
                onNavigateToOtp = { phone ->
                    navController.navigate(Screen.Otp.createRoute(phone))
                },
                onNavigateToDemoMode = {
                    navController.navigate(Screen.MainApp.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 4. OTP Verification Screen
        composable(
            route = Screen.Otp.route,
            arguments = listOf(
                navArgument("phoneNumber") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phoneNumber").orEmpty()
            OtpVerificationScreen(
                phoneNumber = phoneNumber,
                onNavigateToAgeGate = {
                    navController.navigate(Screen.AgeConfirmation.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 5. Age Confirmation Screen
        composable(route = Screen.AgeConfirmation.route) {
            AgeConfirmationScreen(
                onNavigateToRoleSelection = {
                    navController.navigate(Screen.RoleSelection.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 6. Role Selection Screen
        composable(route = Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onNavigateToProfileOnboarding = { _ ->
                    navController.navigate(Screen.ProfileOnboarding.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 7. Profile Onboarding (6 Steps)
        composable(route = Screen.ProfileOnboarding.route) {
            ProfileOnboardingScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToSuccess = {
                    navController.navigate(Screen.ProfileCompletionSuccess.route) {
                        popUpTo(Screen.ProfileOnboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // 8. Profile Completion Success Screen
        composable(route = Screen.ProfileCompletionSuccess.route) {
            val profile by MockProfileRepository.instance.currentProfile.collectAsState()
            ProfileCompletionSuccessScreen(
                profile = profile,
                onExploreRoomieo = {
                    navController.navigate(Screen.MainApp.route) {
                        popUpTo(Screen.ProfileCompletionSuccess.route) { inclusive = true }
                    }
                },
                onEditProfile = {
                    navController.navigate(Screen.ProfileOnboarding.route)
                }
            )
        }

        // 9. Main App Shell (Discover, Matches, Chats, Profile)
        composable(route = Screen.MainApp.route) {
            MainAppShell(
                discoverViewModel = discoverViewModel,
                matchesViewModel = matchesViewModel,
                profileTabViewModel = profileTabViewModel,
                onOpenProfileDetail = { profileId ->
                    navController.navigate(Screen.ProfileDetail.createRoute(profileId))
                },
                onMutualMatch = { matchedProfile ->
                    navController.navigate(Screen.MatchCelebration.createRoute(matchedProfile.id))
                },
                onOpenChat = { matchId ->
                    navController.navigate(Screen.Chat.createRoute(matchId))
                },
                onEditProfile = {
                    navController.navigate(Screen.ProfileOnboarding.route)
                },
                onManageListing = {
                    navController.navigate(Screen.HostListing.route)
                },
                onOpenFlatmateRequests = {
                    navController.navigate(Screen.FlatmateRequests.route)
                },
                onOpenSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onOpenSafety = {
                    navController.navigate(Screen.Safety.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 10. Profile Detail Screen
        composable(
            route = Screen.ProfileDetail.route,
            arguments = listOf(
                navArgument("profileId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId").orEmpty()
            val profile = discoverViewModel.getProfileById(profileId)
            if (profile != null) {
                ProfileDetailScreen(
                    profile = profile,
                    onBackClick = { navController.popBackStack() },
                    onLikeClick = {
                        discoverViewModel.swipeProfileById(profile.id, SwipeDirection.LIKE)
                        navController.popBackStack()
                    },
                    onSkipClick = {
                        discoverViewModel.swipeProfileById(profile.id, SwipeDirection.SKIP)
                        navController.popBackStack()
                    },
                    onReportConfirm = { reason ->
                        discoverViewModel.reportAndHideProfile(profile.id, reason)
                        navController.popBackStack()
                    }
                )
            }
        }

        // 11. Match Celebration Screen
        composable(
            route = Screen.MatchCelebration.route,
            arguments = listOf(
                navArgument("profileId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId").orEmpty()
            val matchedProfile = discoverViewModel.getProfileById(profileId)
            val currentUser by MockProfileRepository.instance.currentProfile.collectAsState()

            if (matchedProfile != null) {
                MatchCelebrationScreen(
                    currentUserAvatarEmoji = currentUser.avatarEmoji,
                    currentUserAvatarResId = currentUser.avatarResId,
                    matchedProfile = matchedProfile,
                    onSendMessageClick = {
                        val match = MockMatchRepository.instance.addMatch(matchedProfile)
                        navController.navigate(Screen.Chat.createRoute(match.id)) {
                            popUpTo(Screen.MatchCelebration.route) { inclusive = true }
                        }
                    },
                    onKeepDiscoveringClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // 12. Chat Screen
        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("matchId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getString("matchId").orEmpty()
            ChatScreen(
                matchId = matchId,
                onBackClick = { navController.popBackStack() },
                onOpenProfileDetail = { profileId ->
                    navController.navigate(Screen.ProfileDetail.createRoute(profileId))
                }
            )
        }

        // 13. Host Listing Screen
        composable(route = Screen.HostListing.route) {
            HostListingScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // 13b. Flatmate Requests Screen
        composable(route = Screen.FlatmateRequests.route) {
            FlatmateRequestsScreen(
                onBackClick = { navController.popBackStack() },
                onOpenProfileDetail = { profileId ->
                    navController.navigate(Screen.ProfileDetail.createRoute(profileId))
                }
            )
        }

        // 14. Settings Screen
        composable(route = Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onOpenSafety = { navController.navigate(Screen.Safety.route) },
                onOpenPreferences = { navController.navigate(Screen.ProfileOnboarding.route) },
                onAccountDeleted = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 15. Safety & Blocked Users Screen
        composable(route = Screen.Safety.route) {
            SafetyScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // 16. Design System Showcase
        composable(route = Screen.DesignSystem.route) {
            DesignSystemShowcaseScreen()
        }
    }
}
