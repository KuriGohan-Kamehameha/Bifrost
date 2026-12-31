package com.moonbench.bifrost.animations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FadeThroughBlackTest {
    @Test fun fadesOutThenInWithoutMixingChannels() {
        val red = 0xFFFF0000.toInt()
        val blue = 0xFF0000FF.toInt()
        val expected = listOf(red, 0xFF800000.toInt(), 0xFF000000.toInt(), 0xFF000080.toInt(), blue)
        expected.forEachIndexed { i, color ->
            assertEquals(color, fadeThroughBlack(red, blue, i / 4f, 0.01f))
            assertEquals(color, fadeThroughBlack(blue, red, 1f - i / 4f, 0.01f))
        }
    }

    @Test fun scalesAllChannelsOfTheSelectedEndpoint() {
        val start = 0xFF204080.toInt()
        val end = 0xFF804020.toInt()
        assertEquals(0xFF102040.toInt(), fadeThroughBlack(start, end, 0.25f, 0.03f))
        assertEquals(0xFF402010.toInt(), fadeThroughBlack(start, end, 0.75f, 0.03f))
    }

    @Test fun everySpeedRendersBlackInBothDirections() {
        for (speed in 0..100) {
            val step = 0.01f + 0.04f * (speed / 100f)
            for (direction in listOf(-1, 1)) {
                var progress = if (direction == 1) 0f else 1f
                var sawBlack = false
                repeat(101) {
                    val rgb = fadeThroughBlack(0xFFFF0000.toInt(), 0xFF0000FF.toInt(), progress, step)
                    assertTrue(rgb and 0xFF == 0 || rgb and 0xFF0000 == 0)
                    if (rgb == 0xFF000000.toInt()) sawBlack = true
                    progress = (progress + step * direction).coerceIn(0f, 1f)
                }
                assertTrue("speed=$speed direction=$direction", sawBlack)
            }
        }
    }
}
