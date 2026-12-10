# 08: Histórico de sessões com edição e exclusão

**What to build:** o segmento Histórico da Biblioteca lista as sessões passadas agrupadas por mês e permite abrir o detalhe, editar e excluir séries e sessões retroativamente, com confirmação destrutiva (UI-20, UI-21; p. 13 e 14).

**Blocked by:** 05

**Status:** ready-for-agent

- [x] Sessões agrupadas por mês com dia, treino, duração, número de séries e status (Concluído, Parcial, Incompleto)
- [x] Detalhe: data, programa, bloco, duração e cards expansíveis por exercício com cargas e repetições
- [x] Editar carga, repetições e tipo de série; excluir série; excluir sessão, sempre com diálogo de confirmação destrutiva
- [x] Indicadores derivados (PRs, 1RM, volume, metas) refletem a edição sem recálculo manual
- [ ] Retratos de fechamento de bloco já aceitos **não** são alterados em silêncio (verificado quando o ticket 13 existir)
- [x] Estado vazio com ação útil
