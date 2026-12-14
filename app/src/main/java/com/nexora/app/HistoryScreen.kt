package com.nexora.app

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date

@Composable
internal fun HistoryScreen(
    history: List<PlayHistoryEntry>,
    gamesByUri: Map<String, GameEntry>,
    missingGameUris: Set<String>,
    isLoading: Boolean,
    message: String?,
    onClearMessage: () -> Unit,
    onOpenLibrary: () -> Unit,
    onPlay: (GameEntry) -> Unit
) {
    val context = LocalContext.current
    val dateFormat = DateFormat.getDateFormat(context)
    val timeFormat = DateFormat.getTimeFormat(context)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = NexoraPagePadding),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NexoraScreenHeading(
                title = stringResource(R.string.nav_history),
                subtitle = stringResource(R.string.history_label)
            )
        }
        if (message != null) {
            item {
                TextButton(onClick = onClearMessage) { Text(message, color = NexoraPink) }
            }
        }
        if (history.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().background(NexoraPanel, RoundedCornerShape(18.dp)).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("◷", color = NexoraPurple, fontSize = 38.sp)
                    Text(stringResource(R.string.no_history_yet), color = NexoraText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.history_empty_description), color = NexoraMuted, fontSize = 13.sp)
                    Button(onClick = onOpenLibrary, shape = RoundedCornerShape(14.dp)) {
                        Text(stringResource(R.string.open_library))
                    }
                }
            }
        } else {
            items(history, key = { it.uri }) { entry ->
                val game = gamesByUri[entry.uri] ?: return@items
                val missing = entry.uri in missingGameUris
                val dateText = if (entry.lastPlayedAt > 0L) {
                    val date = Date(entry.lastPlayedAt)
                    "${dateFormat.format(date)} · ${timeFormat.format(date)}"
                } else stringResource(R.string.history_date_unknown)
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                val coverSize = (maxWidth * 0.32f).coerceIn(76.dp, 118.dp)
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(NexoraPanel)
                        .border(1.dp, NexoraLine, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GameCoverArtwork(
                        gameName = game.name,
                        fallbackLabel = consoleLabel(game.name),
                        modifier = Modifier.size(coverSize).clip(RoundedCornerShape(12.dp))
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(consoleLabel(game.name), color = NexoraPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(game.name.substringBeforeLast('.'), color = NexoraText, fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(dateText, color = NexoraMuted, fontSize = 11.sp)
                        if (missing) {
                            Text(stringResource(R.string.history_file_missing), color = NexoraPink, fontSize = 11.sp)
                        }
                        Button(onClick = { onPlay(game) }, enabled = !missing && !isLoading, shape = RoundedCornerShape(14.dp)) {
                            Text(stringResource(R.string.home_play))
                        }
                    }
                }
                }
            }
        }
    }
}
