# 03: Catálogo completo (100–150 exercícios)

**What to build:** o catálogo embutido passa a ter 100–150 exercícios em português, com grupos musculares, padrões de movimento, famílias e equipamentos consistentes. O usuário autorizou a implementação direta: a revisão humana acontece depois, dentro do próprio app, que permite corrigir qualquer exercício do catálogo.

**Blocked by:** 02

**Status:** ready-for-agent

- [x] 100–150 exercícios de musculação e calistenia, nomes em português, IDs estáveis que nunca mudam
- [x] Toda família agrupa exercícios do mesmo músculo e padrão de movimento, para alimentar as sugestões de variação
- [x] Exercícios só-reps (calistenia) pertencem a famílias com **ordem de dificuldade** definida (do mais fácil ao mais difícil), usada pela progressão do ticket 15
- [x] Incremento padrão de carga por equipamento (barra 2,5 kg, halteres 2 kg, máquina 5 kg)
- [x] Atualização do catálogo em nova versão do app preserva exercícios personalizados e arquivamentos
- [x] Teste que valida o catálogo (IDs únicos, família presente, campos obrigatórios)
- [x] Exercícios do catálogo são **editáveis** pelo usuário (nome, músculo, padrão, família, equipamento, incremento, observações); a edição vale como ajuste local, que uma atualização do catálogo nunca sobrescreve
- [x] Opção "Restaurar original" por exercício editado
