# 01: Esqueleto do projeto

**What to build:** o app e-Volution compila, instala e abre a tela Hoje vazia (UI-01) com a barra de navegação de 4 destinos (Hoje, Progresso, Metas, Biblioteca; UI-02) que preserva o estado de cada aba. Tema claro, escuro e "seguir o sistema" com os tokens de cor e a tipografia da Especificação UI/UX (p. 3–4), engrenagem em Hoje abrindo uma Configurações mínima (só tema, UI-41). Os componentes base já existem para as próximas fatias reutilizarem. A especificação UI/UX em PDF passa a ser versionada junto ao código para consulta de todos os tickets.

**Blocked by:** None (can start immediately).

**Status:** ready-for-agent

- [ ] Nome do app "e-Volution", `applicationId` `br.com.juniorleme.evolutionx`, minSdk 26, só celular
- [ ] Jetpack Compose + Material 3, Hilt, Room (banco vazio, com esquema versionado), Navigation Compose, DataStore, kotlinx.serialization
- [ ] Pacotes `data` (local, repository, backup), `domain` (model, repository, usecase, progression, Kotlin puro) e `ui` (theme, navigation, components e uma pasta por funcionalidade com Screen, ViewModel, UiState e UiEvent)
- [ ] Tema claro e escuro com a paleta da p. 3 e cores semânticas (evolução, estagnação, regressão, informação, recorde); cor dinâmica do Android opcional; seletor Claro/Escuro/Sistema em Configurações
- [ ] Roboto e Roboto Condensed, escala tipográfica da p. 4, números tabulares
- [ ] Componentes base: EvolutScaffold, EvolutTopAppBar, EvolutNavigationBar, PrimaryActionButton, EmptyState, ErrorState, LoadingSkeleton, ConfirmActionDialog
- [ ] Edge-to-edge e WindowInsets corretos; barra de navegação com 80 dp + insets
- [ ] Strings centralizadas em pt-BR; @Preview claro e escuro nos componentes
- [ ] Um teste unitário rodando na CI (GitHub Actions) com o build verde
- [ ] Especificação UI/UX (PDF) adicionada ao repositório
