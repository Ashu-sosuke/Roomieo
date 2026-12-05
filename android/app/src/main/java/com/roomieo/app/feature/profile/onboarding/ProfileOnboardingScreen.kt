package com.roomieo.app.feature.profile.onboarding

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.components.RoomieoProgressIndicator
import com.roomieo.app.core.designsystem.components.RoomieoTextButton
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.feature.profile.onboarding.steps.Step1BasicInfo
import com.roomieo.app.feature.profile.onboarding.steps.Step2AboutMe
import com.roomieo.app.feature.profile.onboarding.steps.Step3Lifestyle
import com.roomieo.app.feature.profile.onboarding.steps.Step4StayDetails
import com.roomieo.app.feature.profile.onboarding.steps.Step5Preferences
import com.roomieo.app.feature.profile.onboarding.steps.Step6Verification

@Composable
fun ProfileOnboardingScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSuccess: (UserProfile) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileOnboardingViewModel = remember { ProfileOnboardingViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is ProfileOnboardingNavigationEvent.NavigateBackToRoleSelection -> onNavigateBack()
                is ProfileOnboardingNavigationEvent.NavigateToCompletionSuccess -> onNavigateToSuccess(event.profile)
            }
        }
    }

    ProfileOnboardingContent(
        uiState = uiState,
        onNextStep = viewModel::onNextStep,
        onPrevStep = viewModel::onPrevStep,
        onSaveAndContinueLater = viewModel::onSaveAndContinueLater,
        // Step 1 callbacks
        onAvatarChanged = viewModel::onAvatarChanged,
        onFullNameChanged = viewModel::onFullNameChanged,
        onAgeChanged = viewModel::onAgeChanged,
        onGenderChanged = viewModel::onGenderChanged,
        onCollegeOrWorkplaceChanged = viewModel::onCollegeOrWorkplaceChanged,
        onOccupationChanged = viewModel::onOccupationChanged,
        onCityChanged = viewModel::onCityChanged,
        onLocalityChanged = viewModel::onLocalityChanged,
        // Step 2 callbacks
        onBioChanged = viewModel::onBioChanged,
        onToggleInterest = viewModel::toggleInterest,
        onToggleLookingForVibe = viewModel::toggleLookingForVibe,
        // Step 3 callbacks
        onFoodChanged = viewModel::onFoodChanged,
        onSmokingChanged = viewModel::onSmokingChanged,
        onDrinkingChanged = viewModel::onDrinkingChanged,
        onSleepScheduleChanged = viewModel::onSleepScheduleChanged,
        onCleanlinessChanged = viewModel::onCleanlinessChanged,
        onGuestsChanged = viewModel::onGuestsChanged,
        onPetsChanged = viewModel::onPetsChanged,
        onCookingChanged = viewModel::onCookingChanged,
        // Step 4 callbacks
        onMoveInDateChanged = viewModel::onMoveInDateChanged,
        onStayDurationChanged = viewModel::onStayDurationChanged,
        onMonthlyBudgetChanged = viewModel::onMonthlyBudgetChanged,
        onLookingForRoomChanged = viewModel::onLookingForRoomChanged,
        onStayTypeChanged = viewModel::onStayTypeChanged,
        // Step 5 callbacks
        onPreferredGenderChanged = viewModel::onPreferredGenderChanged,
        onTogglePreferredArea = viewModel::togglePreferredArea,
        onBudgetRangeChanged = viewModel::onBudgetRangeChanged,
        onPrefFoodChanged = viewModel::onPrefFoodChanged,
        onPrefSmokingChanged = viewModel::onPrefSmokingChanged,
        onPrefPetsChanged = viewModel::onPrefPetsChanged,
        onPrefSleepChanged = viewModel::onPrefSleepChanged,
        // Step 6 callbacks
        onVerificationMethodChanged = viewModel::onVerificationMethodChanged,
        onInstitutionNameChanged = viewModel::onInstitutionNameChanged,
        onWorkEmailChanged = viewModel::onWorkEmailChanged,
        onLinkedInUrlChanged = viewModel::onLinkedInUrlChanged,
        onSubmitVerification = viewModel::submitMockVerification,
        modifier = modifier
    )
}

@Composable
fun ProfileOnboardingContent(
    uiState: ProfileOnboardingUiState,
    onNextStep: () -> Unit,
    onPrevStep: () -> Unit,
    onSaveAndContinueLater: () -> Unit,
    // Step 1
    onAvatarChanged: (String) -> Unit,
    onFullNameChanged: (String) -> Unit,
    onAgeChanged: (String) -> Unit,
    onGenderChanged: (com.roomieo.app.core.model.Gender) -> Unit,
    onCollegeOrWorkplaceChanged: (String) -> Unit,
    onOccupationChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onLocalityChanged: (String) -> Unit,
    // Step 2
    onBioChanged: (String) -> Unit,
    onToggleInterest: (String) -> Unit,
    onToggleLookingForVibe: (String) -> Unit,
    // Step 3
    onFoodChanged: (com.roomieo.app.core.model.FoodPreference) -> Unit,
    onSmokingChanged: (com.roomieo.app.core.model.SmokingPreference) -> Unit,
    onDrinkingChanged: (com.roomieo.app.core.model.DrinkingPreference) -> Unit,
    onSleepScheduleChanged: (com.roomieo.app.core.model.SleepSchedule) -> Unit,
    onCleanlinessChanged: (com.roomieo.app.core.model.CleanlinessLevel) -> Unit,
    onGuestsChanged: (com.roomieo.app.core.model.GuestPolicy) -> Unit,
    onPetsChanged: (com.roomieo.app.core.model.PetPreference) -> Unit,
    onCookingChanged: (com.roomieo.app.core.model.CookingPreference) -> Unit,
    // Step 4
    onMoveInDateChanged: (String) -> Unit,
    onStayDurationChanged: (com.roomieo.app.core.model.StayDuration) -> Unit,
    onMonthlyBudgetChanged: (Int) -> Unit,
    onLookingForRoomChanged: (com.roomieo.app.core.model.RoomType) -> Unit,
    onStayTypeChanged: (com.roomieo.app.core.model.StayType) -> Unit,
    // Step 5
    onPreferredGenderChanged: (String) -> Unit,
    onTogglePreferredArea: (String) -> Unit,
    onBudgetRangeChanged: (min: Int, max: Int) -> Unit,
    onPrefFoodChanged: (String) -> Unit,
    onPrefSmokingChanged: (String) -> Unit,
    onPrefPetsChanged: (String) -> Unit,
    onPrefSleepChanged: (String) -> Unit,
    // Step 6
    onVerificationMethodChanged: (com.roomieo.app.core.model.VerificationType) -> Unit,
    onInstitutionNameChanged: (String) -> Unit,
    onWorkEmailChanged: (String) -> Unit,
    onLinkedInUrlChanged: (String) -> Unit,
    onSubmitVerification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                RoomieoTopBar(
                    title = "Profile Setup",
                    onBackClick = onPrevStep
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Step progress bar & label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step ${uiState.currentStep} of ${uiState.totalSteps}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when (uiState.currentStep) {
                            1 -> "Basic Info"
                            2 -> "About Me"
                            3 -> "Lifestyle"
                            4 -> "Stay Details"
                            5 -> "Preferences"
                            6 -> "Verification"
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                RoomieoProgressIndicator(
                    currentStep = uiState.currentStep,
                    totalSteps = uiState.totalSteps,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        bottomBar = {
            // Sticky Bottom Navigation with Elevation
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoomieoOutlinedButton(
                            text = "Back",
                            onClick = onPrevStep,
                            modifier = Modifier.weight(1f)
                        )

                        RoomieoButton(
                            text = if (uiState.currentStep == uiState.totalSteps) "Complete Profile" else "Continue",
                            onClick = onNextStep,
                            enabled = uiState.canProceedCurrentStep,
                            isLoading = uiState.isLoading,
                            variant = if (uiState.currentStep == uiState.totalSteps) RoomieoButtonVariant.AccentCoral else RoomieoButtonVariant.PrimaryPurple,
                            modifier = Modifier.weight(2f)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    RoomieoTextButton(
                        text = "Save & Continue Later",
                        onClick = onSaveAndContinueLater,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Role-Aware Banner
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (uiState.role == UserRole.HOST) {
                        RoomieoPurplePrimary.copy(alpha = 0.1f)
                    } else {
                        RoomieoCoralAccent.copy(alpha = 0.12f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (uiState.role == UserRole.HOST) RoomieoPurplePrimary else RoomieoCoralAccent)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = uiState.role.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = androidx.compose.ui.graphics.Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (uiState.role == UserRole.HOST) {
                            "Setting up your profile to find flatmates for your space in ${uiState.city}."
                        } else {
                            "Setting up your profile to find rooms & flatmates in ${uiState.city}."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Step Content Switcher
            when (uiState.currentStep) {
                1 -> Step1BasicInfo(
                    uiState = uiState,
                    onAvatarChanged = onAvatarChanged,
                    onFullNameChanged = onFullNameChanged,
                    onAgeChanged = onAgeChanged,
                    onGenderChanged = onGenderChanged,
                    onCollegeOrWorkplaceChanged = onCollegeOrWorkplaceChanged,
                    onOccupationChanged = onOccupationChanged,
                    onCityChanged = onCityChanged,
                    onLocalityChanged = onLocalityChanged
                )
                2 -> Step2AboutMe(
                    uiState = uiState,
                    onBioChanged = onBioChanged,
                    onToggleInterest = onToggleInterest,
                    onToggleLookingForVibe = onToggleLookingForVibe
                )
                3 -> Step3Lifestyle(
                    uiState = uiState,
                    onFoodChanged = onFoodChanged,
                    onSmokingChanged = onSmokingChanged,
                    onDrinkingChanged = onDrinkingChanged,
                    onSleepScheduleChanged = onSleepScheduleChanged,
                    onCleanlinessChanged = onCleanlinessChanged,
                    onGuestsChanged = onGuestsChanged,
                    onPetsChanged = onPetsChanged,
                    onCookingChanged = onCookingChanged
                )
                4 -> Step4StayDetails(
                    uiState = uiState,
                    onMoveInDateChanged = onMoveInDateChanged,
                    onStayDurationChanged = onStayDurationChanged,
                    onMonthlyBudgetChanged = onMonthlyBudgetChanged,
                    onLookingForRoomChanged = onLookingForRoomChanged,
                    onStayTypeChanged = onStayTypeChanged
                )
                5 -> Step5Preferences(
                    uiState = uiState,
                    onPreferredGenderChanged = onPreferredGenderChanged,
                    onTogglePreferredArea = onTogglePreferredArea,
                    onBudgetRangeChanged = onBudgetRangeChanged,
                    onPrefFoodChanged = onPrefFoodChanged,
                    onPrefSmokingChanged = onPrefSmokingChanged,
                    onPrefPetsChanged = onPrefPetsChanged,
                    onPrefSleepChanged = onPrefSleepChanged
                )
                6 -> Step6Verification(
                    uiState = uiState,
                    onVerificationMethodChanged = onVerificationMethodChanged,
                    onInstitutionNameChanged = onInstitutionNameChanged,
                    onWorkEmailChanged = onWorkEmailChanged,
                    onLinkedInUrlChanged = onLinkedInUrlChanged,
                    onSubmitVerification = onSubmitVerification
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(name = "Container - Step 1", showBackground = true)
@Preview(name = "Container - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileOnboardingScreenPreview() {
    RoomieoTheme {
        ProfileOnboardingContent(
            uiState = ProfileOnboardingUiState(),
            onNextStep = {},
            onPrevStep = {},
            onSaveAndContinueLater = {},
            onAvatarChanged = {},
            onFullNameChanged = {},
            onAgeChanged = {},
            onGenderChanged = {},
            onCollegeOrWorkplaceChanged = {},
            onOccupationChanged = {},
            onCityChanged = {},
            onLocalityChanged = {},
            onBioChanged = {},
            onToggleInterest = {},
            onToggleLookingForVibe = {},
            onFoodChanged = {},
            onSmokingChanged = {},
            onDrinkingChanged = {},
            onSleepScheduleChanged = {},
            onCleanlinessChanged = {},
            onGuestsChanged = {},
            onPetsChanged = {},
            onCookingChanged = {},
            onMoveInDateChanged = {},
            onStayDurationChanged = {},
            onMonthlyBudgetChanged = {},
            onLookingForRoomChanged = {},
            onStayTypeChanged = {},
            onPreferredGenderChanged = {},
            onTogglePreferredArea = {},
            onBudgetRangeChanged = { _, _ -> },
            onPrefFoodChanged = {},
            onPrefSmokingChanged = {},
            onPrefPetsChanged = {},
            onPrefSleepChanged = {},
            onVerificationMethodChanged = {},
            onInstitutionNameChanged = {},
            onWorkEmailChanged = {},
            onLinkedInUrlChanged = {},
            onSubmitVerification = {}
        )
    }
}
