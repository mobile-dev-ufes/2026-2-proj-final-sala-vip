# Sala VIP

O **Sala VIP** é um aplicativo Android para grupos de amigos que gostam de assistir filmes juntos. 
Ele oferece duas funcionalidades principais para o usuário:

- **O diário pessoal de filmes**: uma lista do que você quer ver, está vendo ou já viu, com suas notas, comentários e estatísticas.
- **O clube de cinema da turma**: crie um clube, convide amigos por código, marque sessões, deixe todo mundo sugerir e votar no filme da vez e, depois, avalie o filme e acompanhe o ranking do grupo.

<p align="center">
  <img src="docs/screenshots/01-login.png" width="250" alt="Tela de login" />
  <img src="docs/screenshots/03-busca.png" width="250" alt="Tela de busca" />
  <img src="docs/screenshots/09-clube.png" width="250" alt="Tela do clube" />
</p>

---

## Propósito e público-alvo

**Propósito:** O propósito do app é facilitar a organização para grupos de amigos e familiares na hora
de escolher um filme para assistir. Além disso, permite que as pessoas planejem o que querem assistir ou
deixar salvo o que estão vendo e já assistiram.

**Público-alvo:** O app é voltado para grupos de amigos, colegas de faculdade, casais e famílias que
gostam de filmes e de assistirem juntos. Também atende quem gosta de manter um diário pessoal de
filmes, acompanhando estatísticas do próprio gosto.

---

## Funcionalidades

| Área | O que dá para fazer |
|---|---|
| **Conta** | Criar conta e entrar com e-mail e senha |
| **Busca** | Ver filmes populares e buscar por título (dados do TMDB) |
| **Detalhes do filme** | Ver sinopse, gêneros, nota do TMDB e sua nota; adicionar à lista |
| **Minha lista** | Organizar filmes em Quero ver, Vendo e Visto; filtrar por nome; remover |
| **Avaliação** | Dar nota de 0,5 a 5 estrelas, comentário e data em que assistiu |
| **Estatísticas** | Filmes vistos, nota média, total de "quero ver", gêneros mais vistos e distribuição de notas |
| **Clubes** | Criar clube, entrar por código de convite, compartilhar convite, sair do clube |
| **Sessões** | Marcar data/hora, sugerir filmes, votar, encerrar votação e definir o vencedor |
| **Nota da sessão** | Avaliar o filme vencedor da sessão para o clube |
| **Ranking do clube** | Ranking dos filmes vistos pela turma, ordenados pela média de notas |
| **Lembretes** | Notificação 2 horas antes da sessão do clube |
| **Perfil** | Tema claro/escuro, idioma (português/inglês), ligar/desligar lembretes, sair da conta |

---

## Como usar

A navegação principal é feita pela **barra inferior**, com cinco abas: **Lista**, **Buscar**, **Clubes**, **Estatísticas** e **Perfil**.

### Criar conta e entrar

Ao abrir o app pela primeira vez, aparece a tela de login. Nela, você pode acessar a sua
conta caso já a tenha ou criar uma nova clicando em "Cadastre-se".

O app avisa quando o e-mail é inválido, já está cadastrado, a senha é fraca ou as senhas não conferem.

<p align="center">
  <img src="docs/screenshots/01-login.png" width="250" alt="Login" />
  <img src="docs/screenshots/02-cadastro.png" width="250" alt="Cadastro" />
</p>

### Buscar filmes

A aba **Buscar** é a tela inicial após o login. Ela mostra uma lista de filmes em destaque e um campo de busca por título. 
Você pode digitar o que está buscando e clicar na lupa que o app mostrará os filmes que se enquadram com aquele 
título, além disso você pode clicar no botão "carregar mais" para ver mais filmes do que mostrado inicialmente

<p align="center">
  <img src="docs/screenshots/03-busca.png" width="250" alt="Busca de filmes" />
</p>

### Detalhes do filme

A tela mostra o pôster, o título, o ano, os gêneros, a sinopse, a nota do TMDB e a sua nota. Para
guardar o filme, escolha em *Status na sua lista* entre "Quero ver", "Vendo" ou "Visto" e toque em
**Adicionar à lista**. Para dar a sua nota, basta tocar em **Avaliar**.

<p align="center">
  <img src="docs/screenshots/04-detalhes-filme.png" width="250" alt="Detalhes do filme" />
</p>

### Avaliar um filme

Na tela de avaliação, escolha uma nota de 0,5 a 5 estrelas, escreva um comentário (opcional) e
informe quando assistiu ao filme. Ao salvar, o filme é marcado automaticamente como "Visto" na sua
lista. Se você avaliar o mesmo filme de novo, a avaliação anterior é substituída.

<p align="center">
  <img src="docs/screenshots/05-avaliacao.png" width="250" alt="Avaliação de filme" />
</p>

### Minha lista

A aba **Lista** separa seus filmes em três abas, cada uma com um contador: "Quero ver", "Vendo" e
"Visto". O campo de busca filtra a aba aberta pelo nome do filme, e tocar em um filme abre os
detalhes dele. Para remover um filme, basta segurar o dedo sobre ele. Já o botão "+" leva para a busca, onde você pode adicionar novos filmes.


<p align="center">
  <img src="docs/screenshots/06-minha-lista.png" width="250" alt="Minha lista" />
</p>

### Estatísticas

A aba **Estatísticas** resume o seu gosto por filmes. Ela mostra quantos filmes você já viu, a sua
nota média e quantos filmes estão em "Quero ver", além de um gráfico com os 5 gêneros que você mais
assiste e outro com a distribuição das suas notas.

<p align="center">
  <img src="docs/screenshots/07-estatisticas.png" width="250" alt="Estatísticas" />
</p>

### Clubes

A aba **Clubes** lista os clubes de que você participa, com o número de membros e a próxima sessão agendada.
Para criar um clube, toque no botão de criar, dê um nome a ele e confirme; um código de convite de 6
caracteres é gerado automaticamente. Para entrar no clube de um amigo, digite o código que ele te
mandou em "Entrar com código de convite" e toque em "Entrar".

<p align="center">
  <img src="docs/screenshots/08-meus-clubes.png" width="250" alt="Meus clubes" />
  <img src="docs/screenshots/08b-criar-clube.png" width="250" alt="Criar clube" />
</p>

### Tela do clube

Dentro de um clube você vê os membros, o card da próxima sessão e o ranking do clube. O botão
"Convidar" abre o compartilhamento do Android com uma mensagem pronta contendo o código do clube, e o
botão "Sair do clube" remove você do grupo.

<p align="center">
  <img src="docs/screenshots/09-clube.png" width="250" alt="Tela do clube" />
</p>

### Sessões e votação

Uma sessão é um encontro marcado do clube para assistir a um filme, e cada clube pode ter apenas uma
sessão aberta por vez. Para criar uma, toque em "Nova sessão" no card do clube, escolha a data e o
horário e toque em "Criar sessão". Na tela da sessão, qualquer membro pode tocar em "Sugerir outro
filme" para buscar e sugerir um filme, e votar na sugestão que preferir. Cada membro tem um voto, que
pode ser trocado enquanto a votação estiver aberta, e a tela mostra os votos de cada filme em tempo
real. Quem criou a sessão ou o dono do clube podem encerrar a votação, e o filme mais votado vence.

<p align="center">
  <img src="docs/screenshots/10-criar-sessao.png" width="250" alt="Criar sessão" />
  <img src="docs/screenshots/11-votacao.png" width="250" alt="Votação" />
  <img src="docs/screenshots/12-sugerir-filme.png" width="250" alt="Sugerir filme" />
</p>

### Avaliar o filme da sessão e ranking

Depois que a votação é encerrada, aparece no clube o botão "Avaliar filme da sessão", onde cada membro
pode dar a sua nota ao filme vencedor. Essas notas formam o **Ranking do clube**, que lista os filmes
assistidos pela turma ordenados pela média das notas.

<p align="center">
  <img src="docs/screenshots/13-nota-sessao.png" width="250" alt="Nota da sessão" />
  <img src="docs/screenshots/14-ranking.png" width="250" alt="Ranking do clube" />
</p>

### Lembretes de sessão

Quando uma sessão é marcada, o app envia uma notificação 2 horas antes do horário para lembrar você.
Na primeira vez que abrir o app, ele pede permissão para enviar notificações, e os lembretes podem ser
desligados no Perfil.

<p align="center">
  <img src="docs/screenshots/15-notificacao.png" width="250" alt="Notificação de lembrete" />
</p>

### Perfil e configurações

Na aba **Perfil** você encontra o seu nome e e-mail. Por ela, é possível alternar entre o tema escuro
e o claro, ligar ou desligar os lembretes de sessão, trocar o idioma entre português e inglês e sair
de sua conta.

<p align="center">
  <img src="docs/screenshots/16-perfil.png" width="250" alt="Perfil" />
  <img src="docs/screenshots/17-tema-escuro.png" width="250" alt="Tema claro" />
</p>

---

## Mapa de implementação

### Núcleo obrigatório

| Requisito | Local | Link |
| --- | --- | --- |
| Activity do fluxo de autenticação | `ui/AuthActivity.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/AuthActivity.kt#L14-L27) |
| Activity do app principal | `ui/MainActivity.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/MainActivity.kt#L43-L67) |
| Grafo de navegação: autenticação (2 telas) | `res/navigation/auth_navigation.xml` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/res/navigation/auth_navigation.xml#L1-L33) |
| Grafo de navegação: app principal (13 telas) | `res/navigation/main_navigation.xml` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/res/navigation/main_navigation.xml#L1-L190) |
| Passagem de dados (Safe Args) | `ui/SearchFragment.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/SearchFragment.kt#L81-L84) |
| Passagem de dados (recebendo com `navArgs`) | `ui/ReviewFragment.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/ReviewFragment.kt#L36) |
| Passagem de dados (Bundle) | `ui/MyClubsFragment.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/MyClubsFragment.kt#L86) |
| RecyclerView | `ui/adapter/WatchListAdapter.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/adapter/WatchListAdapter.kt#L10-L13) |
| MVVM (ViewModel + LiveData) | `viewModels/SessionVM.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/viewModels/SessionVM.kt#L36-L56) |
| Repository | `data/repository/ClubRepository.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/data/repository/ClubRepository.kt#L27) |
| Singleton (banco de dados) | `data/room/AppDatabase.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/data/room/AppDatabase.kt#L24-L40) |
| Singleton (cliente da API) | `data/client/RetrofitClient.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/data/client/RetrofitClient.kt#L8-L36) |
| Banco local (Room) | `data/room/AppDatabase.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/data/room/AppDatabase.kt#L16-L22) |
| Fonte remota (API REST do TMDB) | `data/service/TmdbService.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/data/service/TmdbService.kt#L9-L22) |
| Estados de carregando, erro e lista vazia | `ui/SearchFragment.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/SearchFragment.kt#L49-L79) |
| Validação de formulário | `viewModels/SessionVM.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/viewModels/SessionVM.kt#L173-L185) |
| Validação de formulário (cadastro) | `viewModels/AuthVM.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/viewModels/AuthVM.kt#L19-L31) |
| strings.xml | `res/values/strings.xml` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/res/values/strings.xml) |
| colors.xml | `res/values/colors.xml` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/res/values/colors.xml) |
| Internacionalização (inglês) | `res/values-en-rUS/strings-en.xml` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/res/values-en-rUS/strings-en.xml) |
| Internacionalização (troca de idioma no app) | `viewModels/ProfileVM.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/viewModels/ProfileVM.kt#L44-L49) |

### Cardápio de funcionalidades

| Requisito | Local | Link |
| --- | --- | --- |
| Autenticação com Firebase Auth (2 pts) | `data/repository/AuthRepository.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/data/repository/AuthRepository.kt#L17-L52) |
| Dados em tempo real com Firestore (2 pts) | `data/repository/SessionRepository.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/data/repository/SessionRepository.kt#L55-L69) |
| Notificações locais (2 pts) | `notification/NotificationHelper.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/notification/NotificationHelper.kt#L29-L48) |
| Tarefa em segundo plano com WorkManager (2 pts) | `notification/ReminderScheduler.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/notification/ReminderScheduler.kt#L14-L30) |
| Busca e filtros em RecyclerView (1 pt) | `viewModels/WatchListVM.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/viewModels/WatchListVM.kt#L31-L43) |
| Compartilhamento via Intent implícito (1 pt) | `ui/ClubFragment.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/ClubFragment.kt#L64-L72) |
| Gráficos com dados do app (1 pt) | `ui/StatsFragment.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/StatsFragment.kt#L59-L81) |
| Tema claro e escuro (1 pt) | `viewModels/ProfileVM.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/viewModels/ProfileVM.kt#L51-L56) |
| Permissões em tempo de execução (1 pt) | `ui/MainActivity.kt` | [permalink](https://github.com/mobile-dev-ufes/2026-2-proj-final-sala-vip/blob/f7cd2f76d3bbd8eb7c274de0af98ffe935723578/app/src/main/java/com/mobile/salavip/ui/MainActivity.kt#L62-L66) |

**Total do cardápio: 13 pontos.**

---

## Como executar

**Requisitos:** Android Studio recente, JDK 11+ e um dispositivo/emulador com **Android 14 (API 34)** ou superior.

1. Clone o repositório:
   ```bash
   git clone git@github.com:mobile-dev-ufes/2026-2-proj-final-sala-vip.git
   ```
2. Crie uma conta no [TMDB](https://www.themoviedb.org/settings/api) e copie o seu **Token de Leitura da API** (API Read Access Token).
3. Crie o arquivo `local.properties` (na raiz do projeto, não versionado), adicione as variavéis:
   ```properties
   TMBD_KEY = bb2fb436a3d2e29d34f7b2a10295bb7b
   TMDB_READ_KEY = eyJhbGciOiJIUzI1NiJ9eyJhdWQiOiJiYjJmYjQzNmEzZDJlMjlkMzRmN2IyYTEwMjk1YmI3YiIsIm5iZiI6MTc5NDk0ODMzNy42MDE5OTk4LCJzdWIiOiI2YWZjYmNmMThmZmNhM2QyOGU2MDQ4YzciLCJzY29wZXMiOlsiYXBpX3JlYWQiXSwidmVyc2lvbiI6MX0.Dw4uoXwsbDnm-ft49ZTRehyqq-1aADBmo1vy-9qp6xQ
   ```
4. Abra o projeto no Android Studio, sincronize o Gradle e execute o módulo `app`.

5. Para o perfil pronto do read.me, use as credenciais de email: fbcs2003@gmail.com e senha: 123123.

---

## Equipe

Projeto final da disciplina de Desenvolvimento Mobile (UFES, 2026/2).

- Filipe de Barro Carneiro Silva
- Marcela Carpenter da Paixão
- Maria Luiza Ferreira Reis Santos

---

## Link do vídeo

[Ir para vídeo de divulgação do app](https://youtube.com/shorts/UTer2qb1lF4)
