# 02: Biblioteca de exercícios (catálogo semente)

**What to build:** a aba Biblioteca lista e busca exercícios de um catálogo embutido pequeno (~15 exercícios) e permite ver o detalhe, criar, editar e arquivar exercícios (UI-03 a UI-06; p. 6, 11 e 13). O modelo de exercício já nasce completo, porque os tickets seguintes dependem dele.

**Blocked by:** 01

**Status:** ready-for-agent

- [ ] Segmentos Exercícios / Programas / Histórico na Biblioteca (só Exercícios funcional por enquanto)
- [ ] Cada exercício tem ID estável, nome, grupo muscular primário e secundário, padrão de movimento, família, equipamento (opcional), tipo de métrica (carga × reps ou só reps), incremento padrão e observações
- [ ] Catálogo semente em JSON carregado de forma idempotente por ID estável, sem duplicar a cada atualização do app
- [ ] Busca sem distinção de acentos; filtros por músculo, padrão, família, métrica e situação (ativo/arquivado)
- [ ] Detalhe do exercício com metadados e atalho "Ver histórico e evolução" (UI-04)
- [ ] Formulário criar/editar com os campos e validações da p. 13; incremento oculto em exercícios só-reps
- [ ] Exercícios do catálogo também podem ser editados pelo usuário (ver ticket 03 para a regra de ajustes locais)
- [ ] Arquivar tira o exercício das novas seleções sem apagar histórico; lista de arquivados com restaurar (UI-06)
- [ ] Só é possível apagar exercício sem nenhuma série registrada
- [ ] Estados vazio, erro e carregamento; teste de repositório com Room
