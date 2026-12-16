package com.nexora.app

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.*

internal val LocalPhysicalKeys = staticCompositionLocalOf { false }

internal data class SpKey(val name: String, val cell: Int, val mask: Int, val dp: Int)

private fun DrawScope.inscription(word: String, at: Offset, height: Float, ink: Int, tracking: Float = .06f) {
    val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        textSize = height
        letterSpacing = tracking
    }
    drawContext.canvas.nativeCanvas.drawText(word, at.x, at.y - (pen.ascent() + pen.descent()) / 2f, pen)
}

// Fixed shell layer. All coordinates scale with the physical case, independently of the ROM.
@Composable
private fun CaseMould(modifier: Modifier, finish: ShellFinish) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val u = w / 100f
        val lid = h * LID_RATIO
        val base = h - lid
        val bevel = CornerRadius(6*u)
        fun plate(y: Float) {
            val top = Offset(0f, y)
            val bounds = Size(w, lid)
            val body = if (finish == ShellFinish.VIOLET) listOf(Color(0xFF514960), Color(0xFF393347),
                Color(0xFF302B40), Color(0xFF201D2C)) else finish.tones()
            drawRoundRect(Brush.verticalGradient(body, y, y+lid), top, bounds, bevel)
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF8B789F), Color(0xFF463950),
                Color(0xFF100E19)), y, y+lid), top, bounds, bevel, style = Stroke(.55f*u))
            drawRoundRect(Color(0x28231A33), top + Offset(u,u), Size(w-2*u,lid-2*u), CornerRadius(5*u), style=Stroke(.6f*u))
        }
        plate(0f)
        plate(base)
        fun indent(x: Float, y: Float, r: Float) {
            val p = Offset(x,y)
            drawCircle(Color(0xFF635671),r,p+Offset(0f,.28f*u))
            drawCircle(Color(0xFF15131F),r,p)
            drawCircle(Color(0xFF292238),r*.72f,p)
        }
        for (x in listOf(.075f,.5f,.925f)) indent(x*w, lid*.041f, 1.15f*u)
        for (x in listOf(.075f,.925f)) indent(x*w,lid*.957f,1.15f*u)
        // Continuous hinge axle and three fitted knuckles.
        drawRect(Color(0xFF14111D), Offset(3*u,lid-2*u), Size(w-6*u,base-lid+4*u))
        val roll = Brush.verticalGradient(if (finish == ShellFinish.VIOLET)
            listOf(Color(0xFF261E33),Color(0xFF635378),Color(0xFF483960),Color(0xFF302741),Color(0xFF1C1729),Color(0xFF473957))
            else finish.tones().let { listOf(it[3],it[0],it[1],it[2],it[3],it[2]) }, lid, base)
        for ((x, span) in listOf(1f to 30f, 31.6f to 36.8f, 69f to 30f)) {
            val pos=Offset(x*u,lid)
            val dims=Size(span*u,base-lid)
            drawRoundRect(roll,pos,dims,CornerRadius(2*u))
            drawRoundRect(Color(0xFF211928),pos,dims,CornerRadius(2*u),style=Stroke(.32f*u))
        }
        for (side in listOf(.18f,.82f)) for (row in -1..1) for (col in 0..3) {
            indent(w*side+(col-1.5f)*3.15f*u, base+lid*.131f+row*2.95f*u, .83f*u)
        }
        for (i in 0..1) {
            val p=Offset(.959f*w,base+lid*(.105f+i*.045f))
            drawCircle(Color(0xFF16141B),1.25f*u,p)
            drawCircle(if(i==0) Color(0xFF84D8A3) else Color(0xFF716C7B),.84f*u,p)
        }
    }
}

private fun ShellFinish.tones(): List<Color> {
    val base = Color(argb)
    return listOf(lerp(base, Color.White, .21f), base, lerp(base, Color.Black, .16f),
        lerp(base, Color.Black, .42f))
}

// Single-piece horizontal chassis. Keep the faceplate and all highlights behind input.
@Composable
private fun MicroBody(modifier: Modifier, finish: ShellFinish, shoulders: Boolean) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val rail = (w - w * MICRO_DISPLAY_FRACTION) * .5f
        val u = minOf(rail,h*.5f)
        val r = CornerRadius(u*.21f)
        val edge = u*.023f
        val tones = finish.tones()
        drawRoundRect(Color(0xFF15141D),cornerRadius=r)
        drawRoundRect(Brush.verticalGradient(tones),Offset(edge,edge),
            Size(w-edge*2,h-edge*2),CornerRadius(u*.19f))
        drawRoundRect(Brush.verticalGradient(listOf(tones.first(),tones[2],tones.last())),
            Offset(edge*.5f,edge*.5f),Size(w-edge,h-edge),r,style=Stroke(edge*.93f))
        drawRoundRect(Color(0x4DFFFFFF),Offset(edge,edge),Size(w-2*edge,h-2*edge),
            CornerRadius(u*.19f),style=Stroke(u*.004f))
        // Smoked glass extends slightly beyond the LCD. The wordmark stays clear of the pixels.
        val glass = Offset(rail-u*.042f,h*.009f)
        val bounds = Size(w-2*glass.x,h-.018f*h)
        val corners=CornerRadius(u*.075f)
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF23222A),Color(0xFF09090E),
            Color(0xFF17161E))),glass,bounds,corners)
        drawRoundRect(Color(0xFF08080C),glass,bounds,corners,style=Stroke(.009f*u))
        inscription("NEXORA",Offset(w*.5f,h*.962f),minOf(h*.032f,u*.096f),0xFFDEDCE5.toInt(),.16f)
        for (x in listOf(rail*.49f,w-rail*.49f)) {
            if (shoulders) {
                val lip=Size(u*.79f,minOf(h*.18f,u*.40f))
                val p=Offset(x-lip.width/2,h*.14f-lip.height/2)
                drawRoundRect(Color(0x44FFFFFF),p+Offset(0f,u*.007f),lip,CornerRadius(u*.073f))
                drawRoundRect(Color(0x77000000),p,lip,CornerRadius(u*.073f))
            } else {
                for (col in -2..2) for (row in -1..1) {
                    val p=Offset(x+col*u*.075f,h*.14f+row*u*.066f)
                    drawCircle(Color(0x66FFFFFF),u*.019f,p+Offset(0f,u*.006f))
                    drawCircle(Color(0xFF1B1923),u*.019f,p)
                }
            }
        }
    }
}

private fun Modifier.lcdFrame(caseWidth: Float, wide: Boolean) = drawBehind {
    if (wide) {
        val edge = minOf(3.dp.toPx(),size.height*.012f,caseWidth.dp.toPx()*.005f)
        val p = Offset(-edge,-edge)
        val rect = Size(size.width+edge*2,size.height+edge*2)
        drawRoundRect(Color(0xFF0B0A10),p,rect,CornerRadius(edge))
        drawRoundRect(Color(0xFF696179),p,rect,CornerRadius(edge),style=Stroke(.7.dp.toPx()))
        return@drawBehind
    }
    val u = caseWidth.dp.toPx()/100f
    val origin = Offset(-3f*u,-3f*u)
    val bounds = Size(size.width+6*u,size.height+10*u)
    val corners = CornerRadius(3*u)
    drawRoundRect(Color(0xFF0A0910),origin,bounds,corners)
    drawRoundRect(Color(0xFF70647E),origin,bounds,corners,style=Stroke(.38f*u))
    drawRect(Color(0xFF262330),Offset(-.5f*u,-.5f*u),Size(size.width+u,size.height+u),style=Stroke(.55f*u))
    inscription("NEXORA", Offset(size.width/2,size.height+3.8f*u),3.4f*u,0xFFEFEAF6.toInt(),.17f)
}

@Composable
internal fun PhysicalConsole(
    settings: TouchControlSettings, aspect: Float, shoulders: Boolean,
    display: @Composable () -> Unit, button: @Composable (SpKey) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black),contentAlignment=Alignment.Center) {
        val shell = consoleShell(maxWidth.value, maxHeight.value)
        val w = shell.width
        val h = shell.height
        val lid = shell.lid
        val deck = h-lid
        val viewport = fitDisplay(shell.displayWidth, shell.displayHeight, aspect, settings.gameScreenScalePercent)
        val slackX = ((shell.displayWidth-viewport.width)/2).coerceAtLeast(0f)
        val slackY = ((shell.displayHeight-viewport.height)/2).coerceAtLeast(0f)
        Box(Modifier.size(w.dp,h.dp)) {
            val wide = shell.horizontal
            val rail = shell.rail
            val finish = ShellFinish.from(settings.shellColorArgb)
            if (wide) {
                MicroBody(Modifier.matchParentSize(),finish,shoulders)
            } else {
                CaseMould(Modifier.matchParentSize(),finish)
                Image(painterResource(R.drawable.nexora_cat_mascot), null,
                    Modifier.offset((w*.423f).dp,(deck + lid*.13f-w*.077f).dp).size((w*.154f).dp),
                    colorFilter=ColorFilter.tint(Color(0xFF221B31)))
            }
            // Bezel follows the actual viewport and stays inside the lid on zoom or pan.
            Box(Modifier.offset(
                ((w-viewport.width)/2 + settings.gameScreenOffsetXDp.toFloat().coerceIn(-slackX,slackX)).dp,
                (shell.screenY-viewport.height/2 + settings.gameScreenOffsetYDp.toFloat().coerceIn(-slackY,slackY)).dp
            ).size(viewport.width.dp,viewport.height.dp).lcdFrame(w,wide).background(Color.Black),
                contentAlignment=Alignment.Center) { display() }

            // Input layer. Retain the existing touch handlers and independent offsets.
            CompositionLocalProvider(LocalPhysicalKeys provides true) {
                val pad = minOf(settings.dpadSizeDp, (if (wide) minOf(rail*.74f,h*.39f)
                    else minOf(w*.346f,lid*.44f)).roundToInt())
                val limit = (if (wide) minOf(rail*.328f,h*.15f) else minOf(w*.153f,lid*.22f)).roundToInt()
                val a = minOf(settings.aSizeDp,limit)
                val b = minOf(settings.bSizeDp,limit)
                fun inset(v: Float, span: Float, d: Int): Float {
                    val margin = minOf(span/2,d*.64f)
                    return v.coerceIn(margin,span-margin)
                }
                val cx = inset((if(wide) rail*.49f else w*.261f)+settings.dpadOffsetXDp,w,pad)
                val cy = inset((if(wide) h*.518f else deck+lid*.484f)+settings.dpadOffsetYDp,h,pad)
                val ax = inset((if(wide) w-rail*.27f else w*.85f)+settings.aOffsetXDp,w,a)
                val ay = inset((if(wide) h*.46f else deck+lid*.425f)+settings.aOffsetYDp,h,a)
                val bx = inset((if(wide) w-rail*.695f else w*.657f)+settings.bOffsetXDp,w,b)
                val by = inset((if(wide) h*.563f else deck+lid*.543f)+settings.bOffsetYDp,h,b)
                Canvas(Modifier.matchParentSize()) {
                    val c = Offset(cx.dp.toPx(),cy.dp.toPx())
                    val r = pad.dp.toPx()*.595f
                    drawCircle(Color(0xFF625572),r,c+Offset(0f,1.dp.toPx()))
                    drawCircle(Brush.verticalGradient(listOf(Color(0xFF191522),Color(0xFF372E46)),c.y-r,c.y+r),r,c)
                    val p = Offset(ax.dp.toPx(),ay.dp.toPx())
                    val q = Offset(bx.dp.toPx(),by.dp.toPx())
                    val mid = (p+q)*.5f
                    val half = maxOf(a,b).dp.toPx()*.632f
                    val len = (p-q).getDistance()
                    if (len < size.width*.43f) {
                        rotate(atan2(p.y-q.y,p.x-q.x)*180f/PI.toFloat(),mid) {
                            val start = mid-Offset(len/2+half,half)
                            val bounds = Size(len+2*half,2*half)
                            drawRoundRect(Color(0xFF625572),start+Offset(0f,1.dp.toPx()),bounds,CornerRadius(half))
                            drawRoundRect(Color(0xFF1B1726),start,bounds,CornerRadius(half))
                        }
                    }
                }
                @Composable fun place(key: SpKey,x: Float,y: Float) {
                    val shoulder = key.cell == 11 || key.cell == 13
                    val width = if (shoulder) key.dp * (198f/76f) else key.dp.toFloat()
                    val left = (x-width/2).coerceIn(0f,(w-width).coerceAtLeast(0f))
                    val top = (y-key.dp/2).coerceIn(0f,(h-key.dp).coerceAtLeast(0f))
                    Box(Modifier.offset(left.dp,top.dp)
                        .size(width.dp,key.dp.dp).semantics { contentDescription = key.name }) {
                        if (key.cell == 5) Canvas(Modifier.matchParentSize()) {
                            val unit = (if (wide) minOf(h,rail*2f) else w).dp.toPx()
                            inscription(key.name,Offset(size.width/2,-unit*.016f),
                                unit*.026f,if(wide && finish == ShellFinish.SILVER) 0xFF211F29.toInt() else 0xFFF5F3FA.toInt())
                        }
                        button(key)
                    }
                }
                place(SpKey("D-pad",0,0,pad),cx,cy)
                place(SpKey("A",7,1,a),ax,ay)
                place(SpKey("B",9,2,b),bx,by)
                if (shoulders) {
                    val cap = (if(wide) minOf(rail*.30f,h*.135f) else minOf(w*.104f,h*.052f)).roundToInt()
                    @Composable fun shoulderKey(name: String, cell: Int, mask: Int, dp: Int, dx: Int, dy: Int) {
                        val key = SpKey(name,cell,mask,minOf(dp,cap))
                        val x = if (wide) rail*.49f else w*.16f
                        val socketW = if (wide) rail*.80f else w*.294f
                        val socketH = if (wide) h*.177f else h*.061f
                        place(key, (if(cell==11) x else w-x) + socketShift(dx,socketW,key.dp*(198f/76f)),
                            (if(wide) h*.14f else h*.5f) + socketShift(dy,socketH,key.dp.toFloat()))
                    }
                    shoulderKey("L",11,512,settings.lSizeDp,settings.lOffsetXDp,settings.lOffsetYDp)
                    shoulderKey("R",13,256,settings.rSizeDp,settings.rOffsetXDp,settings.rOffsetYDp)
                }
                val keyLimit = (if(wide) minOf(h*.123f,rail*.34f) else minOf(w*.157f,lid*.176f)).roundToInt()
                val y = shell.systemKeyY
                place(SpKey("MENU",5,0,minOf(settings.menuSizeDp,keyLimit)),shell.menuX+settings.menuOffsetXDp,y+settings.menuOffsetYDp)
                place(SpKey("SELECT",5,4,minOf(settings.selectSizeDp,keyLimit)),shell.selectX+settings.selectOffsetXDp,y+settings.selectOffsetYDp)
                place(SpKey("START",5,8,minOf(settings.startSizeDp,keyLimit)),shell.startX+settings.startOffsetXDp,y+settings.startOffsetYDp)
            }
        }
    }
}

@Composable
internal fun PhysicalKey(cell: Int, modifier: Modifier) {
    Canvas(modifier) {
        val w=size.width
        val h=size.height
        val pressed=cell!=0 && (cell<5 || cell%2==0)
        val face=Brush.verticalGradient(listOf(Color(0xFF50515A),Color(0xFF35363F),Color(0xFF23242D)))
        val shadow=Color(0xFF0F0F17)
        val light=Color(0xFF636270)
        if (cell<5) {
            val shift = when(cell) {
                1 -> Offset(0f,-h*.017f)
                2 -> Offset(0f,h*.017f)
                3 -> Offset(-w*.017f,0f)
                4 -> Offset(w*.017f,0f)
                else -> Offset.Zero
            }
            val path=Path().apply {
                val a=.325f*w
                val b=.675f*w
                val end=.96f*w
                val edge=.04f*w
                moveTo(a,edge); lineTo(b,edge); lineTo(b,a); lineTo(end,a)
                lineTo(end,b); lineTo(b,b); lineTo(b,end); lineTo(a,end)
                lineTo(a,b); lineTo(edge,b); lineTo(edge,a); lineTo(a,a); close()
            }
            translate(0f,h*.037f) { drawPath(path,shadow,style=Stroke(w*.045f,join=StrokeJoin.Round)); drawPath(path,shadow) }
            translate(shift.x,shift.y) {
                drawPath(path,light,style=Stroke(w*.046f,join=StrokeJoin.Round))
                drawPath(path,face,style=Stroke(w*.035f,join=StrokeJoin.Round))
                drawPath(path,face)
                drawCircle(Color(0xFF292932),w*.106f)
                for (i in 0..3) rotate(i*90f) {
                    val arrow = Path().apply {
                        moveTo(w*.5f,h*.09f); lineTo(w*.57f,h*.19f); lineTo(w*.43f,h*.19f); close()
                    }
                    drawPath(arrow,Color(0xFF8F8A9D))
                }
            }
        } else if (cell>=11) {
            val r=CornerRadius(h*.26f)
            drawRoundRect(shadow,cornerRadius=r)
            val y=if(pressed) .1f*h else .025f*h
            drawRoundRect(face,Offset(0f,y),Size(w,h*.85f),r)
            drawRoundRect(light,Offset(0f,y),Size(w,h*.85f),r,style=Stroke(.7.dp.toPx()))
            inscription(if(cell<13)"L" else "R",Offset(w/2,y+h*.42f),h*.45f,0xFFE0DBEB.toInt())
        } else {
            val small=cell<=6
            val radius = if(small) w*.313f else w*.458f
            if(small) {
                drawCircle(Color(0xFF655574),w*.405f,center+Offset(0f,h*.025f))
                drawCircle(Color(0xFF16131F),w*.405f)
            }
            drawCircle(shadow,radius,center+Offset(0f,h*.042f))
            val p=center+Offset(0f,if(pressed) h*.024f else -h*.032f)
            drawCircle(face,radius,p)
            drawCircle(light,radius,p,style=Stroke(.8.dp.toPx()))
            if(!small) {
                val label=if(cell<9)"A" else "B"
                inscription(label,p+Offset(0f,h*.023f),h*.44f,0xFF101017.toInt())
                inscription(label,p,h*.44f,0xFFC1BACC.toInt())
            }
        }
    }
}
