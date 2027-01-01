# NEXORA para iPhone · 0.1.0 (1)

Versão de desenvolvimento para iPhone arm64 com iOS 17 ou posterior. O aparelho de referência é o iPhone 11 com iOS 27.3.1. O aplicativo é independente da instalação Android.

## Primeiro teste

1. Extraia o ZIP do GitHub Actions e assine o NEXORA.ipa ao instalar pelo AltStore Classic. Não envie credenciais da Apple ao projeto.
2. Use **Importar** para selecionar arquivos próprios .gb, .gbc e .gba descompactados. Arquivos idênticos usam a mesma pasta mesmo se forem renomeados. O título vem do primeiro nome importado.
3. Se tiver progresso de outro aparelho, mantenha o dedo sobre o jogo antes de jogar e escolha **Importar .sav**. Confira a versão do jogo antes de selecionar o arquivo. O app não converte estados rápidos do Android nem verifica a correspondência do save. Guarde o original. Se já houver dados na memória do cartucho, o menu oferece **Exportar .sav**. Exporte cada jogo para uma pasta diferente, pois o nome padrão é battery.sav.
4. Toque no ícone de foto para escolher uma capa, ou na estrela para favoritar. O histórico registra jogos abertos com sucesso.
5. Use o botão de três linhas para pausar, alterar a velocidade, silenciar, salvar, carregar ou sair. Acima de 1× o áudio fica suspenso. Salve pelo menu do próprio jogo para transferir progresso entre dispositivos.
6. Antes de apagar o app, exporte os saves. Os arquivos ficam no armazenamento local do app. Não há sincronização automática.

## Verificação no aparelho

- Testar uma ROM por plataforma nas duas orientações. Conferir a imagem inteira em 10:9 para GB/GBC e 3:2 para GBA.
- Deslizar entre diagonais mantendo A ou B pressionado. Alternar apps e confirmar que o jogo volta pausado.
- Salvar em cada espaço, avançar e carregar. Verificar também o save do cartucho após voltar à biblioteca e reabrir o app.
- Observar volume, atrasos, aquecimento e fluidez ao mudar a velocidade. Link Cable e download automático de capas ainda não fazem parte desta versão.

## Compilação

Em um Mac com Xcode, Git e CMake, rode `bash ios/build.sh` na raiz. O fluxo do GitHub usa macos-15-intel. O script valida o hash da revisão do mGBA, remove a configuração de alvo macOS para a compilação cruzada, executa testes sintéticos no host, compila para arm64 e gera o pacote sem assinatura de distribuição. Não são incluídas ROMs ou BIOS proprietárias.

O script liga mGBA 0.10.5 estaticamente, incluindo blip_buf e inih. As licenças ficam em licenses no pacote. O código da integração está nesta pasta. Para recompilar com alterações na biblioteca, aplique-as na cópia de mgba no script após a conferência do commit e antes de build_core. Revisar as obrigações de distribuição de código e religação antes de uma publicação. Consulte [os avisos](../docs/THIRD_PARTY_NOTICES.md).
