package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoBadgeShape
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

enum class VerifiedBadgeSize(val iconSize: Dp, val containerSize: Dp) {
    Small(iconSize = 14.dp, containerSize = 18.dp),
    Medium(iconSize = 18.dp, containerSize = 24.dp),
    Large(iconSize = 22.dp, containerSize = 28.dp)
}

@Composable
fun RoomieoVerifiedBadge(
    modifier: Modifier = Modifier,
    size: VerifiedBadgeSize = VerifiedBadgeSize.Medium,
    showText: Boolean = false,
    text: String = stringResource(R.string.verified_user)
) {
    val description = stringResource(R.string.cd_verified_badge)

    if (showText) {
        Row(
            modifier = modifier
                .background(
                    color = RoomieoTheme.customColors.verifiedContainer,
                    shape = RoomieoBadgeShape
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .semantics { contentDescription = description },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = RoomieoIcons.VerifiedBadge,
                contentDescription = null,
                tint = RoomieoTheme.customColors.verified,
                modifier = Modifier.size(size.iconSize)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = when (size) {
                    VerifiedBadgeSize.Small -> MaterialTheme.typography.labelSmall
                    VerifiedBadgeSize.Medium -> MaterialTheme.typography.labelMedium
                    VerifiedBadgeSize.Large -> MaterialTheme.typography.labelLarge
                },
                color = RoomieoTheme.customColors.verified,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(size.containerSize)
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = RoomieoIcons.VerifiedBadge,
                contentDescription = null,
                tint = RoomieoTheme.customColors.verified,
                modifier = Modifier.size(size.iconSize)
            )
        }
    }
}

@Preview(name = "Badge - Icon Only Medium")
@Preview(name = "Badge - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoVerifiedBadgeIconPreview() {
    RoomieoTheme {
        RoomieoVerifiedBadge(size = VerifiedBadgeSize.Medium)
    }
}

@Preview(name = "Badge - With Text Pill")
@Composable
private fun RoomieoVerifiedBadgeTextPreview() {
    RoomieoTheme {
        RoomieoVerifiedBadge(
            size = VerifiedBadgeSize.Medium,
            showText = true
        )
    }
}

@Preview(name = "Badge - Large With Text")
@Composable
private fun RoomieoVerifiedBadgeLargePreview() {
    RoomieoTheme {
        RoomieoVerifiedBadge(
            size = VerifiedBadgeSize.Large,
            showText = true
        )
    }
}
