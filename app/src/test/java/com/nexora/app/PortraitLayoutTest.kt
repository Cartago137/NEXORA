package com.nexora.app

import org.junit.Assert.*
import org.junit.Test

class PortraitLayoutTest {
    @Test fun tallPhoneGivesBothHalvesRoom() {
        for (aspect in listOf(1.5f, 160f/144f)) {
            val base = portraitDeckMin(400f, 860f, aspect)
            assertTrue(base in 400f..430f)
            val screen = fitDisplay(350f, 860f - 34f - base - 34f, aspect)
            assertEquals(350f, screen.width, .01f)
        }
    }

    @Test fun noNewWidthLossOnShortScreens() {
        for (w in listOf(320f, 400f, 600f)) for (h in listOf(600f, 720f, 990f)) {
            for (aspect in listOf(1.5f, 160f/144f)) {
                val base = portraitDeckMin(w, h, aspect)
                val before = fitDisplay(w - 50f, h - 68f - 280f, aspect)
                val after = fitDisplay(w - 50f, h - 68f - maxOf(280f, base), aspect)
                assertEquals(before.width, after.width, .01f)
            }
        }
    }
}
