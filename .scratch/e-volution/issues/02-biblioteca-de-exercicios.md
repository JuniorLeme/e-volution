# 02: Biblioteca de exercícios (catálogo semente)

**What to build:** a aba Biblioteca lista e busca exercícios de um catálogo embutido pequeno (~15 exercícios) e permite ver o detalhe, criar, editar e arquivar exercícios (UI-03 a UI-06; p. 6, 11 e 13). O modelo de exercício já nasce completo, porque os tickets seguintes dependem dele.

**Blocked by:** 01

**Status:** ready-for-agent

- [x] Segmentos Exercícios / Programas / Histórico na Biblioteca (só Exercícios funcional por enquanto)
- [x] Cada exercício tem ID estável, nome, grupo muscular primário e secundário, padrão de movimento, família, equipamento (opcional), tipo de métrica (carga × reps ou só reps), incremento padrão e observações
- [x] Catálogo semente em JSON carregado de forma idempotente por ID estável, sem duplicar a cada atualização do app
- [x] Busca sem distinção de acentos; filtros por músculo, padrão, família, métrica e situação (ativo/arquivado)
- [x] Detalhe do exercício com metadados e atalho "Ver histórico e evolução" (UI-04)
- [x] Formulário criar/editar com os campos e validações da p. 13; incremento oculto em exercícios só-reps
- [x] Exercícios do catálogo também podem ser editados pelo usuário (ver ticket 03 para a regra de ajustes locais)
- [x] Arquivar tira o exercício das novas seleções sem apagar histórico; lista de arquivados com restaurar (UI-06)
- [x] Só é possível apagar exercício sem nenhuma série registrada
- [x] Estados vazio, erro e carregamento; teste de repositório com Room
