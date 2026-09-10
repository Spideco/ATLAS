# Atlas

Aplicativo Android nativo em Kotlin para organizar disciplinas, tarefas acadêmicas e lembretes rápidos.

## Abrir e executar

1. Abra esta pasta no Android Studio (JDK 17 e Android SDK 35).
2. Aguarde a sincronização do Gradle.
3. Execute em um dispositivo/emulador Android 8 (API 26) ou superior.
4. No Android 13+, conceda a permissão de notificações. No Android 12+, permita alarmes exatos quando o sistema solicitar.

## Regras de lembrete

- Tarefa: 1 dia antes, 2 dias antes, ou diariamente até a entrega, no horário escolhido ao criar a tarefa.
- Lembrete rápido: disparo único, na data e no horário definidos.
- Após reiniciar o dispositivo ou atualizar o app, os alarmes futuros são agendados novamente.

Os dados ficam apenas no dispositivo, em banco Room (`atlas.db`).
