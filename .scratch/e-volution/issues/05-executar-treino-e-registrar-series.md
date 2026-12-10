# 05: Executar treino e registrar séries

**What to build:** a tela Hoje mostra "Próximo: Treino X" e, ao iniciar, abre a execução em tela cheia (sem barra de navegação) onde cada série é confirmada com um toque, pré-preenchida, e gravada na hora. Ao finalizar, aparece o resumo da sessão e a fila A→B→C avança. Também existe treino livre (UI-13, UI-14, UI-15, UI-17; p. 5, 8, 9 e 10).

**Blocked by:** 04

**Status:** ready-for-agent

- [x] Hoje: card do próximo treino (rotina, exercícios, duração estimada), "Iniciar treino" e "Iniciar treino livre"; fila rotativa que só avança ao finalizar (UI-13)
- [x] Execução: cabeçalho com tempo decorrido e séries feitas, exercício N de M, tabela Série / Anterior / kg / Reps / OK, navegação "Próximo exercício" (UI-14)
- [x] Tipos de série **aquecimento** e **trabalho**, visualmente distintos; "+ Adicionar série"
- [x] Pré-preenchimento com os valores da última sessão do exercício; o usuário pode editar carga e repetições antes e depois de confirmar
- [x] Confirmar grava no Room **antes** do feedback; falha de gravação mostra erro com "Tentar novamente"
- [x] Foco avança após confirmar; uso confortável com uma mão (áreas de toque ≥ 48 dp)
- [x] Treino livre: adicionar exercícios sem programa e **sem avançar a fila** (UI-15)
- [x] Resumo da sessão: duração, séries, volume e botão "Voltar para Hoje", mostrando o próximo treino da fila (UI-17). A contagem de recordes aparece após o ticket 09
- [x] Tabela de séries se reorganiza com fonte ampliada; rótulos para TalkBack
- [x] Testes de ViewModel (fila, pré-preenchimento, gravação)
