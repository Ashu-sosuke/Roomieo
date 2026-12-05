package com.roomieo.app.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val RoomieoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp), // Inputs ~18dp
    large = RoundedCornerShape(24.dp),  // Cards ~24dp
    extraLarge = RoundedCornerShape(28.dp) // Bottom sheets top radius
)

// Specific brand shapes
val RoomieoCardShape = RoundedCornerShape(24.dp)
val RoomieoInputShape = RoundedCornerShape(18.dp)
val RoomieoButtonShape = CircleShape
val RoomieoChipShape = CircleShape
val RoomieoBottomSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val RoomieoBadgeShape = CircleShape
val RoomieoDialogShape = RoundedCornerShape(28.dp)
