package com.roomieo.app.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.roomieo.app.core.designsystem.theme.RoomieoCoralAccent
import com.roomieo.app.core.designsystem.theme.RoomieoPurplePrimary
import kotlin.math.PI
import kotlin.math.sin

/**
 * Custom Roomieo brand mark: purple house silhouette with two people (white + coral) inside.
 */
@Composable
fun RoomieoLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    houseColor: Color = RoomieoPurplePrimary,
    personLeftColor: Color = Color.White,
    personRightColor: Color = RoomieoCoralAccent
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // House roof + body
        val housePath = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.94f, h * 0.42f)
            lineTo(w * 0.84f, h * 0.42f)
            lineTo(w * 0.84f, h * 0.90f)
            lineTo(w * 0.16f, h * 0.90f)
            lineTo(w * 0.16f, h * 0.42f)
            lineTo(w * 0.06f, h * 0.42f)
            close()
        }
        drawPath(path = housePath, color = houseColor)

        // Left person (head + shoulders)
        drawCircle(
            color = personLeftColor,
            radius = w * 0.095f,
            center = Offset(w * 0.38f, h * 0.48f)
        )
        drawRoundRect(
            color = personLeftColor,
            topLeft = Offset(w * 0.25f, h * 0.60f),
            size = Size(w * 0.26f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Right person (head + shoulders)
        drawCircle(
            color = personRightColor,
            radius = w * 0.095f,
            center = Offset(w * 0.62f, h * 0.48f)
        )
        drawRoundRect(
            color = personRightColor,
            topLeft = Offset(w * 0.49f, h * 0.60f),
            size = Size(w * 0.26f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
    }
}

/**
 * Renders a synthetic portrait photograph with clean fallback initials when no drawable is provided.
 */
@Composable
fun RoomieoAvatarImage(
    @DrawableRes photoResId: Int?,
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    shape: Shape = CircleShape,
    borderColor: Color? = null,
    borderWidth: Dp = 2.dp
) {
    val baseModifier = modifier
        .size(size)
        .clip(shape)
        .then(
            if (borderColor != null) {
                Modifier.border(borderWidth, borderColor, shape)
            } else {
                Modifier
            }
        )

    if (photoResId != null) {
        Image(
            painter = painterResource(id = photoResId),
            contentDescription = "$name profile photo",
            contentScale = ContentScale.Crop,
            modifier = baseModifier
        )
    } else {
        val initials = remember(name) {
            name.trim().split(" ").filter { it.isNotEmpty() }.take(2)
                .joinToString("") { it.first().uppercase() }
                .ifEmpty { "R" }
        }
        Box(
            modifier = baseModifier.background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color
)

/**
 * Lightweight animated confetti celebration overlay using Compose Canvas.
 */
@Composable
fun RoomieoConfettiOverlay(
    modifier: Modifier = Modifier
) {
    val particles = remember {
        val colors = listOf(
            RoomieoCoralAccent,
            RoomieoPurplePrimary,
            Color(0xFF7C3AED),
            Color(0xFFF59E0B),
            Color(0xFF10B981)
        )
        List(26) { index ->
            ConfettiParticle(
                xFraction = ((index * 37) % 100) / 100f,
                yOffset = ((index * 19) % 100) / 100f,
                speed = 0.6f + ((index % 5) * 0.15f),
                sizeDp = 5f + (index % 4) * 2f,
                color = colors[index % colors.size]
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            val y = ((p.yOffset + progress * p.speed) % 1f) * size.height
            val sway = sin((progress * 2f * PI + p.xFraction * 10f).toDouble()).toFloat() * 14.dp.toPx()
            val x = (p.xFraction * size.width) + sway
            drawCircle(
                color = p.color.copy(alpha = 0.72f),
                radius = p.sizeDp.dp.toPx() / 2f,
                center = Offset(x, y)
            )
        }
    }
}
