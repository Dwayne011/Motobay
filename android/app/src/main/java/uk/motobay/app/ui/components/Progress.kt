package uk.motobay.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Progress is drawn from the screen's frame clock, not the animation system, so it keeps moving
 * with animations turned off in system settings: a still bar reads as a hang.
 */

private const val SWEEP_NANOS = 1_400_000_000L

/** 0→1 once every 1.4 s, from the frame clock, for as long as it is shown. */
@Composable
private fun sweep(): Float {
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withInfiniteAnimationFrameNanos { it }
        while (true) {
            withInfiniteAnimationFrameNanos { now -> phase = ((now - start) % SWEEP_NANOS).toFloat() / SWEEP_NANOS }
        }
    }
    return phase
}

/**
 * A thin bar. With [fraction], filled to the fraction done; without it (nothing known), a piece
 * 35% of the bar's width slides left to right once every 1.4 s.
 */
@Composable
fun MovingBar(colour: Color, track: Color, modifier: Modifier = Modifier, fraction: Float? = null, height: Dp = 4.dp) {
    val phase = if (fraction == null) sweep() else 0f
    Canvas(
        modifier.fillMaxWidth().height(height).semantics {
            progressBarRangeInfo = if (fraction == null) ProgressBarRangeInfo.Indeterminate else ProgressBarRangeInfo(fraction, 0f..1f)
        },
    ) {
        val r = CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = r)
        if (fraction != null) {
            drawRoundRect(colour, size = Size(size.width * fraction.coerceIn(0f, 1f), size.height), cornerRadius = r)
        } else {
            // The piece enters from the left edge and leaves past the right one.
            val piece = size.width * 0.35f
            val x = -piece + (size.width + piece) * phase
            val left = x.coerceAtLeast(0f)
            val right = (x + piece).coerceAtMost(size.width)
            if (right > left) drawRoundRect(colour, Offset(left, 0f), Size(right - left, size.height), r)
        }
    }
}

/** The loading line: words saying what is happening, over a [MovingBar]. */
@Composable
fun WorkingLine(text: String, colour: Color, track: Color, textColour: Color, modifier: Modifier = Modifier, fraction: Float? = null) {
    Column(modifier) {
        Text(text, style = auroraStyle(12.sp, FontWeight.SemiBold, textColour))
        VSpace(4)
        MovingBar(colour, track, fraction = fraction)
    }
}

/** A small spinning arc for where a bar won't fit (inside a round button), from the frame clock. */
@Composable
fun MovingRing(colour: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.dp) {
    val phase = sweep()
    Canvas(modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }) {
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2
        drawArc(
            colour, startAngle = 360f * phase - 90f, sweepAngle = 270f, useCenter = false,
            topLeft = Offset(inset, inset), size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}
