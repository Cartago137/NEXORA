import SwiftUI
import AVFoundation

final class Session: NSObject, ObservableObject {
    @Published var picture: CGImage?
    @Published var paused = false
    @Published var error: String?
    @Published var speed = 1.0
    @Published var muted = false
    private(set) var running = false
    private var link: CADisplayLink?
    private var previous = 0.0
    private var debt = 0.0
    private var keys: UInt32 = 0
    private var audio = AVAudioEngine()
    private let node = AVAudioPlayerNode()
    private let format = AVAudioFormat(standardFormatWithSampleRate: 44100, channels: 2)!
    private var pcm = [Int16](repeating: 0, count: 4096)
    private var queued = 0
    private var epoch = 0
    private var directory = URL.documentsDirectory

    func start(_ game: Game) {
        guard !running else { return }
        directory = game.folder
        guard nxOpen(game.rom.path, directory.appending(path: "battery.sav").path) else {
            error = "Não foi possível abrir o jogo ou o arquivo de salvamento."
            paused = true
            return
        }
        running = true
        audio.attach(node)
        audio.connect(node, to: audio.mainMixerNode, format: format)
        let display = CADisplayLink(target: self, selector: #selector(tick(_:)))
        display.preferredFramesPerSecond = 60
        display.add(to: .main, forMode: .common)
        link = display
        resume()
    }

    func input(_ mask: UInt32, _ value: UInt32) {
        keys = (keys & ~mask) | (value & mask)
    }

    func pause() {
        paused = true
        keys = 0
        link?.isPaused = true
        epoch += 1
        queued = 0
        node.stop()
        audio.pause()
    }

    func resume() {
        guard running else { return }
        previous = 0
        debt = 0
        paused = false
        link?.isPaused = false
        if !muted && speed == 1 {
            do {
                try AVAudioSession.sharedInstance().setCategory(.ambient)
                try audio.start()
                node.play()
            } catch {
                muted = true
                self.error = "Áudio indisponível. Jogo em modo silencioso."
            }
        }
    }

    func close() {
        link?.invalidate()
        link = nil
        if running {
            pause()
            audio.stop()
            nxClose()
            running = false
        }
    }

    func slot(_ number: Int) -> URL { directory.appending(path: "slot-\(number).state") }
    func save(_ number: Int) {
        let file = slot(number)
        let tmp = directory.appending(path: "pending.state")
        guard nxState(tmp.path, true), rename(tmp.path, file.path) == 0 else {
            error = "Falha ao salvar no espaço \(number)."
            return
        }
        resume()
    }
    func restore(_ number: Int) {
        guard nxState(slot(number).path, false) else {
            error = "Não foi possível restaurar o estado."
            return
        }
        resume()
    }

    @objc private func tick(_ display: CADisplayLink) {
        guard !paused && running else { return }
        let now = display.timestamp
        debt += previous == 0 ? 1 : min(0.05, now - previous) * 59.7275 * speed
        previous = now
        var video: UnsafePointer<UInt32>?
        while debt >= 1 {
            video = nxFrame(keys)
            debt -= 1
            let count = Int(nxAudio(&pcm, 2048))
            if speed == 1 && !muted && count > 0 && queued < 5 { play(count) }
        }
        guard let video else { return }
        let width = Int(nxWidth()), height = Int(nxHeight())
        // Copy before the next frame. Keep the native 256-pixel pitch even on GB.
        let bytes = Data(bytes: video, count: 1024 * height)
        guard let provider = CGDataProvider(data: bytes as CFData) else { return }
        picture = CGImage(width: width, height: height, bitsPerComponent: 8, bitsPerPixel: 32,
            bytesPerRow: 1024, space: CGColorSpaceCreateDeviceRGB(),
            bitmapInfo: CGBitmapInfo(rawValue: CGImageAlphaInfo.noneSkipLast.rawValue),
            provider: provider, decode: nil, shouldInterpolate: false, intent: .defaultIntent)
    }

    private func play(_ count: Int) {
        guard let buffer = AVAudioPCMBuffer(pcmFormat: format, frameCapacity: AVAudioFrameCount(count)),
              let samples = buffer.floatChannelData else { return }
        buffer.frameLength = AVAudioFrameCount(count)
        for i in 0..<count {
            samples[0][i] = Float(pcm[i*2]) / 32768
            samples[1][i] = Float(pcm[i*2+1]) / 32768
        }
        queued += 1
        let ticket = epoch
        node.scheduleBuffer(buffer, completionCallbackType: .dataPlayedBack) { [weak self] _ in
            DispatchQueue.main.async {
                guard let self, self.epoch == ticket else { return }
                self.queued -= 1
            }
        }
    }
}

struct Player: View {
    let game: Game
    let opened: () -> Void
    @Environment(\.dismiss) private var dismiss
    @Environment(\.scenePhase) private var phase
    @StateObject private var session = Session()
    @State private var overwrite: Int?
    var body: some View {
        GeometryReader { proxy in
            let wide = proxy.size.width > proxy.size.height
            let side = min(158, proxy.size.width * 0.205)
            ZStack {
                LinearGradient(colors: [Color.indigo.opacity(0.5), Color.ink], startPoint: .topLeading, endPoint: .bottomTrailing).ignoresSafeArea()
                if wide {
                    HStack(spacing: 5) {
                        VStack { shoulder("L", 512); pad; menu }.frame(width: side)
                        screen
                        VStack { shoulder("R", 256); actions; systemKeys }.frame(width: side)
                    }
                } else {
                    VStack(spacing: 10) {
                        screen.frame(height: proxy.size.height * 0.46)
                        HStack { shoulder("L", 512); Spacer(); menu; Spacer(); shoulder("R", 256) }
                        HStack { pad; Spacer(); actions }.frame(maxHeight: 190)
                        systemKeys
                    }.padding(.horizontal, 12)
                }
            }.frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color.ink.ignoresSafeArea())
        }
        .statusBarHidden()
        .onAppear { session.start(game); if session.running { opened() } }
        .onDisappear { session.close() }
        .onChange(of: phase) { _, state in
            if state != .active && session.running { session.pause() }
        }
        .sheet(isPresented: $session.paused) {
            NavigationStack {
                List {
                    if session.running {
                        Button("Continuar", systemImage: "play.fill") { session.resume() }
                        Section {
                            Picker("Velocidade", selection: $session.speed) {
                                ForEach([1.0,1.5,2.0,3.0], id: \.self) { speed in
                                    Text(speed.formatted() + "×").tag(speed)
                                }
                            }.pickerStyle(.segmented)
                            Toggle("Silenciar", isOn: $session.muted)
                        } footer: { Text("O áudio fica suspenso durante a aceleração.") }
                        Section("Estados do jogo") {
                            ForEach(1...5, id: \.self) { n in
                                let exists = FileManager.default.fileExists(atPath: session.slot(n).path)
                                HStack {
                                    Text("Espaço \(n)")
                                    Spacer()
                                    Button("Salvar") {
                                        if exists { overwrite = n } else { session.save(n) }
                                    }
                                    Button("Carregar") { session.restore(n) }.disabled(!exists)
                                }.buttonStyle(.bordered)
                            }
                        }
                    } else { Text(session.error ?? "Não foi possível abrir o jogo.") }
                    if session.running, let error = session.error { Text(error).foregroundStyle(.orange) }
                    Button("Voltar à biblioteca", role: .destructive) {
                        session.close()
                        dismiss()
                    }
                }.navigationTitle(game.title).navigationBarTitleDisplayMode(.inline)
                .confirmationDialog("Substituir o estado salvo?", isPresented: Binding(get: { overwrite != nil }, set: { if !$0 { overwrite = nil } }), presenting: overwrite) { n in
                    Button("Substituir", role: .destructive) { session.save(n) }
                }
            }.interactiveDismissDisabled()
        }
    }

    private var screen: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 16).fill(.black)
            if let image = session.picture {
                Image(decorative: image, scale: 1).interpolation(.none).resizable().scaledToFit().padding(6)
            }
        }
    }
    private var menu: some View {
        Button { session.pause() } label: {
            Image(systemName: "line.3.horizontal").frame(width: 56, height: 44)
        }.accessibilityLabel("Menu do jogo")
    }
    private func key(_ label: String, _ bit: UInt32, _ round: Bool = false) -> some View {
        Text(label).font(round ? .title3.bold() : .caption2.bold()).foregroundStyle(round ? Color.ink : .white)
            .frame(width: round ? 60 : 62, height: round ? 60 : 34)
            .background(round ? Color.lilac : .white.opacity(0.14), in: Capsule())
            .shadow(color: .black.opacity(0.6), radius: 1, y: 4)
            .frame(minHeight: 44).contentShape(Rectangle())
            .gesture(DragGesture(minimumDistance: 0).onChanged { _ in session.input(bit, bit) }
                .onEnded { _ in session.input(bit, 0) })
    }
    @ViewBuilder private func shoulder(_ label: String, _ bit: UInt32) -> some View {
        if game.ext == "gba" { key(label, bit) } else { Color.clear.frame(width: 62, height: 44) }
    }
    private var systemKeys: some View { HStack(spacing: 8) { key("SELECT", 4); key("START", 8) } }
    private var actions: some View {
        HStack(spacing: 6) { key("B", 2, true).offset(y: 16); key("A", 1, true).offset(y: -16) }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
    private var pad: some View {
        GeometryReader { geo in
            let size = min(geo.size.width, geo.size.height)
            ZStack {
                ForEach([0,90], id: \.self) { angle in
                    RoundedRectangle(cornerRadius: 10).fill(Color(white: 0.23))
                        .frame(width: size * 0.36, height: size).rotationEffect(.degrees(Double(angle)))
                }
                Circle().fill(.black.opacity(0.25)).frame(width: size * 0.22)
            }.frame(width: size, height: size).contentShape(Rectangle())
            .gesture(DragGesture(minimumDistance: 0).onChanged { touch in
                let x = touch.location.x / size - 0.5
                let y = touch.location.y / size - 0.5
                var bits: UInt32 = 0
                if abs(x) > max(0.09, abs(y)*0.45) { bits |= x > 0 ? 16 : 32 }
                if abs(y) > max(0.09, abs(x)*0.45) { bits |= y > 0 ? 128 : 64 }
                session.input(240, bits)
            }.onEnded { _ in session.input(240, 0) })
            .position(x: geo.size.width/2, y: geo.size.height/2)
        }.aspectRatio(1, contentMode: .fit).frame(maxWidth: 160)
    }
}
