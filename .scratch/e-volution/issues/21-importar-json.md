# 21: Importar dados (substitui tudo)

**What to build:** o usuário escolhe um arquivo de backup, vê a validação prévia e confirma a substituição de todos os dados (UI-43; p. 21).

**Blocked by:** 20

**Status:** ready-for-agent

- [x] Validação do arquivo antes de tocar nos dados: versão compatível, estrutura válida; arquivo inválido ou de versão futura é recusado com mensagem clara
- [x] Tela "Substituir todos os dados?" com resumo (versão, programas, sessões, séries, metas) e as ações "Exportar dados atuais", "Cancelar" e "Substituir dados"
- [x] Substituição atômica: se algo falhar, os dados atuais permanecem
- [x] Nada de mesclagem nesta versão
- [x] Testes com arquivos válidos, corrompidos e de versão incompatível
