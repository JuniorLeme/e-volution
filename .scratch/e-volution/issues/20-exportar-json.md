# 20: Exportar dados em JSON

**What to build:** em Configurações > Dados e segurança, o usuário exporta todos os dados em um arquivo JSON versionado, escolhendo onde salvar pelo seletor nativo do Android (UI-42; p. 21).

**Blocked by:** 13, 19

**Status:** ready-for-agent

- [ ] Arquivo com `schemaVersion` e todos os dados necessários para restaurar: exercícios personalizados e arquivamentos, programas, rotinas, blocos e retratos de fechamento, sessões, séries, metas e peso
- [ ] Salvar via Storage Access Framework, sem permissão de armazenamento ampla
- [ ] Confirmação de sucesso e tratamento de falha com "Tentar novamente"
- [ ] Teste de ida e volta: exportar → importar (usado no ticket 21) reproduz os mesmos dados
