# 07: Sessão interrompida e parcial

**What to build:** nada se perde quando o app é fechado ou o treino termina incompleto: a sessão em andamento é retomada, sessões esquecidas são fechadas como incompletas e a finalização parcial preserva as séries, marca exercícios pulados e avança a fila (UI-18, UI-19; p. 9 e 10).

**Blocked by:** 05

**Status:** ready-for-agent

- [x] Ao reabrir o app com sessão em andamento, Hoje mostra a sessão ativa em destaque e permite retomar (UI-19)
- [x] Sessão aberta há mais de 6 h é marcada como **incompleta** na próxima abertura
- [x] Sessão sem nenhuma série é descartada
- [x] Finalizar com exercícios pendentes abre o diálogo "Você concluiu X dos Y exercícios planejados. N séries serão preservadas. M exercícios serão marcados como pulados. A fila avançará." com "Continuar treino" e "Finalizar parcial" (UI-18)
- [x] Finalização parcial com ≥ 1 série de trabalho conta para a fila e para a volta do bloco; treino livre nunca avança a fila
- [x] Os três status (completa, parcial, incompleta) ficam gravados para o Histórico
- [x] Testes de domínio para as regras de fechamento (6 h, vazia, parcial)
