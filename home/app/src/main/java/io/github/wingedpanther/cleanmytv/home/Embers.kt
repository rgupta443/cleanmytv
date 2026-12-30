package io.github.wingedpanther.cleanmytv.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

/** Glowing embers rising over the wallpaper, behind the apps. Drawn live, so they never repeat. Still while not [running]. */
@Composable
fun Embers(running: Boolean, modifier: Modifier = Modifier) {
    val sparks = remember { Sparks() }
    val tick = remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                sparks.step(if (last == 0L) 0f else (now - last) / 1e9f)
                last = now
                tick.longValue = now
            }
            delay(17L) // about 30 frames a second
        }
    }
    Canvas(modifier.fillMaxSize().graphicsLayer()) {
        tick.longValue // redraw when they move
        val unit = size.height / 1080f
        for (i in 0 until sparks.count) {
            val r = sparks.size[i] * unit
            val at = Offset(sparks.x[i] * size.width, sparks.y[i] * size.height)
            val tail = Offset(at.x - sparks.drift[i] * 260f * unit, at.y + r * 3.2f)
            val a = sparks.alpha(i)
            drawCircle(GLOW.copy(alpha = a * 0.16f), r * 3.4f, at)
            drawLine(GLOW.copy(alpha = a * 0.6f), tail, at, r * 1.3f, StrokeCap.Round)
            drawCircle(HOT.copy(alpha = a), r * 0.75f, at)
        }
    }
}

private val GLOW = Color(0xFFFF6A2B)
private val HOT = Color(0xFFFFD2A0)

/** Where each ember is, as fractions of the screen. One that leaves the top starts again below the bottom, somewhere new. */
class Sparks(val count: Int = 46, seed: Int = 7) {
    private val r = Random(seed)
    val x = FloatArray(count) { r.nextFloat() }
    val y = FloatArray(count) { r.nextFloat() }
    val size = FloatArray(count) { 2f + r.nextFloat().let { it * it } * 5f }
    val drift = FloatArray(count) { 0.01f + r.nextFloat() * 0.035f } // screens a second, to the right
    private val rise = FloatArray(count) { 0.03f + r.nextFloat() * 0.07f }
    private val phase = FloatArray(count) { r.nextFloat() * 6.28f }

    /** Flickers, and fades out toward the top. */
    fun alpha(i: Int): Float = (0.62f + 0.3f * sin(phase[i])) * (y[i] * 3f).coerceIn(0f, 1f)

    fun step(dt: Float) {
        // A long gap (Home was away) doesn't throw them about.
        val t = dt.coerceIn(0f, 0.1f)
        for (i in 0 until count) {
            phase[i] = (phase[i] + 3.1f * t) % 6.2831855f
            x[i] += (drift[i] + 0.012f * sin(phase[i] * 2)) * t
            y[i] -= rise[i] * t
            if (y[i] < -0.03f || x[i] > 1.05f) { x[i] = r.nextFloat() * 1.05f - 0.05f; y[i] = 1.02f + r.nextFloat() * 0.05f }
        }
    }
}
