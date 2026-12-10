# 23: Layout adaptativo

**What to build:** a interface se adapta a telas maiores e a paisagem, conforme a especificação UI/UX (p. 24): NavigationRail a partir de 600 dp e mestre-detalhe a partir de 840 dp. O usuário aprovou a inclusão deste ticket na v1.

**Blocked by:** 13, 19

**Status:** ready-for-agent

- [ ] < 600 dp: coluna única e navegação inferior (já entregue nos tickets anteriores)
- [ ] 600–839 dp: NavigationRail no lugar da barra inferior, mantendo o estado de cada destino
- [ ] ≥ 840 dp: mestre-detalhe nas telas de lista (Biblioteca, Histórico, Metas)
- [ ] Retrato e paisagem sem perda de estado, inclusive durante um treino em andamento e com o cronômetro de descanso ativo
- [ ] Tela de execução continua utilizável com uma mão e sem barra de navegação em qualquer largura
- [ ] Previews para as três classes de largura, nos temas claro e escuro
- [ ] Teste de captura (screenshot) ou de semântica para a troca barra inferior ↔ rail
