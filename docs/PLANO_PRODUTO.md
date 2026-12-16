# NEXORA | Plano de produto e design

15/12/2026 · Brasília · PR #52 · feature/retro-hud-0.6.6 · referência de código 5035f36

**Prioridade permanente** — Quem abre uma tela pela primeira vez deve conseguir identificar o que pode fazer, onde tocar e o que aconteceu depois. Cada recurso novo precisa passar por esse teste.

## O que já sabemos

A Home da 0.6.5 foi aprovada. O usuário confirmou que o Save State funciona, sem especificar a versão ou detalhar cada espaço. Preservar os cinco espaços manuais, os saves internos dos jogos e a assinatura. A 0.6.6 compilou com ajustes de tela, capas, carcaça e controles. A avaliação visual no aparelho continua aberta. As propostas abaixo ainda não foram implementadas nesta etapa.

## Ordem de trabalho

### 1. Facilitar o primeiro uso e proteger o progresso

- **Início** — manter a Home aprovada. Sem jogos, destacar “Adicionar jogos” e explicar “Escolha um arquivo ou uma pasta”. Após importar, exibir o que entrou e oferecer “Jogar”. Reservar “Continuar de onde parei” para quando existir um ponto recuperável. Um item recente sozinho não garante retomada.
- **Durante a partida** — manter um único menu ☰. Mostrar “Voltar ao jogo”, “Salvar agora”, “Carregar progresso” e “Velocidade · 1×”. Reunir ajustes de tela, controles e conexão em uma segunda área. Manter “Sair do jogo” separado. Exibir o resultado de cada ação, inclusive falhas.
- **Primeira entrega proposta** — no menu de salvamento, mostrar cinco espaços com imagem da partida, número, data e hora. Aceitar arquivos antigos sem imagem. Espaço vazio só permite salvar. Um toque em “Proteger” impede substituição e exclusão até desbloqueio explícito. Confirmar substituições com número e data. A mensagem “Salvo no espaço 2” só aparece após gravação bem-sucedida.
- **Critérios de teste** — salvar cenas distintas em 1 e 5, proteger 1, fechar o app, reabrir e conferir as duas cenas. Repetir nos demais espaços. Simular falta de armazenamento e imagem ausente. Em caso de falha manter a cópia anterior. Conferir que o save interno permanece acessível.

### 2. Personalização sem confusão

- **Controles** — começar pelo que a pessoa quer mudar. “Mover botões”, “Tamanho e transparência” e “Ajustar tela”. Prévia ao vivo com indicação “Em pé” ou “Deitado”. Mostrar o valor selecionado, oferecer “Cancelar” e “Restaurar padrão” apenas para a orientação em edição. Testar se a prévia corresponde ao jogo em GB/GBC e GBA.
- **Aparência** — grafite e roxo, gato e composição da Home preservados. Manter a carcaça inspirada no SP em pé e no Micro deitado. Conferir contraste, fonte ampliada, áreas de toque, recortes de tela e acesso com leitor de tela. Usar texto junto dos ícones ambíguos. Não depender só da cor para indicar seleção.
- **Biblioteca e histórico** — simplificar cartões, manter capa inteira e nome. Dar acesso a pastas, busca e favoritos sem repetir botões em cada capa. Se faltar um arquivo, oferecer “Localizar jogo”. Confirmar identidade antes de reassociar saves. Testar títulos iguais em pastas diferentes e histórico A/B/A sem duplicação.
- **Controle físico** — depois da prévia, propor mapeamento guiado, teste de botões e perfis opcionais por jogo. Reconectar ou desconectar sem perder o acesso ao menu por toque.

### 3. Recuperação e conveniência

- Antes de carregar, criar ponto temporário para “Desfazer carregamento”. Se falhar, avisar que não será possível desfazer. Invalidar ao trocar de jogo. Testar também se o save interno se mantém íntegro.
- Retomada automática opcional em espaço próprio, separado dos cinco manuais. Registrar jogo, data e compatibilidade com o núcleo. Se estiver inválido, manter acesso aos demais salvamentos e à abertura normal.
- Backup local com prévia do conteúdo, validação e confirmação antes de restaurar. Só avaliar sincronização depois de definir como recuperar versões conflitantes.
- Avaliar retrocesso de poucos segundos com limite de memória e medições de bateria, áudio e tempo de quadro. Evitar alterar a linha do tempo durante uma conexão Link Cable.

## Estabilidade em paralelo

- Em cada versão, conferir o registro de continuidade, versão instalada confirmada, pacote, certificado e artefato. Registrar separadamente compilação, teste em aparelho e aprovação.
- Revalidar imagem proporcional e centralizada em GB/GBC/GBA, rotação, direcional contínuo, multitouch, áudio, pausa, retorno e velocidades 1×, 1,5×, 2× e 3×. Comparar o mesmo jogo e aparelho antes e depois.
- Manter diagnóstico de Final Fantasy I & II separado das mudanças visuais. Link Cable exige teste de conexão, troca, interrupção e recuperação em dois aparelhos para confirmar estabilidade.
- Teste de clareza sem instruções externas — pedir para adicionar um jogo, jogar, ajustar os botões, salvar e retomar. Anotar primeiro toque errado, hesitações e pedidos de ajuda. Corrigir a tela onde surgiu a dúvida antes de adicionar novos atalhos.

## Referências de produto consultadas

| Emulador | Recurso observado | Aplicação proposta |
| --- | --- | --- |
| [Delta](https://faq.deltaemulator.com/using-delta/save-states) | Proteção e prévia de estados | Tornar a proteção visível no cartão |
| [RetroArch](https://docs.libretro.com/guides/xmb-menu-map/) | Desfazer salvamento e carregamento, retrocesso | Começar por desfazer carregamento e medir custo do retrocesso separadamente |
| [Lemuroid](https://github.com/Swordfish90/Lemuroid/blob/master/fastlane/metadata/android/en-US/full_description.txt) | Retomada automática, indexação de jogos e suporte a controle físico | Retomar com segurança, facilitar importação e configuração |
