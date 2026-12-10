# 22: Auto Backup e lembrete mensal de exportação

**What to build:** o backup automático do Android fica ativo para o banco do app e um lembrete mensal discreto convida o usuário a exportar (UI-41, UI-44; p. 21).

**Blocked by:** 20

**Status:** ready-for-agent

- [ ] Auto Backup do Android configurado para o banco e as preferências, com regras explícitas de inclusão
- [ ] Item "Backup do Android" em Configurações com uma tela de informações, **sem exibir status de backup que o app não consiga confirmar**
- [ ] Lembrete mensal de exportação (WorkManager), configurável e desativável em Configurações
- [ ] Notificação do lembrete leva direto à exportação
- [ ] Testes do agendamento do lembrete
