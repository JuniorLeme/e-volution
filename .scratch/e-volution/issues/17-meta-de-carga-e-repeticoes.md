# 17: Meta de carga e repetições

**What to build:** a aba Metas lista as metas (Ativas, Concluídas, Arquivadas) e permite criar uma meta de carga × repetições em um exercício até uma data. O app detecta sozinho quando ela é atingida (UI-35, UI-36, UI-37, UI-40; p. 6, 19 e 20).

**Blocked by:** 05

**Status:** ready-for-agent

- [x] Aba Metas com abas Ativas / Concluídas / Arquivadas e o destaque "Mais próximas do prazo" (3 prazos mais próximos)
- [x] Seleção do tipo de meta (carga e repetições, frequência semanal, peso corporal; UI-36), com os dois últimos ligados pelos tickets 18 e 19
- [x] Formulário de carga/reps: nome, exercício, carga e repetições alvo, data limite (UI-37)
- [x] Atingida na primeira série de **trabalho** com carga × reps ≥ alvo; a tela explica que combinações diferentes podem atingir o mesmo valor
- [x] Estados: em andamento (progresso e valores atuais), atingida (conquista e data), não atingida (prazo vencido, com "Estender prazo" ou "Arquivar", sem linguagem punitiva), arquivada
- [x] Reavaliação automática da meta após edições retroativas no histórico
- [x] GoalCard reutilizável; testes da detecção
- [x] Lembretes de meta ficam **fora** desta entrega (sugestão de UX, não requisito)
