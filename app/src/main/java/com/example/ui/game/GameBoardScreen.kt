package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BuiltInDecks
import com.example.data.model.BoardTile
import com.example.data.model.Deck
import com.example.data.model.PlayMode
import com.example.ui.LittlePairsUiState
import com.example.ui.LittlePairsViewModel
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.DotMuted
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SunshineAccent
import com.example.ui.theme.TangerineDeep
import com.example.ui.theme.TangerinePrimary
import com.example.ui.theme.WarmBrownSecondary

@Composable
fun GameBoardScreen(
    uiState: LittlePairsUiState,
    onTileTap: (BoardTile) -> Unit,
    onSelectDeck: (String) -> Unit,
    onRestartRound: () -> Unit,
    onUnlockParentStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val round = uiState.round
    val settings = uiState.settings
    val activeDeck = uiState.activeDeck
    val totalPairs = round.tiles.size / 2

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                // Warm storybook cream paper backdrop with soft sunny & mint corner glows
                drawRect(CreamBackground)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x45FFE09E), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.12f),
                        radius = size.maxDimension * 0.45f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.12f),
                    radius = size.maxDimension * 0.45f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x282EC4B6), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.85f),
                        radius = size.maxDimension * 0.45f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.85f),
                    radius = size.maxDimension * 0.45f
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Minimal toddler-safe header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                DeckPickerPill(
                    decks = uiState.decks,
                    activeDeck = activeDeck,
                    cardCounts = uiState.cardCounts,
                    onSelectDeck = onSelectDeck
                )

                // Gentle progress star dots (never failure counters or timers)
                if (totalPairs in 1..6 && !round.roundComplete) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.78f))
                            .border(1.dp, Color.White, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        repeat(totalPairs) { index ->
                            val earned = index < round.matchedPairIds.size
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (earned) SunshineAccent else DotMuted,
                                modifier = Modifier
                                    .size(if (earned) 16.dp else 14.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (round.tiles.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 3.dp,
                            modifier = Modifier.border(2.dp, Color.White, CircleShape)
                        ) {
                            IconButton(
                                onClick = onRestartRound,
                                modifier = Modifier.testTag("restart_round_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.cd_shuffle_restart),
                                    tint = WarmBrownSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    ParentGateButton(onUnlock = onUnlockParentStudio)
                }
            }

            // Subtle Quick-Peek animated strip (no scary countdown text)
            QuickPeekBar(
                isPeeking = round.isPeeking,
                peekCycle = round.peekCycle,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp)
            )

            // Main zero-scroll responsive play arena
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.activeDeckCards.isEmpty()) {
                    EmptyDeckPromptCard(
                        deckName = activeDeck?.name ?: "This Deck",
                        onPlayAnimals = { onSelectDeck(BuiltInDecks.ANIMALS_DECK_ID) }
                    )
                } else {
                    val metrics = remember(maxWidth, maxHeight, round.tiles.size) {
                        computeOptimalGrid(maxWidth, maxHeight, round.tiles.size)
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(metrics.gap),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        for (row in 0 until metrics.rows) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(metrics.gap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (col in 0 until metrics.cols) {
                                    val idx = row * metrics.cols + col
                                    if (idx < round.tiles.size) {
                                        val tile = round.tiles[idx]
                                        val isMatched = tile.pairId in round.matchedPairIds
                                        val isSelected = tile.uid in round.selectedUids
                                        val isFlipped = settings.playMode == PlayMode.OPEN ||
                                            round.isPeeking ||
                                            isMatched ||
                                            isSelected
                                        val displayLabel = BuiltInDecks.displayLabel(tile.card, settings.speechLang)

                                        GameCard(
                                            card = tile.card,
                                            displayLabel = displayLabel,
                                            size = metrics.cardSize,
                                            isFlipped = isFlipped,
                                            isSelected = isSelected,
                                            isMatched = isMatched,
                                            justMatched = round.justMatchedPairId == tile.pairId,
                                            showLabel = settings.showLabels,
                                            playMode = settings.playMode,
                                            onTap = { onTileTap(tile) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Gentle Round-Complete Celebration Overlay
        AnimatedVisibility(
            visible = round.roundComplete,
            enter = fadeIn(tween(280)),
            exit = fadeOut(tween(220))
        ) {
            RoundCelebrationOverlay(onPlayAgain = onRestartRound)
        }
    }
}

@Composable
private fun DeckPickerPill(
    decks: List<Deck>,
    activeDeck: Deck?,
    cardCounts: Map<String, Int>,
    onSelectDeck: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.94f),
            shadowElevation = 3.dp,
            onClick = { expanded = true },
            modifier = Modifier
                .border(2.dp, Color.White, CircleShape)
                .testTag("deck_picker_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .padding(horizontal = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(Color(activeDeck?.accentColorArgb ?: 0xFFFF8C42L))
                )
                Icon(
                    imageVector = Icons.Rounded.Style,
                    contentDescription = stringResource(R.string.cd_switch_deck),
                    tint = WarmBrownSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = activeDeck?.name ?: "Decks",
                    style = MaterialTheme.typography.titleSmall,
                    color = CocoaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 112.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        ) {
            decks.forEach { deck ->
                val isActive = deck.id == activeDeck?.id
                val count = cardCounts[deck.id] ?: 0
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.widthIn(min = 168.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(deck.accentColorArgb))
                            )
                            Text(
                                text = deck.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                                color = CocoaInk,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmBrownSecondary
                            )
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = TangerinePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelectDeck(deck.id)
                    },
                    modifier = Modifier
                        .background(if (isActive) CreamSurfaceVariant else Color.Transparent)
                        .testTag("deck_option_${deck.id}")
                )
            }
        }
    }
}

@Composable
private fun QuickPeekBar(
    isPeeking: Boolean,
    peekCycle: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember(peekCycle) { Animatable(1f) }

    LaunchedEffect(isPeeking, peekCycle) {
        if (isPeeking) {
            progress.snapTo(1f)
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = LittlePairsViewModel.QUICK_PEEK_MS.toInt(),
                    easing = LinearEasing
                )
            )
        } else {
            progress.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .height(6.dp)
            .clip(CircleShape)
            .background(if (isPeeking) Color.White.copy(alpha = 0.65f) else Color.Transparent)
    ) {
        if (isPeeking) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(SunshineAccent, TangerinePrimary, BerryAccent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun EmptyDeckPromptCard(
    deckName: String,
    onPlayAnimals: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 8.dp,
        modifier = Modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .border(4.dp, Color.White, RoundedCornerShape(28.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BerrySoft)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = BerryAccent,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.empty_deck_title, deckName),
                style = MaterialTheme.typography.headlineSmall,
                color = CocoaInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.empty_deck_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmBrownSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onPlayAnimals,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TangerinePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("empty_play_animals_button")
            ) {
                Text(
                    text = stringResource(R.string.empty_deck_play_animals),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}

private data class ConfettiStar(
    val xFraction: Float,
    val phaseOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color
)

private val CELEBRATION_STARS = List(18) { i ->
    val colors = listOf(
        SunshineAccent,
        TangerinePrimary,
        MintSecondary,
        BerryAccent,
        Color(0xFFA58BFF),
        Color(0xFF82D173)
    )
    ConfettiStar(
        xFraction = ((i * 19 + 5) % 92) / 100f + 0.04f,
        phaseOffset = (i * 0.13f) % 1f,
        speed = 0.7f + (i % 4) * 0.18f,
        sizeDp = if (i % 3 == 0) 26f else 18f,
        color = colors[i % colors.size]
    )
}

@Composable
private fun RoundCelebrationOverlay(
    onPlayAgain: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "celebration_loop")
    val fallProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )
    val buttonPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "play_again_pulse"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground.copy(alpha = 0.80f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            CELEBRATION_STARS.forEach { star ->
                val t = (fallProgress * star.speed + star.phaseOffset) % 1f
                val x = size.width * star.xFraction
                val y = -40f + (size.height + 100f) * t
                val alpha = when {
                    t < 0.12f -> t / 0.12f
                    t > 0.86f -> (1f - t) / 0.14f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val r = star.sizeDp.dp.toPx() * 0.5f

                rotate(degrees = t * 320f, pivot = Offset(x, y)) {
                    drawPath(
                        path = starPath(x, y, r, r * 0.45f),
                        color = star.color.copy(alpha = alpha)
                    )
                }
            }
        }

        // Single large, obvious Play Again icon button
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(buttonPulse)
                .size(182.dp)
                .shadow(16.dp, RoundedCornerShape(46.dp), ambientColor = Color(0x55FF8C42), spotColor = Color(0x55FF8C42))
                .clip(RoundedCornerShape(46.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFAA4C), TangerineDeep)
                    )
                )
                .border(7.dp, Color.White, RoundedCornerShape(46.dp))
                .testTag("play_again_button")
                .clickable(onClick = onPlayAgain)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_play_again),
                    tint = Color.White,
                    modifier = Modifier.size(76.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.play_again_label),
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }
    }
}
