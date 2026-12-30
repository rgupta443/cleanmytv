package io.github.wingedpanther.cleanmytv.home

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * The superhero scene as plain data: original characters drawn for this app, as SVG path strings, and where each
 * one is at a given second. No Android classes, so a unit test can check it and draw it without a TV.
 */
object HeroArt {
    /** One piece of a figure: filled, or a round-ended line [stroke] units wide. */
    class Part(val d: String, val colour: Long, val stroke: Float = 0f)

    /** A figure around its own origin. The cape hangs from ([capeX], [capeY]) and is redrawn as it moves. */
    class Hero(val name: String, val cape: Long, val capeDark: Long, val trail: Long, val capeX: Float, val capeY: Float,
        val capeLength: Float, val capeDrop: Float, val capeWidth: Float, val parts: List<Part>)

    /** Where a hero is: fractions of the screen, size in screen heights per 1000 units, degrees, and facing. */
    class Pose(val x: Float, val y: Float, val scale: Float, val turn: Float, val left: Boolean)

    private const val SKIN_A = 0xFFE0A37A
    private const val SKIN_B = 0xFF8D5A3C
    private const val SKIN_C = 0xFFF0C6A0
    private const val SKIN_D = 0xFFB97A50

    /** Flying to the right, one fist ahead. */
    private fun flyer(suit: Long, shade: Long, trim: Long, skin: Long, hair: Long, emblem: String) = listOf(
        // The far arm lies back along the body, and the far leg trails straight.
        Part("M34 -6 L4 -26 L-26 -22", shade, 13f),
        Part("M-22 -2 L-70 -8 L-104 -4", shade, 19f),
        Part("M-86 -6 L-122 -2", trim, 17f),
        // The near leg, bent a little at the knee.
        Part("M-20 8 L-62 24 L-92 14", suit, 21f),
        Part("M-78 19 L-110 9", trim, 19f),
        Part("M56 -20 C64 -4 58 17 42 22 L-18 19 C-32 15 -32 -10 -18 -13 Z", suit),
        Part("M42 22 L-18 19 C-28 16 -31 6 -28 0 C0 12 30 12 60 0 C59 10 52 19 42 22 Z", shade),
        Part("M-13 -13 L-13 18", trim, 7f),
        Part("M60 -12 L70 -16", skin, 13f),
        Part("M62 -20 a17 17 0 1 0 34 0 a17 17 0 1 0 -34 0 Z", skin),
        // Swept-back hair, then the mask with its eye.
        Part("M92 -31 C84 -44 64 -42 58 -30 C48 -32 42 -28 38 -22 C48 -24 54 -20 62 -14 C66 -24 78 -30 92 -31 Z", hair),
        Part("M72 -24 L96 -24 L95 -15 L74 -16 Z", trim),
        Part("M84 -21 L92 -21 L91 -18 L85 -18 Z", 0xFFFFFFFF),
        Part("M42 6 L84 16 L122 4", suit, 15f),
        Part("M104 10 L126 3", trim, 17f),
        Part(emblem, trim),
    )

    /** Standing on a roof, hands on hips; the origin is between the boots. */
    private fun stander(suit: Long, shade: Long, trim: Long, skin: Long, hair: Long, emblem: String) = listOf(
        Part("M-10 -88 L-17 -44 L-22 -8", shade, 21f),
        Part("M12 -88 L19 -44 L25 -8", suit, 21f),
        Part("M-19 -34 L-23 -7", trim, 21f),
        Part("M21 -34 L26 -7", trim, 21f),
        Part("M-30 -138 L-56 -112 L-26 -92", shade, 13f),
        Part("M32 -138 L58 -112 L28 -92", suit, 13f),
        Part("M-34 -148 C-20 -156 20 -156 36 -148 C36 -124 24 -106 24 -84 L-22 -84 C-22 -106 -34 -124 -34 -148 Z", suit),
        Part("M-22 -90 L24 -90", trim, 8f),
        Part("M1 -152 L1 -160", skin, 13f),
        Part("M-16 -174 a17 18 0 1 0 34 0 a17 18 0 1 0 -34 0 Z", skin),
        Part("M-19 -166 C-24 -192 -8 -200 4 -198 C20 -198 26 -184 20 -166 C18 -176 12 -184 0 -184 C-10 -184 -16 -176 -19 -166 Z", hair),
        Part("M-15 -179 L17 -179 L15 -169 L4 -171 L-2 -171 L-13 -169 Z", trim),
        Part("M-9 -176 L-3 -175 L-4 -173 L-9 -173 Z", 0xFFFFFFFF),
        Part("M5 -175 L11 -176 L11 -173 L6 -173 Z", 0xFFFFFFFF),
        Part(emblem, trim),
    )

    val EMBER = Hero("Ember", 0xFFFF7A3D, 0xFFC24A22, 0xFFFFB27A, 44f, -16f, 188f, -46f, 58f,
        flyer(0xFF1F8A8C, 0xFF14585F, 0xFFFFC857, SKIN_A, 0xFF3B1F1A, "M22 -8 L29 3 L22 12 L15 3 Z"))
    val VOLT = Hero("Volt", 0xFFB6F04A, 0xFF6FA524, 0xFFD9FF8A, 44f, -16f, 168f, -50f, 50f,
        flyer(0xFF5B3FA8, 0xFF38256F, 0xFFD8F34E, SKIN_B, 0xFF17121F, "M28 -10 L14 4 L21 4 L16 14 L31 0 L23 0 Z"))
    val HALO = Hero("Halo", 0xFFF3E9FF, 0xFFB7A3DB, 0xFFFFFFFF, 44f, -16f, 196f, -42f, 60f,
        flyer(0xFFD43F7F, 0xFF8E2257, 0xFFFDE7F1, SKIN_C, 0xFFE9B44C, "M14 2 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0 Z"))
    val WARDEN = Hero("Warden", 0xFF5D6BE0, 0xFF39429A, 0xFF8FA0FF, 6f, -140f, 128f, 84f, 78f,
        stander(0xFF2B2F55, 0xFF1C2040, 0xFFFFA63D, SKIN_D, 0xFF120E14, "M1 -140 L12 -128 L1 -110 L-10 -128 Z"))

    val FLYERS = listOf(EMBER, VOLT, HALO)

    private class Route(val every: Float, val crossing: Float, val delay: Float, val from: Float, val to: Float, val scale: Float, val left: Boolean)

    // Each crosses slowly, then stays away a while, so the sky is never crowded and the apps stay the focus.
    private val ROUTES = listOf(
        Route(34f, 22f, -6f, 0.33f, 0.27f, 1.05f, false),
        Route(47f, 17f, 9f, 0.12f, 0.17f, 0.72f, true),
        Route(61f, 28f, 27f, 0.52f, 0.43f, 0.86f, false),
    )

    /** Where flyer [i] is at [t] seconds, or null while it's away. */
    fun pose(i: Int, t: Float): Pose? {
        val r = ROUTES[i]
        val at = (((t - r.delay) % r.every) + r.every) % r.every
        if (at > r.crossing) return null
        val u = at / r.crossing
        val x = -0.16f + 1.32f * u
        val y = r.from + (r.to - r.from) * u + 0.012f * sin(t * 1.3f + i * 2f)
        // Nose along the path: the screen is wider than tall, so a small slope is a small angle.
        val climb = (r.to - r.from) * 24f
        return Pose(if (r.left) 1 - x else x, y, r.scale, climb + 2f * sin(t * 0.9f + i), r.left)
    }

    const val CAPE_STEPS = 12

    /**
     * The cape's outline at [t] seconds as x, y pairs into [out]: down the top edge, back along the bottom one.
     * The far end waves more than the shoulders.
     */
    fun cape(h: Hero, t: Float, out: FloatArray = FloatArray((CAPE_STEPS + 1) * 4)): FloatArray {
        val n = CAPE_STEPS
        for (k in 0..n) {
            val u = k / n.toFloat()
            val x = h.capeX - h.capeLength * u
            val wave = 13f * u * sin(u * 5.2f - t * 4.2f) + 5f * u * sin(u * 9f - t * 6.1f)
            val mid = h.capeY + h.capeDrop * u + wave
            val half = h.capeWidth * (0.32f + 0.68f * u) / 2
            out[k * 2] = x; out[k * 2 + 1] = mid - half
            val b = (2 * n + 1 - k) * 2
            out[b] = x + 10f * u; out[b + 1] = mid + half
        }
        return out
    }

    // ---- the city, for when there's no wallpaper ----

    class Block(val x: Float, val top: Float, val w: Float, val near: Boolean)
    class Window(val x: Float, val y: Float, val alpha: Float)

    const val NIGHT_TOP = 0xFF070B24
    const val NIGHT_MID = 0xFF1B1D4D
    const val NIGHT_LOW = 0xFF5A3568
    const val FAR = 0xFF20204A
    const val NEAR = 0xFF0C0E24
    const val LAMP = 0xFFFFD48A
    const val WINDOW_W = 0.0042f
    const val WINDOW_H = 0.013f

    /** The roof Warden stands on. */
    val ROOF = Block(0.79f, 0.56f, 0.13f, true)
    const val STAND_SCALE = 0.95f

    val BLOCKS: List<Block> = run {
        val r = Random(5)
        val out = ArrayList<Block>()
        for (near in listOf(false, true)) {
            var x = -0.02f
            while (x < 1.02f) {
                val w = (if (near) 0.055f else 0.04f) + r.nextFloat() * 0.05f
                out.add(Block(x, (if (near) 0.68f else 0.54f) + r.nextFloat() * 0.14f, w, near))
                x += w + r.nextFloat() * 0.008f
            }
        }
        out + ROOF
    }

    val WINDOWS: List<Window> = run {
        val r = Random(11)
        BLOCKS.filter { it.near }.flatMap { b ->
            val out = ArrayList<Window>()
            var y = b.top + 0.03f
            while (y < 0.98f) {
                var x = b.x + 0.008f
                while (x < b.x + b.w - 0.01f) {
                    if (r.nextFloat() < 0.3f) out.add(Window(x, y, 0.25f + r.nextFloat() * 0.5f))
                    x += 0.0105f
                }
                y += 0.034f
            }
            out
        }
    }

    /** Stars: x, y, size in thousandths of the height. */
    val STARS: List<Triple<Float, Float, Float>> = Random(3).let { r -> List(110) { Triple(r.nextFloat(), r.nextFloat() * 0.55f, 0.6f + r.nextFloat() * 1.3f) } }

    /** The loop repeats after this long, so the clock never grows past what a Float holds exactly. */
    const val LOOP_S = 34 * 47 * 61
    internal const val TURN = (2 * PI).toFloat()
}
