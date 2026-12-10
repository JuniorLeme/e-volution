# 16: Registro de peso corporal

**What to build:** o segmento Peso de Progresso mostra o peso atual, a média de 7 dias e o gráfico de registros, com entrada manual rápida e lembrete semanal opcional (UI-33, UI-34, UI-44 parcial; p. 19).

**Blocked by:** 01

**Status:** ready-for-agent

- [ ] "+ Registrar peso" abre painel inferior com campo decimal (teclado pt-BR), data e salvar (WeightEntrySheet)
- [ ] Editar e excluir registros com confirmação
- [ ] Peso atual, média móvel de 7 dias (calculada dos registros disponíveis) e gráfico de peso e média
- [ ] Mensagem neutra: subir ou descer de peso nunca é rotulado como bom ou ruim
- [ ] Lembrete semanal opcional configurável em Configurações (WorkManager)
- [ ] Estado vazio com ação útil; testes da média móvel
