# 11: Bloco de 2–3 voltas

**What to build:** o programa define um bloco de 2 ou 3 voltas completas da fila. Hoje e o detalhe do programa mostram a volta atual, o treino atual e o progresso do bloco; ao concluir a última volta o bloco fica pronto para fechar (UI-26; p. 5 e 16).

**Blocked by:** 05

**Status:** ready-for-agent

- [ ] Configuração de voltas por bloco (2 ou 3) no programa, editável a cada novo bloco
- [ ] BlockProgressCard reutilizável (programa, número do bloco, "Volta 2 de 3", "4 de 9 treinos", percentual, fila A ✓ B ✓ C ✓ A ✓ B ›) em Hoje e no detalhe do bloco
- [ ] Detalhe do bloco com a grade de voltas × treinos (Feito, Próximo, Pendente)
- [ ] Sessões parciais com ≥ 1 série de trabalho contam; treino livre não conta
- [ ] Ao completar a última volta, Hoje destaca "Bloco pronto para fechar"
- [ ] Testes do contador de voltas e da fila
