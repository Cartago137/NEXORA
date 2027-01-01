using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Text;
using System.IO;
using System.Linq;
using System.Windows.Forms;

partial class Desktop {
    class Hit {public Rectangle r;public Action click,right;}
    List<Hit> targets=new List<Hit>();
    Point mouse=new Point(-1,-1);
    int W {get{return ClientSize.Width;}}
    int H {get{return ClientSize.Height;}}
    int Columns {get{return Math.Max(2,(W-258)/184);}}
    int CardHeight {get{return Math.Min(254,(W-258)/Columns+44);}}
    int maxScroll;
    Graphics canvas;
    const int bg=0x12111a,side=0x1a1925,card=0x242333,light=0xf6f4ff,dim=0xaba9c2,accent=0xb69aff,active=0x3b3159;
    static Color C(int color){return Color.FromArgb(255,(color>>16)&255,(color>>8)&255,color&255);}
    Rectangle Box(int x,int y,int w,int h,int color,int r=12) {
        var rect=new Rectangle(x,y,w,h);
        using(var b=new SolidBrush(C(color))) {
            if(r==0)canvas.FillRectangle(b,rect);
            else using(var p=new GraphicsPath()) {
                int d=r*2;
                p.AddArc(x,y,d,d,180,90);p.AddArc(x+w-d,y,d,d,270,90);
                p.AddArc(x+w-d,y+h-d,d,d,0,90);p.AddArc(x,y+h-d,d,d,90,90);
                p.CloseFigure();canvas.FillPath(b,p);
            }
        }
        return rect;
    }
    void Label(string text,int x,int y,int w,int h,int size,int color,bool bold=false,bool center=false) {
        using(var f=new Font("Segoe UI",size,bold?FontStyle.Bold:FontStyle.Regular,GraphicsUnit.Pixel))
        using(var b=new SolidBrush(C(color)))
        using(var fmt=new StringFormat{LineAlignment=StringAlignment.Center,Alignment=center?StringAlignment.Center:StringAlignment.Near,Trimming=StringTrimming.EllipsisCharacter,FormatFlags=StringFormatFlags.NoWrap})
            canvas.DrawString(text,f,b,new RectangleF(x,y,w,h),fmt);
    }
    void Link(Rectangle r,Action click,Action right=null) {targets.Add(new Hit{r=r,click=click,right=right});}
    void ButtonAt(string text,int x,int y,int w,int h,Action action,bool main=false) {
        bool hover=new Rectangle(x,y,w,h).Contains(mouse);
        Link(Box(x,y,w,h,main?(hover?0xd4c4ff:accent):(hover?active:card),10),action);
        Label(text,x,y,w,h,14,main?bg:light,true,true);
    }
    void Fit(Image img,Rectangle r,bool pixel) {
        double scale=Math.Min((double)r.Width/img.Width,(double)r.Height/img.Height);
        int w=(int)Math.Round(img.Width*scale),h=(int)Math.Round(img.Height*scale);
        var mode=canvas.InterpolationMode;
        canvas.InterpolationMode=pixel?InterpolationMode.NearestNeighbor:InterpolationMode.HighQualityBicubic;
        canvas.PixelOffsetMode=PixelOffsetMode.Half;
        canvas.DrawImage(img,new Rectangle(r.X+(r.Width-w)/2,r.Y+(r.Height-h)/2,w,h),0,0,img.Width,img.Height,GraphicsUnit.Pixel);
        canvas.InterpolationMode=mode;canvas.PixelOffsetMode=PixelOffsetMode.Default;
    }
    protected override void OnPaint(PaintEventArgs e) {
        targets.Clear();canvas=e.Graphics;
        canvas.SmoothingMode=SmoothingMode.AntiAlias;
        canvas.TextRenderingHint=TextRenderingHint.ClearTypeGridFit;
        canvas.Clear(C(bg));
        if(W<300||H<230)return;
        if(current==null) Library(); else Player();
        if(notice!="") {
            int w=Math.Min(490,W-40);
            Box((W-w)/2,H-72,w,44,active);
            Label(notice,(W-w)/2,H-72,w,44,14,light,true,true);
        }
    }
    void Library() {
        Box(0,0,202,H,side,0);
        Fit(cat,new Rectangle(17,24,52,52),false);
        Label("NEXORA",73,25,122,48,22,light,true);
        Label("COLEÇÃO",24,105,150,20,11,dim,true);
        for(int i=0;i<4;i++) {
            int n=i,y=140+54*i;
            var area=new Rectangle(14,y,174,46);
            if(tab==i||area.Contains(mouse))Box(14,y,174,46,tab==i?active:card);
            Label(new[]{"▦","★","◷","⚙"}[i],21,y,35,46,20,tab==i?accent:dim,false,true);
            Label(tabs[i],60,y,124,46,15,tab==i?light:dim,true);
            Link(area,()=>SelectTab(n));
        }
        Label("DESKTOP    /    0.1.0",24,H-57,168,28,12,dim,true);
        Label(tabs[tab],230,20,W-442,52,30,light,true);
        if(tab==3){ ControlsPage();return; }
        ButtonAt("+   Importar jogos",W-202,25,172,44,Import,true);
        Box(232,86,W-262,44,card);
        Label(search==""?"Digite para buscar na coleção…":search,246,86,W-460,44,15,search==""?dim:light);
        var list=VisibleGames();
        Label(list.Count+" jogo(s)",W-164,86,132,44,14,accent,true,true);
        if(list.Count==0) {
            int mid=H/2;
            Fit(cat,new Rectangle((W+202)/2-52,mid-95,104,104),false);
            Label(games.Count==0?"Sua coleção começa aqui":"Nenhum jogo encontrado",204,mid+16,W-204,38,23,light,true,true);
            Label(games.Count==0?"Arraste uma pasta ou arquivos .gb, .gbc e .gba para esta janela.":"Pressione Esc para limpar a busca ou troque de aba.",204,mid+57,W-204,30,15,dim,false,true);
            if(games.Count==0)ButtonAt("Escolher arquivos",(W+202)/2-86,mid+102,172,42,Import,true);
            return;
        }
        int step=(W-246)/Columns;
        maxScroll=Math.Max(0,((list.Count+Columns-1)/Columns)*CardHeight-(H-184));
        scroll=Math.Max(0,Math.Min(scroll,maxScroll));
        canvas.SetClip(new Rectangle(210,144,W-210,H-184));
        for(int i=0;i<list.Count;i++) {
            int x=232+i%Columns*step,y=150+i/Columns*CardHeight-scroll,w=step-16,h=CardHeight-16;
            if(y+h<=144||y>=H-40)continue;
            Game g=list[i];
            Rectangle rect=new Rectangle(x,y,w,h);
            bool hover=rect.Contains(mouse);
            if(i==selected)Box(x-2,y-2,w+4,h+4,accent,15);
            Box(x,y,w,h,hover?active:card,14);
            Rectangle area=new Rectangle(x+10,y+10,w-20,h-76);
            if(g.Art!=null)Fit(g.Art,area,!File.Exists(g.Cover));
            else {
                int tone=g.Platform=="GBA"?0x54428c:g.Platform=="GBC"?0x206563:0x40527a;
                Box(area.X,area.Y,area.Width,area.Height,tone);
                int cx=x+w/2,cy=y+10+area.Height/2;
                Box(cx-40,cy-34,80,68,side,8);
                Box(cx-32,cy-26,64,36,tone,5);
                Label(g.Platform,cx-32,cy-26,64,36,19,light,true,true);
                for(int j=0;j<6;j++)Box(cx-19+j*7,cy+20,4,10,dim,1);
            }
            Label(g.Title,x+12,y+h-62,w-22,30,15,light,true);
            Label(g.Platform,x+12,y+h-34,w-56,24,12,accent,true);
            Link(Rectangle.Intersect(rect,new Rectangle(210,144,W-210,H-184)),()=>Play(g),()=>Options(g,mouse));
            Label(g.Star?"★":"☆",x+w-44,y+h-39,42,36,21,g.Star?0xffce79:dim,false,true);
            Link(Rectangle.Intersect(new Rectangle(x+w-44,y+h-39,42,36),new Rectangle(210,144,W-210,H-184)),()=>Star(g));
        }
        canvas.ResetClip();
        Label("Enter   Jogar      •      Botão direito   Capas e saves      •      Esc   Limpar busca",230,H-38,W-242,34,13,dim);
    }
    void ControlsPage() {
        Label("Clique numa tecla para trocar. As alterações ficam salvas neste PC.",230,77,W-250,36,15,dim);
        int step=(W-254)/2;
        for(int i=0;i<10;i++) {
            int n=i,x=230+i/5*step,y=132+i%5*52;
            Label(labels[i],x,y,step-130,38,16,light,true);
            ButtonAt(binding==i?"Pressione…":keys[i].ToString(),x+step-136,y,118,38,()=>{binding=n;Invalidate();},binding==i);
        }
        Label("Controle XInput    •    A / B, LB / RB, direcional ou analógico esquerdo",230,402,W-248,28,14,accent,true);
        Label("Esc   Pausa     F2   Velocidade     F3   Som     F11   Tela cheia",230,435,W-248,28,14,dim);
        Label("1–5   Espaço de estado     F5   Salvar     F8   Carregar",230,463,W-248,28,14,dim);
    }
    void Player() {
        canvas.Clear(Color.Black);
        if(!full) {
            Box(0,0,W,58,side,0);
            Label(current.Title,18,0,W-440,58,18,light,true);
            ButtonAt(rates[speed]+"×",W-400,10,70,38,Cycle);
            ButtonAt("Tela cheia",W-320,10,114,38,Full);
            ButtonAt(paused?"Continuar":"Pausar   Esc",W-196,10,174,38,()=>Pause(!paused),true);
            Label("Espaço "+slot+"  /  5       F5  Salvar       F8  Carregar       F2  Velocidade       F3  "+(speed>0?"Turbo sem áudio":muted?"Ativar som":"Silenciar"),16,H-38,W-32,38,13,dim,false,true);
        }
        if(Engine.image!=null)Fit(Engine.image,full?ClientRectangle:new Rectangle(0,58,W,H-96),true);
        if(!paused)return;
        using(var shade=new SolidBrush(Color.FromArgb(185,5,4,12)))canvas.FillRectangle(shade,ClientRectangle);
        targets.Clear();
        int x=(W-446)/2,y=(H-418)/2;
        Box(x,y,446,418,side,20);
        Label("Pausa",x+26,y+12,394,50,25,light,true);
        ButtonAt("Continuar   •   Esc",x+26,y+67,394,44,()=>Pause(false),true);
        ButtonAt("Velocidade   "+rates[speed]+"×",x+26,y+123,191,42,Cycle);
        ButtonAt(muted?"Ativar som":"Silenciar",x+229,y+123,191,42,()=>{muted=!muted;Invalidate();});
        Label(File.Exists(current.Slot(slot))?"Estado "+slot+"   •   "+File.GetLastWriteTime(current.Slot(slot)).ToString("dd/MM HH:mm"):"Estado "+slot+"   •   vazio",x+26,y+175,390,32,14,dim);
        for(int i=1;i<=5;i++){int n=i;ButtonAt(i.ToString(),x+26+(i-1)*80,y+214,74,38,()=>{slot=n;Invalidate();},slot==i);}
        ButtonAt("Salvar   F5",x+26,y+264,191,42,()=>State(true));
        ButtonAt("Carregar   F8",x+229,y+264,191,42,()=>State(false));
        ButtonAt("Voltar à biblioteca   •   H",x+26,y+338,394,48,LeaveGame);
    }
    Hit Find(Point pt){return targets.LastOrDefault(t=>t.r.Contains(pt));}
    protected override void OnMouseMove(MouseEventArgs e) {
        mouse=e.Location;
        Cursor=Find(mouse)!=null?Cursors.Hand:Cursors.Default;
        if(current==null||paused)Invalidate();
    }
    protected override void OnMouseDown(MouseEventArgs e) {
        mouse=e.Location;
        Hit hit=Find(mouse);
        if(hit==null)return;
        var act=e.Button==MouseButtons.Right?hit.right:hit.click;
        if(act!=null)Safe(act);
    }
    protected override void OnMouseWheel(MouseEventArgs e) {
        if(current!=null||tab==3)return;
        scroll=Math.Max(0,Math.Min(maxScroll,scroll-e.Delta));Invalidate();
    }
}
