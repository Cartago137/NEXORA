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
}
