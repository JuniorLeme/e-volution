# 18: Meta de frequência semanal

**What to build:** o usuário define "X treinos por semana" e o app fecha cada semana automaticamente com "X de Y treinos realizados" (UI-38; p. 6 e 20).

**Blocked by:** 17

**Status:** ready-for-agent

- [x] Formulário: nome e treinos por semana (sem data limite, ciclo semanal)
- [x] Contagem usa sessões completas e parciais com ≥ 1 série de trabalho; treino livre também conta como treino realizado
- [x] Fechamento automático da semana mostra X de Y e registra atingida ou não
- [x] Card na aba Metas ("2 de 3 treinos realizados") e indicador "Nesta semana 2/3" em Hoje
- [x] Testes do fechamento semanal (virada de semana, semana incompleta)
