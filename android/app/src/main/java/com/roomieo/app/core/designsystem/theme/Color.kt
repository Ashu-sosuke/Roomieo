package com.roomieo.app.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ==========================================
// CORE BRAND TOKENS
// ==========================================
val RoomieoPurplePrimary = Color(0xFF5B21B6)
val RoomieoPurpleLight = Color(0xFF7C3AED)
val RoomieoPurpleDark = Color(0xFF4C1D95)

val RoomieoCoralAccent = Color(0xFFFF7A59)
val RoomieoCoralLight = Color(0xFFFF9478)
val RoomieoCoralDark = Color(0xFFE05835)

val RoomieoLightBackground = Color(0xFFF8F7FF)
val RoomieoDarkText = Color(0xFF1F1B3A)
val RoomieoMuted = Color(0xFF77718F)
val RoomieoBorder = Color(0xFFE9E3F5)

// ==========================================
// DERIVED SURFACE & CONTAINER TOKENS (LIGHT)
// ==========================================
val RoomieoSurfaceLight = Color(0xFFFFFFFF)
val RoomieoSurfaceVariantLight = Color(0xFFF1EFF8)
val RoomieoPurpleContainerLight = Color(0xFFEDE9FE)
val RoomieoOnPurpleContainerLight = Color(0xFF3B0764)
val RoomieoCoralContainerLight = Color(0xFFFFEBE5)
val RoomieoOnCoralContainerLight = Color(0xFF7C1D06)
val RoomieoOutlineLight = RoomieoBorder
val RoomieoOutlineVariantLight = Color(0xFFF0EDF7)
val RoomieoTextPrimaryLight = RoomieoDarkText
val RoomieoTextSecondaryLight = RoomieoMuted
val RoomieoTextTertiaryLight = Color(0xFF9E99B4)

// ==========================================
// DERIVED SURFACE & CONTAINER TOKENS (DARK)
// ==========================================
val RoomieoBackgroundDark = Color(0xFF1F1B3A)
val RoomieoSurfaceDark = Color(0xFF282347)
val RoomieoSurfaceVariantDark = Color(0xFF332D56)
val RoomieoPurpleContainerDark = Color(0xFF4C1D95)
val RoomieoOnPurpleContainerDark = Color(0xFFEDE9FE)
val RoomieoCoralContainerDark = Color(0xFF581D10)
val RoomieoOnCoralContainerDark = Color(0xFFFFDBD1)
val RoomieoOutlineDark = Color(0xFF433B6B)
val RoomieoOutlineVariantDark = Color(0xFF322C52)
val RoomieoTextPrimaryDark = Color(0xFFF8F7FF)
val RoomieoTextSecondaryDark = Color(0xFFB5B0CC)
val RoomieoTextTertiaryDark = Color(0xFF837D9E)

// ==========================================
// STATUS & FEEDBACK TOKENS
// ==========================================
val RoomieoSuccess = Color(0xFF10B981)
val RoomieoSuccessContainer = Color(0xFFD1FAE5)
val RoomieoOnSuccessContainer = Color(0xFF065F46)

val RoomieoError = Color(0xFFEF4444)
val RoomieoErrorContainer = Color(0xFFFEE2E2)
val RoomieoOnErrorContainer = Color(0xFF991B1B)

val RoomieoWarning = Color(0xFFF59E0B)
val RoomieoWarningContainer = Color(0xFFFEF3C7)
val RoomieoOnWarningContainer = Color(0xFF92400E)

val RoomieoVerified = Color(0xFF5B21B6)
val RoomieoVerifiedContainer = Color(0xFFEDE9FE)
val RoomieoOnVerifiedContainer = Color(0xFF3B0764)

// ==========================================
// EXTENDED CUSTOM BRAND PALETTE
// ==========================================
@Immutable
data class RoomieoCustomColors(
    val coral: Color = RoomieoCoralAccent,
    val onCoral: Color = Color.White,
    val coralContainer: Color = RoomieoCoralContainerLight,
    val onCoralContainer: Color = RoomieoOnCoralContainerLight,
    val verified: Color = RoomieoVerified,
    val onVerified: Color = Color.White,
    val verifiedContainer: Color = RoomieoVerifiedContainer,
    val success: Color = RoomieoSuccess,
    val warning: Color = RoomieoWarning,
    val textSecondary: Color = RoomieoTextSecondaryLight,
    val textTertiary: Color = RoomieoTextTertiaryLight,
    val border: Color = RoomieoBorder
)

val LocalRoomieoCustomColors = staticCompositionLocalOf { RoomieoCustomColors() }
