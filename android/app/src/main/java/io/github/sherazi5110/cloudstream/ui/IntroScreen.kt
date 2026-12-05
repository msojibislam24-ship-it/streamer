package io.github.sherazi5110.cloudstream.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

/**
 * The Streamer startup screen (about 2.8 seconds): a thread of light draws the S mark across
 * black, the glow blooms behind it, then the wordmark rises in. A tap or any key skips it;
 * Settings → Appearance turns it off.
 */
@Composable
fun IntroScreen(onDone: () -> Unit) {
    val accent = Palette.accent
    val draw = remember { Animatable(0f) }   // the mark drawing itself
    val glow = remember { Animatable(0f) }   // the bloom behind it
    val words = remember { Animatable(0f) }   // the wordmark rising in
    val done by androidx.compose.runtime.rememberUpdatedState(onDone)
    // It must never hold the app up.
    LaunchedEffect(Unit) { delay(5000); done() }
    LaunchedEffect(Unit) {
        // Start once the first frames are on screen: the app is still busy starting up before that, and an animation
        // begun then skips its first part (the stutter at the start).
        repeat(3) { androidx.compose.runtime.withFrameNanos { } }
        coroutineScope {
            // The mark draws itself, then the glow and the wordmark come in together.
            draw.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
            listOf(
                async { glow.animateTo(1f, tween(500)) },
                async { delay(150); words.animateTo(1f, tween(600)) },
            ).awaitAll()
        }
        delay(700)
        done()
    }
    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .clickable(remember { MutableInteractionSource() }, null) { done() }
            .onKeyEvent { done(); true },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(26.dp)) {
            // The mark on its ink tile: a partial path (the thread of light) grows into the full S,
            // with a bright head travelling the curve while it draws.
            Box(Modifier.size(150.dp).graphicsLayer {
                    val s = 0.82f + 0.18f * draw.value; scaleX = s; scaleY = s
                }.drawBehind {
                    // The glow: a soft accent bloom behind the mark, fading in once the S is drawn.
                    if (glow.value > 0f) drawCircle(
                        Brush.radialGradient(listOf(accent.copy(alpha = 0.42f * glow.value), Color.Transparent), size.minDimension * 0.85f),
                        size.minDimension * 0.85f,
                    )
                },
                contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(104.dp)) {
                    val measure = PathMeasure()
                    measure.setPath(streamMarkPath(), false)
                    val len = measure.length
                    val partial = Path()
                    measure.getSegment(0f, len * draw.value.coerceIn(0f, 1f), partial, true)
                    // Where the thread's head is right now.
                    val pos = floatArrayOf(0f, 0f)
                    val tan = floatArrayOf(0f, 0f)
                    val hasPos = measure.getPosTan(len * draw.value.coerceIn(0f, 1f), pos, tan)
                    scale(size.width / 24f, pivot = Offset.Zero) {
                        drawPath(partial, accent, style = Stroke(width = STREAM_MARK_STROKE, cap = StrokeCap.Round))
                        // The head: a bright dot where the line meets the curve.
                        if (draw.value > 0.01f && draw.value < 0.99f && hasPos) drawCircle(
                            accent.copy(alpha = 0.9f), radius = STREAM_MARK_STROKE * 0.72f,
                            center = Offset(pos[0], pos[1]),
                        )
                    }
                }
            }
            Column(Modifier.graphicsLayer { alpha = words.value; translationY = 16f * (1 - words.value) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("STREAMER", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 6.sp)
                Text("everything, in one flow", color = Color.White.copy(alpha = 0.62f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.5.sp, modifier = Modifier.padding(top = 10.dp))
            }
        }
    }
}
