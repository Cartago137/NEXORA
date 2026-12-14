package com.nexora.app

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayHistoryTest {
    @Test fun firstLaunchIsRecorded() {
        assertEquals(listOf(PlayHistoryEntry("game-a", 100L)),
            recordGameLaunch(emptyList(), "game-a", 100L))
    }

    @Test fun newerLaunchMovesToFront() {
        val old = listOf(PlayHistoryEntry("game-a", 100L))
        assertEquals(listOf(PlayHistoryEntry("game-b", 200L), old.first()),
            recordGameLaunch(old, "game-b", 200L))
    }

    @Test fun replayUpdatesTimeWithoutDuplicatingUri() {
        val old = listOf(PlayHistoryEntry("game-b", 200L), PlayHistoryEntry("game-a", 100L))
        assertEquals(listOf(PlayHistoryEntry("game-a", 300L), old.first()),
            recordGameLaunch(old, "game-a", 300L))
    }

    @Test fun legacyRecordGetsRealDateOnlyWhenPlayedAgain() {
        val old = listOf(PlayHistoryEntry("legacy", 0L))
        assertEquals(listOf(PlayHistoryEntry("legacy", 200L)),
            recordGameLaunch(old, "legacy", 200L))
    }
    @Test fun replayKeepsAccumulatedDuration() {
        val old = listOf(PlayHistoryEntry("a", 100L, 120_000L))
        assertEquals(listOf(PlayHistoryEntry("a", 200L, 120_000L)),
            recordGameLaunch(old, "a", 200L))
    }

    @Test fun durationDoesNotReorderOrDuplicateHistory() {
        val old = listOf(PlayHistoryEntry("b", 200L), PlayHistoryEntry("a", 100L, 30_000L))
        assertEquals(listOf(old.first(), PlayHistoryEntry("a", 100L, 60_000L)),
            addPlayedDuration(old, "a", 30_000L))
        assertEquals(old, addPlayedDuration(old, "a", -1L))
        assertEquals(old, addPlayedDuration(old, "missing", 30_000L))
    }

    @Test fun unknownDurationIsNotDisplayed() {
        assertEquals(null, playedTimeLabel(0L))
        assertEquals("Menos de 1 min", playedTimeLabel(1L))
        assertEquals("1h 1min", playedTimeLabel(3_660_000L))
    }
}
