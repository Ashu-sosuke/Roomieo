package com.roomieo.app.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class RoomieoSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 12.dp,
    val l: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val xxxl: Dp = 32.dp,
    val section: Dp = 40.dp,
    val huge: Dp = 48.dp,
    val minTouchTarget: Dp = 48.dp,
    val buttonHeight: Dp = 52.dp,
    val inputHeight: Dp = 56.dp,
    val cardCornerRadius: Dp = 24.dp,
    val inputCornerRadius: Dp = 18.dp,
    val bottomSheetTopRadius: Dp = 28.dp
)

val LocalRoomieoSpacing = staticCompositionLocalOf { RoomieoSpacing() }
