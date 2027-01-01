import SwiftUI
import UniformTypeIdentifiers
import CryptoKit
import PhotosUI

struct Game: Codable, Identifiable {
    let id: String
    let title: String
    let ext: String
    var favorite = false
    var played: Date?
    var cover: String?
    static let root = URL.documentsDirectory.appending(path: "NEXORA")
    var folder: URL { Self.root.appending(path: id) }
    var rom: URL { folder.appending(path: "game." + ext) }
    var battery: URL { folder.appending(path: "battery.sav") }
    var hasSave: Bool { ((try? battery.resourceValues(forKeys: [.fileSizeKey]).fileSize) ?? 0) > 0 }
    func importSave(_ url: URL) throws {
        let access = url.startAccessingSecurityScopedResource()
        defer { if access { url.stopAccessingSecurityScopedResource() } }
        let size = try url.resourceValues(forKeys: [.fileSizeKey]).fileSize ?? 0
        guard !hasSave, url.pathExtension.lowercased() == "sav", (1...1048576).contains(size)
        else { throw CocoaError(.fileReadCorruptFile) }
        try Data(contentsOf: url).write(to: battery, options: .atomic)
    }
    var metadata: URL { folder.appending(path: "info.json") }
    func store() throws {
        try JSONEncoder().encode(self).write(to: metadata, options: .atomic)
    }

    static func readLibrary() throws -> [Game] {
        try FileManager.default.createDirectory(at: root, withIntermediateDirectories: true)
        return try FileManager.default.contentsOfDirectory(at: root, includingPropertiesForKeys: nil).compactMap { dir in
            guard let data = try? Data(contentsOf: dir.appending(path: "info.json")),
                  let game = try? JSONDecoder().decode(Game.self, from: data),
                  game.id == dir.lastPathComponent, FileManager.default.fileExists(atPath: game.rom.path)
            else { return nil }
            return game
        }
    }

    static func add(_ url: URL) throws -> Game {
        let access = url.startAccessingSecurityScopedResource()
        defer { if access { url.stopAccessingSecurityScopedResource() } }
        let ext = url.pathExtension.lowercased()
        let size = try url.resourceValues(forKeys: [.fileSizeKey]).fileSize ?? 0
        guard ["gba","gb","gbc"].contains(ext), (512...33554432).contains(size)
        else { throw CocoaError(.fileReadCorruptFile) }
        let data = try Data(contentsOf: url, options: .mappedIfSafe)
        let id = SHA256.hash(data: data).map { String(format: "%02x", $0) }.joined()
        let game = Game(id: id, title: url.deletingPathExtension().lastPathComponent, ext: ext)
        if FileManager.default.fileExists(atPath: game.metadata.path) {
            return try JSONDecoder().decode(Game.self, from: Data(contentsOf: game.metadata))
        }
        try FileManager.default.createDirectory(at: game.folder, withIntermediateDirectories: true)
        try data.write(to: game.rom, options: .atomic)
        try game.store()
        return game
    }
}

extension Color {
    static let ink = Color(red: 0.065, green: 0.061, blue: 0.093)
    static let lilac = Color(red: 0.73, green: 0.63, blue: 1)
}

@main
struct Nexora: App {
    var body: some Scene {
        WindowGroup { Library().preferredColorScheme(.dark).tint(.lilac) }
    }
}

struct Library: View {
    @State private var games: [Game] = []
    @State private var query = ""
    @State private var filter = "Todos"
    @State private var importing = false
    @State private var busy = false
    @State private var active: Game?
    @State private var editing: Game?
    @State private var saveTarget: Game?
    @State private var photo: PhotosPickerItem?
    @State private var message: String?
    private var visible: [Game] {
        games.filter {
            (query.isEmpty || $0.title.localizedStandardContains(query)) &&
            (filter == "Todos" || filter == $0.ext.uppercased() ||
             (filter == "Favoritos" && $0.favorite) || (filter == "Histórico" && $0.played != nil))
        }.sorted {
            filter == "Histórico" ? ($0.played ?? .distantPast) > ($1.played ?? .distantPast)
                : $0.title.localizedStandardCompare($1.title) == .orderedAscending
        }
    }
    func update(_ game: Game) {
        do {
            try game.store()
            if let index = games.firstIndex(where: { $0.id == game.id }) { games[index] = game }
        } catch { message = "Não foi possível atualizar a biblioteca." }
    }
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    HStack {
                        Image(uiImage: UIImage(contentsOfFile: Bundle.main.path(forResource: "Icon60@2x", ofType: "png") ?? "") ?? UIImage())
                            .resizable().frame(width: 44, height: 44).clipShape(RoundedRectangle(cornerRadius: 12))
                        Text("NEXORA").font(.title2.bold()).tracking(4)
                        Spacer()
                        if busy { ProgressView() }
                        Button { importing = true } label: { Label("Importar", systemImage: "plus") }
                            .buttonStyle(.borderedProminent).foregroundStyle(Color.ink).disabled(busy)
                    }
                    if filter == "Todos", query.isEmpty,
                       let last = games.filter({ $0.played != nil }).max(by: { $0.played! < $1.played! }) {
                        Button { active = last } label: {
                            HStack {
                                Image(systemName: "play.circle.fill").font(.largeTitle)
                                VStack(alignment: .leading) {
                                    Text("JOGAR NOVAMENTE").font(.caption2.bold()).tracking(2)
                                    Text(last.title).font(.headline).foregroundStyle(.white).lineLimit(2)
                                }
                                Spacer()
                            }.padding().background(.purple.opacity(0.19), in: RoundedRectangle(cornerRadius: 18))
                        }
                    }
                    HStack {
                        Image(systemName: "magnifyingglass")
                        TextField("Buscar na coleção", text: $query)
                        if !query.isEmpty { Button { query = "" } label: { Image(systemName: "xmark.circle.fill") } }
                    }.padding(12).background(.white.opacity(0.07), in: Capsule())
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack {
                            ForEach(["Todos","Favoritos","Histórico","GBA","GBC","GB"], id: \.self) { item in
                                Button(item) { filter = item }.buttonStyle(.bordered)
                                    .tint(item == filter ? Color.lilac : .gray)
                            }
                        }
                    }
                    if visible.isEmpty {
                        ContentUnavailableView(games.isEmpty ? "Sua primeira partida" : "Nenhum jogo aqui",
                            systemImage: "gamecontroller",
                            description: Text(games.isEmpty ? "Toque em Importar e escolha seus arquivos .gb, .gbc ou .gba no app Arquivos." : "Tente outro filtro ou busca."))
                    }
                    LazyVGrid(columns: [GridItem(.adaptive(minimum: 146), spacing: 16)], alignment: .leading, spacing: 22) {
                        ForEach(visible) { game in
                            GameCard(game: game, play: { active = game }, star: {
                                var copy = game
                                copy.favorite.toggle()
                                update(copy)
                            }, edit: { editing = game })
                            .contextMenu {
                                Button("Trocar capa", systemImage: "photo") { editing = game }
                                if game.hasSave {
                                    ShareLink(item: game.battery) { Label("Exportar .sav", systemImage: "square.and.arrow.up") }
                                } else {
                                    Button("Importar .sav", systemImage: "square.and.arrow.down") { saveTarget = game }
                                }
                            }
                        }
                    }
                }.padding()
            }.background(Color.ink)
        }
        .task {
            do { games = try Game.readLibrary() } catch { message = error.localizedDescription }
        }
        .fileImporter(isPresented: $importing, allowedContentTypes: [.item], allowsMultipleSelection: true) { result in
            guard case .success(let urls) = result else { return }
            busy = true
            Task {
                let failed = await Task.detached(priority: .userInitiated) {
                    urls.filter { (try? Game.add($0)) == nil }.map(\.lastPathComponent)
                }.value
                busy = false
                do { games = try Game.readLibrary() } catch { message = error.localizedDescription }
                if !failed.isEmpty { message = "Não foi possível importar " + failed.joined(separator: ", ") }
            }
        }
        .sheet(item: $saveTarget) { game in
            SavePicker(game: game) { result in
                saveTarget = nil
                message = result
            }
        }
        .sheet(item: $editing) { game in
            PhotosPicker(selection: $photo, matching: .images) {
                Label("Escolher capa para " + game.title, systemImage: "photo")
            }.padding().presentationDetents([.medium])
            .onChange(of: photo) { _, item in
                guard let item else { return }
                Task {
                    defer { photo = nil; editing = nil }
                    do {
                        guard let data = try await item.loadTransferable(type: Data.self),
                              let image = UIImage(data: data),
                              let thumb = await image.byPreparingThumbnail(ofSize: CGSize(width: 800, height: 800)),
                              let jpg = thumb.jpegData(compressionQuality: 0.92)
                        else { throw CocoaError(.fileReadCorruptFile) }
                        var copy = game
                        copy.cover = UUID().uuidString + ".jpg"
                        try jpg.write(to: game.folder.appending(path: copy.cover!), options: .atomic)
                        update(copy)
                    } catch { message = "Não foi possível abrir a capa." }
                }
            }
        }
        .fullScreenCover(item: $active) { game in
            Player(game: game) {
                var copy = game
                copy.played = Date()
                update(copy)
            }
        }
        .alert("Biblioteca", isPresented: Binding(get: { message != nil }, set: { if !$0 { message = nil } })) {
            Button("OK") { message = nil }
        } message: { Text(message ?? "") }
    }
}

struct GameCard: View {
    let game: Game
    let play: () -> Void
    let star: () -> Void
    let edit: () -> Void
    @State private var cover: UIImage?
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Button(action: play) {
                ZStack {
                    Color.clear.aspectRatio(1, contentMode: .fit)
                    if let cover {
                        Image(uiImage: cover).resizable().scaledToFit()
                    } else {
                        RoundedRectangle(cornerRadius: 18).fill(LinearGradient(colors: [.purple.opacity(0.48), .indigo.opacity(0.25)], startPoint: .topLeading, endPoint: .bottomTrailing))
                        Image(systemName: "gamecontroller.fill").font(.largeTitle)
                    }
                }
            }.buttonStyle(.plain)
            HStack {
                Text(game.ext.uppercased()).font(.caption.bold()).foregroundStyle(Color.lilac)
                Spacer()
                Button(action: star) { Image(systemName: game.favorite ? "star.fill" : "star") }
                Button(action: edit) { Image(systemName: "photo.badge.plus") }.accessibilityLabel("Trocar capa")
            }
            Button(action: play) { Text(game.title).font(.subheadline.bold()).multilineTextAlignment(.leading).lineLimit(2) }.tint(.white)
        }.task(id: game.cover) {
            if let file = game.cover { cover = UIImage(contentsOfFile: game.folder.appending(path: file).path) }
        }
    }
}

struct SavePicker: View {
    let game: Game
    let finish: (String) -> Void
    @State private var picker = false
    var body: some View {
        VStack(spacing: 18) {
            Text(game.title).font(.headline)
            Text("Escolha o arquivo .sav da mesma versão do jogo. Estados rápidos não são compatíveis com esta opção.")
            Button("Abrir Arquivos") { picker = true }.buttonStyle(.borderedProminent)
        }.padding().presentationDetents([.medium])
        .fileImporter(isPresented: $picker, allowedContentTypes: [.item]) { result in
            do {
                try game.importSave(result.get())
                finish("Progresso importado para " + game.title)
            } catch { finish("Confira o arquivo .sav. Um progresso existente não será substituído.") }
        }
    }
}
