package io.github.wingedpanther.cleanmytv.home

import org.junit.Assert.assertEquals
import org.junit.Test

class ShowcaseTest {
    @Test fun `the dock leads in Showcase and the rest keeps its order`() {
        val cfg = HomeConfig(layout = "showcase", sections = listOf("nowplaying", "watchnext", "dock", "grid"))
        assertEquals(listOf("dock", "nowplaying", "watchnext", "grid"), sectionOrder(cfg))
        assertEquals(cfg.sections, sectionOrder(cfg.copy(layout = "shelf")))
    }

    @Test fun `a dock the owner turned off stays off`() {
        val cfg = HomeConfig(layout = "showcase", sections = listOf("watchnext", "grid"))
        assertEquals(cfg.sections, sectionOrder(cfg))
    }

    @Test fun `the wallpaper blurs in as the first screen scrolls away`() {
        assertEquals(0f, showcaseAway(0, 0, 400f), 0f)
        assertEquals(0.5f, showcaseAway(0, 200, 400f), 0f)
        assertEquals(1f, showcaseAway(0, 900, 400f), 0f)
        assertEquals(1f, showcaseAway(2, 0, 400f), 0f)
    }
}
