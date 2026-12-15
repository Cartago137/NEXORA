package com.nexora.app

import org.junit.Assert.*
import org.junit.Test

class PlaybackAdjustmentsTest {
    @Test fun oldOffsetsCannotRevealEdges() {
        assertEquals(0f, wallpaperOffset(.1f, 1f), 0f)
        for (step in 0..200) {
            val zoom = 1f + step / 100f
            for (sign in listOf(-1f, 1f)) {
                val offset = wallpaperOffset(sign, zoom)
                assertTrue(offset - zoom / 2 <= -.5f + .00001f)
                assertTrue(offset + zoom / 2 >= .5f - .00001f)
            }
        }
        assertEquals(.12f, wallpaperOffset(.12f, 1.5f), 0f)
    }

    @Test fun gbaRetainsGainAndIgnoresTail() {
        val data = shortArrayOf(10000, -10000, 123)
        GamePcm(false).process(data, 1)
        assertArrayEquals(shortArrayOf(6000, -6000, 123), data)
    }

    @Test fun stereoChannelsAndBatchBoundaries() {
        val input = shortArrayOf(20000, 0, 0, 0, 0, 0, 0, 0)
        val part1 = input.copyOfRange(0, 4)
        val part2 = input.copyOfRange(4, 8)
        val split = GamePcm(true)
        split.process(part1, 2)
        split.process(part2, 2)
        GamePcm(true).process(input, 4)
        assertArrayEquals(input, part1 + part2)
        assertTrue(input[4] > 0)
        for (i in 1..7 step 2) assertEquals(0, input[i].toInt())
    }

    @Test fun attenuatesDcAndHighFrequencyWithoutWraparound() {
        val data = ShortArray(8192) { if (it % 4 == 1) -32768 else 32767 }
        GamePcm(true).process(data, 4096)
        assertTrue(kotlin.math.abs(data[8190].toInt()) < 10)
        assertTrue(kotlin.math.abs(data[8191].toInt()) < 8000)
    }
}
