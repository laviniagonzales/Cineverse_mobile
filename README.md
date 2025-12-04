# 🎬 Cineverse – Catálogo de Filmes em Kotlin

O **Cineverse** é um aplicativo Android desenvolvido em **Kotlin**, utilizando a **API do TMDB** para exibir filmes, detalhes, avaliações e informações de forma moderna, rápida e responsiva.  
Foi construído com foco em aprendizado, boas práticas e organização visual, integrando recursos reais de um app profissional de catálogo.

---

## 📱 Funcionalidades

- 🔍 **Listagem de filmes populares**  
- ⭐ **Avaliação, gênero e ano no estilo Netflix**  
- 🎥 **Tela de detalhes com pôster e sinopse**  
- ❤️ **Sistema de favoritos**  
- 🔄 **Integração com API via Retrofit**  
- 🌐 **Consumo dos dados do TMDB com validação e tratamento**  
- 🎨 **Interface moderna com ConstraintLayout**  
- 👤 **Tela de login e cadastro customizadas**  
- 🧭 **Navegação simples e intuitiva**

---

## 🧪 Tecnologias Utilizadas

| Tecnologia | Uso |
|-----------|-----|
| **Kotlin** | Linguagem principal do app |
| **Android Studio** | Ambiente de desenvolvimento |
| **Retrofit** | Consumo da API TMDB |
| **Gson Converter** | Conversão de JSON |
| **TMDB API** | Fonte dos dados dos filmes |
| **ConstraintLayout** | Estrutura visual eficiente |
| **RecyclerView** | Lista de filmes otimizada |
| **ViewBinding** | Acesso seguro aos componentes |
| **Git + GitHub** | Controle de versão |

---

## 🖼 Layouts Desenvolvidos

- Tela de login  
- Tela de cadastro  
- Tela principal com catálogos  
- Tela de detalhes do filme  
- Card de filme com estilo Netflix  
- Favoritos  
- Ícones customizados (back, favorite, etc.)  
- Botões customizados (Cineverse Red)

---

## 📱 *Funcionalidades*

✔️ Pesquisar filmes e séries
✔️ Visualizar detalhes (sinopse, nota, elenco, trailer, pôster…)
✔️ Autenticação com Firebase
✔️ Favoritar conteúdos
✔️ Histórico de visualizações
✔️ Carregamento otimizado com cache e imagens da TMDB
✔️ Interface moderna e intuitiva

---

## 📂 Estrutura do Projeto

Cineverse/
├── app/
│ ├── java/com.example.cineverse/
│ │ ├── activities/
│ │ ├── adapters/
│ │ ├── models/
│ │ ├── network/
│ │ └── utils/
│ ├── res/
│ │ ├── layout/
│ │ ├── drawable/
│ │ ├── mipmap/
│ │ └── values/
│ └── AndroidManifest.xml
└── build.gradle

## 🧵 Fluxo de Navegação

1. Login / Cadastro  
2. Tela inicial com filmes  
3. Seleção de filme  
4. Tela de detalhes  
5. Opção de favoritos  

---

## 🎥 *Integração com TMDB*

O app consome os endpoints públicos do TMDB para obter:

* Filmes populares
* Séries populares
* Em alta
* Busca
* Detalhes
* Elenco
* Imagens

## 🖼 *UI / UX*

O projeto segue:

* Layouts modernos
* Paleta baseada em temas escuros e claros
* Material Design 3
* Animações suaves (se implementadas)

---

## 🛠 *Build e Execução*

1. Abrir o projeto no *Android Studio*
2. Conectar emulador ou dispositivo físico
3. Rodar:


Run > Run 'app'


---



