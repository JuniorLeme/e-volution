# 16: Registro de peso corporal

**What to build:** o segmento Peso de Progresso mostra o peso atual, a média de 7 dias e o gráfico de registros, com entrada manual rápida e lembrete semanal opcional (UI-33, UI-34, UI-44 parcial; p. 19).

**Blocked by:** 01

**Status:** ready-for-agent

- [x] "+ Registrar peso" abre painel inferior com campo decimal (teclado pt-BR), data e salvar (WeightEntrySheet)
- [x] Editar e excluir registros com confirmação
- [x] Peso atual, média móvel de 7 dias (calculada dos registros disponíveis) e gráfico de peso e média
- [x] Mensagem neutra: subir ou descer de peso nunca é rotulado como bom ou ruim
- [x] Lembrete semanal opcional configurável em Configurações (WorkManager)
- [x] Estado vazio com ação útil; testes da média móvel
