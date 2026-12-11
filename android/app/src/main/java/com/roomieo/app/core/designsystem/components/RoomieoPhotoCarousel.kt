package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.icons.RoomieoIcons
import com.roomieo.app.core.designsystem.theme.RoomieoBackgroundDark
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoCoralDark
import com.roomieo.app.core.designsystem.theme.RoomieoPurpleDark
import com.roomieo.app.core.designsystem.theme.RoomieoPurpleLight
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import com.roomieo.app.core.designsystem.theme.RoomieoTheme
import com.roomieo.app.core.designsystem.theme.RoomieoVerified
import com.roomieo.app.core.model.PhotoSlide
import com.roomieo.app.core.model.PhotoSlideTheme

@Composable
fun RoomieoPhotoCarousel(
    slides: List<PhotoSlide>,
    modifier: Modifier = Modifier,
    onCenterTap: (() -> Unit)? = null
) {
    val safeSlides = slides.ifEmpty {
        listOf(
            PhotoSlide(
                title = "Roomieo Profile",
                subtitle = "Verified Member",
                emoji = "",
                theme = PhotoSlideTheme.PURPLE_VIBE
            )
        )
    }

    var currentIndex by remember(safeSlides) { mutableIntStateOf(0) }
    val currentSlide = safeSlides[currentIndex.coerceIn(0, safeSlides.lastIndex)]

    val gradientColors = when (currentSlide.theme) {
        PhotoSlideTheme.PURPLE_VIBE -> listOf(RoomieoPurpleLight, RoomieoPurplePrimary, RoomieoPurpleDark)
        PhotoSlideTheme.CORAL_WARM -> listOf(RoomieoCoralAccent, RoomieoCoralDark, RoomieoPurpleDark)
        PhotoSlideTheme.TEAL_FRESH -> listOf(RoomieoVerified, RoomieoPurplePrimary, RoomieoBackgroundDark)
        PhotoSlideTheme.INDIGO_NIGHT -> listOf(RoomieoPurplePrimary, RoomieoBackgroundDark, RoomieoPurpleDark)
    }

    Box(
        modifier = modifier
            .background(Brush.verticalGradient(gradientColors))
            .pointerInput(safeSlides, onCenterTap) {
                detectTapGestures { offset ->
                    val width = size.width.toFloat()
                    when {
                        offset.x < width * 0.28f && safeSlides.size > 1 -> {
                            currentIndex = (currentIndex - 1).coerceAtLeast(0)
                        }
                        offset.x > width * 0.72f && safeSlides.size > 1 -> {
                            currentIndex = (currentIndex + 1).coerceAtMost(safeSlides.lastIndex)
                        }
                        else -> onCenterTap?.invoke()
                    }
                }
            }
    ) {
        if (currentSlide.imageResId != null) {
            Image(
                painter = painterResource(id = currentSlide.imageResId),
                contentDescription = currentSlide.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Subtle vector fallback when no drawable photo is attached
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RoomieoIcons.Person,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        // Top Story-style progress bars
        if (safeSlides.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                safeSlides.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == currentIndex) Color.White else Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }
        }

        // Slide caption pill (only when non-photo or secondary slide)
        if (currentSlide.imageResId == null || currentIndex > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 30.dp, start = 14.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = currentSlide.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bottom subtle scrim for legible text overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
        )
    }
}

@Preview(name = "Photo Carousel - Light")
@Preview(name = "Photo Carousel - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoPhotoCarouselPreview() {
    RoomieoTheme {
        RoomieoPhotoCarousel(
            slides = listOf(
                PhotoSlide("Aarav • 22", "CS Student at Graphic Era", "", PhotoSlideTheme.PURPLE_VIBE),
                PhotoSlide("The Space", "2 BHK • Clement Town", "", PhotoSlideTheme.CORAL_WARM)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        )
    }
}
