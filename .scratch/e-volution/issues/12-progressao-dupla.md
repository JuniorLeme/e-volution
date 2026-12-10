# 12: Progressão dupla na execução

**What to build:** ao iniciar um exercício, a carga vem sugerida pela progressão dupla, com a justificativa visível e ajustável antes de registrar (UI-27; p. 8 e 16). O motor mora no `domain` (Kotlin puro) e é desenvolvido com TDD.

**Blocked by:** 05

**Status:** ready-for-agent

- [x] Regra: sobe a carga **somente** quando todas as séries de trabalho da sessão anterior atingiram o topo da faixa de repetições; caso contrário mantém a carga
- [x] Nova carga arredondada ao incremento válido do exercício
- [x] Exemplo da p. 16 como testes: 80 kg × 12/12/12 numa faixa 8–12 → 82,5 kg; 80 kg × 12/11/10 → manter 80 kg
- [x] ProgressionSuggestionCard na execução ("↑ Progressão sugerida: +2,5 kg. Você atingiu o topo da faixa nas séries anteriores.") com a carga editável
- [x] A UI só apresenta o resultado do `domain`, sem calcular progressão
- [x] Aquecimento ignorado; primeira execução sem histórico não sugere nada
- [x] Cobertura de testes dos casos de borda (faixa mínima, incremento irregular, séries faltando)
