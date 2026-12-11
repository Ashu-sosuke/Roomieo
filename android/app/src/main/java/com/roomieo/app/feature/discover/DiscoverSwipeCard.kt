package com.roomieo.app.feature.discover

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.components.RoomieoPhotoCarousel
import com.roomieo.app.core.designsystem.components.RoomieoVerifiedBadge
import com.roomieo.app.core.designsystem.components.VerifiedBadgeSize
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoCardShape
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.PetPreference
import com.roomieo.app.core.model.SmokingPreference
import com.roomieo.app.core.model.SwipeDirection
import com.roomieo.app.core.model.UserRole
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverSwipeCard(
    profile: DiscoverProfile,
    isTopCard: Boolean,
    onSwipe: (SwipeDirection) -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember(profile.id) { Animatable(0f) }
    val swipeThreshold = 260f

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }

    val dragProgress = (offsetX.value / swipeThreshold).coerceIn(-1f, 1f)
    val cardAlpha = if (isTopCard) {
        (1f - abs(dragProgress) * 0.25f).coerceIn(0.65f, 1f)
    } else {
        0.92f
    }

    val gestureModifier = if (isTopCard) {
        Modifier.pointerInput(profile.id) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    scope.launch {
                        when {
                            offsetX.value > swipeThreshold -> {
                                offsetX.animateTo(
                                    targetValue = 1200f,
                                    animationSpec = tween(durationMillis = 220)
                                )
                                onSwipe(SwipeDirection.LIKE)
                            }
                            offsetX.value < -swipeThreshold -> {
                                offsetX.animateTo(
                                    targetValue = -1200f,
                                    animationSpec = tween(durationMillis = 220)
                                )
                                onSwipe(SwipeDirection.SKIP)
                            }
                            else -> {
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                    }
                },
                onDragCancel = {
                    scope.launch {
                        offsetX.animateTo(0f, spring())
                    }
                },
                onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    scope.launch {
                        offsetX.snapTo(offsetX.value + dragAmount)
                    }
                }
            )
        }
    } else {
        Modifier
    }

    Card(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = if (isTopCard) offsetX.value else 0f
                rotationZ = if (isTopCard) offsetX.value / 28f else 0f
                scaleX = if (isTopCard) 1f else 0.95f
                scaleY = if (isTopCard) 1f else 0.95f
                alpha = cardAlpha
            }
            .then(gestureModifier),
        shape = RoomieoCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isTopCard) 8.dp else 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. PERSON-FIRST PHOTO CAROUSEL + OVERLAY
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                RoomieoPhotoCarousel(
                    slides = profile.photoSlides,
                    onCenterTap = onCardClick,
                    modifier = Modifier.fillMaxSize()
                )

                // Top-right Verified Pill (matching brand board)
                if (profile.isVerified) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 28.dp, end = 14.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.94f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoomieoVerifiedBadge(size = VerifiedBadgeSize.Small)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Verified",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Role top-left pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 28.dp, start = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (profile.role == UserRole.HOST) "Has a Room" else "Looking for Room",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // LIKE / SKIP Swipe Stamps
                if (isTopCard && dragProgress > 0.12f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 68.dp, start = 24.dp)
                            .alpha((dragProgress * 1.4f).coerceIn(0f, 1f))
                            .border(3.dp, RoomieoCoralAccent, RoundedCornerShape(12.dp))
                            .background(RoomieoCoralAccent.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "LIKE",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoomieoCoralAccent
                        )
                    }
                } else if (isTopCard && dragProgress < -0.12f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 68.dp, end = 24.dp)
                            .alpha((-dragProgress * 1.4f).coerceIn(0f, 1f))
                            .border(3.dp, Color.White, RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "SKIP",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                // Person-first Overlay at bottom of photo
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${profile.fullName}, ${profile.age}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (profile.isVerified) {
                            Spacer(modifier = Modifier.width(8.dp))
                            RoomieoVerifiedBadge(size = VerifiedBadgeSize.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${profile.occupation} • ${profile.collegeOrWorkplace}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${profile.area}, ${profile.city} • ${profile.distanceKm} km away",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            // 2. BIO, LIFESTYLE TAGS & SECONDARY FLAT DETAILS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = profile.shortBio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Lifestyle Tags
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompactTag("${profile.foodPreference.emoji} ${profile.foodPreference.displayName}")
                    CompactTag("${profile.sleepSchedule.emoji} ${profile.sleepSchedule.displayName}")
                    if (profile.smoking == SmokingPreference.NEVER) {
                        CompactTag("🚭 Non-smoker")
                    }
                    if (profile.pets == PetPreference.LOVE_PETS || profile.pets == PetPreference.OKAY_WITH_PETS) {
                        CompactTag("🐾 Pet friendly")
                    }
                }

                // Secondary Flat / Budget Details Strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (profile.flatDetails != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = RoomieoIcons.Home,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${profile.flatDetails.flatType} • ${profile.area}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${currencyFormatter.format(profile.flatDetails.rentShare)}/mo • Dep ${currencyFormatter.format(profile.flatDetails.deposit)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Move-in: ${profile.moveInDate}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Budget ${currencyFormatter.format(profile.monthlyBudget)}/mo",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactTag(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Preview(name = "Swipe Card - Host Light", showBackground = true)
@Preview(name = "Swipe Card - Host Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DiscoverSwipeCardPreview() {
    RoomieoTheme {
        DiscoverSwipeCard(
            profile = MockDiscoverData.profiles.first(),
            isTopCard = true,
            onSwipe = {},
            onCardClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp)
                .padding(16.dp)
        )
    }
}
