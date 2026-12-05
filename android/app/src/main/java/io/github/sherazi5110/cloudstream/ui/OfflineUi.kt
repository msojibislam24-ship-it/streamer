package io.github.sherazi5110.cloudstream.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * No internet: the mark breathing over a slow signal wave drifting beneath it, Try again, and
 * the way to the downloads, which still play.
 */
@Composable
fun OfflineState(modifier: Modifier = Modifier, onRetry: () -> Unit) {
    Column(modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // The mark, breathing slowly, over a soft wave looking for a signal.
        val pulse by rememberInfiniteTransition(label = "offline").animateFloat(0.5f, 1f,
            infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "pulse")
        val phase by rememberInfiniteTransition(label = "signal").animateFloat(0f, (2 * PI).toFloat(),
            infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "phase")
        Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(160.dp)) {
                // The wave: a thin line of light wandering beneath the mark.
                val y = size.height * 0.86f
                val path = Path()
                var first = true
                val step = (size.width / 36f).coerceAtLeast(6f)
                var x = -step
                while (x <= size.width + step) {
                    val u = x / size.width
                    val yy = y + size.height * 0.035f * sin(u * 9f + phase) + size.height * 0.015f * sin(u * 17f - phase * 1.6f)
                    if (first) { path.moveTo(x, yy); first = false } else path.lineTo(x, yy)
                    x += step
                }
                drawPath(
                    path,
                    Brush.horizontalGradient(
                        listOf(Palette.accent.copy(alpha = 0f), Palette.accent.copy(alpha = 0.8f), Palette.accent.copy(alpha = 0f)),
                    ),
                    style = Stroke(width = 3f, cap = StrokeCap.Round),
                )
            }
            StreamMark(Modifier.size(104.dp).alpha(pulse))
        }
        Text("You're offline", style = MaterialTheme.typography.titleLarge)
        Text("Streamer can't reach the internet. Check your Wi-Fi, then try again. Downloaded titles still play.",
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = Palette.muted)
        Row(Modifier.padding(top = 8.dp), horizontalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Try again", Icons.Filled.Refresh, compact = true) { onRetry() }
            PillButton("Downloads", Icons.Filled.Download, primary = false, compact = true) { openLibraryDownloads = true; Nav.select(Tab.LIBRARY) }
        }
    }
}
