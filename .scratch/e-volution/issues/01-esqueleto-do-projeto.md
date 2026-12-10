# 01: Esqueleto do projeto

**What to build:** o app e-Volution compila, instala e abre a tela Hoje vazia (UI-01) com a barra de navegação de 4 destinos (Hoje, Progresso, Metas, Biblioteca; UI-02) que preserva o estado de cada aba. Tema claro, escuro e "seguir o sistema" com a identidade da Especificação UI/UX **v2.0** (p. 3–4 e 28–30): verde-lima, preto mineral, painéis chanfrados e Roboto Condensed. Engrenagem em Hoje abre uma Configurações mínima (só tema, UI-41). Os componentes base já existem para as próximas fatias reutilizarem.

**Blocked by:** None (can start immediately).

**Status:** ready-for-agent

- [x] Nome do app "e-Volution", `applicationId` `br.com.juniorleme.evolutionx`, minSdk 26, celular como alvo principal
- [x] Jetpack Compose + Material 3, Hilt, Room (banco com uma tabela técnica mínima, esquema versionado), Navigation Compose, DataStore, kotlinx.serialization
- [x] Pacotes `data` (local, repository, backup), `domain` (model, repository, usecase, progression, Kotlin puro) e `ui` (theme, navigation, components e uma pasta por funcionalidade)
- [x] Tema v2.0: escuro (Primary #C6FF00, onPrimary #192300, Background #101114, Surface #191B20, Container #262930) e claro (Primary #466500, Background #F5F6F8, Primary Container #E7F7B1), com as cores semânticas (evolução, estagnação, regressão, informação, recorde) e variantes escuras no tema claro; seletor Claro/Escuro/Sistema em Configurações
- [x] Formas centralizadas em `ui/theme`: cards de destaque `CutCornerShape(16.dp)`, cards `RoundedCornerShape(12.dp)`, campos 8 dp, sheets 28 dp
- [x] Roboto Condensed Bold em títulos e métricas, Roboto no texto, itálico só na marca, números tabulares; escala tipográfica da p. 4
- [x] Componentes base: EvolutionScaffold, EvolutionTopAppBar, EvolutionNavigationBar (indicador em pílula verde-lima), PrimaryActionButton, EmptyState, ErrorState, LoadingSkeleton, ConfirmActionDialog, mais a marca em V (BrandMark)
- [x] Hoje no estado inicial (UI-01): "Sua evolução começa aqui" com "Criar programa" e "Iniciar treino livre"
- [x] Ícone adaptativo com o V simplificado; edge-to-edge e WindowInsets corretos; barra de navegação com 80 dp + insets
- [x] Strings centralizadas em pt-BR; @Preview claro e escuro nos componentes
- [x] Um teste unitário rodando na CI (GitHub Actions) com o build verde
- [x] Especificação UI/UX v2.0 (PDF) versionada em `docs/`
- [ ] Verificação visual em aparelho ou emulador (a sessão do Claude não executa o app; a CI só compila e roda os testes)
