package com.nexora.app

import org.junit.Assert.*
import org.junit.Test

class PortraitLayoutTest {
    @Test fun portraitPhoneMatchesReference() {
        val shell = portraitShell(400f, 860f)
        assertEquals(372f, shell.width, .01f)
        assertEquals(shell.height * .08f, shell.height - 2 * shell.lid, .001f)
        val gba = fitDisplay(shell.displayWidth, shell.displayHeight, 1.5f)
        assertEquals(.835f, gba.width / shell.width, .001f)
    }

    @Test fun allLcdSizesStayWithinTheLid() {
        for (w in listOf(320f, 400f, 600f)) for (h in listOf(600f, 720f, 990f)) {
            val shell = portraitShell(w,h)
            assertTrue(shell.width <= w && shell.height <= h)
            for (aspect in listOf(1.5f, 160f/144f)) for (scale in listOf(60,85,100)) {
                val frame = fitDisplay(shell.displayWidth, shell.displayHeight, aspect, scale)
                assertEquals(aspect, frame.width/frame.height, .001f)
                assertTrue(frame.width + shell.width * .07f < shell.width)
                assertTrue(frame.height + shell.width * .11f < shell.lid)
            }
        }
    }
}
