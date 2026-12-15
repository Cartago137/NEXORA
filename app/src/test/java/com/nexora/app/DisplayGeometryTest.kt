package com.nexora.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayGeometryTest {
    @Test fun handheldFitsPortrait() {
        val gb = fitDisplay(360f, 440f, 160f / 144f)
        assertEquals(360f, gb.width, .01f)
        assertEquals(324f, gb.height, .01f)
        val gba = fitDisplay(360f, 440f, 240f / 160f)
        assertEquals(240f, gba.height, .01f)
    }

    @Test fun handheldFitsLandscape() {
        val gb = fitDisplay(420f, 240f, 160f / 144f)
        assertEquals(266.6667f, gb.width, .01f)
        assertEquals(240f, gb.height, .01f)
        val gba = fitDisplay(420f, 240f, 1.5f)
        assertEquals(360f, gba.width, .01f)
        assertEquals(240f, gba.height, .01f)
    }

    @Test fun realCoverRatioDeterminesFrame() {
        val cover = fitDisplay(120f, 120f, .75f)
        assertEquals(90f, cover.width, .01f)
        assertEquals(120f, cover.height, .01f)
    }

    @Test fun legacyZoomCannotExceedBounds() {
        val fit = fitDisplay(200f, 120f, 1.5f, 120)
        assertTrue(fit.width <= 200f)
        assertTrue(fit.height <= 120f)
        assertEquals(1.5f, fit.width / fit.height, .01f)
    }
}
