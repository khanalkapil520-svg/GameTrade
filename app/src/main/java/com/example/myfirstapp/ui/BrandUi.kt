package com.example.myfirstapp.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.R

private val LogoForeground = Color(0xFF1A1414)
private val LogoBackground = Color(0xFF4AD1BC)

private val LucidaCalligraphy = FontFamily(
    Font(R.font.lucida_calligraphy)
)

@Composable
fun BrandBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "water_bg")

    val bubble1X = transition.animateFloat(
        initialValue = 120f,
        targetValue = 520f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble1X"
    )

    val bubble1Y = transition.animateFloat(
        initialValue = 240f,
        targetValue = 120f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble1Y"
    )

    val bubble2X = transition.animateFloat(
        initialValue = 820f,
        targetValue = 500f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble2X"
    )

    val bubble2Y = transition.animateFloat(
        initialValue = 820f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble2Y"
    )

    val bubble3X = transition.animateFloat(
        initialValue = 240f,
        targetValue = 780f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble3X"
    )

    val bubble3Y = transition.animateFloat(
        initialValue = 1150f,
        targetValue = 760f,
        animationSpec = infiniteRepeatable(
            animation = tween(9500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble3Y"
    )

    val waveShift = transition.animateFloat(
        initialValue = 0f,
        targetValue = 220f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveShift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEAF8FF))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF4FDFF),
                        Color(0xFFDFF6FF),
                        Color(0xFFCDEEFF),
                        Color(0xFFE8FBFF)
                    )
                ),
                style = Fill
            )

            val wave1 = Path().apply {
                moveTo(0f, size.height * 0.18f)
                quadraticTo(
                    size.width * 0.25f,
                    size.height * 0.10f + waveShift.value * 0.03f,
                    size.width * 0.5f,
                    size.height * 0.18f
                )
                quadraticTo(
                    size.width * 0.75f,
                    size.height * 0.26f - waveShift.value * 0.02f,
                    size.width,
                    size.height * 0.18f
                )
                lineTo(size.width, 0f)
                lineTo(0f, 0f)
                close()
            }

            drawPath(
                path = wave1,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color(0xFFB8ECF5).copy(alpha = 0.18f)
                    )
                )
            )

            val wave2 = Path().apply {
                moveTo(0f, size.height * 0.72f)
                quadraticTo(
                    size.width * 0.28f,
                    size.height * 0.64f - waveShift.value * 0.02f,
                    size.width * 0.54f,
                    size.height * 0.74f
                )
                quadraticTo(
                    size.width * 0.8f,
                    size.height * 0.82f + waveShift.value * 0.02f,
                    size.width,
                    size.height * 0.73f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            drawPath(
                path = wave2,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFAEE9F5).copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )

            fun drawWaterBubble(center: Offset, radius: Float, fillColor: Color) {
                drawCircle(
                    color = fillColor,
                    radius = radius,
                    center = center
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = radius * 0.06f)
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = radius * 0.78f,
                    center = center + Offset(-radius * 0.08f, -radius * 0.08f),
                    style = Stroke(width = radius * 0.03f)
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = radius * 0.14f,
                    center = center + Offset(-radius * 0.28f, -radius * 0.28f)
                )
            }

            drawWaterBubble(
                center = Offset(bubble1X.value, bubble1Y.value),
                radius = size.minDimension * 0.18f,
                fillColor = Color(0xFF8DE9E1).copy(alpha = 0.12f)
            )

            drawWaterBubble(
                center = Offset(bubble2X.value, bubble2Y.value),
                radius = size.minDimension * 0.22f,
                fillColor = Color(0xFFA8DFFF).copy(alpha = 0.11f)
            )

            drawWaterBubble(
                center = Offset(bubble3X.value, bubble3Y.value),
                radius = size.minDimension * 0.14f,
                fillColor = Color(0xFFD7F2FF).copy(alpha = 0.10f)
            )
        }

        content()
    }
}

@Composable
fun GameTradeLogo(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(108.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            shadowElevation = 10.dp,
            color = LogoBackground
        ) {}

        Text(
            text = "GT",
            color = LogoForeground,
            fontSize = 30.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = LucidaCalligraphy
        )
    }
}
