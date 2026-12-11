package com.roomieo.app.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = RoomieoPurpleLight,
    onPrimary = Color.White,
    primaryContainer = RoomieoPurpleContainerDark,
    onPrimaryContainer = RoomieoOnPurpleContainerDark,
    secondary = RoomieoCoralAccent,
    onSecondary = Color.White,
    secondaryContainer = RoomieoCoralContainerDark,
    onSecondaryContainer = RoomieoOnCoralContainerDark,
    background = RoomieoBackgroundDark,
    onBackground = RoomieoTextPrimaryDark,
    surface = RoomieoSurfaceDark,
    onSurface = RoomieoTextPrimaryDark,
    surfaceVariant = RoomieoSurfaceVariantDark,
    onSurfaceVariant = RoomieoTextSecondaryDark,
    outline = RoomieoOutlineDark,
    outlineVariant = RoomieoOutlineVariantDark,
    error = RoomieoError,
    onError = Color.White,
    errorContainer = RoomieoErrorContainer,
    onErrorContainer = RoomieoOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = RoomieoPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = RoomieoPurpleContainerLight,
    onPrimaryContainer = RoomieoOnPurpleContainerLight,
    secondary = RoomieoCoralAccent,
    onSecondary = Color.White,
    secondaryContainer = RoomieoCoralContainerLight,
    onSecondaryContainer = RoomieoOnCoralContainerLight,
    background = RoomieoLightBackground,
    onBackground = RoomieoDarkText,
    surface = RoomieoSurfaceLight,
    onSurface = RoomieoDarkText,
    surfaceVariant = RoomieoSurfaceVariantLight,
    onSurfaceVariant = RoomieoTextSecondaryLight,
    outline = RoomieoOutlineLight,
    outlineVariant = RoomieoOutlineVariantLight,
    error = RoomieoError,
    onError = Color.White,
    errorContainer = RoomieoErrorContainer,
    onErrorContainer = RoomieoOnErrorContainer
)

@Composable
fun RoomieoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val customColors = if (darkTheme) {
        RoomieoCustomColors(
            coral = RoomieoCoralAccent,
            onCoral = Color.White,
            coralContainer = RoomieoCoralContainerDark,
            onCoralContainer = RoomieoOnCoralContainerDark,
            verified = RoomieoVerified,
            onVerified = Color.White,
            verifiedContainer = RoomieoSurfaceVariantDark,
            success = RoomieoSuccess,
            warning = RoomieoWarning,
            textSecondary = RoomieoTextSecondaryDark,
            textTertiary = RoomieoTextTertiaryDark,
            border = RoomieoOutlineDark
        )
    } else {
        RoomieoCustomColors(
            coral = RoomieoCoralAccent,
            onCoral = Color.White,
            coralContainer = RoomieoCoralContainerLight,
            onCoralContainer = RoomieoOnCoralContainerLight,
            verified = RoomieoVerified,
            onVerified = Color.White,
            verifiedContainer = RoomieoVerifiedContainer,
            success = RoomieoSuccess,
            warning = RoomieoWarning,
            textSecondary = RoomieoTextSecondaryLight,
            textTertiary = RoomieoTextTertiaryLight,
            border = RoomieoBorder
        )
    }

    CompositionLocalProvider(
        LocalRoomieoSpacing provides RoomieoSpacing(),
        LocalRoomieoCustomColors provides customColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = RoomieoShapes,
            content = content
        )
    }
}

object RoomieoTheme {
    val spacing: RoomieoSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalRoomieoSpacing.current

    val customColors: RoomieoCustomColors
        @Composable
        @ReadOnlyComposable
        get() = LocalRoomieoCustomColors.current
}
