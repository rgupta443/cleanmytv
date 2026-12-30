package io.github.wingedpanther.cleanmytv.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import kotlinx.coroutines.delay

/**
 * Superheroes behind the apps: three fly past now and then, their capes moving. With [city] (no wallpaper) they
 * fly over a night skyline, and a fourth stands on a roof. The skyline is drawn once into its own layer; only the
 * figures are redrawn, about 30 times a second. While [running] is false they hold still, as [Snow] does.
 */
@Composable
fun Heroes(running: Boolean, city: Boolean, modifier: Modifier = Modifier) {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                // A long gap (Home was away) doesn't make them jump.
                val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceIn(0f, 0.1f)
                last = now
                time.floatValue = (time.floatValue + dt) % HeroArt.LOOP_S
            }
            delay(FRAME_MS)
        }
    }
    if (city) Canvas(modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) { drawCity() }
    val flyers = remember { HeroArt.FLYERS.map { Figure(it) } }
    val warden = remember { Figure(HeroArt.WARDEN) }
    Canvas(modifier.fillMaxSize().graphicsLayer()) {
        val t = time.floatValue
        if (city) {
            val roof = HeroArt.ROOF
            figure(warden, Offset((roof.x + roof.w * 0.5f) * size.width, roof.top * size.height), HeroArt.STAND_SCALE, 0f, false, t)
        }
        for ((i, f) in flyers.withIndex()) {
            val p = HeroArt.pose(i, t) ?: continue
            figure(f, Offset(p.x * size.width, p.y * size.height), p.scale, p.turn, p.left, t, trail = true)
        }
    }
}

/** The pause after each frame, for about 30 frames a second. */
private const val FRAME_MS = 17L

/** A hero with its paths parsed once, and buffers for the cape so a frame allocates next to nothing. */
private class Figure(val hero: HeroArt.Hero) {
    val parts = hero.parts.map { p ->
        Triple(PathParser().parsePathString(p.d).toPath(), Color(p.colour), if (p.stroke > 0) Stroke(p.stroke, cap = StrokeCap.Round, join = StrokeJoin.Round) else null)
    }
    val points = FloatArray((HeroArt.CAPE_STEPS + 1) * 4)
    val cape = Path()
    val brush = Brush.horizontalGradient(listOf(Color(hero.capeDark), Color(hero.cape)), hero.capeX - hero.capeLength, hero.capeX)
    val trail = Brush.horizontalGradient(listOf(Color(hero.trail).copy(alpha = 0f), Color(hero.trail).copy(alpha = 0.34f)), -430f, -60f)
}

private fun DrawScope.figure(f: Figure, at: Offset, scale: Float, turn: Float, left: Boolean, t: Float, trail: Boolean = false) {
    val s = scale * size.height / 1000f
    withTransform({
        translate(at.x, at.y)
        // Mirrored for the ones flying left, so the turn mirrors with them.
        scale(if (left) -s else s, s, Offset.Zero)
        rotate(turn, Offset.Zero)
    }) {
        if (trail) for (y in floatArrayOf(-14f, 2f, 17f)) drawLine(f.trail, Offset(-430f + y * 3, y), Offset(-60f, y), strokeWidth = 5f, cap = StrokeCap.Round)
        HeroArt.cape(f.hero, t, f.points)
        f.cape.rewind()
        f.cape.moveTo(f.points[0], f.points[1])
        for (k in 1 until f.points.size / 2) f.cape.lineTo(f.points[k * 2], f.points[k * 2 + 1])
        f.cape.close()
        drawPath(f.cape, f.brush)
        for ((path, colour, stroke) in f.parts) if (stroke != null) drawPath(path, colour, style = stroke) else drawPath(path, colour)
    }
}

private fun DrawScope.drawCity() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(0f to Color(HeroArt.NIGHT_TOP), 0.45f to Color(HeroArt.NIGHT_MID), 0.8f to Color(HeroArt.NIGHT_LOW)))
    for ((x, y, r) in HeroArt.STARS) drawCircle(Color.White.copy(alpha = 0.55f), r * h / 1000f, Offset(x * w, y * h))
    val moon = Offset(0.68f * w, 0.2f * h)
    drawCircle(Brush.radialGradient(listOf(Color(0x55FFF1D0), Color(0x00FFF1D0)), moon, 0.17f * h), 0.17f * h, moon)
    drawCircle(Color(0xFFFFF1D0), 0.055f * h, moon)
    for (b in HeroArt.BLOCKS) drawRect(Color(if (b.near) HeroArt.NEAR else HeroArt.FAR), Offset(b.x * w, b.top * h), Size(b.w * w, (1 - b.top) * h))
    for (l in HeroArt.WINDOWS) drawRect(Color(HeroArt.LAMP).copy(alpha = l.alpha), Offset(l.x * w, l.y * h), Size(HeroArt.WINDOW_W * w, HeroArt.WINDOW_H * h))
}
