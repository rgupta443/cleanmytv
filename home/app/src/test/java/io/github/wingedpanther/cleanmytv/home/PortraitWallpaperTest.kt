package io.github.wingedpanther.cleanmytv.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PortraitWallpaperTest {
    @Test fun `the head turns with the app and stays within its poses`() {
        assertEquals(0, portraitPose(0f))
        assertEquals(17, portraitPose(.47f))
        assertTrue(portraitPose(.2f) < portraitPose(.5f) && portraitPose(.5f) < portraitPose(.8f))
        assertEquals(46, portraitPose(1f))
        assertEquals(48, portraitPose(5f))
    }
}
