package io.github.wingedpanther.cleanmytv.home

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.roundToInt

/** Head poses from left to right, then the shoulders under them, which never move. */
private const val POSES = 49
/** Where the figure stands, as a share of the screen's width. */
private const val STANDS_AT = .47f

/** The pictures are the owner's own and stay out of the repository, so a build may have none. */
internal fun hasPortraits(ctx: Context) = ctx.assets.list("portraits")?.contains("portrait$POSES.webp") == true

/** The head pose that looks at [gaze], a share of the screen's width. */
internal fun portraitPose(gaze: Float): Int = (17 + (gaze - STANDS_AT) * 54).roundToInt().coerceIn(0, POSES - 1)

private val targetX = mutableFloatStateOf(.5f)
private val focusChange = mutableIntStateOf(0)

// Follow the actual tile center, including when a row scrolls under focus.
internal fun Modifier.portraitTarget(cfg: HomeConfig): Modifier = if (cfg.portrait == "off") this else composed {
    val view = LocalView.current
    val tile = remember { TilePosition() }
    this.onGloballyPositioned {
        tile.x = ((it.positionInRoot().x + it.size.width / 2f) / view.width.coerceAtLeast(1)).coerceIn(0f, 1f)
        if (tile.focused) targetX.floatValue = tile.x
    }.onFocusChanged {
        if (it.isFocused && !tile.focused) focusChange.intValue++
        tile.focused = it.isFocused
        if (tile.focused) targetX.floatValue = tile.x
    }
}

private class TilePosition(var x: Float = .5f, var focused: Boolean = false)

/** A figure behind the apps whose head turns to the app in focus, and looks around by itself now and then. */
@Composable
internal fun PortraitWallpaper(active: Boolean, motion: Boolean) {
    val assets = LocalContext.current.assets
    val frames by produceState<List<ImageBitmap>?>(null) {
        value = withContext(Dispatchers.IO) {
            List(POSES + 1) { i ->
                ensureActive()
                assets.open("portraits/portrait$i.webp").use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
            }
        }
    }
    val gaze = remember { Animatable(.5f) }
    LaunchedEffect(active, motion) {
        if (!active || !motion) return@LaunchedEffect
        // Scrolling can put a new app at the same x. Restart tracking even then.
        snapshotFlow { focusChange.intValue to targetX.floatValue }.collectLatest { (_, x) ->
            gaze.animateTo(x, tween(320, easing = FastOutSlowInEasing))
            delay(4200)
            gaze.animateTo(.5f, tween(480))
            while (true) {
                delay(6000)
                gaze.animateTo(listOf(.22f, .78f).random(), tween(530))
                delay(950)
                gaze.animateTo(.5f, tween(570))
            }
        }
    }
    val pictures = frames ?: return
    Canvas(Modifier.fillMaxSize().graphicsLayer()) { room() }
    Canvas(Modifier.fillMaxSize().graphicsLayer()) { figure(pictures[portraitPose(gaze.value)], pictures[POSES]) }
}

/** The figure looking ahead, at half size: what frosted glass over it blurs. */
internal fun portraitStill(ctx: Context): ImageBitmap {
    fun picture(i: Int) = ctx.assets.open("portraits/portrait$i.webp").use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
    val out = ImageBitmap(960, 540)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(out), Size(960f, 540f)) {
        room()
        figure(picture(portraitPose(.5f)), picture(POSES))
    }
    return out
}

private fun DrawScope.room() = drawRect(Brush.radialGradient(listOf(Color(0xff476e98), Color(0xff070e1b)), Offset(.48f * size.width, .3f * size.height), .55f * size.width))

private fun DrawScope.figure(head: ImageBitmap, shoulders: ImageBitmap) {
    val h = size.height.roundToInt()
    val w = (size.height * .85f).roundToInt()
    val left = (STANDS_AT * size.width - w / 2f).roundToInt()
    val upper = (size.height * 560f / 760).roundToInt()
    drawImage(head, dstOffset = IntOffset(left, 0), dstSize = IntSize(w, upper))
    drawImage(shoulders, dstOffset = IntOffset(left, upper), dstSize = IntSize(w, h - upper))
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0xff070e1b)), size.height * .59f, size.height * .85f))
}
