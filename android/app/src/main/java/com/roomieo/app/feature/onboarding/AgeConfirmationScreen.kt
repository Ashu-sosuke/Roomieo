package com.roomieo.app.feature.onboarding

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoTopBar
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoInputShape
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoSuccess
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun AgeConfirmationScreen(
    onNavigateToRoleSelection: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AgeConfirmationViewModel = remember { AgeConfirmationViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is AgeConfirmationNavigationEvent.NavigateToRoleSelection -> onNavigateToRoleSelection()
            }
        }
    }

    AgeConfirmationContent(
        uiState = uiState,
        onDateChanged = viewModel::onDateChanged,
        onConfirmAge = viewModel::confirmAge,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

@Composable
fun AgeConfirmationContent(
    uiState: AgeConfirmationUiState,
    onDateChanged: (day: String, month: String, year: String) -> Unit,
    onConfirmAge: () -> Unit,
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
            // Shield emblem
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(RoomieoPurplePrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RoomieoIcons.Lock,
                    contentDescription = null,
                    tint = RoomieoPurplePrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Confirm your age",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Roomieo is exclusively for adults aged 18 and older. Please enter your date of birth.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Date of birth 3-box row
            Text(
                text = "Date of Birth",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val dayFocus = remember { FocusRequester() }
            val monthFocus = remember { FocusRequester() }
            val yearFocus = remember { FocusRequester() }
            val focusManager = LocalFocusManager.current

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Day Box
                OutlinedTextField(
                    value = uiState.day,
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }.take(2)
                        onDateChanged(clean, uiState.month, uiState.year)
                        if (clean.length == 2 && uiState.day.length < 2) {
                            monthFocus.requestFocus()
                        }
                    },
                    label = { Text("DD") },
                    placeholder = { Text("01") },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(dayFocus),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { monthFocus.requestFocus() }
                    ),
                    shape = RoomieoInputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                )

                // Month Box
                OutlinedTextField(
                    value = uiState.month,
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }.take(2)
                        onDateChanged(uiState.day, clean, uiState.year)
                        if (clean.length == 2 && uiState.month.length < 2) {
                            yearFocus.requestFocus()
                        }
                    },
                    label = { Text("MM") },
                    placeholder = { Text("05") },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(monthFocus),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { yearFocus.requestFocus() }
                    ),
                    shape = RoomieoInputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                )

                // Year Box
                OutlinedTextField(
                    value = uiState.year,
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }.take(4)
                        onDateChanged(uiState.day, uiState.month, clean)
                        if (clean.length == 4 && uiState.year.length < 4) {
                            focusManager.clearFocus()
                        }
                    },
                    label = { Text("YYYY") },
                    placeholder = { Text("2002") },
                    modifier = Modifier
                        .weight(1.4f)
                        .focusRequester(yearFocus),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    shape = RoomieoInputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                )
            }

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // State 1: Under-18 Blocked State Card
            if (uiState.isUnder18) {
                Card(
                    shape = RoomieoCardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = RoomieoIcons.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .size(28.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Age Restriction Notice",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "You must be 18 or older to join Roomieo. As you are currently under 18, access cannot be granted. We look forward to welcoming you when you turn 18!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            } else if (uiState.isEligible && uiState.calculatedAge != null) {
                // State 2: Eligible State Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(RoomieoSuccess.copy(alpha = 0.15f))
                        .border(1.dp, RoomieoSuccess.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = RoomieoIcons.Check,
                            contentDescription = null,
                            tint = RoomieoSuccess,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Eligible to join (Age: ${uiState.calculatedAge})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = RoomieoSuccess
                            )
                            Text(
                                text = "Age requirements met. You can proceed to choose your role.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Privacy Reassurance
            Text(
                text = "Privacy note: Your date of birth is kept private and never shown to other users. Only your calculated age will be shown on your profile.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Continue Button (disabled if not eligible or under 18)
            RoomieoButton(
                text = "Confirm & Continue",
                onClick = onConfirmAge,
                enabled = uiState.isEligible && !uiState.isUnder18 && !uiState.isLoading,
                isLoading = uiState.isLoading,
                variant = RoomieoButtonVariant.PrimaryPurple,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Age Confirmation - Default")
@Preview(name = "Age Confirmation - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AgeConfirmationDefaultPreview() {
    RoomieoTheme {
        AgeConfirmationContent(
            uiState = AgeConfirmationUiState(day = "15", month = "08", year = "2002", calculatedAge = 24, isEligible = true),
            onDateChanged = { _, _, _ -> },
            onConfirmAge = {},
            onNavigateBack = {}
        )
    }
}

@Preview(name = "Age Confirmation - Under 18 Blocked")
@Composable
private fun AgeConfirmationUnder18Preview() {
    RoomieoTheme {
        AgeConfirmationContent(
            uiState = AgeConfirmationUiState(day = "10", month = "02", year = "2010", calculatedAge = 16, isUnder18 = true),
            onDateChanged = { _, _, _ -> },
            onConfirmAge = {},
            onNavigateBack = {}
        )
    }
}
