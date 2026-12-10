# 13: Resumo de fim de bloco

**What to build:** ao fechar o bloco, cada exercício é classificado (evoluiu, estagnou, regrediu) comparando com o bloco anterior, e o app propõe o próximo bloco. O usuário aceita tudo com um toque ou edita item a item. O resumo aceito fica congelado e pode ser reaberto manualmente (UI-28, UI-29, UI-31, UI-32; p. 17–18).

**Blocked by:** 11, 12

**Status:** ready-for-agent

**Decisão aprovada pelo usuário:** a especificação UI/UX (p. 18) deixava em aberto o critério quando melhor carga, 1RM estimado e repetições totais divergem. Critério adotado: classificar pelo **1RM estimado** (variação > +1% = evoluiu; entre −1% e +1% = olhar repetições totais de trabalho, e se subiram ≥ 5% = evoluiu, senão estagnou; < −1% = regrediu). Mínimo de 2 sessões do exercício no bloco; abaixo disso, "Dados insuficientes".

- [x] Classificação feita no `domain` com TDD; a UI nunca deduz classificação própria
- [x] Estados: Evoluiu, Estagnou, Regrediu, Sem comparação (sem bloco anterior) e Dados insuficientes (sem conclusão), cada um com texto, símbolo e cor
- [x] Tabela comparativa por exercício (melhor carga, 1RM estimado, total de reps, variação) com os períodos e dados ausentes explícitos
- [x] Cabeçalho "Bloco N concluído" com contagem de evoluíram/estagnaram/regrediram
- [x] Ação "Aceitar e iniciar próximo bloco" e "Editar sugestões" (UI-31); o próximo bloco usa o que foi aceito
- [x] Retrato do fechamento persistido; edições retroativas do histórico não o alteram; reabrir manualmente
- [x] Histórico de blocos acessível (UI-32)
- [x] Nunca comparar exercícios diferentes como equivalentes
