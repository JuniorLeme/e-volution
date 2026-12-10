# e-Volution

App Android (Kotlin) para registrar treinos, guardar o histórico e analisar ganhos e metas. Objetivo central: ajudar o usuário a **não estagnar** em carga nem em exercícios.

- Repositório: https://github.com/JuniorLeme/e-volution
- `applicationId`: `br.com.juniorleme.evolutionx`
- Idioma da interface e dos textos: português do Brasil (strings sempre em recursos, nunca no código)

## Autorização de Git (vale só para este repositório)

O dono do projeto autoriza o Claude a, **neste repositório e sem pedir confirmação a cada vez**:

- criar commits;
- fazer `git push` para `origin`, na `main` ou em branches de trabalho.

Limites que continuam valendo:

- Nunca usar `push --force`, `--force-with-lease`, `reset --hard` em commits já enviados ou qualquer reescrita de histórico sem pedido explícito.
- Nunca apagar branches ou tags remotas, nem alterar configurações do repositório no GitHub.
- Nunca commitar segredos (chaves, `keystore`, `local.properties`, tokens) nem backups ou dados pessoais de treino (arquivos JSON exportados pelo app).
- Commits pequenos e focados, de preferência um por ticket (ou parte coerente dele), com mensagem curta em português que cite o número do ticket (ex.: `05: registrar séries com gravação imediata`).
- Rodar os testes antes de enviar; não enviar código que não compila ou com a CI quebrada.
- Esta autorização não se estende a nenhum outro repositório.

## Fonte da verdade

- Tickets: `.scratch/e-volution/issues/NN-*.md` (23 tickets, cada um com seus bloqueios e critérios de aceite). Trabalhe um ticket por vez, na ordem das dependências, e marque os critérios concluídos.
- Especificação visual (**v2.0, base principal de UI/UX**): `docs/e-Volution_Especificacao_Tecnica_UI_UX_v2.0.pdf`. As interfaces são citadas nos tickets por ID (UI-01 a UI-44). As páginas 28–30 definem a direção artística: preto mineral e verde-lima (#C6FF00), cards de destaque chanfrados (`CutCornerShape(16.dp)`), cards comuns com raio 12 dp, campos com raio 8 dp, sheets com 28 dp, Roboto Condensed Bold em títulos e métricas, Roboto no texto, itálico só na marca, diagonais e o "V" apenas em áreas livres. Os componentes se chamam `Evolution*` (ex.: `EvolutionScaffold`).
- Especificação funcional: documento "e-Volution — Especificação v1" no projeto Insights do Claude.

## Arquitetura

- Kotlin, Jetpack Compose + Material 3, MVVM, Room, Hilt, Navigation Compose, DataStore, WorkManager, kotlinx.serialization. minSdk 26. Celular como alvo principal; tablets, dobráveis e paisagem entram pelo layout adaptativo (ticket 23).
- Módulo único, com os pacotes `data`, `domain` e `ui`.
  - `domain` é **Kotlin puro** (sem Android) e concentra progressão dupla, estagnação, 1RM e avaliação de bloco. Desenvolva com TDD.
  - `ui` tem uma pasta por funcionalidade com `Screen`, `ViewModel`, `UiState` e `UiEvent`. A UI não acessa DAOs nem calcula progressão.
- Dados locais (local-first). Sem conta, backend ou sincronização.
- PRs, 1RM, volume e gráficos são derivados por consulta, nunca armazenados. O retrato de fechamento de bloco é a única exceção e fica congelado.

## Regras de domínio que não podem ser violadas

- Cada série é gravada no banco no instante em que é confirmada; o feedback na tela só aparece após o sucesso.
- Aquecimento nunca entra em PR, 1RM, volume de trabalho ou comparação de blocos.
- 1RM pela fórmula de Epley, ignorando séries acima de 12 repetições.
- Treino livre não avança a fila do programa.
- Exercício com histórico só pode ser arquivado, nunca apagado.
- Edições retroativas no histórico não alteram em silêncio um fechamento de bloco já aceito.
- Estado de um exercício ou meta sempre combina texto, símbolo e cor.

## Ambiente de build

- A sessão do Claude não alcança Gradle, Maven nem o SDK do Android (hosts bloqueados). A validação do build e dos testes é feita pela CI do GitHub (`.github/workflows/ci.yml`): empurre para um branch de trabalho, espere a CI e só então leve para a `main`.

## Qualidade

- Previews (`@Preview`) nos temas claro e escuro para cada componente.
- Acessibilidade: áreas de toque de pelo menos 48 dp, contraste 4,5:1, rótulos para TalkBack, tabela de séries que se reorganiza com fonte ampliada.
- Testes unitários na CI; Room instrumentado; testes de UI só nos fluxos críticos (iniciar treino, registrar série, finalizar).
