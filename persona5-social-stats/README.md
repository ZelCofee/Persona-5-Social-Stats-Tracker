# Persona 5 Social Stats

Tracker de atributos sociais no estilo **Persona 5**: some pontos por tarefas do dia e veja sua
estrela de stats crescer. Projeto de fã, feito para uso pessoal.

## Recursos
- Estrela de 5 atributos (Knowledge, Guts, Proficiency, Kindness, Charm) com 5 ranks cada.
- Pontos de 1 a 3 (♪, ♪♪, ♪♪♪), com animação de notas, som e tela de **RANK UP!!**
- **Missões diárias** editáveis: crie, edite e exclua; cada uma vale **uma vez por dia**.
- Tarefa personalizada com animação e som especiais.
- Diário de atividades (com opção de desfazer), edição manual de pontos e backup em JSON.
- **Customização:** loja de wallpapers. Cada ponto ganho vira 1 de saldo; comprar um wallpaper não reduz seus ranks.
- **Agenda / Calendário:** lembretes com data e hora, repetição (todo dia/semana/mês), aviso antes, ícone e pontos ao concluir.
- **Notificações (Android):** os lembretes viram notificações mesmo com o app fechado e são reagendados depois de reiniciar o celular.
- Os dados ficam salvos no próprio navegador (`localStorage`).

## Como usar
- Abra o `index.html` no navegador (precisa de internet para carregar o Tailwind e as fontes), ou
- publique no **GitHub Pages**:
  1. Crie um repositório no GitHub e envie estes arquivos (**Add file → Upload files**).
  2. Vá em **Settings → Pages**.
  3. Em **Build and deployment**, escolha **Deploy from a branch**, branch `main`, pasta `/ (root)`, e salve.
  4. Depois de ~1 minuto o site fica em `https://SEU-USUARIO.github.io/NOME-DO-REPOSITORIO/`.
- No celular, abra o link e use **Adicionar à tela inicial** para ter um ícone de app.

## Estrutura
```
index.html   ← a aplicação inteira (HTML, CSS, JS, imagens, sons e animações embutidos)
.nojekyll    ← faz o GitHub Pages servir o arquivo como está
```
Tudo está num único arquivo (~2,8 MB). Dentro do `<script>` estão as configurações que você pode editar:
`STAT_CONFIG` (ranks e pontos de cada atributo) e `DEFAULT_PRESETS` (missões iniciais).

## Aviso sobre direitos autorais
Persona 5 e seus nomes, logotipo, artes e sons pertencem à Atlus / SEGA. Este é um projeto de fã, sem fins
comerciais, e **não é afiliado nem endossado** por elas. O `index.html` embute o logotipo, imagens e sons do jogo.
Se for tornar o repositório **público**, considere remover esses arquivos ou deixar o repositório **privado**.

## Android (app + widgets + lembretes)
O app Android fica em `android/` (abra essa pasta no Android Studio e rode ▶). Ele abre a página
`android/app/src/main/assets/index.html` num WebView e conversa com o Android pela ponte `AndroidBridge`.

- **Widgets:** *P5 Estrela* (a estrela com as etiquetas em volta; tocar numa etiqueta abre o painel de pontos) e *P5 Missões do dia*.
- **Lembretes:** `ReminderScheduler`, `ReminderReceiver` e `BootReceiver` (em `android/app/src/main/java/com/p5/socialstats/`)
  agendam os alarmes e mostram as notificações. Na primeira vez, abra o **Calendário** no app e toque para ativar as notificações.
- **Ao mudar a página:** copie o `index.html` da raiz para `www/index.html`, `android/app/src/main/assets/index.html`
  e `android/app/src/main/assets/public/index.html` (os quatro precisam ser iguais).
