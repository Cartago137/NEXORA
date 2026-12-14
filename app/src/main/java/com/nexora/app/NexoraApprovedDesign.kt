package com.nexora.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date

internal val NexoraPinkStrong = Color(0xFFEA46C8)
internal val NexoraPurpleDeep = Color(0xFF6721BA)
internal val NexoraBackgroundGlow = Color(0xFF171022)

internal enum class NexoraGlyph { HOME, LIBRARY, HISTORY, SETTINGS, GAME, COLLECTION, PLAY, MORE, CLOCK, CALENDAR, ARROW, HANDHELD, AUDIO, SPARK, SPEED }

internal fun Modifier.nexoraCard(radius: Dp = 16.dp, featured: Boolean = false): Modifier {
    val shape = RoundedCornerShape(radius)
    return clip(shape).background(Brush.linearGradient(
        if (featured) listOf(Color(0xFF52235E), NexoraPanel, NexoraBackgroundGlow)
        else listOf(NexoraPanelLight.copy(alpha = .65f), NexoraPanel)
    )).border(1.dp, Brush.linearGradient(
        if (featured) listOf(NexoraPink, NexoraPurpleDeep, NexoraLine)
        else listOf(NexoraLine, NexoraLine.copy(alpha = .55f))
    ), shape)
}

@Composable
internal fun NexoraApprovedHeader(compact: Boolean) {
    Box(Modifier.fillMaxWidth().height(if (compact) 64.dp else 104.dp)
        .background(Brush.linearGradient(listOf(NexoraBackground, NexoraPanel, NexoraBackground)))) {
        Canvas(Modifier.fillMaxSize()) {
            val p = Path().apply {
                moveTo(0f, size.height * .95f)
                cubicTo(size.width*.18f,size.height*.10f,size.width*.48f,size.height*.80f,size.width*.78f,0f)
                lineTo(size.width*.48f,0f)
                cubicTo(size.width*.25f,size.height*.55f,size.width*.08f,size.height*.08f,0f,size.height*.48f)
                close()
            }
            drawPath(p, Brush.linearGradient(listOf(NexoraPinkStrong.copy(alpha=.24f),NexoraPurpleDeep.copy(alpha=.09f))))
        }
        Column(Modifier.align(Alignment.CenterStart).padding(start=20.dp,end=76.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                val logoSize = if (compact) 25.sp else 34.sp
                Text("NE",color=NexoraText,fontSize=logoSize,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,letterSpacing=(-1).sp)
                Text("X",color=NexoraPink,fontSize=logoSize,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,letterSpacing=(-1).sp)
                Text("ORA",color=NexoraText,fontSize=logoSize,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,letterSpacing=(-1).sp)
            }
            Text("Seu hub retrô",color=NexoraMuted,fontSize=if(compact) 12.sp else 15.sp,fontStyle=FontStyle.Italic)
        }
        Box(Modifier.align(Alignment.CenterEnd).padding(end=19.dp).size(if(compact) 42.dp else 68.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                rotate(15f) {
                    val w=size.width; val h=size.height; val c=NexoraPink.copy(alpha=.24f)
                    drawRoundRect(c,Offset(w*.13f,h*.04f),Size(w*.74f,h*.91f),CornerRadius(w*.08f),style=Stroke(w*.025f))
                    drawRoundRect(c,Offset(w*.23f,h*.13f),Size(w*.54f,h*.38f),CornerRadius(w*.04f),style=Stroke(w*.024f))
                    drawLine(c,Offset(w*.28f,h*.69f),Offset(w*.49f,h*.69f),w*.048f,StrokeCap.Round)
                    drawLine(c,Offset(w*.385f,h*.59f),Offset(w*.385f,h*.79f),w*.048f,StrokeCap.Round)
                    drawCircle(c,w*.055f,Offset(w*.64f,h*.74f)); drawCircle(c,w*.055f,Offset(w*.76f,h*.65f))
                }
            }
        }
    }
}

@Composable
internal fun NexoraGradientAction(label:String,onClick:()->Unit,modifier:Modifier=Modifier,enabled:Boolean=true,play:Boolean=false) {
    val shape=RoundedCornerShape(13.dp)
    Row(modifier.heightIn(min=46.dp).clip(shape)
        .background(Brush.linearGradient(if(enabled) listOf(NexoraPinkStrong,NexoraPurpleDeep) else listOf(NexoraPanelLight,NexoraPanel)))
        .border(1.dp,NexoraPink.copy(alpha=if(enabled) .60f else .15f),shape)
        .clickable(enabled=enabled,role=Role.Button,onClick=onClick).padding(horizontal=8.dp,vertical=8.dp),
        horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
        if(play) {
            NexoraDrawGlyph(NexoraGlyph.PLAY,NexoraText,Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(label,color=if(enabled) NexoraText else NexoraMuted,fontSize=13.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable
internal fun NexoraPlatform(label:String) {
    val shape=RoundedCornerShape(7.dp)
    Text(label,modifier=Modifier.clip(shape).background(NexoraBackground.copy(alpha=.94f))
        .border(1.dp,NexoraLine,shape).padding(horizontal=6.dp,vertical=3.dp),
        color=NexoraText,fontSize=10.sp,fontWeight=FontWeight.Bold)
}

@Composable
internal fun NexoraCover(game:GameEntry,modifier:Modifier=Modifier,platform:Boolean=false) {
    val shape=RoundedCornerShape(9.dp)
    Box(modifier.clip(shape).background(NexoraPanelLight).border(1.dp,NexoraLine,shape)) {
        GameCoverArtwork(gameName=game.name,modifier=Modifier.fillMaxSize(),fallbackLabel=consoleLabel(game.name))
        if(platform) Box(Modifier.align(Alignment.BottomStart).padding(4.dp)) { NexoraPlatform(consoleLabel(game.name)) }
    }
}

@Composable
internal fun NexoraApprovedHome(
    games:List<GameEntry>,history:List<PlayHistoryEntry>,missingGameUris:Set<String>,isLoading:Boolean,
    onPlay:(GameEntry)->Unit,onOpenLibrary:()->Unit,onOpenHistory:()->Unit,onImportGame:()->Unit,
    onUpdateGame:(GameEntry)->Unit,message:String?,onClearMessage:()->Unit
) {
    val byUri=games.associateBy { it.uri }
    val recent=history.mapNotNull { byUri[it.uri] }.distinctBy { it.uri }
    val featured=recent.firstOrNull() ?: games.firstOrNull()
    Column(Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(NexoraBackgroundGlow,NexoraBackground,NexoraBackgroundGlow)))
        .verticalScroll(rememberScrollState()).padding(horizontal=14.dp,vertical=12.dp),
        verticalArrangement=Arrangement.spacedBy(16.dp)) {
        if(message!=null) {
            Row(Modifier.fillMaxWidth().nexoraCard().clickable(onClick=onClearMessage).padding(12.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(message,color=NexoraPink,fontSize=12.sp,modifier=Modifier.weight(1f))
                Text("×",color=NexoraMuted,fontSize=20.sp)
            }
        }
        if(featured!=null) {
            ApprovedHero(featured,history.firstOrNull { it.uri==featured.uri },
                !isLoading && featured.uri !in missingGameUris,featured.uri in missingGameUris,
                {onPlay(featured)},onUpdateGame)
        } else ApprovedEmpty("Sua coleção começa aqui","Adicione um jogo para começar a jogar.","Adicionar jogos",onImportGame)

        ApprovedSection(NexoraGlyph.GAME,"Jogados recentemente","Ver tudo",onOpenHistory)
        if(recent.isEmpty()) ApprovedEmpty("Nenhum jogo recente","Os jogos abertos aparecerão aqui.","Ver biblioteca",onOpenLibrary)
        else BoxWithConstraints(Modifier.fillMaxWidth()) {
            val tileWidth=((maxWidth-16.dp)/3f).coerceIn(98.dp,178.dp)
            LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                items(recent.take(12),key={it.uri}) { game ->
                    ApprovedTile(game,tileWidth,true,game.uri in missingGameUris,isLoading) {onPlay(game)}
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(NexoraLine.copy(alpha=.45f)))
        ApprovedSection(NexoraGlyph.COLLECTION,"Sua coleção","Ver biblioteca",onOpenLibrary,"(${games.size} jogos)")
        if(games.isNotEmpty()) BoxWithConstraints(Modifier.fillMaxWidth()) {
            val tileWidth=((maxWidth-21.dp)/4f).coerceIn(78.dp,140.dp)
            LazyRow(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                items(games,key={it.uri}) { game ->
                    ApprovedTile(game,tileWidth,false,game.uri in missingGameUris,isLoading) {onPlay(game)}
                }
            }
        }
        NexoraGradientAction("Adicionar jogos",onImportGame,Modifier.fillMaxWidth())
    }
}

@Composable
private fun ApprovedHero(game:GameEntry,entry:PlayHistoryEntry?,enabled:Boolean,missing:Boolean,onPlay:()->Unit,onUpdate:(GameEntry)->Unit) {
    val context=LocalContext.current
    val date=entry?.lastPlayedAt?.takeIf { it>0L }?.let { android.text.format.DateFormat.getDateFormat(context).format(Date(it)) }
    var showOptions by remember(game.uri) { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxWidth().nexoraCard(featured=true)) {
        val coverWidth=(maxWidth*.32f).coerceIn(76.dp,152.dp)
        Canvas(Modifier.matchParentSize()) {
            val step=size.width/24f
            for(i in 12..23) {
                val tower=size.height*(if(i%3==0) .42f else .26f)
                drawRect(NexoraPurple.copy(alpha=.065f),Offset(i*step,size.height*.75f-tower),Size(step*.85f,tower))
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically) {
            NexoraCover(game,Modifier.width(coverWidth).aspectRatio(1f))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                    NexoraDrawGlyph(NexoraGlyph.GAME,NexoraMuted,Modifier.size(16.dp))
                    Text(if(entry!=null) "Último jogo" else "Jogo em destaque",color=NexoraMuted,fontSize=12.sp)
                }
                Text(game.name.substringBeforeLast('.'),color=NexoraText,fontSize=19.sp,lineHeight=23.sp,fontWeight=FontWeight.ExtraBold,maxLines=3,overflow=TextOverflow.Ellipsis)
                NexoraPlatform(consoleLabel(game.name))
                if(date!=null) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(NexoraLine))
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        NexoraDrawGlyph(NexoraGlyph.CALENDAR,NexoraMuted,Modifier.size(14.dp))
                        Text("Última vez: $date",color=NexoraMuted,fontSize=11.sp)
                    }
                }
                playedTimeLabel(entry?.playedMillis ?: 0L)?.let { duration ->
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        NexoraDrawGlyph(NexoraGlyph.CLOCK,NexoraMuted,Modifier.size(14.dp))
                        Text("Tempo registrado: $duration",color=NexoraMuted,fontSize=11.sp,lineHeight=14.sp)
                    }
                }
                if(missing) Text("Arquivo indisponível",color=NexoraPink,fontSize=11.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
                    NexoraGradientAction(if(entry!=null) "Continuar" else "Jogar",onPlay,Modifier.weight(1f),enabled,play=true)
                    Box {
                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).border(1.dp,NexoraLine,RoundedCornerShape(13.dp))
                            .clickable(role=Role.Button){showOptions=true}.semantics {contentDescription="Opções do jogo"},contentAlignment=Alignment.Center) {
                            NexoraDrawGlyph(NexoraGlyph.MORE,NexoraText,Modifier.size(20.dp))
                        }
                        DropdownMenu(expanded=showOptions,onDismissRequest={showOptions=false}) {
                            DropdownMenuItem(text={Text(if(game.isFavorite) "Remover favorito" else "Favoritar")},onClick={onUpdate(game.copy(isFavorite=!game.isFavorite));showOptions=false})
                            DropdownMenuItem(text={Text(if(game.isPinned) "Desafixar" else "Fixar na biblioteca")},onClick={onUpdate(game.copy(isPinned=!game.isPinned));showOptions=false})
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApprovedEmpty(title:String,description:String,action:String,onClick:()->Unit) {
    Column(Modifier.fillMaxWidth().nexoraCard().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text(title,color=NexoraText,fontSize=17.sp,fontWeight=FontWeight.Bold)
        Text(description,color=NexoraMuted,fontSize=12.sp)
        NexoraGradientAction(action,onClick)
    }
}

@Composable
private fun ApprovedSection(icon:NexoraGlyph,title:String,action:String,onClick:()->Unit,detail:String?=null) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
        NexoraDrawGlyph(icon,NexoraPink,Modifier.size(21.dp))
        Column(Modifier.weight(1f)) {
            Text(title,color=NexoraText,fontSize=16.sp,fontWeight=FontWeight.ExtraBold)
            if(detail!=null) Text(detail,color=NexoraMuted,fontSize=11.sp)
        }
        Row(Modifier.heightIn(min=44.dp).clip(RoundedCornerShape(8.dp)).clickable(role=Role.Button,onClick=onClick).padding(horizontal=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            Text(action,color=NexoraPink,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=1)
            NexoraDrawGlyph(NexoraGlyph.ARROW,NexoraPink,Modifier.size(14.dp))
        }
    }
}

@Composable
private fun ApprovedTile(game:GameEntry,width:Dp,recent:Boolean,missing:Boolean,isLoading:Boolean,onPlay:()->Unit) {
    Column(Modifier.width(width).clip(RoundedCornerShape(9.dp))
        .clickable(enabled=!missing && !isLoading,role=Role.Button,onClick=onPlay)
        .semantics {contentDescription=game.name},verticalArrangement=Arrangement.spacedBy(4.dp)) {
        // Square art area preserves full GBA boxes; tall covers are fitted without cropping.
        NexoraCover(game,Modifier.fillMaxWidth().aspectRatio(if(recent) 1.35f else 1f),platform=true)
        Text(game.name.substringBeforeLast('.'),color=NexoraText,fontSize=11.sp,lineHeight=14.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
        if(missing) Text("Arquivo indisponível",color=NexoraPink,fontSize=10.sp)
    }
}

@Composable
internal fun NexoraApprovedNavigation(selectedIndex:Int,isLandscape:Boolean,onSelect:(Int)->Unit) {
    val labels=listOf(stringResource(R.string.nav_home),stringResource(R.string.nav_library),stringResource(R.string.nav_history),stringResource(R.string.nav_settings))
    val icons=listOf(NexoraGlyph.HOME,NexoraGlyph.LIBRARY,NexoraGlyph.HISTORY,NexoraGlyph.SETTINGS)
    if(isLandscape) Column(Modifier.width(84.dp).fillMaxHeight().background(NexoraPanel).verticalScroll(rememberScrollState()).padding(5.dp),verticalArrangement=Arrangement.spacedBy(8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        labels.forEachIndexed {i,label-> ApprovedNavItem(label,icons[i],i==selectedIndex,Modifier.fillMaxWidth()){onSelect(i)} }
    } else Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart=22.dp,topEnd=22.dp))
        .background(NexoraPanel).border(1.dp,NexoraLine.copy(alpha=.55f),RoundedCornerShape(topStart=22.dp,topEnd=22.dp))
        .padding(horizontal=6.dp,vertical=7.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
        labels.forEachIndexed {i,label-> ApprovedNavItem(label,icons[i],i==selectedIndex,Modifier.weight(1f)){onSelect(i)} }
    }
}

@Composable
private fun ApprovedNavItem(label:String,icon:NexoraGlyph,isSelected:Boolean,modifier:Modifier,onClick:()->Unit) {
    val brush=Brush.linearGradient(if(isSelected) listOf(NexoraPinkStrong.copy(alpha=.38f),NexoraPurpleDeep.copy(alpha=.23f)) else listOf(Color.Transparent,Color.Transparent))
    val color=if(isSelected) NexoraPink else NexoraMuted
    Column(modifier.heightIn(min=58.dp).clip(RoundedCornerShape(15.dp)).background(brush)
        .clickable(role=Role.Tab,onClick=onClick).semantics {selected=isSelected}
        .padding(vertical=7.dp,horizontal=1.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
        NexoraDrawGlyph(icon,color,Modifier.size(23.dp))
        Text(label,color=color,fontSize=10.sp,fontWeight=if(isSelected) FontWeight.Bold else FontWeight.Medium,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable
internal fun NexoraDrawGlyph(icon:NexoraGlyph,color:Color,modifier:Modifier) {
    Canvas(modifier) {
        scale(size.width/24f,size.height/24f,pivot=Offset.Zero) {
            fun line(x1:Float,y1:Float,x2:Float,y2:Float)=drawLine(color,Offset(x1,y1),Offset(x2,y2),1.8f,StrokeCap.Round)
            fun outline(x:Float,y:Float,w:Float,h:Float,r:Float=2f)=drawRoundRect(color,Offset(x,y),Size(w,h),CornerRadius(r),style=Stroke(1.8f))
            fun dot(x:Float,y:Float,r:Float=1.3f)=drawCircle(color,r,Offset(x,y))
            fun polygon(vararg xy:Float,filled:Boolean=false) {
                val p=Path().apply {moveTo(xy[0],xy[1]);for(i in 2 until xy.size step 2) lineTo(xy[i],xy[i+1]);close()}
                if(filled) drawPath(p,color) else drawPath(p,color,style=Stroke(1.8f))
            }
            when(icon) {
                NexoraGlyph.HOME -> polygon(2f,10f,12f,2f,22f,10f,20f,10f,20f,22f,14f,22f,14f,15f,10f,15f,10f,22f,4f,22f,4f,10f,filled=true)
                NexoraGlyph.LIBRARY -> {outline(3f,3f,4f,18f,1f);outline(9f,3f,4f,18f,1f);rotate(-18f,pivot=Offset(17f,12f)){outline(16f,3f,4f,18f,1f)}}
                NexoraGlyph.HISTORY -> {drawArc(color,-135f,292f,false,Offset(3f,3f),Size(18f,18f),style=Stroke(1.8f,cap=StrokeCap.Round));line(3f,3f,3f,9f);line(3f,9f,9f,9f);line(12f,7f,12f,12f);line(12f,12f,16f,15f)}
                NexoraGlyph.SETTINGS -> {drawCircle(color,8f,Offset(12f,12f),style=Stroke(1.8f));drawCircle(color,3f,Offset(12f,12f),style=Stroke(1.8f));for(i in 0..7) rotate(i*45f,pivot=Offset(12f,12f)){line(12f,1f,12f,4f)}}
                NexoraGlyph.GAME -> {outline(2f,6f,20f,13f,5f);line(5f,12f,11f,12f);line(8f,9f,8f,15f);dot(16f,10f);dot(19f,14f)}
                NexoraGlyph.COLLECTION -> {polygon(2f,8f,12f,2f,22f,8f,12f,14f);line(2f,14f,12f,20f);line(12f,20f,22f,14f)}
                NexoraGlyph.PLAY -> polygon(6f,3f,21f,12f,6f,21f,filled=true)
                NexoraGlyph.MORE -> {dot(5f,12f);dot(12f,12f);dot(19f,12f)}
                NexoraGlyph.CLOCK -> {drawCircle(color,9f,Offset(12f,12f),style=Stroke(1.8f));line(12f,6f,12f,12f);line(12f,12f,16f,14f)}
                NexoraGlyph.CALENDAR -> {outline(3f,5f,18f,16f);line(3f,10f,21f,10f);line(8f,2f,8f,7f);line(16f,2f,16f,7f)}
                NexoraGlyph.ARROW -> {line(3f,12f,21f,12f);line(15f,6f,21f,12f);line(21f,12f,15f,18f)}
                NexoraGlyph.HANDHELD -> {outline(3f,4f,18f,16f);outline(8f,7f,8f,10f);line(4f,10f,6f,10f);dot(18f,13f,1f)}
                NexoraGlyph.AUDIO -> {polygon(3f,9f,8f,9f,14f,4f,14f,20f,8f,15f,3f,15f);drawArc(color,-55f,110f,false,Offset(8f,4f),Size(14f,16f),style=Stroke(1.8f))}
                NexoraGlyph.SPARK -> polygon(12f,2f,14f,9f,22f,12f,14f,15f,12f,22f,10f,15f,2f,12f,10f,9f)
                NexoraGlyph.SPEED -> polygon(13f,2f,4f,14f,11f,14f,10f,22f,20f,9f,13f,9f)
            }
        }
    }
}
