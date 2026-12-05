package io.github.sherazi5110.cloudstream.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Streamer's own brand: a monoline "S" wave (two mirrored curves, perfectly point-symmetric
 * about its centre), drawn as vector curves — not a picture — so it is crisp at every size,
 * from the 18-unit logo in Home to the launcher icon and the TV banner.
 */
object Brand {
    /** The rainbow of the logo style "Rainbow". */
    val rainbow = listOf(Color(0xFFFF5F6D), Color(0xFFFFC371), Color(0xFF4ADE80), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFFF472B6))

    /** The tile the mark sits on (the launcher background colour). */
    val ink = Color(0xFF0F1118)
}

/**
 * The Streamer mark in a 24×24 design space (y grows down). The top half is designed; the bottom
 * half is its 180° mirror about (12, 12.6), which makes the hooks, terminals and stroke exactly
 * symmetric and the joins smooth by construction.
 */
fun streamMarkPath(): Path = Path().apply {
    moveTo(17.0f, 5.4f)
    cubicTo(16.4f, 2.8f, 8.6f, 2.7f, 7.4f, 8.0f)
    cubicTo(6.5f, 11.0f, 9.0f, 12.6f, 12.0f, 12.6f)
    cubicTo(15.0f, 12.6f, 17.5f, 14.2f, 16.6f, 17.2f)
    cubicTo(15.4f, 22.5f, 7.6f, 22.4f, 7.0f, 19.8f)
}

/** The stroke weight of the mark, in the same 24-unit design space. */
const val STREAM_MARK_STROKE = 3.9f

/** The mark alone, stroked in the logo style (the theme's colour, or the rainbow). */
@Composable
fun StreamMark(modifier: Modifier, tint: Color = Palette.accent, rainbow: Boolean = ThemeState.logoRainbow) {
    Canvas(modifier) {
        val k = size.width / 24f
        scale(k, pivot = Offset.Zero) {
            if (rainbow) drawPath(
                streamMarkPath(),
                Brush.linearGradient(Brand.rainbow, Offset(4f, 0f), Offset(20f, 24f)),
                style = Stroke(width = STREAM_MARK_STROKE, cap = StrokeCap.Round),
            ) else drawPath(
                streamMarkPath(),
                tint,
                style = Stroke(width = STREAM_MARK_STROKE, cap = StrokeCap.Round),
            )
        }
    }
}

/** The logo: the mark on an ink tile. Follows the theme's colour. */
@Composable
fun Logo(size: Dp = 36.dp) {
    Box(Modifier.size(size).background(Brand.ink, RoundedCornerShape(size * 0.24f)), contentAlignment = Alignment.Center) {
        StreamMark(Modifier.size(size * 0.68f))
    }
}
