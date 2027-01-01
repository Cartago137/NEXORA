using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Runtime.InteropServices;
using System.Text;
using System.Windows.Forms;
using System.Linq;
using System.Security.Cryptography;
using System.Collections.Generic;

static class Engine {
    const string Dll = "NexoraCore.dll";
    [DllImport(Dll)] static extern byte nxOpen(byte[] rom, byte[] save);
    [DllImport(Dll)] public static extern void nxClose();
    [DllImport(Dll)] static extern int nxWidth();
    [DllImport(Dll)] static extern int nxHeight();
    [DllImport(Dll)] static extern IntPtr nxFrame(uint keys);
    [DllImport(Dll)] static extern byte nxState(byte[] path, int writing);
    [DllImport(Dll)] static extern void soundFrame(int play);
    [DllImport(Dll)] public static extern void soundInit();
    [DllImport(Dll)] public static extern void soundStop();
    [DllImport("winmm.dll")] public static extern int timeBeginPeriod(uint t);
    [DllImport("winmm.dll")] public static extern int timeEndPeriod(uint t);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] static extern short GetAsyncKeyState(int code);
    [DllImport("xinput1_4.dll")] static extern int XInputGetState(int index, out Pad state);
    [StructLayout(LayoutKind.Sequential)] struct Pad {
        public uint number;
        public ushort buttons;
        public byte lt,rt;
        public short x,y,rx,ry;
    }
    public static bool Down(Keys key) { return GetAsyncKeyState((int)key)<0; }
    public static uint Controller(out bool menu) {
        Pad pad;
        menu=false;
        if(XInputGetState(0,out pad)!=0) return 0;
        int b=pad.buttons;
        menu=(b&0x40)!=0;
        uint k=0;
        for(int i=0;i<10;i++) if((b&buttons[i])!=0) k|=1u<<i;
        if(pad.x>14000) k|=16;
        if(pad.x< -14000) k|=32;
        if(pad.y>14000) k|=64;
        if(pad.y< -14000) k|=128;
        return k;
    }
    static int[] buttons={0x1000,0x2000,32,16,8,4,1,2,512,256};
    static byte[] Utf(string s) { return Encoding.UTF8.GetBytes(s+"\0"); }
    public static Bitmap image;
    static int[] row=new int[256];
    public static bool Open(Game game) {
        if(nxOpen(Utf(game.Rom),Utf(game.Save))==0) return false;
        image=new Bitmap(nxWidth(),nxHeight(),PixelFormat.Format32bppRgb);
        return true;
    }
    public static void Close() {
        nxClose();
        if(image!=null) image.Dispose();
        image=null;
    }
    public static void Frame(uint keys,bool audible,bool display) {
        var source=nxFrame(keys);
        soundFrame(audible ? 1 : 0);
        if(!display) return;
        var r=new Rectangle(0,0,image.Width,image.Height);
        var bits=image.LockBits(r,ImageLockMode.WriteOnly,PixelFormat.Format32bppRgb);
        try {
            for(int y=0;y<r.Height;y++) {
                Marshal.Copy(IntPtr.Add(source,1024*y),row,0,r.Width);
                for(int x=0;x<r.Width;x++) {
                    int c=row[x];
                    row[x]=((c&255)<<16)|(c&65280)|((c>>16)&255);
                }
                Marshal.Copy(row,0,IntPtr.Add(bits.Scan0,y*bits.Stride),r.Width);
            }
        } finally { image.UnlockBits(bits); }
    }
    public static bool State(string path,bool writing) {
        if(!writing) return nxState(Utf(path),0)!=0;
        string tmp=path+".tmp";
        if(nxState(Utf(tmp),1)==0) return false;
        if(File.Exists(path)) File.Replace(tmp,path,null); else File.Move(tmp,path);
        return true;
    }
}

class Game {
    public string Folder,Title,Platform;
    public string Rom {get{return Path.Combine(Folder,"game."+Platform.ToLowerInvariant());}}
    public string Save {get{return Path.Combine(Folder,"battery.sav");}}
    public string Cover {get{return Path.Combine(Folder,"cover.png");}}
    public string Slot(int i) {return Path.Combine(Folder,"slot-"+i+".state");}
    public bool Star;
    public DateTime Played;
    public Bitmap Art;
    public string Marker(string name) {return Path.Combine(Folder,name);}
    public void RefreshArt() {
        if(Art!=null) Art.Dispose();
        Art=null;
        foreach(string p in new[]{Cover,Marker("last.png")}) {
            if(!File.Exists(p)) continue;
            try {using(var img=Image.FromFile(p)) Art=new Bitmap(img); break;} catch(ArgumentException) {}
        }
    }
    public void SetCover(string file) {
        using(var img=Image.FromFile(file)) {
            double scale=Math.Min(1,640.0/Math.Max(img.Width,img.Height));
            using(var thumb=new Bitmap(img,Math.Max(1,(int)(img.Width*scale)),Math.Max(1,(int)(img.Height*scale))))
                thumb.Save(Cover,ImageFormat.Png);
        }
        RefreshArt();
    }
    public static bool Supported(string p) {
        return new[]{".gb",".gbc",".gba"}.Contains(Path.GetExtension(p).ToLowerInvariant());
    }
    public static Game Import(string p) {
        var fi=new FileInfo(p);
        if(!Supported(p)||fi.Length<512||fi.Length>33554432) throw new InvalidDataException("Use uma ROM .gb, .gbc ou .gba descompactada de até 32 MB.");
        string id;
        using(var sha=SHA256.Create()) using(var f=File.OpenRead(p)) id=BitConverter.ToString(sha.ComputeHash(f)).Replace("-","").ToLowerInvariant();
        string folder=Path.Combine("Dados",id);
        Directory.CreateDirectory(folder);
        var g=new Game{Folder=folder,Title=Path.GetFileNameWithoutExtension(p),Platform=fi.Extension.Substring(1).ToUpperInvariant()};
        if(!File.Exists(g.Marker("title.txt"))) {
            File.Copy(p,g.Rom,true);
            File.WriteAllText(g.Marker("title.txt"),g.Title);
        }
        g=Read(folder);
        if(!File.Exists(g.Cover)) {
            foreach(string suffix in new[]{".png",".jpg",".jpeg"}) {
                string cover=Path.ChangeExtension(p,suffix);
                if(File.Exists(cover)) { g.SetCover(cover);break; }
            }
        }
        return g;
    }
    public static Game Read(string folder) {
        var g=new Game{Folder=folder};
        var file=Directory.GetFiles(folder,"game.*").First(Supported);
        g.Platform=Path.GetExtension(file).Substring(1).ToUpperInvariant();
        g.Title=File.ReadAllText(g.Marker("title.txt"));
        g.Star=File.Exists(g.Marker("star"));
        g.Played=File.Exists(g.Marker("played"))?File.GetLastWriteTime(g.Marker("played")):DateTime.MinValue;
        g.RefreshArt();
        return g;
    }
}
