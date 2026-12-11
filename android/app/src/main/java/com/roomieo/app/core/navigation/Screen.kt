package com.roomieo.app.core.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Otp : Screen("otp/{phoneNumber}") {
        fun createRoute(phoneNumber: String): String = "otp/$phoneNumber"
    }
    data object AgeConfirmation : Screen("age_confirmation")
    data object RoleSelection : Screen("role_selection")
    data object ProfileOnboarding : Screen("profile_onboarding")
    data object ProfileCompletionSuccess : Screen("profile_completion_success")
    data object MainApp : Screen("main_app")
    data object ProfileDetail : Screen("profile_detail/{profileId}") {
        fun createRoute(profileId: String): String = "profile_detail/$profileId"
    }
    data object MatchCelebration : Screen("match_celebration/{profileId}") {
        fun createRoute(profileId: String): String = "match_celebration/$profileId"
    }
    data object Chat : Screen("chat/{matchId}") {
        fun createRoute(matchId: String): String = "chat/$matchId"
    }
    data object HostListing : Screen("host_listing")
    data object FlatmateRequests : Screen("flatmate_requests")
    data object Settings : Screen("settings")
    data object Safety : Screen("safety")
    data object DesignSystem : Screen("design_system")
}
