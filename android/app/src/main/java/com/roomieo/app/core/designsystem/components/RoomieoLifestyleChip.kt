package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoChipShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun RoomieoLifestyleChip(
    text: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    icon: ImageVector? = null,
    emoji: String? = null
) {
    val isClickable = onClick != null
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }

    val clickableModifier = if (isClickable) {
        Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoomieoChipShape)
            .clickable(role = Role.Checkbox, onClick = onClick!!)
    } else {
        Modifier.clip(RoomieoChipShape)
    }

    Box(
        modifier = modifier
            .then(clickableModifier)
            .background(color = containerColor, shape = RoomieoChipShape)
            .border(width = 1.dp, color = borderColor, shape = RoomieoChipShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (emoji != null) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

@Composable
fun RoomieoFilterChip(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    FilterChip(
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium
            )
        },
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = RoomieoChipShape,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = RoomieoIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    )
}

@Preview(name = "Lifestyle Chip - Selected")
@Preview(name = "Lifestyle Chip - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoLifestyleChipSelectedPreview() {
    RoomieoTheme {
        RoomieoLifestyleChip(
            text = "Vegetarian",
            emoji = "🥦",
            isSelected = true,
            onClick = {}
        )
    }
}

@Preview(name = "Lifestyle Chip - Unselected")
@Composable
private fun RoomieoLifestyleChipUnselectedPreview() {
    RoomieoTheme {
        RoomieoLifestyleChip(
            text = "Night Owl",
            emoji = "🦉",
            isSelected = false,
            onClick = {}
        )
    }
}

@Preview(name = "Filter Chip - Selected")
@Composable
private fun RoomieoFilterChipSelectedPreview() {
    RoomieoTheme {
        RoomieoFilterChip(
            text = "Girls Only",
            selected = true,
            onSelectedChange = {}
        )
    }
}

@Preview(name = "Filter Chip - Unselected")
@Composable
private fun RoomieoFilterChipUnselectedPreview() {
    RoomieoTheme {
        RoomieoFilterChip(
            text = "Bachelors Allowed",
            selected = false,
            onSelectedChange = {}
        )
    }
}
