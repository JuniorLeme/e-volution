# 09: Gráfico por exercício, 1RM e recordes pessoais

**What to build:** a aba Progresso (segmento Exercícios) mostra, para o exercício escolhido, o gráfico de carga máxima ou 1RM estimado ao longo do tempo, com recorde pessoal e última evolução. Recordes são detectados automaticamente e celebrados sem bloquear o treino (UI-22, UI-23; p. 5 e 15).

**Blocked by:** 05

**Status:** ready-for-agent

- [ ] Seletor de exercício; alternância Carga máxima / 1RM estimado; períodos 1M, 3M, 6M, 1A e Tudo; toque no ponto mostra valor, unidade e sessão
- [ ] 1RM por Epley (carga × (1 + reps/30)), ignorando séries acima de 12 repetições (elas continuam contando em volume)
- [ ] Aquecimentos nunca entram em carga máxima, 1RM ou PR
- [ ] Exercícios só-reps mostram repetições máximas e totais, sem 1RM e sem carga inventados
- [ ] Cartões "1RM estimado", "Recorde pessoal" e "Última evolução"
- [ ] PR detectado automaticamente; banner não bloqueante durante a execução (PersonalRecordBanner), contagem no resumo da sessão (ticket 05) e em Hoje; tela de recordes (UI-23)
- [ ] Tudo derivado por consulta, nada duplicado na UI
- [ ] Gráficos com valores e unidades acessíveis (descrição para TalkBack)
- [ ] Testes unitários do cálculo de 1RM e da detecção de PR
