<!-- README baseado no template do Prof. Dr. João Paulo Aramuni -->

---

# 🎨 Prisma — Universidade de Artes · Sistema de Matrículas 👩‍💻

> [!NOTE]
> Sistema de matrículas da **Prisma — Universidade de Artes**: a secretaria gera o currículo do semestre, os alunos montam a sua **"paleta do semestre"** (4 disciplinas de 1ª opção + 2 alternativas) e o **Sistema de Cobranças** é notificado automaticamente.
> Desenvolvido em **Spring Boot + React + MongoDB Atlas**, com login obrigatório para alunos, professores e secretaria.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        A <b>Prisma</b> é uma universidade de artes fictícia, com cursos de <i>Artes Visuais</i>, <i>Música</i>, <i>Artes Cênicas</i>, <i>Cinema e Audiovisual</i> e <i>Design</i>. Este projeto informatiza todo o ciclo de matrículas do semestre: <b>geração do currículo</b>, <b>abertura e encerramento do período de matrículas</b>, <b>escolha de disciplinas pelos alunos</b> com limite de vagas, <b>cancelamento automático</b> de disciplinas com menos de 3 alunos, <b>uso de alternativas</b> como reserva e <b>notificação ao Sistema de Cobranças</b>. Professores consultam os alunos matriculados em cada disciplina que lecionam. O projeto foi desenvolvido no <b>Laboratório 03</b> da disciplina <i>Desenvolvimento e Integração de Aplicações Web</i> (DIAW) do curso de Engenharia de Software da PUC Minas.
      </div>
    </td>
    <td>
      <div>
        <img src="frontend/public/prisma.svg" alt="Logo da Prisma — Universidade de Artes" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

[![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue?style=for-the-badge)](https://github.com/mafemelo/lab3-sistemamatricula) ![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.0-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-3.10.2-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![React](https://img.shields.io/badge/React-18.3.1-007ec6?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-6.4-007ec6?style=for-the-badge&logo=vite&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white) ![GitHub repo size](https://img.shields.io/github/repo-size/mafemelo/lab3-sistemamatricula?style=for-the-badge&logo=files) ![GitHub last commit](https://img.shields.io/github/last-commit/mafemelo/lab3-sistemamatricula?style=for-the-badge&logo=clockify) ![GitHub commit activity](https://img.shields.io/github/commit-activity/m/mafemelo/lab3-sistemamatricula?style=for-the-badge&color=007ec6&logo=gitkraken)

> ✅ **Concluído** — protótipo funcional com todos os requisitos do Laboratório 03.

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Diagramas](#diagramas)
- [Modelagem e Histórias de Usuário](#-modelagem-e-histórias-de-usuário)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Inicialização do Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
  - [Aplicação Web](#-aplicação-web)
  - [Exemplo de saída no Terminal](#-exemplo-de-saída-no-terminal)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 💻 **Repositório:** [github.com/mafemelo/lab3-sistemamatricula](https://github.com/mafemelo/lab3-sistemamatricula)
* 📖 **Documentação (UML):** [docs/uml](docs/uml) · [Evolução dos modelos v1 → v2](docs/uml/CHANGELOG-modelos.md)
* 🔌 **API:** tabela completa de endpoints em [docs/uml/v2/diagrama-de-arquitetura.md](docs/uml/v2/diagrama-de-arquitetura.md#endpoints-da-api)

---

## 📝 Sobre o Projeto

- **Por que existe:** uma universidade precisa informatizar o seu sistema de matrículas, hoje controlado manualmente pela secretaria.
- **Qual problema resolve:** organiza o currículo de cada semestre, controla quando os alunos podem se matricular, aplica automaticamente os limites de vagas (mínimo de 3 e máximo de 60 alunos por disciplina) e garante que o aluno seja cobrado apenas pelas disciplinas que vai cursar.
- **Contexto:** acadêmico, Laboratório 03 de DIAW (PUC Minas), a partir da descrição de um Product Owner.
- **Diferencial:** a escolha de disciplinas foi pensada como a **"paleta do semestre"** de um estudante de artes: cada curso tem sua cor, as vagas aparecem em tempo real e as alternativas funcionam como reserva caso uma disciplina de 1ª opção seja cancelada.

### 📏 Regras de negócio implementadas

| Regra do enunciado | Onde está no código |
|---|---|
| Aluno escolhe **4 disciplinas de 1ª opção** e **2 alternativas** | `Aluno.MAX_PRIMEIRA_OPCAO`, `Aluno.MAX_ALTERNATIVAS`, `MatriculaService.matricular()` |
| Matricular e cancelar **somente durante o período de matrículas** | `Curriculo.isPeriodoAberto()`, `MatriculaService` |
| **Máximo de 60 alunos**; ao atingir, as matrículas são encerradas | `Disciplina.MAX_ALUNOS`, `MatriculaService.reservarVaga()` (atualização atômica no MongoDB) |
| No fim do período, **menos de 3 alunos → disciplina cancelada**; 3 ou mais → ativa | `Disciplina.encerrarPeriodo()`, `CurriculoService.encerrarPeriodo()` |
| Alternativas substituem disciplinas de 1ª opção canceladas (premissa adotada) | `CurriculoService.encerrarPeriodo()` |
| Após a inscrição, o **Sistema de Cobranças é notificado** | `SistemaCobrancas` + `SistemaCobrancasSimulado`, `CobrancaService.notificar()` |
| Professores consultam os alunos de cada disciplina | `MatriculaService.turmasDoProfessor()` |
| Todos os usuários têm senha validada no login | `Usuario.validarSenha()`, `AuthService.login()` |

> [!NOTE]
> As premissas adotadas onde o enunciado deixa margem de interpretação estão em [docs/uml/CHANGELOG-modelos.md](docs/uml/CHANGELOG-modelos.md#decisões-de-projeto-premissas).

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação:** login obrigatório com usuário e senha para alunos, professores e secretaria; senhas criptografadas com BCrypt e acesso por perfil.
- 🎨 **Paleta do semestre (aluno):** catálogo de disciplinas com filtro por curso, barra de vagas em tempo real, matrícula como 1ª opção ou alternativa e cancelamento dentro do período.
- 🎼 **Minhas turmas (professor):** lista de alunos matriculados em cada disciplina que leciona.
- 🗂️ **Secretaria:** cadastro completo (CRUD) de cursos, disciplinas, alunos e professores.
- 📅 **Currículo e período:** geração do currículo do semestre, abertura e encerramento do período de matrículas, com relatório de disciplinas ativas e canceladas.
- 🔄 **Integração com sistema externo:** notificação ao Sistema de Cobranças a cada inscrição e no encerramento do período.
- 🧾 **Cobranças:** o aluno vê a própria cobrança; a secretaria acompanha todas as cobranças do semestre.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Framework/Biblioteca:** React 18.3
* **Linguagem:** JavaScript (ES6+), JSX
* **Roteamento:** React Router 6
* **Estilização:** CSS puro com variáveis (identidade visual própria), tipografia Jost (títulos) + Instrument Sans (textos)
* **Gerenciamento de Estado:** Context API (sessão do usuário) e hooks
* **Build Tool:** Vite 6

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0 (Web MVC, Data MongoDB, Security)
* **Build e dependências:** Apache Maven
* **Banco de Dados:** MongoDB Atlas
* **Persistência:** Spring Data MongoDB (`MongoRepository` e `MongoTemplate`)
* **Autenticação:** Spring Security, BCrypt e token assinado (HMAC-SHA256) no cabeçalho `Authorization: Bearer`

### ⚙️ Infraestrutura & DevOps

* **Cloud:** MongoDB Atlas (cluster gratuito)
* **Versionamento:** Git e GitHub, com commits no padrão Conventional Commits

---

## 🏗 Arquitetura

O sistema segue uma **arquitetura em camadas** com front-end e back-end separados, que conversam por uma **API REST (JSON)**:

- **Front-end (React + Vite):** telas separadas por perfil (`pages/aluno`, `pages/professor`, `pages/secretaria`). O arquivo `api.js` centraliza as chamadas HTTP e envia o token de login.
- **Back-end (Spring Boot), em camadas:**
  - **security:** filtro que valida o token e libera cada rota apenas para o perfil correto (`/api/aluno/**`, `/api/professor/**`, `/api/secretaria/**`).
  - **controller:** recebe as requisições REST e devolve DTOs.
  - **service:** concentra **todas as regras de negócio** (limites de matrícula, período, encerramento, cobrança).
  - **repository:** acesso ao MongoDB com Spring Data.
  - **model:** entidades de domínio, idênticas ao diagrama de classes.
  - **integration:** contrato `SistemaCobrancas` (interface) com uma implementação simulada.
- **Padrões adotados:** Service Layer, Repository, DTO, injeção de dependência e herança (`Usuario` → `Aluno`, `Professor`, `Secretaria`).
- **Decisões importantes:**
  - O limite de 60 alunos é garantido por uma **atualização atômica** no MongoDB (`findAndModify` com `alunosInscritos < 60`), o que evita ultrapassar o limite com acessos simultâneos.
  - O sistema externo de cobranças é acessado por uma **interface**, o que permite trocar a simulação por uma integração real sem alterar as regras.
- **Trade-off:** o Sistema de Cobranças é simulado (registra a cobrança no banco e no log), já que o enunciado não define a API do sistema financeiro.

### Diagramas

| Diagrama de Arquitetura | Diagrama de Classes |
| :---: | :---: |
| **Visão Geral (todas as classes por camada)** | **Modelo de Domínio (v2)** |
| <a href="docs/uml/v2/diagrama-de-arquitetura.png"><img src="docs/uml/v2/diagrama-de-arquitetura.png" alt="Diagrama de Arquitetura" width="380px"></a> | <a href="docs/uml/v2/diagrama-de-classes.png"><img src="docs/uml/v2/diagrama-de-classes.png" alt="Diagrama de Classes" width="380px"></a> |
| **Casos de Uso (v2)** | **Endpoints da API** |
| <a href="docs/uml/v2/casos-de-uso.png"><img src="docs/uml/v2/casos-de-uso.png" alt="Diagrama de Casos de Uso" width="380px"></a> | [Tabela de endpoints](docs/uml/v2/diagrama-de-arquitetura.md#endpoints-da-api) |

> Clique nas imagens para ampliar. Os diagramas também estão em Mermaid nos arquivos `.md`, renderizados pelo próprio GitHub.

---

## 🧩 Modelagem e Histórias de Usuário

Todas as versões dos modelos UML produzidas ao longo do projeto estão no repositório:

| Diagrama | v1 (inicial) | v2 (final, corrigida) |
|---|---|---|
| Casos de uso | [v1](docs/uml/v1/casos-de-uso.md) | [v2](docs/uml/v2/casos-de-uso.md) |
| Classes | [v1](docs/uml/v1/diagrama-de-classes.md) | [v2](docs/uml/v2/diagrama-de-classes.md) |
| Arquitetura | — | [v2](docs/uml/v2/diagrama-de-arquitetura.md) |
| O que mudou entre as versões | | [CHANGELOG-modelos.md](docs/uml/CHANGELOG-modelos.md) |

### 📖 Histórias de Usuário

#### 🎨 Aluno

**HU01 — Login**
Como **aluno**, quero entrar no sistema com meu usuário e senha, para acessar minha matrícula com segurança.
- ✅ Credenciais inválidas exibem mensagem de erro.
- ✅ Sem login, nenhuma tela interna pode ser acessada.

**HU02 — Matricular-me em disciplinas de 1ª opção**
Como **aluno**, quero escolher até **4 disciplinas de 1ª opção** no currículo do semestre, para montar minha grade.
- ✅ Só é possível durante o período de matrículas aberto.
- ✅ A 5ª disciplina de 1ª opção é recusada.
- ✅ Disciplinas com 60 alunos aparecem como **lotadas** e não aceitam novas inscrições.
- ✅ Não é possível se matricular duas vezes na mesma disciplina.

**HU03 — Escolher disciplinas alternativas**
Como **aluno**, quero escolher até **2 disciplinas alternativas**, para garantir uma reserva caso alguma de 1ª opção não aconteça.
- ✅ A 3ª alternativa é recusada.
- ✅ No encerramento do período, se uma disciplina de 1ª opção for cancelada, a alternativa assume o lugar dela (na ordem de escolha), desde que a alternativa esteja ativa e tenha vaga.

**HU04 — Cancelar matrícula**
Como **aluno**, quero cancelar uma matrícula feita anteriormente, para ajustar minha grade.
- ✅ Só é possível durante o período de matrículas.
- ✅ A vaga é liberada imediatamente (uma disciplina lotada volta a aceitar inscrições).

**HU05 — Ver minha grade e minha cobrança**
Como **aluno**, quero ver as disciplinas em que estou inscrito e o valor que será cobrado, para acompanhar minha situação no semestre.
- ✅ A cobrança é atualizada a cada inscrição ou cancelamento (o Sistema de Cobranças é notificado).

#### 🎼 Professor

**HU06 — Ver alunos por disciplina**
Como **professor**, quero ver a lista de alunos matriculados em cada disciplina que leciono, para me preparar para o semestre.
- ✅ O professor só vê as próprias disciplinas.
- ✅ A lista mostra nome, matrícula, curso e se o aluno entrou como 1ª opção ou alternativa.

#### 🗂️ Secretaria

**HU07 — Manter cursos**
Como **secretaria**, quero cadastrar, editar e excluir cursos (nome e número de créditos), para organizar a oferta da universidade.

**HU08 — Manter disciplinas**
Como **secretaria**, quero cadastrar, editar e excluir disciplinas, vinculando-as a um curso e a um professor, para compor o currículo.

**HU09 — Manter alunos e professores**
Como **secretaria**, quero cadastrar, editar e excluir alunos e professores, com usuário e senha, para que possam acessar o sistema.
- ✅ O login (usuário) é único no sistema.
- ✅ A senha é armazenada criptografada (BCrypt).

**HU10 — Gerar currículo do semestre**
Como **secretaria**, quero gerar o currículo do semestre escolhendo as disciplinas ofertadas, para definir o que os alunos podem cursar.

**HU11 — Abrir e encerrar o período de matrículas**
Como **secretaria**, quero abrir e encerrar o período de matrículas, para controlar quando os alunos podem se inscrever ou cancelar.
- ✅ Ao encerrar: disciplina com **menos de 3 alunos** é **cancelada**; com **3 ou mais** fica **ativa** para o semestre seguinte.
- ✅ Alternativas são promovidas para substituir disciplinas canceladas.
- ✅ As cobranças são recalculadas com as disciplinas efetivas.

**HU12 — Acompanhar cobranças**
Como **secretaria**, quero ver as cobranças enviadas ao Sistema de Cobranças, para conferir os valores por aluno.

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK:** versão **25** (necessário para o back-end Spring Boot)
* **Apache Maven:** versão 3.9 ou superior
* **Node.js:** versão LTS (v20.x ou superior), para o front-end React
* **Gerenciador de Pacotes:** npm
* **MongoDB Atlas:** um cluster (o plano gratuito serve)

---

### 🔑 Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

A forma recomendada é criar o arquivo **`backend/src/main/resources/application-local.properties`**. Ele está no `.gitignore`, então a senha do banco **nunca** vai para o GitHub. O `application.properties` carrega esse arquivo automaticamente.

```properties
spring.mongodb.uri=mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/prisma?retryWrites=true&w=majority
spring.data.mongodb.uri=mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/prisma?retryWrites=true&w=majority
```

Também é possível usar variáveis de ambiente do sistema:

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | String de conexão do MongoDB Atlas (com o banco `prisma`). | `mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/prisma` |
| `MONGODB_DATABASE` | Nome do banco (opcional). | `prisma` |
| `TOKEN_SECRET` | Chave usada para assinar os tokens de login (opcional). | `uma_chave_longa_e_segura` |

#### 2 Front-end (React, Vite)

Nenhuma variável é obrigatória: em desenvolvimento, o Vite redireciona `/api` para `http://localhost:8080`. Para apontar para outra API, crie `frontend/.env.local`:

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base do back-end (opcional). | `http://localhost:8080` |

---

### 📦 Instalação de Dependências

1. **Clone o repositório:**

```bash
git clone https://github.com/mafemelo/lab3-sistemamatricula.git
cd lab3-sistemamatricula
```

2. **Instale as dependências:**

#### Front-end (React)

```bash
cd frontend
npm install
cd ..
```

#### Back-end (Spring Boot)

```bash
cd backend
mvn clean install -DskipTests
cd ..
```

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

1. Em [cloud.mongodb.com](https://cloud.mongodb.com), crie ou use um cluster.
2. Em **Security → Database Access**, crie um usuário com senha (de preferência só letras e números).
3. Em **Security → Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Connect → Drivers**, copie a string de conexão e acrescente o banco **`prisma`** logo após `.net/`.
5. Configure a string conforme [Variáveis de Ambiente](#-variáveis-de-ambiente).

As coleções são criadas automaticamente. Na primeira execução, com o banco vazio, o sistema cria os **dados de demonstração**: 5 cursos, 15 disciplinas, 5 professores, 15 alunos, o currículo 2027/1 com período aberto e matrículas de exemplo.

---

### ⚡ Como Executar a Aplicação

Execute em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```
🚀 *O back-end estará disponível em **http://localhost:8080**.*

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm run dev
```
🎨 *O front-end estará disponível em **http://localhost:5173**.*

#### 🔑 Acessos de demonstração

Senha de todos: **`prisma123`**

| Perfil | Usuário | Observação |
|---|---|---|
| Secretaria | `secretaria` | Helena Duarte |
| Professor | `prof.caio` | Também: `prof.marina`, `prof.lia`, `prof.otavio`, `prof.clara` |
| Aluno | `aluno.ana` | Começa sem matrículas, ideal para demonstração |
| Aluno | `aluno.felipe` | Tem uma alternativa que será usada no encerramento |

> [!NOTE]
> Docker não é utilizado neste projeto: o banco roda no MongoDB Atlas (nuvem).

---

## 🚀 Deploy

O projeto foi entregue para execução local. Para publicar:

```bash
# 1. Build do Front-end: gera a pasta /dist com arquivos estáticos
cd frontend
npm run build

# 2. Build do Back-end: gera o .jar executável em /target
cd ../backend
mvn clean package -DskipTests

# 3. Execução do Back-end em produção
java -jar target/prisma-matriculas-1.0.0.jar
```

> 🔑 Em produção, configure `MONGODB_URI` e `TOKEN_SECRET` no provedor, inclua a URL do front-end em `app.cors.origens` e defina `VITE_API_URL` no build do front-end.

---

## 📂 Estrutura de Pastas

```
.
├── .gitignore                         # 🧹 Ignora node_modules, target, dist e application-local.properties
├── README.md                          # 📘 Documentação principal
├── LICENSE                            # ⚖️ Licença MIT
│
├── /frontend                          # 📁 Aplicação React + Vite
│   ├── .env.example                   # 🧩 Exemplo de variáveis do front-end
│   ├── index.html                     # 🌐 HTML base e fontes
│   ├── vite.config.js                 # ⚙️ Proxy /api → back-end
│   ├── /public                        # 📂 Logo (prisma.svg)
│   └── /src
│       ├── main.jsx · App.jsx         # 🚪 Entrada e rotas protegidas por perfil
│       ├── api.js                     # 🔌 Chamadas HTTP com token
│       ├── auth.jsx                   # 🔐 Sessão do usuário (Context API)
│       ├── styles.css                 # 🎨 Identidade visual
│       ├── /components                # 🧱 Layout, selos, barra de vagas, modal
│       └── /pages
│           ├── Login.jsx
│           ├── /aluno                 # 🎨 Minha paleta do semestre
│           ├── /professor             # 🎼 Minhas turmas
│           └── /secretaria            # 🗂️ Semestre, cadastros (Crud) e cobranças
│
├── /backend                           # 📁 Aplicação Spring Boot
│   ├── pom.xml                        # 🛠️ Build e dependências
│   └── /src/main
│       ├── /java/br/pucminas/prisma
│       │   ├── PrismaApplication.java # 🚀 Classe principal
│       │   ├── /config                # 🔧 Segurança, CORS e dados de demonstração
│       │   ├── /controller            # 🎮 Endpoints REST
│       │   ├── /dto                   # ✉️ Objetos de entrada e saída da API
│       │   ├── /exception             # 💥 Exceções e tratador global
│       │   ├── /integration           # 🔄 Sistema de Cobranças (interface + simulação)
│       │   ├── /model                 # 🧬 Entidades do domínio (+ /enums)
│       │   ├── /repository            # 🗄️ Repositórios Spring Data MongoDB
│       │   ├── /security              # 🛡️ Token e filtro de autenticação
│       │   └── /service               # ⚙️ Regras de negócio
│       └── /resources
│           └── application.properties # ⚙️ Configuração (sem senhas)
│
└── /docs
    ├── historias-de-usuario.md        # 📖 Histórias de usuário
    ├── /telas                         # 🖼️ Capturas de tela
    └── /uml
        ├── CHANGELOG-modelos.md       # 📝 Evolução v1 → v2 e premissas
        ├── /v1                        # 🧭 Modelos iniciais
        └── /v2                        # ✅ Modelos finais (alinhados ao código)
```

---

## 🎥 Demonstração

### 🌐 Aplicação Web

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Aluno — Minha paleta do semestre** |
| <img src="docs/telas/login.png" alt="Tela de Login" width="380px"> | <img src="docs/telas/aluno.png" alt="Tela do Aluno" width="380px"> |
| **Professor — Minhas turmas** | **Secretaria — Semestre e período de matrículas** |
| <img src="docs/telas/professor.png" alt="Tela do Professor" width="380px"> | <img src="docs/telas/secretaria.png" alt="Tela da Secretaria" width="380px"> |

### 💻 Exemplo de Saída no Terminal

#### 1. Login pela API (cURL)

```bash
curl -X POST 'http://localhost:8080/api/auth/login' \
     -H 'Content-Type: application/json' \
     -d '{"login":"aluno.ana","senha":"prisma123"}'
```

**Saída esperada:**
```json
{
  "token": "<token-de-acesso>",
  "id": "<id-do-aluno>",
  "nome": "Ana Beatriz Rocha",
  "login": "aluno.ana",
  "perfil": "ALUNO"
}
```

#### 2. Matrícula como 1ª opção

```bash
curl -X POST 'http://localhost:8080/api/aluno/matriculas' \
     -H 'Authorization: Bearer <token-de-acesso>' \
     -H 'Content-Type: application/json' \
     -d '{"disciplinaId":"<id-da-disciplina>","prioridade":"PRIMEIRA_OPCAO"}'
```

**Saída esperada ao tentar uma 5ª disciplina de 1ª opção (HTTP 400):**
```json
{ "erro": "Você já escolheu as 4 disciplinas de 1ª opção." }
```

#### 3. Log do Sistema de Cobranças

```text
INFO  SistemaCobrancasSimulado : [Sistema de Cobranças] Notificação recebida — aluno Yasmin Costa (2027015), semestre 2027/1, 4 disciplina(s), total R$ 2190,00
INFO  DataSeeder               : Dados de demonstração criados. Logins: secretaria / prof.caio / aluno.ana — senha: prisma123
```

---

## 🧪 Testes

Os testes foram **manuais**, seguindo as regras do enunciado:

| # | Cenário | Resultado esperado |
|---|---|---|
| 1 | Login com senha errada | Mensagem "Usuário ou senha inválidos." |
| 2 | Aluno escolhe a 5ª disciplina de 1ª opção | Recusado |
| 3 | Aluno escolhe a 3ª alternativa | Recusado |
| 4 | Disciplina atinge 60 alunos | Status **Lotada** e matrículas encerradas |
| 5 | Aluno cancela matrícula em disciplina lotada | Vaga liberada e disciplina volta a **Aberta** |
| 6 | Matrícula com o período fechado | Recusado |
| 7 | Secretaria encerra o período | Disciplinas com menos de 3 alunos ficam **Canceladas**; alternativas são aplicadas |
| 8 | Aluno acessa rota de secretaria | Acesso negado (HTTP 403) |

---

## 🔗 Documentações utilizadas

* 📖 **Front-end:** [Documentação oficial do **React**](https://react.dev/reference/react)
* 📖 **Build Tool:** [Guia de configuração do **Vite**](https://vitejs.dev/config/)
* 📖 **Back-end:** [Documentação oficial do **Spring Boot**](https://docs.spring.io/spring-boot/index.html)
* 📖 **Migração Spring Boot 4:** [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)
* 📖 **Persistência:** [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* 📖 **Segurança:** [Spring Security](https://docs.spring.io/spring-security/reference/)
* 📖 **Banco de dados:** [MongoDB Atlas — Documentação](https://www.mongodb.com/docs/atlas/)
* 📖 **Diagramas:** [Mermaid](https://mermaid.js.org/)
* 📖 **Guia de estilo:** [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
|---------|----------|-----------------|-------------|-----------|
| Maria Fernanda (Mafê Melo) | <div align="center"><img src="https://github.com/mafemelo.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/mafemelo"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/mariafernandameloereis"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:fernanda.meloereis@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

---

## 🤝 Contribuição

1. Faça um `fork` do projeto.
2. Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3. Faça commit das suas mudanças (`git commit -m 'feat: adiciona nova funcionalidade X'`), seguindo o padrão [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).
4. Faça o `push` para a branch (`git push origin feature/minha-feature`).
5. Abra um **Pull Request (PR)**.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](LICENSE)**.

---
