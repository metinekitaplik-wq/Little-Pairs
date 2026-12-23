package com.example.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CardItem
import com.example.data.model.PlayMode
import com.example.media.drawableRes
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.MatchGlowGreen
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SunshineAccent
import com.example.ui.theme.TangerinePrimary
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

private data class SparkleSpec(
    val angleDeg: Float,
    val distanceFactor: Float,
    val color: Color,
    val radiusDp: Float
)

private val MATCH_SPARKLES = listOf(
    SparkleSpec(-90f, 0.62f, SunshineAccent, 9f),
    SparkleSpec(-35f, 0.58f, BerryAccent, 8f),
    SparkleSpec(25f, 0.58f, TangerinePrimary, 8.5f),
    SparkleSpec(90f, 0.58f, Color(0xFFA58BFF), 7.5f),
    SparkleSpec(150f, 0.58f, MintSecondary, 8f),
    SparkleSpec(-145f, 0.58f, SunshineAccent, 8.5f)
)

@Composable
fun GameCard(
    card: CardItem,
    displayLabel: String,
    size: Dp,
    isFlipped: Boolean,
    isSelected: Boolean,
    isMatched: Boolean,
    justMatched: Boolean,
    showLabel: Boolean,
    playMode: PlayMode,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_flip_rotation"
    )

    val matchPulse = remember { Animatable(1f) }
    val sparkleProgress = remember { Animatable(0f) }

    LaunchedEffect(justMatched) {
        if (justMatched) {
            matchPulse.snapTo(1f)
            matchPulse.animateTo(1.09f, tween(170, easing = FastOutSlowInEasing))
            matchPulse.animateTo(0.97f, tween(140, easing = FastOutSlowInEasing))
            matchPulse.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(justMatched) {
        if (justMatched) {
            sparkleProgress.snapTo(0f)
            sparkleProgress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        } else {
            sparkleProgress.snapTo(0f)
        }
    }

    val selectedScale by animateFloatAsState(
        targetValue = when {
            isSelected -> 1.045f
            playMode == PlayMode.OPEN && isMatched && !justMatched -> 0.95f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_selected_scale"
    )

    val cardAlpha by animateFloatAsState(
        targetValue = if (playMode == PlayMode.OPEN && isMatched && !justMatched) 0.48f else 1f,
        animationSpec = tween(380),
        label = "card_open_alpha"
    )

    val hiddenDesc = stringResource(R.string.cd_hidden_card)
    val cardShape = RoundedCornerShape(20.dp)
    val labelFontSize = (size.value * 0.115f).coerceIn(11f, 17f).sp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .scale(selectedScale * matchPulse.value)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 14f * density
                }
                .shadow(
                    elevation = if (isSelected || justMatched) 10.dp else 6.dp,
                    shape = cardShape,
                    ambientColor = Color(0x368A6C4C),
                    spotColor = Color(0x368A6C4C)
                )
                .clip(cardShape)
                .alpha(cardAlpha)
                .semantics {
                    contentDescription = if (isFlipped) displayLabel else hiddenDesc
                    role = Role.Button
                }
                .testTag("game_card_${card.id}")
                .clickable(
                    enabled = !isMatched,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTap
                )
        ) {
            if (rotation <= 90f) {
                CardBackFace()
            } else {
                // Counter-rotate front face by 180deg so artwork & labels are never mirrored
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    CardFrontFace(
                        card = card,
                        displayLabel = displayLabel,
                        isSelected = isSelected,
                        isMatched = isMatched,
                        playMode = playMode,
                        showLabel = showLabel,
                        labelFontSize = labelFontSize
                    )
                }
            }
        }

        // Lightweight match sparkle burst
        if (justMatched && sparkleProgress.value > 0f && sparkleProgress.value < 1f) {
            val p = sparkleProgress.value
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val baseRadius = this.size.minDimension
                val alphaVal = if (p < 0.25f) p / 0.25f else (1f - p) / 0.75f

                MATCH_SPARKLES.forEach { spec ->
                    val rad = Math.toRadians(spec.angleDeg.toDouble())
                    val dist = baseRadius * spec.distanceFactor * p
                    val sx = cx + (dist * cos(rad)).toFloat()
                    val sy = cy + (dist * sin(rad)).toFloat()
                    val r = spec.radiusDp.dp.toPx() * (0.4f + 0.7f * p)
                    drawPath(
                        path = starPath(sx, sy, r, r * 0.45f),
                        color = spec.color.copy(alpha = alphaVal.coerceIn(0f, 1f))
                    )
                }
            }
        }
    }
}

@Composable
private fun CardBackFace() {
    val cardShape = RoundedCornerShape(20.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(TangerinePrimary, cardShape)
            .border(5.dp, Color.White, cardShape)
    ) {
        // Playful polka dots + inner dashed storybook frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 24.dp.toPx()
            var row = 0
            var y = step * 0.5f
            while (y < size.height) {
                var x = if (row % 2 == 0) step * 0.5f else step
                while (x < size.width) {
                    drawCircle(
                        color = if (row % 2 == 0) Color(0x55FFFBF2) else Color(0x66FFD166),
                        radius = 2.6.dp.toPx(),
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step * 0.85f
                row++
            }

            val inset = size.minDimension * 0.14f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.68f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(
                    size.width - inset * 2f,
                    size.height - inset * 2f
                ),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize(0.42f)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.28f))
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = Color(0xFFFFF8DC),
                modifier = Modifier.fillMaxSize(0.72f)
            )
        }
    }
}

@Composable
private fun CardFrontFace(
    card: CardItem,
    displayLabel: String,
    isSelected: Boolean,
    isMatched: Boolean,
    playMode: PlayMode,
    showLabel: Boolean,
    labelFontSize: androidx.compose.ui.unit.TextUnit
) {
    val cardShape = RoundedCornerShape(20.dp)
    val ringColor = when {
        isSelected -> SunshineAccent
        isMatched && playMode == PlayMode.CLASSIC -> MatchGlowGreen
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(card.bgColorArgb), cardShape)
            .border(5.dp, Color.White, cardShape)
            .then(
                if (ringColor != Color.White) {
                    Modifier.border(3.5.dp, ringColor, cardShape)
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 8.dp,
                    end = 8.dp,
                    top = 8.dp,
                    bottom = if (showLabel) 6.dp else 8.dp
                )
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val photoFile = card.photoPath?.let { File(it) }
                when {
                    photoFile != null && photoFile.exists() -> {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(photoFile)
                                .crossfade(false)
                                .build(),
                            contentDescription = displayLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(13.dp))
                        )
                    }
                    card.artKey != null -> {
                        Image(
                            painter = painterResource(card.artKey.drawableRes()),
                            contentDescription = displayLabel,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize(if (showLabel) 0.92f else 0.94f)
                        )
                    }
                    else -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color.White.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = displayLabel.take(2),
                                style = MaterialTheme.typography.headlineMedium,
                                color = CocoaInk
                            )
                        }
                    }
                }
            }

            if (showLabel) {
                Text(
                    text = displayLabel,
                    color = CocoaInk,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                )
            }
        }

        if (isMatched) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(22.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(SunshineAccent)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

internal fun starPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((-90 + i * 36).toDouble())
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
