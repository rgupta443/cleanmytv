package io.github.wingedpanther.cleanmytv.home

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HeroesTest {
    @Test fun `heroes are on for a new TV, and turning them off sticks`() {
        assertTrue(HomeConfig().heroes)
        val off = HomeConfig.fromJson(JSONObject("""{"heroes":false}"""))
        assertFalse(off.heroes)
        assertFalse(HomeConfig.fromJson(off.toJson()).heroes)
    }

    @Test fun `this build doesn't look for updates or listen to the sound unless asked`() {
        assertFalse(HomeConfig().updateCheck)
        assertFalse(HomeConfig().visualiser)
    }

    @Test fun `every flyer shows up, crosses the whole screen and stays above the apps`() {
        for (i in HeroArt.FLYERS.indices) {
            val seen = (0 until 1300).mapNotNull { HeroArt.pose(i, it * 0.1f) }
            assertTrue("flyer $i starts off screen", seen.minOf { it.x } < -0.1f)
            assertTrue("flyer $i leaves the screen", seen.maxOf { it.x } > 1.1f)
            assertTrue("flyer $i height", seen.all { it.y in 0.08f..0.55f })
        }
        assertNotNull("someone is in the sky when Home first opens", HeroArt.pose(0, 0f))
    }

    @Test fun `the cape stays on the shoulders and closes on itself`() {
        for (h in HeroArt.FLYERS + HeroArt.WARDEN) for (t in listOf(0f, 1.7f, 500f)) {
            val p = HeroArt.cape(h, t)
            assertEquals((HeroArt.CAPE_STEPS + 1) * 4, p.size)
            assertEquals(h.capeX, p[0], 0.01f)
            assertEquals(h.capeX, p[p.size - 2], 0.01f)
            assertTrue(p.all { it.isFinite() })
        }
    }

    @Test fun `a row goes round at its ends only`() {
        assertEquals(0, rollTarget(6, 7, 1))
        assertEquals(6, rollTarget(0, 7, -1))
        assertEquals(null, rollTarget(3, 7, 1))
        assertEquals(null, rollTarget(0, 1, 1))
        assertEquals(40, HomeConfig.fromJson(JSONObject("""{"dock_size":40}""")).dockSize)
    }

    @Test fun `embers stay on screen and keep coming`() {
        val s = Sparks()
        repeat(3000) { s.step(0.033f) }
        for (i in 0 until s.count) {
            assertTrue(s.x[i] in -0.1f..1.1f && s.y[i] in -0.05f..1.1f)
            assertTrue(s.alpha(i) in 0f..1f)
        }
    }

    /** Draws a few moments as SVG when HERO_PREVIEW names a folder, to look at the scene without a TV. */
    @Test fun preview() {
        val dir = System.getenv("HERO_PREVIEW")?.let { File(it) } ?: return
        dir.mkdirs()
        for (t in listOf(4f, 14f, 38f)) File(dir, "heroes-${t.toInt()}.svg").writeText(svg(t))
    }

    private fun css(c: Long) = "#%06X".format(c and 0xFFFFFF)

    private fun svg(t: Float): String = buildString {
        val w = 1920f; val h = 1080f
        append("""<svg xmlns="http://www.w3.org/2000/svg" width="1920" height="1080" viewBox="0 0 1920 1080"><defs><linearGradient id="n" x2="0" y2="1"><stop offset="0" stop-color="${css(HeroArt.NIGHT_TOP)}"/><stop offset=".45" stop-color="${css(HeroArt.NIGHT_MID)}"/><stop offset=".8" stop-color="${css(HeroArt.NIGHT_LOW)}"/></linearGradient></defs><rect width="1920" height="1080" fill="url(#n)"/>""")
        for ((x, y, r) in HeroArt.STARS) append("""<circle cx="${x * w}" cy="${y * h}" r="${r * h / 1000}" fill="#fff" opacity=".55"/>""")
        append("""<circle cx="${0.68f * w}" cy="${0.2f * h}" r="${0.055f * h}" fill="#FFF1D0"/>""")
        for (b in HeroArt.BLOCKS) append("""<rect x="${b.x * w}" y="${b.top * h}" width="${b.w * w}" height="${(1 - b.top) * h}" fill="${css(if (b.near) HeroArt.NEAR else HeroArt.FAR)}"/>""")
        for (l in HeroArt.WINDOWS) append("""<rect x="${l.x * w}" y="${l.y * h}" width="${HeroArt.WINDOW_W * w}" height="${HeroArt.WINDOW_H * h}" fill="${css(HeroArt.LAMP)}" opacity="${l.alpha}"/>""")
        fun figure(f: HeroArt.Hero, x: Float, y: Float, scale: Float, turn: Float, left: Boolean, trail: Boolean) {
            val s = scale * h / 1000
            append("""<g transform="translate(${x * w} ${y * h}) scale(${if (left) -s else s} $s) rotate($turn)">""")
            if (trail) for (ty in listOf(-14, 2, 17)) append("""<path d="M${-430 + ty * 3} $ty L-60 $ty" stroke="${css(f.trail)}" stroke-width="5" opacity=".15"/>""")
            append("""<polygon points="${HeroArt.cape(f, t).joinToString(" ")}" fill="${css(f.cape)}"/>""")
            for (p in f.parts) append(if (p.stroke > 0) """<path d="${p.d}" fill="none" stroke="${css(p.colour)}" stroke-width="${p.stroke}" stroke-linecap="round" stroke-linejoin="round"/>""" else """<path d="${p.d}" fill="${css(p.colour)}"/>""")
            append("</g>")
        }
        figure(HeroArt.WARDEN, HeroArt.ROOF.x + HeroArt.ROOF.w / 2, HeroArt.ROOF.top, HeroArt.STAND_SCALE, 0f, false, false)
        for ((i, f) in HeroArt.FLYERS.withIndex()) HeroArt.pose(i, t)?.let { figure(f, it.x, it.y, it.scale, it.turn, it.left, true) }
        append("</svg>")
    }
}
