package com.nexora.app

import android.text.format.DateFormat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    var query by remember { mutableStateOf("") }
    val filtered = history.filter { entry ->
        gamesByUri[entry.uri]?.name?.contains(query.trim(), ignoreCase = true) == true
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = NexoraPagePadding),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NexoraScreenHeading(
                title = stringResource(R.string.nav_history),
                subtitle = "${history.size} jogo(s) · Jogados recentemente"
            )
        }
        if (history.isNotEmpty()) item {
            OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),
                singleLine=true,label={Text(stringResource(R.string.search_games))},
                trailingIcon={ if(query.isNotEmpty()) TextButton(onClick={query=""}) {Text("Limpar")} })
        }
        if (message != null) item {
            TextButton(onClick = onClearMessage) { Text(message, color = NexoraPink) }
        }
        if (history.isEmpty()) item {
            Column(Modifier.fillMaxWidth().nexoraCard().padding(20.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
                NexoraDrawGlyph(NexoraGlyph.HISTORY,NexoraPink,Modifier.size(38.dp))
                Text(stringResource(R.string.no_history_yet),color=NexoraText,fontSize=19.sp,fontWeight=FontWeight.Bold)
                Text(stringResource(R.string.history_empty_description),color=NexoraMuted,fontSize=13.sp)
                NexoraGradientAction(stringResource(R.string.open_library),onOpenLibrary)
            }
        } else if(filtered.isEmpty()) item {
            Text(stringResource(R.string.no_games_in_view),color=NexoraMuted,modifier=Modifier.padding(12.dp))
        } else items(filtered,key={it.uri}) { entry ->
            val game=gamesByUri[entry.uri] ?: return@items
            val missing=entry.uri in missingGameUris
            val dateText=if(entry.lastPlayedAt>0L) {
                val date=Date(entry.lastPlayedAt)
                "${dateFormat.format(date)} · ${timeFormat.format(date)}"
            } else stringResource(R.string.history_date_unknown)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // Redistribute the existing row width; do not scale or crop the artwork.
                val coverSize=(maxWidth*.32f).coerceIn(76.dp,118.dp)
                Row(Modifier.fillMaxWidth().nexoraCard(16.dp).padding(10.dp),
                    horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    NexoraCover(game,Modifier.size(coverSize))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        NexoraPlatform(consoleLabel(game.name))
                        Text(game.name.substringBeforeLast('.'),color=NexoraText,fontSize=14.sp,lineHeight=19.sp,
                            fontWeight=FontWeight.SemiBold,maxLines=2,overflow=TextOverflow.Ellipsis)
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                            NexoraDrawGlyph(NexoraGlyph.CALENDAR,NexoraMuted,Modifier.size(13.dp))
                            Text(dateText,color=NexoraMuted,fontSize=11.sp,lineHeight=15.sp)
                        }
                        playedTimeLabel(entry.playedMillis)?.let { duration ->
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                                NexoraDrawGlyph(NexoraGlyph.CLOCK,NexoraMuted,Modifier.size(13.dp))
                                Text(duration,color=NexoraMuted,fontSize=11.sp,lineHeight=15.sp)
                            }
                        }
                        if(missing) Text(stringResource(R.string.history_file_missing),color=NexoraPink,fontSize=11.sp)
                        NexoraGradientAction(stringResource(R.string.home_play),{onPlay(game)},enabled=!missing && !isLoading,play=true)
                    }
                }
            }
        }
    }
}
