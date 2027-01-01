# NEXORA — Project Continuity and Engineering State

## 2027-01-01 20:10 (Brasília, UTC−3) — Windows Desktop 0.1.0 x64

- Primeira compilação Windows, desktop/windows, PR #59 em rascunho, base 2ffbb3e (iOS 0.1.0 / 1, Android 0.6.11 / 28). Sem confirmação de instalação no PC. As outras plataformas não foram alteradas.
- Compilação 2485dde28cd2150b67370f8a15673bcdaa060ace, GitHub Actions 53214050198 aprovada. Artefato 18431223032. ZIP conferido após download, SHA-256 94fad1c53c30c81592da82b2314f8f03990fc2d73f7f9791d190c6663b3d12bc. NEXORA.exe x64 SHA-256 1c4a8a89379ebfc2090419c00fbfbd88a3ee9bf94ab5a36580b92bcb0820926d. Manter NexoraCore.dll junto ao executável.
- Windows CI validou três formatos sintéticos, áudio gerado, persistência GB, abertura da interface, acentos, duplicatas por conteúdo, cinco estados e captura. Conferida a imagem da biblioteca. Pendente validar jogos reais, som, teclado e XInput no PC. Capas locais e captura automática, sem catálogo remoto nem Link Cable. Sem merge.
## 2027-01-01 19:21 (Brasília, UTC−3) — iOS 0.1.0 / 1

- Primeira linha iOS, branch ios/iphone11, PR #58 em rascunho, base Android 0.6.11 / 28 (6017691, última compilação registrada, instalação dessa versão não confirmada). Android permanece intacto.
- Commit de compilação 5c1a0c2c478ca2a814016e9a04511784231c9ca9. GitHub Actions 53208032126 concluída com sucesso, artefato 18429361977. Executável Mach-O arm64 e hashes do ZIP e do IPA conferidos após download. SHA-256 IPA c78f9e5ecaf9b624479f8e4ecef18f31193593d501aeda74fc12a3fdae09e6bb.
- SwiftUI, mGBA 0.10.5, iOS 17+, IPA para assinatura pessoal. Testes sintéticos de GB/GBC/GBA no host, vídeo, contagem de amostras, estados e persistência GB aprovados. Guia em ios/README.md.
- Pendente assinar e validar instalação, tela, som, multitoque, estados e transferência de .sav no iPhone 11 com iOS 27.3.1. Sem confirmação de uso no aparelho. Sem publicação ou merge.

## 2026-12-15 21:35 (Brasília, UTC−3) — 0.6.11 / 28 horizontal Micro e cores

- Última versão usada por contexto: 0.6.10 / 27. Usuário pediu mudança horizontal e perguntou sobre personalização. PR #57 em rascunho, feature/micro-shell-0.6.11, base e09b9d0, build c64391fbd3265bab61e7c7ec36198542ae9c0a6a.
- Horizontal com moldura central escura, marca, laterais com relevo, MENU à esquerda, SELECT/START à direita e área disponível de até 90% da altura da carcaça. Geometria vertical preservada. Configurações > Controles > Carcaça permite seis acabamentos, prévia horizontal e reexibição sem excluir foto. Cor compartilhada pelas orientações, violeta padrão. Sem mudança de áudio, núcleo ou saves.
- Run 49684287642 bem-sucedida, testes JVM aprovados. Artefato 16947184191, ZIP verificado, SHA-256 do APK 38332af09b869e877bbd32a7e311f385701f3723e1dd52e450684ae294933656. Assinatura v2 e conteúdo conferidos, certificado compatível, com.nexora.app 0.6.11/28, arm64-v8a e x86_64.
- Pendente validar em aparelho conforto e contraste na horizontal, persistência da cor ao reiniciar, rotação e configurações personalizadas. Sem merge ou publicação.

## 2026-12-15 21:24 (Brasília, UTC−3) — Visor e carcaça 0.6.10 / 27

- Última versão usada por contexto: 0.6.9 / 26. Capturas de jogo nas duas orientações. Pedido de ampliar um pouco o visor e deixar o conjunto mais natural. L/R apareciam acima dos encaixes, horizontal usava os sprites claros antigos.
- PR #56 em rascunho, fix/console-fit-0.6.10 a partir de 7652765, build 47f9dd881dfe4ec1aad16beef189d6a258854d08. Visor vertical até 89% da largura da carcaça, base horizontal Micro com controles grafite, L/R limitados aos encaixes sem substituir preferências salvas, fundo preto. Nas dimensões das capturas em escala total, larguras GBA estimadas de 609 e 849 px. Foto e controles livres seguem em modo separado. Sem mudanças no núcleo, áudio ou saves.
- Actions 49682369052 passou nos testes JVM e na compilação. Artefato 16946576703, ZIP conferido, APK SHA-256 0cff3fb4fcd8e3a20362c3b869446b87385c4d0e6a511b9b9e0ba70b84c44d9a. Manifesto com.nexora.app 0.6.10 / 27, arm64-v8a e x86_64. Assinatura v2, integridade e certificado conferidos contra a referência anterior.
- Pendente verificar conforto e estética no aparelho, em especial L/R, editor e rotação em GBA e GB/GBC. Sem merge ou publicação.

## 2026-12-15 21:10 (Brasília, UTC−3) — Carcaça física 0.6.9 / 26

- Última usada confirmada pelo contexto: 0.6.7 / 24 com áudio aprovado e faixa resolvida. A 0.6.8 foi uma etapa intermediária sem teste confirmado. Nova referência interpretada como vertical conforme descrição detalhada. Manter horizontal Micro.
- PR #55 em rascunho, feature/physical-sp-0.6.9 a partir de 004493f, compilação 15f24a088435941dfdb795d59a50da23bfec9c47. Carcaça grafite/violeta em camadas, tampa e base de 46%, dobradiça 8%, apoios e marca, duas grades, gato, LEDs decorativos, controles em relevo e cavidades, L/R na dobradiça para GBA, turbo no menu. Jogo e editor compartilham o desenho. Foto personalizada ou Controles sem carcaça mantêm o visual livre.
- Primeira tentativa 49679793421 falhou por sintaxe. Corrigida no commit acima. Actions 49680093412 e testes JVM aprovados, ZIP do artefato 16945263259 verificado. APK SHA-256 798254ecbd37a5bebbcb89bdea582dbc402d0b129c5c1f9f78d69d66d7bab9b1. Manifesto com.nexora.app 0.6.9/26, arm64-v8a e x86_64, integridade e assinatura v2 verificadas com o certificado da 0.6.7.
- Pendente: conferir estética e conforto no aparelho, mudança de orientação, personalização, multitoque e persistência de áudio e saves. Sem merge ou publicação.

## 2026-12-15 21:00 (Brasília, UTC−3) — Carcaça vertical 0.6.8 / 25

- Última versão usada e confirmada no contexto: 0.6.7 / 24. Usuário aprovou áudio e confirmou que a faixa preta superior desapareceu. Preservar ambos. Pediu base menos compacta e tela integrada ao estilo SP.
- PR #54 em rascunho, fix/sp-portrait-0.6.8 a partir de ffb18d0, compilação e7893cbb9d20b7fb327e58f68417fdf76e64dbf8. Reserva adaptativa para os botões, A/B em diagonal, moldura ao redor da imagem e dobradiça encostada nas duas partes. Editor ajustado. Mantidos áudio, fundo personalizado, horizontal e saves.
- Actions 49678638242 concluída com sucesso, testes JVM de proporção e demais testes aprovados. Artefato 16946030501 com ZIP conferido. APK SHA-256 169783fcb608187fe06d56c29296002a74b3a6f02df03df1e29e4e553abb5fad, assinatura v2 e conteúdo verificados, certificado igual ao da 0.6.7. Manifesto com.nexora.app 0.6.8/25, arm64-v8a e x86_64.
- Pendente: validação visual e conforto em GB/GBC/GBA na vertical sem foto personalizada, ajustes de posição e retorno após rotação. Sem merge ou publicação.

## 2026-12-15 20:53 (Brasília, UTC−3) — Áudio aprovado no aparelho

- Última versão testada pelo usuário no contexto da entrega: 0.6.7 / 24, PR #53, fix/audio-wallpaper-0.6.7, compilação ec760cb76890040806eec9908216fd2f0188ca54. O usuário aprovou o áudio. Preservar esse resultado como referência para testes de regressão.
- A faixa superior ainda aguarda confirmação separada. Nenhuma alteração no APK.
- Preferência de entrega: enviar sempre o link direto do APK na conversa, com o nome do arquivo e a versão.

## 2026-12-15 19:18 (Brasília, UTC−3) — 0.6.7 / 24 para teste

- Última usada por contexto: 0.6.6 / 23 (sem leitura do aparelho). Usuário aprovou o tamanho em Pokémon Yellow e relatou som estourado e faixa superior. Captura 1080×2400 com cerca de 238 px de fundo descoberto. Vídeo mono AAC 44,1 kHz com pico de 0,253 da escala, sem prova de saturação na saída gravada. Causa sonora ainda incerta.
- PR #53 em rascunho, fix/audio-wallpaper-0.6.7 a partir de 9802723, commit ec760cb76890040806eec9908216fd2f0188ca54. Fundo ocupa a janela e limita o deslocamento pelo zoom, inclusive no editor. Jogo e controles preservam proporção e recorte seguro. Filtro estéreo só para GB/GBC, reserva inicial de 32 ms, correção de deriva, liberação na pausa e AUDIO_DIAG para falhas de alimentação. Sem mudanças nos saves.
- Actions 49660674783 concluída com sucesso, testes JVM e APK assinado. Artefato 16936264245, ZIP confere. APK SHA-256 927c9a0034378c436f12fff48fd472259c2fef9a2af8e62a67940b6b4c3e8978. Verificados assinatura v2 e conteúdo, certificado igual ao da 0.6.6, com.nexora.app, 0.6.7/24, arm64-v8a e x86_64.
- Pendente no Moto G54: comparar mesma cena em 1×, pausar e retomar, testar aceleração, fundo antigo e zoom em ambas as orientações. Sem confirmação física de correção, sem merge ou publicação.

## 2026-12-15 19:02 (Brasília, UTC−3) — Plano de produto e verificação da 0.6.6

- PR #52 em rascunho, feature/retro-hud-0.6.6. [Plano de produto](PLANO_PRODUTO.md) em e9a058d. Prioridade permanente em todas as telas: ação principal evidente, linguagem simples, retorno visível e opções avançadas sob demanda. Nesta etapa só houve mudanças de documentação.
- Última versão com uso confirmado por número: 0.6.5 / 22. Usuário confirmou Save State funcionando sem especificar versão ou cobertura dos cinco espaços. Manter testes de persistência e regressão.
- Última compilação verificada: 0.6.6 / 23, com.nexora.app, commit 5035f3627cba9eddd073d55b48fc237ca0c6560b, Actions 49651171889 bem-sucedida, artefato release 16932611212. ZIP confere com digest do GitHub. APK SHA-256 14a8d41a47c7d2c70b6b62b9a8c6f0b2911abc5de0afacf32540d06ce1379f0c. Assinatura v2 e resumo do conteúdo verificados, certificado SHA-256 c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc. Manifesto com ícones e versão conferido. ABIs arm64-v8a e x86_64.
- Pendente no aparelho: confirmar instalação desta versão, enquadramento GB/GBC, capas, controles e visual nas duas orientações. Sem merge ou publicação. Proposta seguinte: prévia, data e proteção nos espaços manuais.

## 2026-12-15 18:24 (Brasília) — CI trigger correction
- PR #52 retargeted to beta/0.6.0, an allowed CI base; mergeable confirmed, remains draft and unmerged. No workflow run found for prior candidate 3333a3f678732d50798f44f0da5d2d39967801ae. This documentation-only commit triggers synchronization; source and version 0.6.6/code23 unchanged. Build and signed artifact verification pending.

## 2026-12-15 14:23 (America/Sao_Paulo) — execute master prompt: 0.6.6 display and retro HUD candidate
- User confirms 0.6.5 visual Home approved, reports Pokémon Yellow occupying top-left of oversized black framebuffer and letterboxed recent cover borders. Baseline now 0.6.5/code22 user-used, PR #51, build c0b373d9c2fbd6b4465b8995f7d8349becfaacd7, run 49197691833, artifact 16711007703. Rechecked actual delivered APK and ZIP SHA-256 against previous record and APK ZIP CRC integrity and both native ABIs. No independent device metadata read. Branch feature/retro-hud-0.6.6 from bb2043458125fcc6a3b9eb45fd6ac1aaab9a70fc. Preserve Home approved composition and history, signing configuration, package, mascot, saves.
- Technical diagnosis: native bridge previously queried desiredVideoDimensions before core->reset; pinned upstream src/gb/core.c selects model during reset, desired dimensions depend on GB model and sgbBorders (256x224 vs 160x144). User screenshot image-to-black-area ratios are consistent with 160/256 and 144/224. Strong source-based hypothesis, not device-confirmed. Configure sgb.borders=0 only for shared GB core, query dimensions after reset, require expected handheld dimensions (160x144 GB/GBC, 240x160 GBA), log VIDEO_GEOMETRY with pitch 256, reject unexpected sizes rather than silently render wrong. Keep original mGBA pin, native stride and packed JNI row copy. Intentional SGB border output not supported in this handheld-only candidate. Native fix commit 9cf4ce692bbd4d54aa0090b1ce0d2e16bc18f9dd.
- Artwork: use decoded bitmap ratio and actual fitted inner border, shared cover component across Home/History/Library; recent square slots replace fixed 1.35 landscape aspect. Keep full artwork with Fit, no brand added. Different image aspects may leave spacing between slots but not within the artwork border; catalog expansion not part of this fix. Commits a40bdf2283956531c8d6ee54b75179e8e4b087da, 9b90af73f3f5ff1efd5fccd8f3878fedf3b68cfa, 8593b8100d225a2db82914f5ac427a00c256c4c9.
- Controls: collapsible Appearance/Layout/Display groups, separate orientation profiles still used, editor, opacity/reset, bounded display scale and center reset, real in-game quick scale/opacity controls, Continue action; preserve save/load 5 slots, four speeds, link and exit. Existing clip-overlay preference had no active gameplay implementation; not exposed as working feature. No fabricated external controller mappings, profiles per game, vibration or restart; these remain future functionality if implemented. Existing legacy >100% display values are clamped to avoid crop; screen offsets limited to remaining room. User-defined background/bare-control behavior retained.
- HUD: portrait SP-inspired housing, bezel, hinge and existing control deck; landscape Micro-inspired single rectangular housing, narrower adaptive side widths, central bezel; GB family shoulder buttons already gated by platform, preserve native touch masks, continuous D-pad, buttons and saved offsets. Adaptive size caps prevent normal controls crowding, display cutout insets respected. Editor preview updated to match main layout more closely, remains approximate and exposes GBA controls for global profiles. User custom backgrounds/bare controls intentionally bypass housing. Commits 3c7a8fd2a31f8676d23df230ef764e057b0ffad4, 7d3fe218495f127a8a60ae595c6e7ae4752ffdfb, 7c38e0433d4d0aadca63482c25d8fb971b2bc8d7, ce0ee30d6ddbefd8e7f2fb91a9fe666190215cac.
- Added fitDisplay pure geometry and 4 JVM tests for portrait, landscape, non-square cover and oversized legacy scale (6e785ae8ba096f43e3868495f36f63843b60bbe9, 94cde29aec76f8b50018189b9bad1a4f3a32276b). Tests pending CI. Candidate 0.6.6/code23 version bump 5e8cb73a9f9909b75ed25daee37a77f35f29afce. Before delivery verify actual signed artifact and compare prior certificate. Device regression pending GB/GBC/GBA in both orientations, Pokémon Yellow, controls/custom offsets/multitouch, save states, audio/link, history/play duration, covers and fidelity. No merge/public release. Do not claim completion until build and device validation.

## 2026-12-15 13:59 (America/Sao_Paulo) — 0.6.5 release candidate verified and delivered
- Built 2026-12-13 23:23:39 Brasília; PR #51, branch feature/approved-design-0.6.5, source c0b373d9c2fbd6b4465b8995f7d8349becfaacd7. Actions run 49197691833 (#771) success; JVM unit tests, debug/release assembly, persistent signing and artifact upload all successful.
- Release artifact 16711007703 successfully downloaded. ZIP SHA-256 d732d1196f02c29b16d7cd1c8730913f45643261416693551314dc7d7314c8e2 matches Actions digest. Extracted APK SHA-256 72701b2be0a5b55effc1085183fb7fb32a24c72ca353187cfc2edaad3ef2e06a (12,327,600 bytes), archive CRC integrity passed. Parsed binary manifest: com.nexora.app, versionName 0.6.5, versionCode 22, ABIs arm64-v8a/x86_64. Extracted v2 signer certificate SHA-256 c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc matches 0.6.4 APK directly. Full apksigner cryptographic verification unavailable.
- Delivery candidate NEXORA-0.6.5.apk; download https://github.com/Cartago137/NEXORA/actions/runs/49197691833/artifacts/16711007703. User-installed baseline remains 0.6.4/code21 until installation confirmed. Visual fidelity, device regression and exact history card dimensions remain unverified. No merge or public release.

## 2026-12-13 23:19 (America/Sao_Paulo) — approved visual redesign candidate 0.6.5
- User confirmed History works on 0.6.4 with screenshot 1000234834.png; authorizes autonomous design/implementation. Baseline now user-tested 0.6.4/code21 from PR #50, run 49194513410, artifact 16710241049, source 17f96eb6533bffacfa4e411b7ce79b0272b71da3. Local delivered APK hash rechecked: 0de1a047fdf7774e392582d13bdc0d2d5950bc068c8dfd1cf4d8f1c1c18adda4; previous certificate extraction documented below. Device signature not independently reread.
- New branch feature/approved-design-0.6.5 from af015736d3a6fe4287a032df82697ebe143ae8c2. Read approved reference Kotlin and integration spec. Adapted to existing Compose callbacks in NexoraApprovedDesign.kt, not a raster screenshot. Active header/navigation/Home replaced, no cat in header, app icon unchanged. Real game data, recent history, collection count, favorite/pin menu, failure state, disabled missing/loading actions, fit covers. Bottom nav portrait and right rail landscape.
- History cover allocation 76–118dp within full-width outer card; text reflows, no deliberate fixed card height increase; actual row height depends on content and font. Interpretation: unchanged outer card width rather than unchanged 76dp thumbnail box (image already filled that box). History search/count, shared gradients and calendar icons. Library adaptive grid, favorite-only filter/count, improved label/action sizing; settings shared panels and vector glyphs. Exact fidelity/height on device not yet measured.
- Added backward-compatible playedMillis field to existing history JSON, preserves totals across launches; monotonic foreground time after first frame ready, excludes background/function and link menus, 30-second checkpoints and flush on cancellation; not a precise measure of active input and may lose unflushed interval in abrupt process death. Old unknown totals omitted. Three new pure JVM tests added, not yet executed.
- No native C++/mGBA changes, no save format/path, touch layout, library database or signing configuration changes; shared colors can affect existing game menu. Version 0.6.5/code22 commit 7b25a800e7ab4d0aa5eb274be5da654a94357bf6. Source commits cf155c06b578966b6f4ffa81b81bc6038b558fd8, 03485557fe287dd49deb568d78a1cd9cc7d805f0, 97874dc75f93687d871e62c39b2893a91484, f2fbbc3aadef80504723de5dabe23c3d93c15c06, 1b7e3b47dc0bd58581ddd6e71a15c775b954645d, 432076ee3810e0ca7e5be7455576c105c20c17b3, c99f70daf73b8ad22acf0a849165d619d959dadb, b926187710d1d63cc53da34def3766c56a6fdc14, 16f02904f3677e34e5fd8bbfc7d7458eb9ce42ff, 94d2ac1cff8d9f428f96af065c620e701905eafe, a9f077cf4943e8a3306cf6f5848adcfbe108b628, 627f141ec7732f396f82ad3b915f8cc0f0c191f1, b4669670232273188f3634c1323482330b8ca97f, 6b26c69d9f29717c3edab1aa2ff1b6f5503ae59f.
- Pending CI/unit tests, signed APK inspection, device tests in both orientations, visual comparison and save/link regression; no merge/public release. Remaining audit: artwork catalog gaps (FIFA cover not verified), nested library scrolling, localization, large-font accessibility and old unused launcher components. Do not present as finished application before validation.

## 2026-12-13 22:54:58 (America/Sao_Paulo; artifact creation timestamp) — 0.6.4 signed candidate built and inspected
- PR #50, branch feature/history-ui-coherence, built source commit 17f96eb6533bffacfa4e411b7ce79b0272b71da3. Actions run 49194513410 succeeded; JVM unit tests, debug build, persistent signing key preparation, signed Release build and artifact upload all succeeded.
- Release artifact 16710241049, nexora-release-apk, not expired; downloaded ZIP SHA-256 4b240f7a1fbd7741ca505fa287c0258ed727630f2ac75416f9149e2c9e46fa4f matches Actions digest. Extracted app-release.apk SHA-256 0de1a047fdf7774e392582d13bdc0d2d5950bc068c8dfd1cf4d8f1c1c18adda4. Parsed APK manifest: com.nexora.app, versionName 0.6.4, versionCode 21, ABIs arm64-v8a/x86_64. Extracted v2 certificate SHA-256 c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc matches actual 0.6.3 artifact. Full cryptographic apksigner verification unavailable in current runtime; device installation and visual/history regression tests pending. 0.6.3 remains last user-reported installed baseline until 0.6.4 installation confirmed.
- This candidate includes functional History and initial shared theme, NOT the newly approved reference image redesign. New design code NexoraReferenceDesign.kt is separate and not integrated. Do not merge or publish public release.
- Download: https://github.com/Cartago137/NEXORA/actions/runs/49194513410/artifacts/16710241049

## 2026-12-13 22:50 (America/Sao_Paulo; approximate) — prepare 0.6.4 candidate
- User authorized continuation. Verified previous CI run 49186791080 on source 9ee096338a0c2c831858ed11cb8e7e934fcdf785 completed successfully, unit tests/debug/release/upload steps passed, release artifact 16706067985 not expired and successfully downloaded.
- Inspected actual APK from ZIP: com.nexora.app, 0.6.3/code20, arm64-v8a and x86_64, SHA-256 3eded49d3633b104b6c0873d7126b5a6cc781c5d051cac379e1e8325b6aedb12; extracted APK v2 signer certificate SHA-256 c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc matches historical certificate. Extraction is not full cryptographic verification; installed device certificate not independently read. User reports testing 0.6.3.
- Candidate branch feature/history-ui-coherence, version 0.6.4/code21 bump commit 2c7575062624e8d97e6ca3100669f79f3193d423. Preserves same application ID, signing configuration and ABIs. History and shared UI changes documented below. Pending candidate CI and actual artifact inspection, device tests. No merge or publication; keep draft.

## 2026-12-13 22:46 (America/Sao_Paulo) — resume development; UI coherence and History
- User clarified alternative working Final Fantasy ROM is also Portuguese; prior entries assuming it was unmodified are superseded. Exact alternate patch/checksum unknown. Original problematic BR ROM remains a known non-blocking compatibility limitation.
- User requested audit of visual coherence across tabs before starting History. Created feature/history-ui-coherence from exact ebb136a8f497166039dff50fc14e95ea1144f05e on test/ff-frame-diagnostics-0.6.3 (latest reported installed 0.6.3/code20; actual device/artifact identity still pending verification). No merge or release.
- Static audit in docs/UI_COHERENCE_AUDIT.md. Shared Home palette/theme/heading and margins; actual persistent History implemented on successful native load, legacy last URI migrated with unknown date; Home uses same records. MainActivity/HomeScreen/strings updated; tests added. No native core, save format, control layout or mascot changes. Some shared gameplay colors may change via theme.
- Source commits cbaa559d9789baaef03ea82523b5233178a383a7, 8607deda89b86df20755dd6cd09adbf93cfe00f2, 2286a9f41c99946fabd03a982eed8236f3c3c60f, f6469970713dc3936a9d208b33b9eea06c45729f, af94c2acc1fe265d47cef890bc912675ecbbe91c, 08bd36ce93d6e8189628e19f67f58fb98d5b2d3c, 559786f81dd04e534e874123cb1a8a7136c6fa3b, 730ff46f12dab8d2bbd2624ba5870a1007a7e0d0, 4a68562f3112bd12186a47fe2f1434a55f56d03f.
- Source-only candidate, version remains 0.6.3/code20; not an APK update. Build/unit tests and device visual/regression validation pending. Before next APK, follow gate and bump above confirmed installed version. Preserve draft PR #49. No claim of tested fix.

## 2026-12-13 evening (America/Sao_Paulo; exact minute not captured) — user decision: defer translated Final Fantasy incompatibility
- User explicitly authorizes ignoring/deprioritizing translated Final Fantasy I & II BR incompatibility after unmodified ROM succeeded in standalone mGBA. Treat as known compatibility limitation, unresolved root cause, non-blocking for NEXORA development. No further targeted BIOS, ROM patch, CPU or renderer experiments unless user reopens investigation.
- Retain mGBA and preserve all diagnostics in draft PR #49. Resume general development priorities, including History not updating and verification of five save-state slots. Before any new APK, follow build gate, verify latest user-installed baseline (reported 0.6.3/code20), signing identity, feature set and actual downloadable artifact. Do not merge draft diagnostic branches or compile an APK merely to close this investigation. No code/build changes in this entry.

## 2026-12-13 evening (America/Sao_Paulo; exact minute not captured) — unmodified ROM comparison succeeds
- User confirms unmodified ROM works in standalone mGBA after being instructed to test European original with same configuration. Region, checksum and effective external BIOS loading not independently verified. Translated BR ROM (previously recorded SHA-256 1756df8fd521fbc27e778884ed25114650e98ece673240b6eb67cb3f20c03a94, CRC32 BF81FAD2) fails both NEXORA and standalone mGBA 0.10.5, but user reports success in My Boy.
- Compatibility issue isolated to translated ROM versus mGBA in tested conditions; exact patch identity, faulting instruction and root cause still unknown. No evidence justifying renderer/UI changes or replacement of mGBA. Do not claim all ROMs work or that translation alone is definitively defective.
- Next: identify patch release and base checksum, investigate patch changes and compare behavior on latest development mGBA and original hardware if available. Test unmodified ROM in NEXORA as regression control when practical. Keep 0.6.3/code20 user-reported baseline and PR #49 draft; no new APK or gameplay code modifications.

## 2026-12-13 — clarification of second crash (Brasilia evening; exact minute unavailable)
- User confirms screenshot with invalid address E0010090 was from translated BR ROM, not original European ROM. Original unmodified ROM comparison remains pending. External BIOS effective loading not independently verified. No APK or gameplay code changes.

## 2026-12-13 after 22:21 (America/Sao_Paulo; exact review minute not captured) — second standalone crash screenshot
- New user screenshot of Windows mGBA 0.10.5 shows "Jumped to invalid address: E0010090", distinct from prior 0449D1A4. No unimplemented-BIOS dialog visible in this screenshot; absence of a visible dialog does not prove absence of warning or effective external BIOS loading.
- Screenshot title FF1&2DAWNOFS does not distinguish patched BR and unmodified European ROM. Await user clarification of which ROM was tested; do not record unmodified ROM failure or success without confirmation. No code/build changes.

## 2026-12-13 after 22:21 (America/Sao_Paulo; exact minute not captured) — external BIOS test and matching translation reports
- User reports identical symptom after downloading/configuring external BIOS in standalone mGBA. BIOS checksum and effective loading not independently confirmed, so HLE-only explanation weakened but not conclusively excluded.
- FURT translation release thread https://www.romhacking.net.br/index.php?topic=2528.15 posts #19 (2023-09-21) and #26 (2025-04-08) report matching corrupt map and white-screen loop, including on mGBA development 0.11 build 2023-09-16 and other emulators. Post #20 reports success in VBA-M 2.1.6 and GBA.emu 1.5.45. Translation release 1.0 dated 2023-08-22 targets European base CRC32 7C9854C6; exact identity of user patched ROM CRC32 BF81FAD2 with this release remains unverified.
- Strong external corroboration of translation/emulator compatibility problem, not proof of exact root cause or confirmed patch fix. Next compare unmodified European ROM from user's lawful copy, then verify translation patch identity and compare CPU/memory behavior if needed. Do not replace mGBA, bundle BIOS, modify gameplay code or compile speculative APK. Maintain draft PR #49; no new build.

## 2026-12-13 after 22:21 (America/Sao_Paulo; exact review minute not captured) — standalone crash dialogs
- Two user screenshots visually verify Windows mGBA 0.10.5 (title FF1&2DAWNOFS) reproduces crash. Dialogs: "Chamada da BIOS não implementada" (recommends official BIOS) and "Jumped to invalid address: 0449D1A4".
- This confirms an unimplemented BIOS call warning and invalid CPU execution address outside NEXORA; graphics corruption may be a consequence of execution/decompression or memory corruption. Warning could also be a downstream symptom of an earlier invalid control flow. No SWI number or CPU trace yet; do not claim HLE is proven root cause.
- Priority next test: same ROM, same standalone 0.10.5, clean boot, with known-good user-supplied original GBA BIOS (16 KiB, SHA-1 300c20df6731a33952ded8c436f7f186d25d3492), compare with HLE and capture desktop BIOS/CPU logs if still fails. No distributing proprietary BIOS with NEXORA. If confirmed, design optional validated BIOS import, preserve HLE fallback. Test development build and unmodified ROM as needed. No new APK or gameplay source changes.

## 2026-12-13 22:21 (America/Sao_Paulo) — standalone mGBA reproduces defect
- User reports exactly the same error in standalone Windows mGBA using exactly the same BR Final Fantasy I & II Dawn of Souls ROM (previously identified SHA-256 1756df8fd521fbc27e778884ed25114650e98ece673240b6eb67cb3f20c03a94, CRC32 BF81FAD2). Test instructions specified mGBA 0.10.5 and a fresh game without imported save states; standalone version, configuration, and ROM hash not independently rechecked. User previously reported My Boy runs this ROM.
- This establishes user-reported reproduction outside NEXORA; Android UI/JNI/Bitmap are not necessary to trigger the symptom. Strong evidence of mGBA/ROM compatibility issue, not yet proof of an upstream bug versus translation patch relying on emulator-specific behavior. Do not claim a confirmed fix.
- Next discriminating tests: verify standalone version and ROM hash; test same ROM on official development build and compare an unmodified original ROM of the corresponding region if legally available, keeping separate saves. Investigate upstream issues/commits and HLE BIOS/CPU/PPU behavior if still reproducible. No new APK or source changes; preserve 0.6.3 candidate, PR #49 draft and all user saves.

## 2026-12-13 22:08 or later (America/Sao_Paulo; video filename time, exact review minute not captured) — matching test video reviewed
- User supplied WhatsApp Video 2026-12-13 at 22.08.28.mp4, duration 70.13s, 382x850 compressed video. Starts with previous white game screen, returns to launcher and opens NEXORA again. Fresh game startup around video 11–12s, character creation through ~33s, scene transition ~35–38s, corrupt repeating tiles with character sprites visible ~39–46s, pale transition ~47–48s, visually near-white game viewport ~49s through end. NEXORA controls remain visible.
- Approximate alignment with targeted log: fresh ROM load 22:00:21.774, stationary native hash begins 22:00:58.473 (36.7s after load), consistent with near-white transition around video 49s. Exact synchronization not established; video compressed and lacks continuous clock. Pixel sample of central viewport after 49s averages near RGB 249, not proof of exact native values. Native white counter only counts ARGB 0xFFFFFFFF, so white=0 does not exclude near-white output. Hashes do not establish exact framebuffer content.
- CMake and native bridge re-read: pinned mGBA 0.10.5 commit 26b7884bc25a5933960f3cdcd98bac1ae14d42e2; 32-bit conversion extracts low-byte R, G, B, forces opaque alpha. No code changes. Stronger evidence of core/native execution issue, not yet proven upstream mGBA defect. Next discriminating test: exact same BR ROM in standalone mGBA 0.10.5 on PC, fresh boot without importing NEXORA save states, then compare current upstream stable if necessary. Keep user saves intact; no new APK until diagnosis advances.

## 2026-12-13 22:01:24 (America/Sao_Paulo; last log timestamp) — targeted 0.6.3 capture
- User supplied nexora-final.txt, filtered NEXORA tag. 29 FRAME_DIAG and 29 BITMAP_DIAG samples across two process IDs; all mismatch=0. Fresh process PID 9645 loaded ROM and battery save at 22:00:21.774–21.836; first frame completed and 60-frame milestone logged.
- Fresh process frame 2160 at 22:00:58.473 through frame 3120 at 22:01:24.849: nine sampled frames share raw=fe4bcaa5, argb=jni=9f9d18b5, matching Bitmap, white=0. Native sampled image hash is stationary for at least 26.376s despite runFrame returning. Core duration rises from 7.275ms at frame 2040 to 30.955ms at 2160; subsequent samples 21.537–33.316ms. Sampling interval grows from about 2s to about 3s. Strong evidence of upstream framebuffer stagnation; not proof of exact mGBA CPU/PPU or frontend configuration cause. White=0 contradicts assuming the native frame is fully white; simultaneous video not yet received, and hashes do not independently verify conversion or Canvas presentation.
- Next: receive matching video if recorded; compare exact ROM in reference mGBA 0.10.5 and a current stable version, review core configuration and native execution. Preserve installed baseline 0.6.3/code20 (user report, exact package metadata/artifact still pending verification). No new APK, merge or gameplay changes.

## 2026-12-13 21:50–21:54 (America/Sao_Paulo) — user test evidence for 0.6.3 candidate, PR #49
- User reports 0.6.3 installed and same Final Fantasy corruption persists; new diagnostic tags present in logcat, supporting use of instrumented build. Exact installed version/code and signed artifact identity not independently verified yet; expected 0.6.3/code20. Do not fall back to 0.6.2 when building next candidate.
- Logcat 21:49:53–21:51:55: 44 FRAME_DIAG and 44 BITMAP_DIAG samples, all mismatch=0 within each stage. Native dimensions 240x160, pitch 256, color_t 4 bytes. Core frame count reaches 5160, Kotlin count restarts during capture; do not align counters by frame number after restart. No evidence of JNI or Bitmap copy mismatch in sampled frames.
- Separate 52-second video (status bar 21:53): title and character creation normal, intro around 36s, repeated corrupt tiles around 39s, vertical lines around 42s, white screen from approximately 45s. Controls remain visually intact. This video is not time-aligned with the prior logcat; cannot conclude that native framebuffer was white at the moment shown. Hash checks do not validate color conversion correctness, GPU presentation, or game execution.
- Next: capture targeted log and video simultaneously, verify installed version via dumpsys, compare exact ROM in reference mGBA 0.10.5, investigate core configuration/BIOS and native output before new speculative fixes. No new APK or gameplay modifications; retain draft PR and saves.

## 2026-12-13 — 0.6.3 diagnostic instrumentation (Brasilia evening; exact minute not captured)
- Branch test/ff-frame-diagnostics-0.6.3; installed baseline 0.6.2/code19 confirmed via ADB.
- Native instrumentation commit c066e97e2d362c199a0bd8ad541c70f755e772a9; Android Bitmap readback commit 1c7f82b6335a8d6008d4bfa7c3f6c4004853c9b1; version bump e48742fcdffcbf7ed560802318c18b21dca15148.
- FRAME_DIAG and BITMAP_DIAG log first frame and every 120 frames, hashes and mismatch counts; native logs pitch, color size, white pixel count and core duration. Hashes alone do not prove correct color conversion or actual screen presentation. BIOS effective configuration and reference mGBA reproduction remain pending.
- No intentional save, UI, history or emulator configuration changes. CI, signed artifact verification and device test pending. Do not merge or claim a fix.

## Current authoritative device baseline — 2026-12-13 21:34 or later (America/Sao_Paulo; exact confirmation minute not captured)

- ADB dumpsys confirmed installed NEXORA 0.6.2 / versionCode 19, package com.nexora.app, minSdk 26, targetSdk 36. This supersedes the older 0.6.1 baseline below.
- Associated candidate source: 699e9965236a1e48a496ddb9e92fdc1adb4024ed, draft PR #48; run 47714551730, artifact 16015405052. Installed certificate not independently re-read today.
- User reports persistent Final Fantasy corruption; logcat captured 2026-12-13 at 21:31 shows ROM/core/save initialization and first runFrame/copy completed. No proof of corruption origin. HLE BIOS change did not resolve reported symptom.
- Next candidate planned 0.6.3 / code 20, diagnostic instrumentation only: compare native framebuffer, conversion/JNI and Android presentation, verify effective BIOS and stride; reference mGBA reproduction pending. No new build or code fix yet. Preserve saves and mascot; keep PR draft.

## MANDATORY RELEASE / APK BUILD GATE — READ BEFORE EVERY NEW COMPILATION

- **Continuity update:** 2026-12-06 19:13:14 America/Sao_Paulo (UTC−3); committed as `0d54738896633fe1440c1d212d72e8bb860a484b` on `beta/0.6.0`.

**This section is authoritative for version selection. A new chat, summary, branch, or old CI artifact must never override the latest verified user-used build recorded here.**

Before starting any APK compilation intended for the user:

1. Read this file first, including this gate and the latest worklog.
2. Inspect the repository branches and open PRs; identify the active candidate branch and its exact HEAD commit. Do not assume `main` is the latest product version.
3. Inspect the latest user-provided / user-confirmed APK and the latest successful signed Release artifact. Cross-check `versionName`, `versionCode`, `applicationId`, supported ABIs, signing certificate identity (when accessible), artifact/run ID and source commit.
4. The **minimum baseline** is the latest version the user confirms they installed or used. A build with a lower `versionCode`, older feature set, or unrelated branch is forbidden as an update candidate.
5. Before compiling, set a strictly higher `versionCode` and an appropriate `versionName` on the selected active candidate branch. Never reset or copy version numbers from `main` without proving it is the current user-used baseline.
6. After compiling, verify the workflow used the intended branch and commit, tests/build/signing/upload all succeeded, and the produced APK metadata matches the planned package/version/ABIs. Inspect the artifact itself when possible; a green CI alone is insufficient.
7. Update this document immediately after every new build with timestamp (America/Sao_Paulo, UTC−3), branch, source commit, versionName/versionCode, Actions run ID/result, artifact ID/hash, signing verification status, and device-test status.
8. Do not deliver a Debug APK when the user needs an update-installable Release APK. Do not tell the user to uninstall their existing app to work around a rejected update; preserve app data and saves.
9. If the latest installed APK, version metadata, source branch, or signing identity cannot be verified, stop before creating a release build and resolve the uncertainty first.

### Current confirmed installation baseline — user tested 2026-12-06

- **User-confirmed latest installed version:** NEXORA **0.6.1**, `versionCode = 18`.
- **Source commit associated with the installed build:** `e21d0dcd95d20691331b5096a440b6eed69b7cbc` on `fix/final-fantasy-framebuffer-0.6.1` (PR #47, draft).
- **Evidence:** user installed 0.6.1 and reported the app works, but Final Fantasy I & II still has the exact same graphical corruption.
- **Signing certificate SHA-256:** `c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc`; the 0.6.1 candidate was independently checked against the user-provided 0.6.0 APK certificate.
- **Next update rule:** candidate must retain the complete 0.6.1 feature set and use `versionCode >= 19`.
- **Launcher icon:** the 0.6.1 candidate inherits the adaptive cat mascot resources and manifest references from the 0.6.0 beta.
- **Rejected historical build:** 0.3.1 / code 4 is obsolete and must never be used as a baseline.
- **Current device result:** synchronization-only 0.6.1 did not fix Final Fantasy graphics. Do not call PR #47 a successful game fix; it remains draft.

---




## Latest worklog — Final Fantasy HLE BIOS A/B diagnostic candidate 0.6.2

- **Timestamp:** 2026-12-06 20:04 America/Sao_Paulo (UTC−3).
- **Stage:** user-requested installable diagnostic build after 0.6.1 failed to change the exact Final Fantasy I & II graphics symptom.
- **Baseline read before build:** user-confirmed installed 0.6.1 / versionCode 18, source commit `e21d0dcd95d20691331b5096a440b6eed69b7cbc`; certificate SHA-256 `c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc`.
- **Branch:** `test/ff1-2-hle-bios-0.6.2`, created from PR #47 head `28528730694c509ef8b46f4384adb7b546135b0a` (includes the 0.6.1 framebuffer synchronization change and all existing beta features).
- **Candidate:** NEXORA 0.6.2 / `versionCode = 19`; `applicationId = com.nexora.app`; ABIs `arm64-v8a`, `x86_64`.
- **Single experimental change:** enable the mGBA BIOS boot path (`useBios=true`, `skipBios=false`) to test the built-in HLE BIOS path when no external BIOS file is supplied. This is an A/B diagnostic hypothesis, not a proven fix. No pixel conversion, renderer, stride, controls, saves, library or UI changes.
- **Preservation:** no ROM, battery-save or Save State files are modified. Keep the installed app and update in place.
- **PR:** pending creation against `beta/0.6.0`; do not merge.
- **CI/artifact/signing/device result:** pending; after CI, verify version metadata, mascot icon, ABIs and certificate against the fingerprint above. Physical test pending.

## Previous worklog — 0.6.1 framebuffer candidate build completed

- **Timestamp:** 2026-12-06 19:49 America/Sao_Paulo (UTC−3).
- **Branch / source commit:** `fix/final-fantasy-framebuffer-0.6.1` / `e21d0dcd95d20691331b5096a440b6eed69b7cbc`.
- **Candidate:** NEXORA 0.6.1, `versionCode = 18`, `applicationId = com.nexora.app`, `minSdk = 26`, ABIs `arm64-v8a` and `x86_64`; settings read from `app/build.gradle.kts` at the exact source commit.
- **GitHub Actions:** run `47709261260`, job `146270881607`; JVM unit tests, Debug build, persistent signing preparation, signed Release build and artifact upload all completed successfully.
- **Release artifact:** artifact ID `16012981711`, `nexora-release-apk`; downloaded as `nexora-0.6.1-release.zip`. APK SHA-256: `7e54bfff19b1f7b852fc6a6b11b62977a98eff41c3842649b5e51a734736d94a`.
- **Signing comparison:** APK v2 signing certificate SHA-256 independently extracted from the generated APK is `c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc`, exactly matching the fingerprint recorded from the user's 0.6.0 APK. This verifies update-signature compatibility.
- **Launcher resources:** source contains adaptive launcher icons `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml`, foreground `drawable/nexora_cat_mascot.xml`; manifest references `@mipmap/ic_launcher` and `@mipmap/ic_launcher_round`. The 0.3.1 experimental build did not have these. The 0.6.1 candidate inherits the 0.6.0 icon resources.
- **PR:** #47 remains open/draft, base `beta/0.6.0`; not merged.
- **Validation status:** CI/build/signing/artifact checks passed. Physical-device install, icon display, exact Final Fantasy ROM graphics, and Pokémon FireRed/save regression remain untested. Do not mark Final Fantasy issue resolved until user reports the in-game result.
- **Delivery note:** candidate is now safe to test as an update over 0.6.0 from the signing-certificate and versionCode checks; keep existing app installed and do not uninstall.
- **Issue:** #45 remains open; the framebuffer race fix is plausible but not yet confirmed as the complete root cause.

---

## Latest worklog — Final Fantasy framebuffer synchronization candidate

- **Timestamp:** 2026-12-06 19:30 America/Sao_Paulo (UTC−3).
- **Stage:** investigate Final Fantasy I & II (BR) graphics corruption using the confirmed 0.6.0 product baseline; prepare a narrowly scoped presentation-layer correction.
- **Repository / branch:** `Cartago137/NEXORA` / `fix/final-fantasy-framebuffer-0.6.1`, based on `beta/0.6.0` HEAD `1bacf0c42a61593a7a4f9737f35198e55fea98f7`.
- **Candidate version:** `0.6.1`, `versionCode = 18`; existing user baseline remains 0.6.0 / 17 until a new build is installed and confirmed.
- **Code change:** `MainActivity.kt` now uses one shared monitor for `Bitmap.setPixels` writes and Compose `Canvas.drawImage` reads. This addresses the concrete unsynchronized mutable-Bitmap access found in the 0.6.0 source. Native pixel conversion, mGBA configuration, BIOS flags, dimensions and 256-pixel native pitch are intentionally unchanged.
- **Root-cause confidence:** this is a concrete race and plausible presentation-layer cause, not yet proven to be the cause of the repeated tile corruption. Do not mark Final Fantasy as fixed before the exact ROM is retested on the user's phone.
- **mGBA history check:** issue #1711 described corruption with the OpenGL renderer and was fixed in mGBA 0.9.0 through interruptible HLE BIOS calls. NEXORA pins mGBA 0.10.5 and compiles the software renderer. Therefore the old issue is not direct evidence for changing BIOS flags or renderer configuration in this project.
- **ROM identity:** exact user ROM SHA-256 `1756df8fd521fbc27e778884ed25114650e98ece673240b6eb67cb3f20c03a94`, CRC32 `BF81FAD2`; user confirmed it runs normally in My Boy.
- **Signing evidence:** the user-provided 0.6.0 APK certificate SHA-256 is `c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc`. The rejected 0.3.1 APK has the same certificate fingerprint, so certificate mismatch was not the cause of that rejection; its versionCode 4 was below the installed 17. Compare the new candidate APK certificate to this exact fingerprint before delivery.
- **Build gate:** read this document before compilation; verify candidate branch/HEAD and version metadata; CI, artifact metadata and signing comparison pending. The Android workflow triggers PRs targeting `beta/0.6.0`.
- **PR:** #47 (draft, open), targeting `beta/0.6.0`; https://github.com/Cartago137/NEXORA/pull/47.
- **Validation:** static source edits committed; automated tests/build pending; physical-device Final Fantasy and Pokémon FireRed regression pending.
- **Safety:** no changes to ROM, battery saves, Save State files, or `main`; do not claim the issue is resolved until user confirmation.

---

## Latest worklog — USA-only artwork matching and portrait screen adjustment

- **Timestamp:** 2026-12-06T07:14:11 America/Sao_Paulo (UTC−3).
- **Stage:** Beta 0.6.0 — correct the GBA artwork catalog to use verified USA-region archive filenames only; make the portrait game display draggable and pinch-resizable with saved per-orientation offsets.
- **Repository / branch:** `Cartago137/NEXORA` / `beta/0.6.0`.
- **PR:** #44 (draft; not merged).
- **Changes:** `GameArtwork.kt` uses strict alias matching rather than substring matching, rejects non-USA filenames, corrects filenames against the Libretro GBA Named_Boxarts tree, and prefetches the USA artwork catalog to app-private cache on first Home visit so downloaded covers remain available offline. The catalog intentionally omits Japan/Europe-only titles and entries with no verified USA box art; those keep the NEXORA placeholder.
- **Portrait layout:** added saved per-orientation X/Y offsets for the game display. In Controls > layout editor, drag the preview to reposition it and use a two-finger pinch to resize; “Centralizar tela” resets position and scale. The live portrait player uses the saved offsets. Existing five independent Save State slots and legacy slot-1 migration are preserved.
- **USA source verification:** filenames were checked against the Libretro thumbnails repository tree for Nintendo Game Boy Advance. This verifies archive filenames only; it does not certify commercial copyright ownership or artwork licensing.
- **CI validation:** GitHub Actions run #741 completed successfully on commit `c9c5bc4dfc79074625b0a4e51e9e933fcd6d5be0`; JVM tests, debug APK and signed release APK all succeeded. This is automated build validation, not a physical-device test.
- **Baseline before this change:** branch head `f51be18a9b7ac9a9fb4eaa8791f512a30c42979e`; CI run #739 passed JVM tests and produced debug/release APK artifacts for that earlier source.
- **Outstanding:** bump Android package version to 0.6.0 (versionCode 17), rerun CI, inspect the final APK; Motorola G54 test of five-slot save/load round-trip, app-restart persistence, portrait screen drag/resize persistence, USA artwork matching, first-run prefetch and offline use. A green CI is not physical-device validation.
- **Safety:** PR #44 remains draft; `main` untouched; no public release.

---

## Latest worklog — Five Save State slots

- **Timestamp:** 2026-12-06 06:54:20 America/Sao_Paulo (UTC−3).
- **Stage:** Save State usability correction, based on first user device feedback.
- **Repository / branch:** `Cartago137/NEXORA` / `beta/0.6.0`.
- **PR:** #44 (draft; not merged).
- **User test feedback:** on the user's device, Save State successfully saves and loads, but the UI only exposes one state slot. Link Cable could not be tested; status remains **untested**, not failed.
- **Change commits:** `7ec354a0e563de20fbcf920200a47610034654b3` added five independent per-game files (`slot1` through `slot5`) and a five-row Save/Load interface; `912964a8300c558ef299b9648f217ff3bf3a55e5` adds automatic migration of the previous single save-state file into slot 1 when slot 1 is empty. Empty slots cannot be loaded. Saving/loading remains disabled while Link Cable is connected.
- **Compatibility:** the previous single-slot state is preserved and copied into slot 1 on first launch after updating; the original file is left untouched.
- **Validation:** source changes committed. CI and APK build pending; no claim of compile success for this change yet. User device test after a fresh APK is pending.
- **Visual scope:** no gameplay layout or other screen design changes in this commit.
- **Safety:** PR #44 remains draft; `main` untouched; no public release.

---

## Latest worklog — Restore the previously approved gameplay layout

- **Timestamp:** 2026-12-06 06:52:49 America/Sao_Paulo (UTC−3).
- **Stage:** UI rollback — restore the portrait gameplay layout that preceded the 2026-11-30 clamshell redesign.
- **Repository / branch:** `Cartago137/NEXORA` / `beta/0.6.0`.
- **PR:** #44 (draft; no merge).
- **Reference source:** commit `22164e7cb69fe4521f0bed516f1fdf3c9409dc3e`, immediately before commit `ec9c3a1b45a8dfa8c898b5d3cbf782dba17e520f` introduced the clamshell portrait UI.
- **Change commit:** `bce44b2c4f587067d39ce66b94e883c93d254b68` — restored the simple portrait composition: game frame centered in the available upper area and the established `GbaPortraitControlDeck` below it; removed the clamshell body, hinge/speaker decoration, integrated turbo button, and now-irrelevant shell-color picker.
- **Preserved:** current gameplay/session logic, GBA/GB/GBC detection, shoulder-button visibility rules, configurable touch controls, function menu (Save/Load State, speed, Link Cable, exit), screen aspect-ratio handling, and landscape layout. No emulator/native code was changed.
- **Validation:** source change committed; fresh Android CI and physical Motorola G54 validation are pending. Do not describe the new APK as tested until the fresh run succeeds and device checks are completed.
- **User preference recorded:** the user rejected the purple GBA SP clamshell gameplay screen shown on 2026-12-06 and explicitly requested return to the last approved layout. Do not redesign the gameplay appearance again unless explicitly requested.
- **Safety:** PR #44 remains draft; `main` remains untouched; no release or publication.

---

Last updated: 2026-12-06 06:40:22 America/Sao_Paulo (UTC−3)

## Latest worklog — Beta 0.6.0 preparation

- **Timestamp:** 2026-12-06 06:40:22 America/Sao_Paulo (UTC−3).
- **Stage:** Phase 1 — establish an isolated beta preparation line and audit the 0.5.2 candidate.
- **Repository:** `Cartago137/NEXORA`.
- **Branch created:** `beta/0.6.0`.
- **Starting commit:** `56645702e9c01c360c248a3a09ad81f0951cb6cd` (head of draft PR #37, based on unified PR #33).
- **Commits made on beta branch:**
  - `fc5df1a9b202955651beb5c49027fd26bf30b6af` — restore visible/touchable L/R shoulder controls in portrait GBA shell; hide them for GB/GBC.
  - `e76142e35115653e1fdcc184cf41c4b59934a40e` — enable Android build workflow for pushes and pull requests targeting `beta/0.6.0`.
  - `53d7af58035d0a756de1f24822dce4de953ed36d` — refresh README status from stale 0.4.1 to 0.5.2 candidate / 0.6.0 beta preparation.
- **Baseline CI:** PR #37 candidate commit `56645702e9c01c360c248a3a09ad81f0951cb6cd`, workflow run #713 / ID `46395794715`, conclusion **success**. JVM test step, Debug APK and signed Release APK steps succeeded; artifacts were uploaded. This CI predates the new beta-branch changes.
- **Current validation:** a fresh CI run for the beta branch is **pending**. Motorola G54 physical acceptance is **pending**.
- **Known candidate regression addressed in source:** portrait GBA SP shell had omitted L/R controls even though the previous portrait deck supported them. The beta branch restores the two shoulder controls and keeps them GBA-only. This change is not yet validated on-device.
- **Documentation correction:** README had incorrectly called 0.4.1 the current milestone; it now identifies 0.5.2 as the integrated candidate and 0.6.0 as the beta being prepared.
- **Workflow correction:** the Android Actions workflow did not trigger for the new beta branch; its push and pull-request filters now include `beta/0.6.0`.
- **Pending:** run CI on the latest beta head; inspect build/test output and APK artifacts; review Save State/Load State, GB/GBC/GBA gameplay, screen scaling, audio, controls, rotation and app persistence on Motorola G54; resolve licensing/README details; prepare tester feedback channel.
- **Not included in Beta acceptance yet:** Pokémon Link Cable remains experimental until validated with two physical Android devices and a real game trade.
- **Safety:** no PR was merged; `main` remains untouched. No public release has been created.

---


Last updated: 2026-11-30 (portrait clamshell gameplay update prepared; CI/device validation pending)

This is the durable engineering handoff for the Android NEXORA app. Update it after every meaningful implementation, test, or decision. Do not rely on chat history alone.

## Product identity and scope

- Product: NEXORA Android handheld emulator.
- First-release systems: Game Boy Advance (GBA), Game Boy (GB), and Game Boy Color (GBC).
- UI: Kotlin + Jetpack Compose; native emulation: C/C++ + JNI + mGBA.
- mGBA pinned commit: `26b7884bc25a5933960f3cdcd98bac1ae14d42e2`.
- Languages: Portuguese, English and Spanish.
- Visual identity: NEXORA dark-purple premium gamer UI, original user-drawn cat mascot, restrained pink/violet accents.
- Never merge to `main`, publish a production release, or replace the user's accepted baseline without explicit approval.
- Build success is not physical-device validation.

## Source-control baseline

- Repository: `Cartago137/NEXORA`
- Current unified branch: `feature/nexora-unified-next-release`
- Current draft PR: [#33 — Unify NEXORA Link Cable, gameplay tools and latest interface](https://github.com/Cartago137/NEXORA/pull/33)
- App source release commit: `f9659941cb297757e26e35b2349533f0957a8606`.
- Android app version is `0.4.0` (`versionCode = 4`). Release notes: `docs/RELEASE_NOTES_0.4.0.md`.
- Previous complete green CI: run #475 / `43941142412`, version 0.3.0 (historical only).
- Final NEXORA 0.4.0 CI: run #519 / `43944029339`, source commit `f9659941cb297757e26e35b2349533f0957a8606`; status `success`. All 17 JVM tests passed, debug APK assembled, persistent release signing key prepared, and signed release APK assembled/uploaded.
- Final 0.4.0 debug artifact: `14264167074`.
- Final 0.4.0 signed release artifact: `14265325988`.
- Release artifact ZIP SHA-256: `c01e37c0ee8fde33571adc358ff7976a77e2480fe6f25b38094745556ae21efb`.
- Extracted signed APK SHA-256: `7258c7f33ea12485bedd9589a65ea107c9816f5d309155fde4001f8ed9072fb7`.
- APK contains `arm64-v8a` and `x86_64` native libraries and exports the expected JNI methods for frame rendering, active console dimensions/platform, Link attach and Save State/Load State.
- Historical feature branches and draft PRs are preserved for traceability: Link protocol/SIO (#22–#24), Library (#29), speed/D-pad (#30), and GB/GBC (#20). The unified PR #33 carries the combined work.
- Temporary conflict-check PR #32 was closed; it was not merged.
- No PR is to be merged without explicit user approval.

## Implemented in the unified branch (source integrated; physical validation still pending)

### Console support and video
- mGBA is configured with `M_CORE_GBA=ON` and `M_CORE_GB=ON`.
- `mCoreIsCompatible` detects GBA versus the shared GB/GBC core from the cartridge header; file extensions are not trusted for actual core selection.
- Native framebuffer uses a 256x224 maximum backing buffer and packs the active dimensions into Kotlin's IntArray.
- JNI exposes active width, height and platform.
- Player preserves native aspect ratio: GBA normally 240x160 (3:2); GB/GBC normally 160x144 (10:9).
- GB/GBC player hides GBA-only L/R shoulder controls and disables the GBA Link Cable action.
- ROM import accepts `.gb` and `.gbc` in addition to existing GBA formats.
- Library has All/GBA/GB/GBC filters and compact system labels. The filter currently classifies by filename extension; actual emulation selection uses the ROM header. Persisting detected platform metadata is future work.

### Home, Library and navigation
- Library folders, search, unfiled filter, favorites, pinned games/folders, multi-select, bulk move and safe folder deletion.
- Removing a game from the Library keeps the original file unless the user separately confirms deletion.
- Pinned games/folders remain at the top.
- Mascot appears in launcher/adaptive icon, splash and in-app header.
- Selected game cover art preserves full aspect ratio with `ContentScale.Fit`; no NEXORA overlays or watermarks are placed on cover artwork.
- Portrait uses the established bottom navigation.
- Landscape now uses a vertical navigation rail on the RIGHT edge; the content remains to its left. The Activity handles orientation/screen-size configuration changes so current Compose state and native session are not discarded during rotation.

### Player controls and gameplay function menu
- Runtime emulation speed: 1.0x, 1.5x, 2.0x and 3.0x; default resets to 1.0x for each new game session.
- Frame pacing and Android AudioTrack playback rate are adjusted together.
- D-pad is one continuous gesture surface: finger can drag between directions and diagonals without lifting; only D-pad bits change, preserving held A/B/L/R/START/SELECT.
- One hamburger button opens the compact localized `NEXORA — MENU DE FUNÇÕES` overlay.
- Menu actions: Save State, Load State, speed selector, Link Cable / Pokémon trade, and Exit game.
- Opening the menu pauses frame/audio processing; closing resumes the game. Android Back remains a separate action.
- Save/Load closes the menu after the operation and reports the result.

### Portrait clamshell gameplay update — 2026-11-30
- Replaced the simple portrait control deck with a GBA SP-inspired clamshell composition: upper black display bezel, hinge seam, speaker details, lower D-pad/action-button deck, MENU/SELECT/START and TURBO.
- Portrait shell is opaque, so a selected wallpaper can no longer show through the body/control area. The wallpaper remains behind the shell/outside its edges.
- Shell base color is user-selectable in Settings > Appearance (green, purple, graphite, silver, red, blue). Highlight and shadow tones are derived from the selected base color; the choice is shared between portrait/landscape profiles.
- TURBO toggles between 1.0x and 3.0x. The standard in-game function menu still provides 1.0x/1.5x/2.0x/3.0x.
- GameFrame continues to fit the active native aspect ratio instead of stretching GB/GBC frames to GBA dimensions. The display bezel clips zoomed content to its screen area.
- This update is prepared on `integration/save-state-audio-unified`, layered on the unified development PR #33 through PR #37. It does not change `main`.
- Validation still required: GitHub Actions build/JVM tests, then Motorola G54 checks with Pokémon Yellow, Pokémon Red, and a GBA title. Confirm each image is centered, fully visible, correctly scaled, and never leaks wallpaper into the shell. CI success alone is not physical-device validation.

### Save States
- JNI calls mGBA `mCoreSaveStateNamed` / `mCoreLoadStateNamed` with `SAVESTATE_ALL`.
- Files live in app-private `filesDir/save_states` and use a SHA-256 identifier derived from the imported ROM URI.
- Save writes to a temporary file and atomically replaces the previous state only after successful serialization.
- Native Save/Load refuses while the remote SIO driver is still attached; UI disables the actions during a Link session or teardown.
- Source implementation is integrated. Still required: save → advance → load round-trip; missing/corrupt file behavior; app restart persistence; test on both GBA and GB-family ROMs.

### Pokémon Link Cable
- NXLP v1 bounded binary protocol, incremental TCP decoder and local Wi-Fi TCP host/join on port 38271.
- Four-digit room code, session handshake, player roles, game code and ROM CRC32 identity validation. Both devices must use the exact same ROM/revision.
- JNI queues connect the transport to a custom mGBA GBA MULTI 16-bit SIO driver: P0 host, P1 joiner.
- Link room is accessible from the in-game function menu.
- Native SIO callback never performs socket I/O and no longer blocks on a condition variable. P0 polls the bounded result slot every 2048 GBA cycles with a 4-second timeout.
- P1 fails a pending transfer if the peer disconnects rather than reporting false success.
- Kotlin transport has bounded handshake reads, cancellable host acceptance, tracked pending connect jobs, serialized teardown/reconnect, and Ping/Pong heartbeat with a 10-second response deadline.
- JVM tests cover protocol framing/validation, host/join, incompatible game/ROM rejection, cancellation while hosting, and serial transfer/result transport.
- Important limitation: the direct remote SIO implementation is not proven deterministic distributed lockstep. While SIOCNT is BUSY, a local core may continue advancing until the remote result arrives. A successful build or TCP test does not prove Pokémon trade correctness.

## Required validation and known blockers

The user currently does not have a second phone available. Do not claim an actual Pokémon trade was physically validated.

### Automated
- Run `:app:testDebugUnitTest`.
- Build debug and release APKs; inspect complete Actions logs and artifacts.
- Verify both configured native ABIs and JNI exports.
- Re-run CI after all current Link hardening commits; run #475 predates those changes.
- Review test output and fix every failure, then repeat.

### Motorola G54 (Android 15)
- GBA, GB and GBC ROM loading, frame dimensions/aspect ratio, audio, controls and native battery saves.
- Speed switching 1.0x/1.5x/2.0x/3.0x and audio latency.
- D-pad directional transitions, diagonals, release/cancel and simultaneous buttons.
- Save State/Load State round-trip, corrupt/missing state and app restart.
- Portrait/landscape Home, Library, Settings, right rail, scroll position and game continuity.
- Library filters, folders, pin/favorite, multi-select and safe deletion.
- Mascot icon, splash and artwork caching.

### Two-device Pokémon acceptance
- Two Android devices on the same Wi-Fi, same NEXORA build, same exact Pokémon FireRed ROM/revision.
- Host/join; enter Cable Club on both devices; complete and confirm an actual Pokémon trade.
- Verify both games' battery saves, repeat a second trade, test disconnect during transfer and reconnect.
- If transfer timing or game state diverges, replace the direct asynchronous event approach with a stricter distributed SIO/lockstep design before calling the feature ready.

## Handoff protocol

1. Inspect current PR, branch and Actions before editing.
2. Work in focused stages; after each stage inspect diffs, run relevant tests, fix issues and repeat.
3. Commit all source and documentation changes to the unified feature branch.
4. Record exact commit, CI run, artifacts, tests and remaining physical checks here.
5. Keep PR #33 draft until acceptance criteria are met. Never merge without explicit approval.
6. Clearly distinguish the Android NEXORA app from the separate NEXORA AI Control Center.

## Next engineering steps

1. Keep the 0.4.0 signed APK and source commit aligned; do not replace it with a different build without updating release notes.
2. Continue reviewing native SIO transfer ordering, BUSY/READY, IRQ, player role and disconnect behavior; add native tests where feasible.
3. Validate Save State round-trip and GB/GBC emulation on physical hardware when available.
4. Complete the Motorola G54 regression checklist (speed, audio, D-pad, Library, orientation, mascot and artwork).
5. Complete two-device FireRed Cable Club trade acceptance before describing Pokémon exchange as fully ready.


## Latest worklog — Final Fantasy BIOS/HLE diagnostic 0.6.2

- **Timestamp:** 2026-12-06 20:14:46 America/Sao_Paulo (UTC−3) (GitHub Actions run completed at 23:14:46 UTC).
- **Stage:** isolated diagnostic build prepared for user retest; no fix claimed.
- **User-confirmed baseline:** NEXORA 0.6.1 / versionCode 18, commit `28528730694c509ef8b46f4384adb7b546135b0a`; same Final Fantasy I & II BR ROM (SHA-256 `1756df8fd521fbc27e778884ed25114650e98ece673240b6eb67cb3f20c03a94`, CRC32 `BF81FAD2`).
- **Candidate:** 0.6.2 / versionCode 19, branch `test/ff1-2-hle-bios-0.6.2`, source HEAD `699e9965236a1e48a496ddb9e92fdc1adb4024ed`, draft PR #48.
- **Single runtime diagnostic change:** `options.useBios = true` and `options.skipBios = false`; keeps pinned mGBA 0.10.5, pixel conversion, native pitch, renderer, Compose framebuffer synchronization, controls, saves and app features unchanged.
- **Research basis:** mGBA issue #1711 reports corrupted top rows in Final Fantasy I GBA while talking to NPCs; mGBA 0.9.0 release notes explicitly list interruptible HLE BIOS calls as fixing #1711. Issue #1919 reports separate flicker when text windows open/close, but has no linked fix/milestone in upstream release notes. These reports are similar symptoms, not proof that the user's ROM-specific defect has the same cause.
- **Automated validation:** GitHub Actions run #755 / ID `47714551730`, conclusion **success**; JVM unit tests, debug APK, signed Release APK and uploads all completed successfully.
- **Release artifact:** artifact ID `16015405052`; extracted APK SHA-256 `4dfe5eec281dad0d26a20c74ece7e86162381c1b0727a71400af006f1e57823c`. APK version/package/ABIs are sourced from the build config: `com.nexora.app`, version 0.6.2 / code 19, `arm64-v8a` and `x86_64`.
- **Signing:** extracted APK signing certificate SHA-256 verified as `c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc`, matching the installed 0.6.1 baseline certificate. Update installation should preserve app data and saves.
- **Physical test:** pending user retest with the exact same Final Fantasy BR ROM. Do not merge PR #48, mark the defect fixed, or publish stable release until user confirms. If graphics remain corrupted, discard the BIOS hypothesis and investigate the native framebuffer output/transfer and the game-specific rendering path.
