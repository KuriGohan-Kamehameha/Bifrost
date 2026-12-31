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

    @Test fun zeroReactivityTakes24SecondsForTheFullRoundTrip() {
        val step = fadeStep(0f, throughBlack = true)
        assertEquals(24_000f, 2f * FADE_FRAME_MS / step, 0.01f)
        val red = 0xFFFF0000.toInt()
        val blue = 0xFF0000FF.toInt()
        val black = 0xFF000000.toInt()
        val expected = listOf(red, black, blue, black, red)
        for (frame in 0..800 step 200) {
            val position = minOf(frame, 800 - frame) * step
            assertEquals(expected[frame / 200], fadeThroughBlack(red, blue, position, step))
        }
    }

    @Test fun preservesOtherSpeedsAndDirectFades() {
        for (percent in 0..100) {
            val speed = percent / 100f
            val original = 0.01f + 0.04f * speed
            assertEquals(original, fadeStep(speed, throughBlack = false), 0f)
            if (percent > 0) assertEquals(original, fadeStep(speed, throughBlack = true), 0f)
        }
    }

    @Test fun everySpeedRendersBlackInBothDirections() {
        for (speed in 0..100) {
            val step = fadeStep(speed / 100f, throughBlack = true)
            for (direction in listOf(-1, 1)) {
                var progress = if (direction == 1) 0f else 1f
                var sawBlack = false
                repeat(401) {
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
