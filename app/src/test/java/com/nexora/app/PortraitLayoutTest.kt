package com.nexora.app

import org.junit.Assert.*
import org.junit.Test

class PortraitLayoutTest {
    @Test fun portraitPhoneMatchesReference() {
        val shell = consoleShell(400f, 860f)
        assertEquals(380f, shell.width, .01f)
        assertEquals(shell.height * .064f, shell.height - 2 * shell.lid, .001f)
        val gba = fitDisplay(shell.displayWidth, shell.displayHeight, 1.5f)
        assertEquals(.89f, gba.width / shell.width, .001f)
    }

    @Test fun landscapeFillsMoreOfTheFixtureWithoutCropping() {
        val shell = consoleShell(1520f,720f)
        assertTrue(shell.horizontal)
        val gba = fitDisplay(shell.displayWidth,shell.displayHeight,1.5f)
        assertTrue(gba.width > 900f)
        assertEquals(1.5f,gba.width/gba.height,.001f)
        assertTrue(shell.screenY - gba.height/2 > 0)
        assertTrue(shell.screenY + gba.height/2 < shell.height*.94f)
        val gb = fitDisplay(shell.displayWidth,shell.displayHeight,160f/144f)
        assertEquals(160f/144f,gb.width/gb.height,.001f)
    }

    @Test fun microSystemButtonsAreBesideTheScreen() {
        for (width in listOf(960f, 1280f, 1520f, 1840f)) {
            val s = consoleShell(width,720f)
            val halfKey = minOf(s.height*.123f,s.rail*.34f)/2f
            assertTrue(s.menuX + halfKey < s.rail)
            assertTrue(s.selectX - halfKey > s.width-s.rail)
            assertTrue(s.selectX + halfKey < s.startX - halfKey)
            assertTrue(s.startX + halfKey < s.width)
            assertTrue(s.systemKeyY + halfKey < s.height)
        }
    }

    @Test fun finishValuesRoundTripAndOldDefaultsKeepViolet() {
        for (finish in ShellFinish.values()) assertEquals(finish,ShellFinish.from(finish.argb))
        assertEquals(ShellFinish.VIOLET,ShellFinish.from(0xFF238A5DL))
        assertEquals(ShellFinish.VIOLET,ShellFinish.from(0L))
    }

    @Test fun savedShoulderOffsetsStayInsideHinge() {
        for (v in listOf(-180,-35,0,12,180)) {
            val shift = socketShift(v,52f,44f)
            assertTrue(kotlin.math.abs(shift) + 22f <= 26f)
        }
        assertEquals(0f,socketShift(22,24f,30f),0f)
    }

    @Test fun allLcdSizesStayWithinTheLid() {
        for (w in listOf(320f, 400f, 600f)) for (h in listOf(600f, 720f, 990f)) {
            val shell = consoleShell(w,h)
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
