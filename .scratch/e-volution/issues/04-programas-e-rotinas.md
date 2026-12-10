# 04: Criar programa e rotinas

**What to build:** na Biblioteca, o usuário cria um programa a partir de um modelo (ABC, Upper/Lower, Full body) ou em branco, edita as rotinas, configura cada exercício da rotina e ativa o programa (UI-07 a UI-12; p. 11–13). A tela Hoje sem programa mostra o primeiro acesso com "Criar programa" e "Iniciar treino livre" (p. 9).

**Blocked by:** 02

**Status:** ready-for-agent

- [x] Lista de programas com o ativo em destaque e os demais abaixo (UI-07)
- [x] Seleção de modelo (ABC, Upper/Lower, Full body, em branco) e fluxo: modelo → nome → rotinas → exercícios → revisar → salvar → ativar (UI-08, UI-09)
- [x] Editor de rotina: nome, ordem dos exercícios por arrastar e soltar **com** alternativa de mover acima/abaixo (UI-10)
- [x] Seleção de exercícios pesquisável (UI-11)
- [x] Configuração por exercício em painel inferior: séries de trabalho, aquecimento opcional, faixa de repetições (mínimo ≤ máximo), incremento (oculto em só-reps) e descanso padrão (120/90/60 s por tipo, editável) (UI-12)
- [x] Só um programa ativo por vez
- [x] Primeiro acesso em Hoje com as duas ações (Criar programa, Iniciar treino livre)
- [ ] Teclado decimal pt-BR nos campos numéricos, estados vazio/erro, previews claro e escuro  <!-- teclado e estados feitos; previews claro/escuro das telas ficam para a rodada final de qualidade -->
- [x] Voltas por bloco ficam para o ticket 11
