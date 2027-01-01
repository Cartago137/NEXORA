using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Linq;
using System.Windows.Forms;
using System.Diagnostics;
using System.Threading;

partial class Desktop : Form {
    List<Game> games=new List<Game>();
    Game current;
    Keys[] keys={Keys.X,Keys.Z,Keys.Back,Keys.Enter,Keys.Right,Keys.Left,Keys.Up,Keys.Down,Keys.S,Keys.A};
    string[] labels={"A","B","Select","Start","Direita","Esquerda","Cima","Baixo","R","L"};
    string[] tabs={"Biblioteca","Favoritos","Histórico","Controles"};
    int tab,scroll,speed,slot=1,binding=-1,selected;
    double[] rates={1,1.5,2,3};
    bool paused,full,muted,lastPadMenu;
    Rectangle savedBounds;
    FormWindowState savedState;
    string search="",notice="";
    DateTime until;
    Stopwatch clock=Stopwatch.StartNew();
    double next,libPoll;
    uint previousButtons;
    Bitmap cat;
    bool testing;
    static string root=AppDomain.CurrentDomain.BaseDirectory;
    [STAThread] static int Main(string[] args) {
        Directory.SetCurrentDirectory(root);
        bool test=args.Contains("--test");
        try {
            Engine.SetProcessDPIAware();
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.SetUnhandledExceptionMode(UnhandledExceptionMode.ThrowException);
            bool first;
            using(var guard=new Mutex(true,@"Local\NexoraDesktop01",out first)) {
                if(!first) {MessageBox.Show("O NEXORA já está aberto.");return 1;}
                using(var app=new Desktop(test)) {
                    if(test) app.Test();
                    else {
                        Engine.timeBeginPeriod(1);
                        Engine.soundInit();
                        try {
                            app.Show();
                            if(args.Length>0) app.Add(args);
                            while(!app.IsDisposed) {
                                Application.DoEvents();
                                if(!app.IsDisposed) app.TickFrame();
                                Thread.Sleep(1);
                            }
                        } finally {
                            Engine.Close(); Engine.soundStop(); Engine.timeEndPeriod(1);
                        }
                    }
                }
            }
            return 0;
        } catch(Exception e) {
            if(test) File.WriteAllText("test.log",e.ToString());
            else MessageBox.Show(e.Message+"\nVerifique se extraiu o ZIP inteiro em uma pasta gravável.","NEXORA");
            return 1;
        }
    }
    Desktop(bool test) {
        testing=test;
        Text="NEXORA   /   Desktop";
        Icon=Icon.ExtractAssociatedIcon(Application.ExecutablePath);
        using(var stream=typeof(Desktop).Assembly.GetManifestResourceStream("cat"))
        using(var logo=new Bitmap(stream)) cat=new Bitmap(logo);
        ClientSize=new Size(1080,670);
        MinimumSize=new Size(820,550);
        StartPosition=FormStartPosition.CenterScreen;
        DoubleBuffered=true;
        ResizeRedraw=true;
        BackColor=Color.FromArgb(18,17,26);
        AllowDrop=true;
        DragEnter+=(s,e)=>{if(current==null && e.Data.GetDataPresent(DataFormats.FileDrop)) e.Effect=DragDropEffects.Copy;};
        DragDrop+=(s,e)=>Add((string[])e.Data.GetData(DataFormats.FileDrop));
        Deactivate+=(s,e)=>{if(current!=null) Pause(true);};
        Directory.CreateDirectory("Dados");
        foreach(string sub in Directory.GetDirectories("Dados")) {
            try {games.Add(Game.Read(sub));} catch(Exception) {Notify("Um item não pôde ser aberto. Confira a pasta Dados.");}
        }
        if(File.Exists("teclas.txt")) {
            var lines=File.ReadAllLines("teclas.txt");
            if(lines.Length==10) for(int i=0;i<10;i++) {
                Keys k;
                if(Enum.TryParse(lines[i],out k)) keys[i]=k;
            }
        }
    }
    void Test() {
        Show();
        Application.DoEvents();
        var rom=new byte[32768];
        byte[] header={0x18,0xfe,0,0,0xce,0xed,0x66,0x66};
        Array.Copy(header,0,rom,256,8);
        File.WriteAllBytes("Teste ação.gb",rom);
        File.WriteAllBytes("outro.gb",rom);
        Add(new[]{"Teste ação.gb","outro.gb"});
        if(games.Count!=1) throw new Exception("duplicate");
        using(var b=new Bitmap(Width,Height)) {DrawToBitmap(b,ClientRectangle); b.Save("preview.png",ImageFormat.Png);}
        Engine.soundInit();
        Play(games[0]);
        if(current==null || Engine.image.Width!=160) throw new Exception("video");
        for(int i=0;i<25;i++) Engine.Frame(0,true,true);
        for(int i=1;i<=5;i++) if(!Engine.State(current.Slot(i),true)||!Engine.State(current.Slot(i),false)) throw new Exception("state");
        Pause(true); Refresh(); LeaveGame();
        Engine.soundStop();
        if(!File.Exists(games[0].Marker("last.png"))) throw new Exception("thumbnail");
        File.WriteAllText("test.log","Windows UI, duplicate detection, UTF-8, video, 5 states and snapshot OK");
        Close();
    }
    void Notify(string text) {notice=text;until=DateTime.Now.AddSeconds(3);Invalidate();}
    void Safe(Action action) {
        try {action();}
        catch(Exception ex) {if(testing) throw;MessageBox.Show(this,ex.Message,"NEXORA");}
    }
    void SelectTab(int index) {tab=index;search="";binding=-1;scroll=selected=0;Invalidate();}
    List<Game> VisibleGames() {
        var list=games.Where(x=>x.Title.IndexOf(search,StringComparison.CurrentCultureIgnoreCase)>=0);
        if(tab==1) list=list.Where(x=>x.Star);
        if(tab==2) return list.Where(x=>x.Played!=DateTime.MinValue).OrderByDescending(x=>x.Played).ToList();
        return list.OrderBy(x=>x.Title).ToList();
    }
    void Add(string[] paths) {
        if(current!=null) return;
        int count=0,failed=0;
        Cursor=Cursors.WaitCursor;
        try {
            foreach(var path in paths) {
                var files=Directory.Exists(path)?Directory.GetFiles(path).Where(Game.Supported).ToArray():new[]{path};
                foreach(string file in files) {
                    try {
                        var g=Game.Import(file);
                        var old=games.FirstOrDefault(x=>x.Folder==g.Folder);
                        if(old!=null) {old.RefreshArt();if(g.Art!=null)g.Art.Dispose();continue;}
                        games.Add(g);count++;
                    } catch(Exception) {if(testing) throw;failed++;}
                }
            }
        } finally { Cursor=Cursors.Default; }
        SelectTab(0);
        Notify(count+" novo(s) jogo(s)"+(failed==0?"":"   •   "+failed+" arquivo(s) inválido(s)"));
    }
    void Import() {
        using(var d=new OpenFileDialog{Filter="Jogos de Game Boy|*.gba;*.gbc;*.gb",Multiselect=true,RestoreDirectory=true})
            if(d.ShowDialog(this)==DialogResult.OK) Add(d.FileNames);
    }
    void Options(Game game,Point p) {
        var menu=new ContextMenuStrip();
        menu.Items.Add("Jogar",null,(s,e)=>Safe(()=>Play(game)));
        menu.Items.Add(game.Star?"Remover dos favoritos":"Adicionar aos favoritos",null,(s,e)=>Safe(()=>Star(game)));
        menu.Items.Add("Escolher capa…",null,(s,e)=>Safe(()=>{
            using(var d=new OpenFileDialog{Filter="Capa|*.png;*.jpg;*.jpeg",RestoreDirectory=true})
                if(d.ShowDialog(this)==DialogResult.OK) {game.SetCover(d.FileName);Invalidate();}
        }));
        menu.Items.Add("Importar progresso (.sav)…",null,(s,e)=>Safe(()=>{
            using(var d=new OpenFileDialog{Filter="Progresso do cartucho|*.sav",RestoreDirectory=true}) {
                if(d.ShowDialog(this)!=DialogResult.OK) return;
                long n=new FileInfo(d.FileName).Length;
                if(n<1||n>1048576) throw new InvalidDataException("Tamanho de save inválido.");
                if(File.Exists(game.Save) && new FileInfo(game.Save).Length>0) {
                    if(MessageBox.Show(this,"Substituir o progresso? Uma cópia do anterior ficará na pasta do jogo.","NEXORA",MessageBoxButtons.YesNo)!=DialogResult.Yes) return;
                    File.Copy(game.Save,game.Save+"."+DateTime.Now.Ticks+".bak");
                }
                File.Copy(d.FileName,game.Save,true);Notify("Progresso importado");
            }
        }));
        menu.Items.Add("Exportar progresso (.sav)…",null,(s,e)=>Safe(()=>{
            if(!File.Exists(game.Save)||new FileInfo(game.Save).Length==0) {Notify("Salve dentro do jogo primeiro.");return;}
            using(var d=new SaveFileDialog{FileName=game.Title+".sav",Filter="Progresso|*.sav",RestoreDirectory=true})
                if(d.ShowDialog(this)==DialogResult.OK) File.Copy(game.Save,d.FileName,true);
        }));
        menu.Items.Add("Abrir pasta do jogo",null,(s,e)=>Process.Start("explorer.exe",Path.GetFullPath(game.Folder)));
        menu.Closed+=(s,e)=>BeginInvoke(new Action(menu.Dispose));
        menu.Show(this,p);
    }
    void Star(Game g) {
        if(g.Star) File.Delete(g.Marker("star")); else File.WriteAllText(g.Marker("star"),"1");
        g.Star=!g.Star;Invalidate();
    }
    void Play(Game g) {
        if(!Engine.Open(g)) {Notify("Não foi possível abrir a ROM ou o save.");return;}
        current=g;paused=false;speed=0;slot=1;next=clock.Elapsed.TotalSeconds;
        g.Played=DateTime.Now;File.WriteAllText(g.Marker("played"),"1");
        Text="NEXORA   /   "+g.Title;notice="";Invalidate();
    }
    void Pause(bool value) {paused=value;next=clock.Elapsed.TotalSeconds;Invalidate();}
    void Full() {
        if(!full) {
            savedState=WindowState;WindowState=FormWindowState.Normal;savedBounds=Bounds;
            var target=Screen.FromControl(this).Bounds;
            FormBorderStyle=FormBorderStyle.None;Bounds=target;
        } else {
            FormBorderStyle=FormBorderStyle.Sizable;Bounds=savedBounds;WindowState=savedState;
        }
        full=!full;
    }
    void LeaveGame() {
        if(current==null)return;
        var g=current;
        try {
            Engine.image.Save(g.Marker("last.png"),ImageFormat.Png);g.RefreshArt();
        } finally {
            Engine.Close();current=null;paused=false;
            if(full)Full();
            Text="NEXORA   /   Desktop";notice="";Invalidate();
        }
    }
    protected override void OnFormClosing(FormClosingEventArgs e) {
        if(current!=null) Safe(LeaveGame);
        base.OnFormClosing(e);
    }
    void State(bool writing) {
        string file=current.Slot(slot);
        if(!writing && !File.Exists(file)) {Notify("Espaço vazio");return;}
        if(writing && File.Exists(file)) {
            Pause(true);
            if(MessageBox.Show(this,"Substituir o estado "+slot+"?","NEXORA",MessageBoxButtons.YesNo)!=DialogResult.Yes)return;
        }
        if(Engine.State(file,writing)) {Pause(false);Notify((writing?"Salvo":"Restaurado")+"   •   Espaço "+slot);}
        else Notify("Falha ao acessar o estado");
    }
    void Cycle() {speed=(speed+1)%rates.Length;Invalidate();}
    void TickFrame() {
        double now=clock.Elapsed.TotalSeconds;
        if(notice!=""&&DateTime.Now>until) {notice="";Invalidate();}
        if(!Focused || Form.ActiveForm!=this) return;
        if(current==null) {
            if(now<libPoll)return;
            libPoll=now+0.03;
            bool unused;uint pad=Engine.Controller(out unused);
            uint edge=pad&~previousButtons;previousButtons=pad;
            if(edge!=0 && tab!=3) {
                if((edge&16)!=0) MoveSelection(1);
                if((edge&32)!=0) MoveSelection(-1);
                if((edge&64)!=0) MoveSelection(-Columns);
                if((edge&128)!=0) MoveSelection(Columns);
                if((edge&1)!=0) Safe(PlaySelected);
            }
            return;
        }
        if(now<next)return;
        bool menu;uint input=Engine.Controller(out menu);
        if(menu&&!lastPadMenu)Pause(!paused);
        lastPadMenu=menu;
        if(paused) {next=now+0.02;return;}
        for(int i=0;i<keys.Length;i++) if(Engine.Down(keys[i])) input|=1u<<i;
        if(now-next>0.09) next=now;
        double step=1/(59.7275*rates[speed]);
        do {
            next+=step;
            Engine.Frame(input,speed==0&&!muted,next>now);
        } while(next<=now);
        Invalidate();
    }
    void PlaySelected() {
        var list=VisibleGames();
        if(selected<list.Count)Play(list[selected]);
    }
    void MoveSelection(int delta) {
        selected=Math.Max(0,Math.Min(VisibleGames().Count-1,selected+delta));
        int y=selected/Columns*CardHeight;
        scroll=Math.Max(0,Math.Min(y,Math.Max(scroll,y+CardHeight-ClientSize.Height+162)));
        Invalidate();
    }
    protected override bool ProcessCmdKey(ref Message m,Keys data) {
        Keys k=data&Keys.KeyCode;
        if(data==(Keys.Alt|Keys.F4))return base.ProcessCmdKey(ref m,data);
        if((m.LParam.ToInt64()&(1L<<30))!=0 && (current!=null||tab==3))return true;
        if(current!=null) {
            if(k==Keys.Escape)Pause(!paused);
            if(k==Keys.F11)Full();
            if(k==Keys.F5)Safe(()=>State(true));
            if(k==Keys.F8)Safe(()=>State(false));
            if(k==Keys.F2)Cycle();
            if(k==Keys.F3)muted=!muted;
            if(k>=Keys.D1&&k<=Keys.D5)slot=(int)k-(int)Keys.D0;
            if(paused&&k==Keys.H)Safe(LeaveGame);
            Invalidate();return true;
        }
        if(tab==3) {
            if(k==Keys.Escape)SelectTab(0);
            else if(binding>=0) {
                if((k>=Keys.F1&&k<=Keys.F12)||(k>=Keys.D1&&k<=Keys.D5)||k==Keys.Menu||k==Keys.ControlKey||k==Keys.ShiftKey)
                    Notify("Tecla reservada. Escolha outra.");
                else {
                    int other=Array.IndexOf(keys,k);
                    if(other>=0)keys[other]=keys[binding];
                    keys[binding]=k;binding=-1;
                    Safe(()=>File.WriteAllLines("teclas.txt",keys.Select(x=>x.ToString())));
                    Invalidate();
                }
            }
            return true;
        }
        if(k==Keys.Enter){Safe(PlaySelected);return true;}
        if(k==Keys.Left||k==Keys.Right||k==Keys.Up||k==Keys.Down) {
            MoveSelection(k==Keys.Left?-1:k==Keys.Right?1:k==Keys.Up?-Columns:Columns);return true;
        }
        if(k==Keys.Escape){SelectTab(tab);return true;}
        return base.ProcessCmdKey(ref m,data);
    }
    protected override void OnKeyPress(KeyPressEventArgs e) {
        if(tab==3||current!=null)return;
        if(e.KeyChar=='\b'&&search.Length>0)search=search.Substring(0,search.Length-1);
        if(!char.IsControl(e.KeyChar)&&search.Length<64)search+=e.KeyChar;
        scroll=selected=0;Invalidate();
    }
}
