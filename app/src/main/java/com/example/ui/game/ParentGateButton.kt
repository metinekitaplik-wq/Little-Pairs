package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.TangerinePrimary
import com.example.ui.theme.TangerineSoft
import com.example.ui.theme.WarmBrownSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PARENT_HOLD_DURATION_MS = 2000L

/**
 * Toddler-proof Parent Gate button: requires holding continuously for 2 seconds
 * with a circular progress ring before unlocking Parent Studio.
 */
@Composable
fun ParentGateButton(
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnUnlock by rememberUpdatedState(onUnlock)
    val scope = rememberCoroutineScope()
    var progress by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    val desc = stringResource(R.string.cd_parent_gate)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .scale(if (isHolding) 0.94f else 1f)
            .shadow(4.dp, CircleShape, ambientColor = Color(0x338A6C4C), spotColor = Color(0x338A6C4C))
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.94f))
            .border(2.dp, Color.White, CircleShape)
            .semantics {
                contentDescription = desc
                role = Role.Button
            }
            .testTag("parent_gate_button")
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isHolding = true
                    progress = 0f
                    var unlocked = false

                    val holdJob = scope.launch {
                        val start = System.currentTimeMillis()
                        while (true) {
                            val elapsed = System.currentTimeMillis() - start
                            val fraction = (elapsed.toFloat() / PARENT_HOLD_DURATION_MS).coerceIn(0f, 1f)
                            progress = fraction
                            if (fraction >= 1f) {
                                unlocked = true
                                isHolding = false
                                progress = 0f
                                currentOnUnlock()
                                break
                            }
                            delay(16L)
                        }
                    }

                    waitForUpOrCancellation()
                    if (!unlocked) {
                        holdJob.cancel()
                        isHolding = false
                        progress = 0f
                    }
                }
            }
    ) {
        if (isHolding || progress > 0f) {
            Canvas(modifier = Modifier.size(44.dp)) {
                val strokeWidth = 3.8.dp.toPx()
                drawArc(
                    color = TangerineSoft,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = TangerinePrimary,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (isHolding) TangerinePrimary else WarmBrownSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}
