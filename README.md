<p align="center">
  <img src="docs/banner.png" alt="Atlas — seu planner acadêmico" width="100%">
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img alt="Versão 1.4" src="https://img.shields.io/badge/vers%C3%A3o-1.4-004AAD?style=for-the-badge">
</p>

<p align="center">
  <b>Atlas</b> é um aplicativo Android para estudantes organizarem a vida acadêmica:<br>
  cadastre suas disciplinas, acompanhe os prazos das tarefas e receba lembretes na hora certa.
</p>

<p align="center">
  <a href="../../releases/latest"><b>📥 Baixar a versão mais recente</b></a>
  &nbsp;•&nbsp;
  <a href="#-funcionalidades">Funcionalidades</a>
  &nbsp;•&nbsp;
  <a href="#-instalação">Instalação</a>
  &nbsp;•&nbsp;
  <a href="#-para-desenvolvedores">Para desenvolvedores</a>
</p>

---

## ✨ Funcionalidades

### 🏠 Tela inicial

Tudo o que importa logo ao abrir o app. O cartão **Próximo prazo** destaca a entrega mais próxima, e os botões **Ver tarefas** e **Ver lembretes** alternam entre a lista de tarefas pendentes e os próximos lembretes — dá para concluir uma tarefa ali mesmo.

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-inicio-tarefas.png" width="260" alt="Tela inicial com tarefas pendentes"></td>
    <td align="center"><img src="docs/screenshots/02-inicio-lembretes.png" width="260" alt="Tela inicial com próximos lembretes"></td>
  </tr>
  <tr>
    <td align="center"><sub>Tarefas pendentes</sub></td>
    <td align="center"><sub>Próximos lembretes</sub></td>
  </tr>
</table>

### ✅ Tarefas

- **Filtro por disciplina:** toque em uma matéria para ver só as tarefas dela. Cada filtro mostra quantas tarefas pendentes existem.
- **Ordenar por:** data de entrega ou ordem alfabética.
- **Concluir com animação:** o check é desenhado, a tarefa é riscada e sai da lista suavemente.
- **Confirmação antes de concluir ou excluir**, para evitar toques acidentais.

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/03-tarefas.png" width="260" alt="Lista de tarefas com filtros"></td>
    <td align="center"><img src="docs/screenshots/04-filtro-ordenar.png" width="260" alt="Filtro por disciplina e menu de ordenação"></td>
    <td align="center"><img src="docs/screenshots/06-confirmar-conclusao.png" width="260" alt="Confirmação ao concluir tarefa"></td>
  </tr>
  <tr>
    <td align="center"><sub>Todas as tarefas</sub></td>
    <td align="center"><sub>Filtro + ordenação</sub></td>
    <td align="center"><sub>Confirmação</sub></td>
  </tr>
</table>

### ➕ Cadastro rápido

Novas tarefas, disciplinas e lembretes são criados em um pop-up, sem sair da tela atual. Na tarefa você escolhe a disciplina, a data de entrega e quando quer ser avisado.

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/05-nova-tarefa.png" width="260" alt="Pop-up de nova tarefa"></td>
    <td align="center"><img src="docs/screenshots/07-disciplinas.png" width="260" alt="Tela de disciplinas"></td>
    <td align="center"><img src="docs/screenshots/08-lembretes.png" width="260" alt="Tela de lembretes"></td>
  </tr>
  <tr>
    <td align="center"><sub>Nova tarefa</sub></td>
    <td align="center"><sub>Disciplinas</sub></td>
    <td align="center"><sub>Lembretes</sub></td>
  </tr>
</table>

### 🔔 Lembretes e notificações

| Tipo | Quando avisa |
| --- | --- |
| **Lembrete de tarefa** | 1 dia antes, 2 dias antes ou todo dia até a entrega, no horário escolhido ao criar a tarefa |
| **Lembrete rápido** | Uma única vez, na data e no horário definidos |

Os alarmes são reagendados automaticamente depois de reiniciar o celular ou atualizar o app.

### 🔒 Privacidade

O Atlas funciona **100% offline**: não tem conta, login nem servidor. Todos os dados ficam salvos apenas no seu celular. Tarefas concluídas são apagadas do armazenamento para manter o app leve.

---

## 📲 Instalação

1. Acesse a página de [**Releases**](../../releases/latest) e baixe o arquivo `ATLAS-vX.Y.apk` da versão mais recente.
2. Abra o arquivo no celular. Se o Android pedir, permita a instalação de apps desta fonte.
3. Ao abrir o Atlas pela primeira vez:
   - no **Android 13 ou superior**, permita as **notificações**;
   - no **Android 12 ou superior**, permita os **alarmes e lembretes** quando o sistema pedir.

> **Requisitos:** Android 8.0 (API 26) ou superior.
> Novas versões podem ser instaladas por cima da anterior, sem perder seus dados.

---

## 💻 Para desenvolvedores

### Tecnologias

| | |
| --- | --- |
| **Linguagem** | Kotlin 2.0 (JDK 17) |
| **Interface** | Jetpack Compose + Material 3, fonte Plus Jakarta Sans |
| **Arquitetura** | ViewModel + Repository, com `StateFlow` |
| **Banco de dados** | Room (SQLite) |
| **Notificações** | `AlarmManager` com alarmes exatos e `BroadcastReceiver` |
| **SDK** | mínimo 26 · alvo 35 |

### Estrutura do projeto

```text
app/src/main/java/com/atlas/academic/
├── MainActivity.kt              # Telas em Compose (início, disciplinas, tarefas, lembretes e pop-ups)
├── MainViewModel.kt             # Estado da interface e ações do usuário
├── data/
│   ├── Models.kt                # Entidades: disciplina, tarefa e lembrete rápido
│   ├── AtlasDao.kt              # Consultas do Room
│   ├── AtlasDatabase.kt         # Banco local (atlas.db)
│   ├── AtlasRepository.kt       # Regras de negócio e agendamento dos alarmes
│   └── AtlasConverters.kt       # Conversores de data, hora e tipo de lembrete
└── notifications/
    ├── NotificationScheduler.kt # Agenda e cancela os alarmes
    ├── AtlasAlarmReceiver.kt    # Exibe as notificações
    └── BootReceiver.kt          # Reagenda após reiniciar ou atualizar
```

### Como compilar

1. Abra a pasta do projeto no **Android Studio** (JDK 17 e Android SDK 35).
2. Aguarde a sincronização do Gradle.
3. Execute em um celular ou emulador com Android 8.0+.

Para gerar o APK pela linha de comando:

```bash
./gradlew assembleRelease
```

O APK é gerado em `app/build/outputs/apk/release/app-release.apk`.

---

## 🗓️ Histórico de versões

| Versão | Novidades |
| --- | --- |
| [**1.4**](../../releases/tag/v1.4) | Filtros por disciplina e opção "Ordenar por" na tela de tarefas; confirmação ao excluir disciplinas e lembretes |
| [**1.3**](../../releases/tag/v1.3) | Listas de tarefas e lembretes na tela inicial, animação ao concluir, confirmações e limpeza de tarefas concluídas |
| [**1.2**](../../releases/tag/v1.2) | Novo topo da tela inicial com a logo e mensagem de boas-vindas |
| [**1.1**](../../releases/tag/v1.1) | Formulários de criação redesenhados como pop-up |
| [**1.0**](../../releases/tag/v1.0) | Primeira versão: disciplinas, tarefas e lembretes com notificações |

---

<p align="center">
  <img src="design/logo.png" width="48" alt="Logo do Atlas"><br>
  <sub>Feito para deixar a rotina de estudos mais leve.</sub>
</p>
