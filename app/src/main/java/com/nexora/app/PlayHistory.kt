package com.nexora.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** One record per library URI. Zero means a legacy launch with no recorded date. */
internal data class PlayHistoryEntry(val uri: String, val lastPlayedAt: Long, val playedMillis: Long = 0L)

internal fun recordGameLaunch(
    history: List<PlayHistoryEntry>, uri: String, timestamp: Long
): List<PlayHistoryEntry> = listOf(PlayHistoryEntry(uri, timestamp, history.firstOrNull { it.uri == uri }?.playedMillis ?: 0L)) + history.filterNot { it.uri == uri }

internal fun addPlayedDuration(history: List<PlayHistoryEntry>, uri: String, durationMillis: Long): List<PlayHistoryEntry> {
    if (durationMillis <= 0L) return history
    return history.map { entry ->
        if (entry.uri != uri) entry else entry.copy(
            playedMillis = entry.playedMillis + durationMillis.coerceAtMost(Long.MAX_VALUE - entry.playedMillis)
        )
    }
}

internal fun playedTimeLabel(millis: Long): String? {
    if (millis <= 0L) return null
    val minutes = millis / 60_000L
    return when {
        minutes == 0L -> "Menos de 1 min"
        minutes < 60L -> "$minutes min"
        else -> "${minutes / 60}h ${minutes % 60}min"
    }
}

internal object PlayHistoryStore {
    private const val PREFS = "nexora_home"
    private const val KEY = "play_history_v1"
    private const val LEGACY_KEY = "last_played_uri"

    fun load(context: Context): List<PlayHistoryEntry> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, null)
        if (raw == null) {
            return prefs.getString(LEGACY_KEY, null)?.takeIf { it.isNotBlank() }
                ?.let { listOf(PlayHistoryEntry(it, 0L)) } ?: emptyList()
        }
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val entry = array.optJSONObject(i) ?: continue
                    val uri = entry.optString("uri")
                    if (uri.isNotBlank()) add(PlayHistoryEntry(uri, entry.optLong("lastPlayedAt", 0L), entry.optLong("playedMillis", 0L).coerceAtLeast(0L)))
                }
            }.distinctBy { it.uri }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, history: List<PlayHistoryEntry>) {
        val array = JSONArray()
        history.forEach { entry ->
            array.put(JSONObject().put("uri", entry.uri).put("lastPlayedAt", entry.lastPlayedAt).put("playedMillis", entry.playedMillis))
        }
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, array.toString())
        val latest = history.firstOrNull()
        if (latest == null) editor.remove(LEGACY_KEY) else editor.putString(LEGACY_KEY, latest.uri)
        editor.apply()
    }
}
