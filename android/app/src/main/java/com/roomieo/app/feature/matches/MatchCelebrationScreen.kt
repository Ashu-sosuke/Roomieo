package com.roomieo.app.feature.matches

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomieo.app.core.designsystem.components.RoomieoButton
import com.roomieo.app.core.designsystem.components.RoomieoButtonVariant
import com.roomieo.app.core.designsystem.components.RoomieoLifestyleChip
import com.roomieo.app.core.designsystem.components.RoomieoOutlinedButton
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurpleDark
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.SmokingPreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchCelebrationScreen(
    currentUserAvatarEmoji: String,
    matchedProfile: DiscoverProfile,
    onSendMessageClick: () -> Unit,
    onKeepDiscoveringClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entranceScale = remember { Animatable(0.85f) }
    val entranceAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        entranceScale.animateTo(1f, animationSpec = tween(450, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        entranceAlpha.animateTo(1f, animationSpec = tween(350))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "heart_pulse")
    val heartScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart_scale"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .scale(entranceScale.value)
                .alpha(entranceAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Subtle celebratory badge
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(RoomieoCoralAccent.copy(alpha = 0.14f))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "✨ Mutual Match",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = RoomieoCoralAccent
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "It's a match!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "You both want to connect.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Side-by-side Avatars with animated Coral Heart
            Box(
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Current User Avatar
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .offset(x = 12.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(RoomieoPurplePrimary, RoomieoPurpleDark)
                                )
                            )
                            .border(4.dp, MaterialTheme.colorScheme.background, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = currentUserAvatarEmoji, fontSize = 52.sp)
                    }

                    // Matched User Avatar
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .offset(x = (-12).dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(RoomieoCoralAccent, RoomieoPurplePrimary)
                                )
                            )
                            .border(4.dp, MaterialTheme.colorScheme.background, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = matchedProfile.avatarEmoji, fontSize = 52.sp)
                    }
                }

                // Pulsing Heart Centerpiece
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .scale(heartScale)
                        .clip(CircleShape)
                        .background(RoomieoCoralAccent)
                        .border(3.dp, MaterialTheme.colorScheme.background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = RoomieoIcons.Heart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Matched User Name + Verified Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${matchedProfile.fullName}, ${matchedProfile.age}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (matchedProfile.isVerified) {
                    Spacer(modifier = Modifier.width(8.dp))
                    RoomieoVerifiedBadge(size = VerifiedBadgeSize.Medium)
                }
            }

            Text(
                text = "${matchedProfile.occupation} • ${matchedProfile.area}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Lifestyle compatibility tags
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RoomieoLifestyleChip(
                    text = matchedProfile.foodPreference.displayName,
                    emoji = matchedProfile.foodPreference.emoji,
                    isSelected = true
                )
                RoomieoLifestyleChip(
                    text = matchedProfile.sleepSchedule.displayName,
                    emoji = matchedProfile.sleepSchedule.emoji,
                    isSelected = true
                )
                if (matchedProfile.smoking == SmokingPreference.NEVER) {
                    RoomieoLifestyleChip(
                        text = "Non-smoker",
                        emoji = "🚭",
                        isSelected = true
                    )
                }
                RoomieoLifestyleChip(
                    text = matchedProfile.cleanliness.displayName,
                    emoji = matchedProfile.cleanliness.emoji,
                    isSelected = false
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Send a Message CTA
            RoomieoButton(
                text = "Send a message",
                onClick = onSendMessageClick,
                leadingIcon = RoomieoIcons.Chat,
                variant = RoomieoButtonVariant.AccentCoral,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Keep Discovering
            RoomieoOutlinedButton(
                text = "Keep discovering",
                onClick = onKeepDiscoveringClick,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "🔒 Your phone number is private.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Match Celebration - Light", showBackground = true)
@Preview(name = "Match Celebration - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MatchCelebrationScreenPreview() {
    RoomieoTheme {
        MatchCelebrationScreen(
            currentUserAvatarEmoji = "👨‍💻",
            matchedProfile = MockDiscoverData.profiles.first { it.fullName == "Riya" },
            onSendMessageClick = {},
            onKeepDiscoveringClick = {}
        )
    }
}
