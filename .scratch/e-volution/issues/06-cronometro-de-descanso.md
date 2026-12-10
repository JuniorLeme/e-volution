# 06: Cronômetro de descanso

**What to build:** ao confirmar uma série de trabalho o descanso inicia sozinho, com painel expansível e mini barra recolhida, ajuste de ±15 s e "pular". Ao acabar, vibra e notifica mesmo com a tela bloqueada (UI-16; p. 8 e 10). O Galaxy Fit3 espelha essa notificação e vibra no pulso.

**Blocked by:** 05

**Status:** ready-for-agent

- [x] Descanso inicia ao confirmar série de **trabalho** (não no aquecimento) com o tempo padrão do exercício; reinicia a cada nova série
- [x] Painel expandido (tempo restante, "de 02:00", −15 s, +15 s, próxima série sugerida, "Pular descanso") e mini barra quando recolhido
- [x] O cronômetro nunca bloqueia a edição da próxima série
- [x] Serviço em primeiro plano com notificação de alta prioridade mostrando o tempo restante
- [x] Fim do descanso: vibração e som opcional, ambos configuráveis em Configurações ("Som do descanso", "Vibração")
- [x] Permissões de notificação tratadas (Android 13+) com explicação clara se negadas
- [x] O cronômetro sobrevive a bloqueio de tela e troca de exercício
- [x] Testes do temporizador (ajuste, pular, reinício)
