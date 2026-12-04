# Persona 5 Social Stats

Tracker de atributos sociais no estilo **Persona 5**: some pontos por tarefas do dia e veja sua
estrela de stats crescer. Projeto de fã, feito para uso pessoal.

## Recursos
- Estrela de 5 atributos (Knowledge, Guts, Proficiency, Kindness, Charm) com 5 ranks cada.
- Pontos de 1 a 3 (♪, ♪♪, ♪♪♪), com animação de notas, som e tela de **RANK UP!!**
- **Missões diárias** editáveis: crie, edite e exclua; cada uma vale **uma vez por dia**.
- Tarefa personalizada com animação e som especiais.
- Diário de atividades (com opção de desfazer), modo widget, edição manual de pontos e backup em JSON.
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
Tudo está num único arquivo (~1,6 MB). Dentro do `<script>` estão as configurações que você pode editar:
`STAT_CONFIG` (ranks e pontos de cada atributo) e `DEFAULT_PRESETS` (missões iniciais).

## Aviso sobre direitos autorais
Persona 5 e seus nomes, logotipo, artes e sons pertencem à Atlus / SEGA. Este é um projeto de fã, sem fins
comerciais, e **não é afiliado nem endossado** por elas. O `index.html` embute o logotipo, imagens e sons do jogo.
Se for tornar o repositório **público**, considere remover esses arquivos ou deixar o repositório **privado**.
