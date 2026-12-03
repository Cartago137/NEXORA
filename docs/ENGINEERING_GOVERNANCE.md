# NEXORA — Governança de Engenharia e Plano de Auditoria

**Status:** documento de referência de desenvolvimento  
**Última revisão:** 2026-12-03  
**Repositório:** Cartago137/NEXORA

Este documento registra as decisões de engenharia tomadas após a avaliação crítica do NEXORA. Ele complementa o README e não declara como concluído nenhum recurso que ainda dependa de validação.

## 1. Princípios obrigatórios

1. **Estabilidade antes de expansão:** corrigir regressões e riscos de arquitetura antes de adicionar funcionalidades não essenciais.
2. **Uma fonte de verdade:** cada recurso deve ter uma implementação canônica, uma issue de acompanhamento e critérios objetivos de aceite.
3. **Implementado não significa validado:** distinguir código presente, compilação, testes automatizados e validação em aparelho físico.
4. **Mudanças pequenas e revisáveis:** preferir PRs focadas, com escopo limitado e testes próprios.
5. **Preservar o que funciona:** não substituir ou remover recursos existentes sem inventário, justificativa e teste de regressão.
6. **Nenhum merge destrutivo automático:** branches e PRs existentes não devem ser fechadas, rebaseadas à força ou mescladas apenas para reduzir a quantidade. Primeiro mapear dependências e confirmar o conteúdo.
7. **Compatibilidade documentada:** declarar separadamente versões Android, ABIs e aparelhos efetivamente testados.

## 2. Estado de referência

A branch `main` é a linha estável e deve permanecer conservadora. A auditoria anterior encontrou nela uma aplicação Android com Kotlin, Jetpack Compose, JNI, C/C++ e integração mGBA. A linha principal consultada ainda não contém toda a consolidação GBA/GB/GBC e a experiência visual das branches de desenvolvimento.

A linha unificada descrita na PR de consolidação inclui trabalho substancial em:
- GBA, GB e GBC;
- biblioteca, filtros, pastas, favoritos e fixados;
- controles touch, gestos contínuos e velocidades;
- Save States;
- áudio e sincronização;
- protocolo Link Cable e transporte Wi-Fi;
- localização da interface.

Esses itens continuam sujeitos a validação de integração e, quando dependem de hardware/rede, validação física. Em particular, o Link Cable não deve ser anunciado como funcionalmente concluído antes de uma troca real entre dois dispositivos e verificação dos dois saves.

## 3. Riscos prioritários identificados

### P0 — Integridade da linha de desenvolvimento
Há muitas branches e pull requests abertas com áreas de sobreposição. A PR unificada é extensa e outras PRs dependem dela ou tratam de áreas que também aparecem nela. Isso aumenta o risco de conflitos, duplicação e regressões.

**Regra:** criar um mapa de dependências antes de consolidar. Não mesclar PRs grandes em sequência sem verificar a base, os commits incluídos e os arquivos sobrepostos.

### P0 — Validação real do emulador
Build verde e testes JVM não comprovam áudio estável, desempenho contínuo, salvamento confiável, compatibilidade de controles ou multiplayer real.

**Regra:** cada release precisa de uma matriz de testes por aparelho, Android, ABI, sistema emulado e cenário.

### P1 — Concentração de responsabilidades
A inspeção de `MainActivity.kt` encontrou navegação, telas, ciclo do jogador, renderização, áudio, controles e biblioteca concentrados em um arquivo grande.

**Direção:** decompor gradualmente por responsabilidade, sem reescrever tudo de uma vez:
- navegação e shell do aplicativo;
- Home e biblioteca;
- sessão de jogo e ciclo de vida;
- renderização de vídeo;
- pipeline de áudio;
- entrada e mapeamento de controles;
- persistência e configurações;
- integração JNI/core.

Não criar módulos Gradle prematuramente. Primeiro estabelecer limites claros e interfaces testáveis; modularizar quando houver benefício comprovado.

### P1 — Pipeline de vídeo e concorrência
O caminho inspecionado usa framebuffer de 240×160, transferência JNI e atualização de Bitmap por quadro. Áudio e execução de frames também precisam ser avaliados quanto à contenção no acesso ao core.

Isso é um **alvo de medição**, não uma causa raiz confirmada.

**Direção:** instrumentar tempos de execução, cópias, atrasos, underruns de áudio e frames perdidos antes de otimizar. Evitar otimizações especulativas.

### P1 — Licenças e documentação
A licença do aplicativo NEXORA precisa de decisão explícita do mantenedor. Licenças e avisos de componentes de terceiros devem ser mantidos e atribuídos corretamente. Não escolher uma licença para o projeto sem autorização do proprietário.

## 4. Organização recomendada do fluxo Git

Estratégia desejada, a adotar gradualmente:
- `main`: linha estável, reproduzível e validada;
- uma linha de integração para a próxima versão (por exemplo, `develop`, se aprovada e criada);
- `feature/*`: uma funcionalidade delimitada;
- `fix/*`: uma correção delimitada;
- `docs/*`: documentação e governança.

Não criar uma branch de integração paralela sem antes definir qual PR/branch atual será sua base canônica. Não renomear nem apagar branches existentes durante a auditoria.

Toda PR deve informar:
- objetivo e escopo;
- branch-base e dependências;
- arquivos/áreas afetados;
- comportamento anterior e novo;
- testes executados e resultados;
- testes físicos pendentes;
- riscos e plano de reversão.

## 5. Critérios mínimos de conclusão

Um recurso só pode ser marcado como concluído quando:
1. o código está integrado à linha definida;
2. build relevante passa;
3. testes automatizados relevantes passam;
4. regressões relacionadas são verificadas;
5. documentação é atualizada;
6. validação física é registrada quando o recurso depende de dispositivo, áudio, toque, sensores, armazenamento ou rede.

Usar estados explícitos:
- **Planejado**
- **Em desenvolvimento**
- **Compilado**
- **Testado automaticamente**
- **Validado em aparelho**
- **Concluído**

## 6. Plano de execução priorizado

### Fase A — Governança e inventário
- [x] Registrar princípios de engenharia e critérios de aceite.
- [x] Inventário inicial das PRs candidatas e suas relações de base.
- [x] Identificar a linha canônica candidata da próxima versão.
- [ ] Completar o inventário de todas as branches e comparar conteúdos exclusivos.
- [ ] Definir matriz de compatibilidade e validação.

### Fase B — Diagnóstico e estabilidade
- [ ] Criar diagnóstico de FPS, frame time, áudio, memória e estado do core.
- [ ] Reproduzir e medir stutter/chiado antes de alterar o pipeline.
- [ ] Testar Save State: salvar, encerrar processo, reabrir, carregar e comparar estado.
- [ ] Testar saves normais sem perda ou corrupção.
- [ ] Validar entrada touch contínua e múltiplos botões simultâneos.

### Fase C — Arquitetura sustentável
- [ ] Separar sessão de jogo, renderização, áudio, entrada e persistência.
- [ ] Definir contratos Kotlin/JNI e ownership/threading do core.
- [ ] Adicionar testes unitários para regras independentes da UI.
- [ ] Avaliar modularização Gradle somente após estabilizar os limites.

### Fase D — Consolidação do produto
- [ ] Integrar GBA/GB/GBC com detecção e dimensões corretas.
- [ ] Consolidar biblioteca e preferências sem duplicação.
- [ ] Finalizar tela de jogo ajustável em retrato e paisagem.
- [ ] Validar Link Cable em dois aparelhos reais antes de declarar pronto.

## 7. Matriz mínima de validação física

Registrar aparelho, versão Android, ABI, versão do app, ROM legal de teste, resultado e evidência.

| Área | Cenário mínimo |
|---|---|
| Inicialização | abrir, sair, voltar do background e retomar |
| GBA | iniciar, jogar por 20 minutos, pausar e retomar |
| GB/GBC | proporção, dimensões, cores e áudio |
| Áudio | 1x, 1.5x, 2x e 3x; procurar underruns/chiado |
| Save normal | salvar, encerrar processo, reabrir e conferir |
| Save State | salvar slot, reiniciar app, carregar e conferir |
| Controles | toque, arraste contínuo, diagonais e botões simultâneos |
| Orientação | retrato/paisagem e persistência dos layouts |
| Biblioteca | importar, remover, pasta, favorito, fixado e capa |
| Multiplayer | dois aparelhos, mesma rede, handshake, sessão real e ambos os saves |

## 8. Ideias futuras — não bloquear a estabilização

Após as fases prioritárias, avaliar:
- perfis de controles por jogo e orientação;
- metadados e capas com edição manual;
- backups e exportação/importação de saves;
- estatísticas locais de tempo de jogo;
- suporte ampliado a controles Bluetooth/USB;
- filtros gráficos opcionais e leves;
- screenshots e galeria;
- conquistas locais;
- arquitetura extensível para outros núcleos, somente após GBA/GB/GBC estarem sólidos.

## 9. Regra de decisão para novas propostas

Avaliar cada proposta por utilidade, viabilidade, impacto no desempenho, compatibilidade, manutenção, risco de regressão e prioridade. Classificar como:
- **Aprovada**
- **Aprovada com ressalvas**
- **Adiar**
- **Rejeitada**

A aprovação de uma ideia não autoriza automaticamente implementação, merge ou remoção de código. O mantenedor deve poder revisar mudanças de escopo e integração.


## 10. Inventário inicial das PRs — 2026-12-03

Este snapshot registra o estado consultado no GitHub em 2026-12-03. Ele cobre as PRs mais diretamente relacionadas à próxima versão e não substitui a comparação de todas as branches.

| PR | Base → head | Escopo observado | CI observado | Decisão atual |
|---|---|---|---|---|
| #33 | `main` → `feature/nexora-unified-next-release` (`d0ff964`) | 79 arquivos; consolidação do app GBA/GB/GBC, biblioteca, controles, áudio, Save States e Link Cable | Android build #698: success | Linha-base candidata da próxima versão |
| #37 | PR #33 → `integration/save-state-audio-unified` (`5664570`) | 9 arquivos; shell retrô, ajustes de áudio/Save State e persistência de aparência | Android build #713: success | Camada incremental sobre #33; revisar antes de integrar |
| #30 | `feature/library-folders` → `feature/player-speed-and-touch-gestures` (`08d164a`) | 13 arquivos; navegação, menu de jogo e gestos/velocidade | Android build #719: success | Linha paralela; comparar com #33/#37 antes de aproveitar mudanças |
| #42 | `main` → `docs/engineering-governance` (`e2b01f8`) | Documento de governança | Não exige build Android | Revisão documental independente |

### Dependências e sobreposições

- #37 é explicitamente baseada na head da #33. As duas alteram `app/build.gradle.kts`, `app/src/main/cpp/native_bridge.cpp` e `app/src/main/java/com/nexora/app/MainActivity.kt`, além de documentação. A ordem de revisão deve respeitar #33 antes de #37.
- #30 usa uma base diferente (`feature/library-folders`) e não deve ser mesclada diretamente na cadeia #33 → #37. Seus recursos devem ser comparados e portados seletivamente somente se ainda não estiverem presentes na linha candidata.
- #42 é isolada em documentação e pode ser revisada separadamente.
- A branch `main` consultada aponta para `03c18c0`; deve permanecer intacta até que os gates da linha candidata sejam satisfeitos e o mantenedor autorize a integração.

### Evidência e limites

Os workflows #698, #713 e #719 terminaram com conclusão `success`. Isso comprova que esses commits passaram pelo workflow Android observado; não comprova instalação/execução correta no aparelho nem valida áudio, Save State, GB/GBC ou multiplayer real.

A revisão estática da #37 identificou alterações em:
- uso de `PlaybackParams.setSpeed` com fallback para `setPlaybackRate`;
- abertura do arquivo temporário de Save State com `O_RDWR`;
- substituição do deck retrato pelo console clamshell e opção TURBO;
- sincronização da cor do console entre perfis de orientação.

Essas alterações foram registradas como pontos de revisão, não como defeitos confirmados. A correção de Save State precisa de teste de ciclo completo em aparelho; áudio precisa de medição nas quatro velocidades; layout precisa de verificação física em retrato/paisagem.

### Próxima sequência

1. Completar o inventário de PRs e branches que possam conter trabalho exclusivo.
2. Revisar estaticamente #33 e #37, começando pelos arquivos JNI, ciclo de vida do core, áudio e persistência.
3. Corrigir problemas comprovados em PRs pequenas, mantendo a cadeia de dependência.
4. Só então iniciar a decomposição incremental de `MainActivity.kt` e a instrumentação de desempenho.
5. Não mesclar em `main` nem declarar release pronta sem validação física e autorização explícita.
