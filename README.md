# 🎨 Prisma — Universidade de Artes · Sistema de Matrículas

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?logo=springboot)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react)
![Vite](https://img.shields.io/badge/Vite-6-646CFF?logo=vite)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-47A248?logo=mongodb)

> **LAB03 — DIAW (Desenvolvimento e Integração de Aplicações Web)** · Engenharia de Software · PUC Minas
> Professor: João Paulo Carneiro Aramuni

---

## 📚 Índice
- [Sobre o projeto](#-sobre-o-projeto)
- [Funcionalidades](#-funcionalidades)
- [Regras de negócio](#-regras-de-negócio)
- [Modelagem UML](#-modelagem-uml)
- [Histórias de usuário](#-histórias-de-usuário)
- [Tecnologias](#-tecnologias)
- [Arquitetura e estrutura de pastas](#-arquitetura-e-estrutura-de-pastas)
- [Como executar](#-como-executar)
- [Acessos de demonstração](#-acessos-de-demonstração)
- [Telas](#-telas)
- [Autora](#-autora)

---

## 📝 Sobre o projeto

A **Prisma — Universidade de Artes** é uma universidade fictícia com cinco cursos: **Artes Visuais, Música, Artes Cênicas, Cinema e Audiovisual e Design**.
Este sistema informatiza as matrículas: a secretaria gera o currículo de cada semestre e controla o período de matrículas; os alunos montam a sua **"paleta do semestre"** com até 4 disciplinas de 1ª opção e 2 alternativas; os professores consultam os alunos de cada disciplina; e o **Sistema de Cobranças** é notificado para cobrar o aluno pelas disciplinas do semestre.

## ✨ Funcionalidades

| Perfil | O que faz |
|---|---|
| 🔐 Todos | Login obrigatório com usuário e senha (senha criptografada com BCrypt, token de acesso) |
| 🎨 Aluno | Vê o currículo do semestre, filtra por curso, matricula-se (1ª opção ou alternativa), cancela matrículas, acompanha a própria cobrança |
| 🎼 Professor | Vê as disciplinas que leciona e a lista de alunos matriculados em cada uma |
| 🗂️ Secretaria | Mantém cursos, disciplinas, alunos e professores; gera o currículo do semestre; abre e encerra o período de matrículas; vê as cobranças enviadas |

## 📏 Regras de negócio

| Regra do enunciado | Onde está no código |
|---|---|
| Aluno escolhe **4 disciplinas de 1ª opção** e **2 alternativas** | `Aluno.MAX_PRIMEIRA_OPCAO`, `Aluno.MAX_ALTERNATIVAS`, `MatriculaService.matricular()` |
| Matricular/cancelar **somente no período de matrículas** | `Curriculo.isPeriodoAberto()`, `MatriculaService` |
| **Máximo de 60 alunos**; ao atingir, as matrículas são encerradas | `Disciplina.MAX_ALUNOS`, `MatriculaService.reservarVaga()` (atualização atômica no MongoDB) |
| No fim do período, **menos de 3 alunos → disciplina cancelada**; 3 ou mais → ativa | `Disciplina.encerrarPeriodo()`, `CurriculoService.encerrarPeriodo()` |
| Alternativas substituem disciplinas de 1ª opção canceladas (premissa adotada) | `CurriculoService.encerrarPeriodo()` |
| Após a inscrição, o **Sistema de Cobranças é notificado** | `SistemaCobrancas` (interface) + `SistemaCobrancasSimulado`, `CobrancaService.notificar()` |
| Professor vê os alunos de cada disciplina | `MatriculaService.turmasDoProfessor()` |
| Todos os usuários têm senha validada no login | `Usuario.validarSenha()`, `AuthService.login()` |

As premissas adotadas estão detalhadas em [docs/uml/CHANGELOG-modelos.md](docs/uml/CHANGELOG-modelos.md).

## 🧩 Modelagem UML

Todas as versões ficam no repositório, como o enunciado pede:

| Diagrama | v1 (inicial) | v2 (final) |
|---|---|---|
| Casos de uso | [v1](docs/uml/v1/casos-de-uso.md) | [v2](docs/uml/v2/casos-de-uso.md) |
| Classes | [v1](docs/uml/v1/diagrama-de-classes.md) | [v2](docs/uml/v2/diagrama-de-classes.md) |
| Arquitetura | — | [v2](docs/uml/v2/diagrama-de-arquitetura.md) |
| O que mudou entre as versões | | [CHANGELOG-modelos.md](docs/uml/CHANGELOG-modelos.md) |

### Diagrama de casos de uso (v2)
![Casos de uso](docs/uml/v2/casos-de-uso.png)

### Diagrama de classes (v2)
![Diagrama de classes](docs/uml/v2/diagrama-de-classes.png)

### Diagrama de arquitetura (v2)
![Arquitetura](docs/uml/v2/diagrama-de-arquitetura.png)

## 📖 Histórias de usuário

### 🎨 Aluno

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

### 🎼 Professor

**HU06 — Ver alunos por disciplina**
Como **professor**, quero ver a lista de alunos matriculados em cada disciplina que leciono, para me preparar para o semestre.
- ✅ O professor só vê as próprias disciplinas.
- ✅ A lista mostra nome, matrícula, curso e se o aluno entrou como 1ª opção ou alternativa.

### 🗂️ Secretaria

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

## 🛠 Tecnologias

- **Back-end:** Java 25 · Spring Boot 4.0 (Web MVC, Data MongoDB, Security) · Apache Maven
- **Front-end:** React 18 · Vite 6 · React Router
- **Banco de dados:** MongoDB Atlas
- **Autenticação:** login com usuário e senha, senhas com BCrypt, token assinado (HMAC-SHA256) enviado no cabeçalho `Authorization: Bearer`
- **Modelagem:** UML em Mermaid (renderizado pelo próprio GitHub) + imagens PNG

## 🏗 Arquitetura e estrutura de pastas

```
lab3-sistemamatricula/
├── backend/                         # API REST — Spring Boot
│   ├── pom.xml
│   └── src/main/java/br/pucminas/prisma/
│       ├── model/                   # entidades (Usuario, Aluno, Disciplina, Matricula, ...) e enums
│       ├── repository/              # Spring Data MongoDB
│       ├── service/                 # regras de negócio
│       ├── controller/              # endpoints REST
│       ├── security/                # token e filtro de autenticação
│       ├── integration/             # SistemaCobrancas (interface + simulação)
│       ├── dto/  exception/
│       └── config/                  # segurança, CORS e dados de demonstração
├── frontend/                        # React + Vite
│   └── src/
│       ├── pages/aluno | professor | secretaria
│       ├── components/              # layout, selos, barra de vagas, modal
│       └── api.js · auth.jsx
└── docs/
    ├── uml/v1 · uml/v2              # diagramas
    └── telas/                       # capturas de tela
```

## 🔧 Como executar

### Pré-requisitos
- JDK 25 e Maven 3.9+
- Node.js 20+
- Um cluster no **MongoDB Atlas** (o plano gratuito M0 serve)

### 1. MongoDB Atlas
1. Em [cloud.mongodb.com](https://cloud.mongodb.com), crie (ou use) um cluster.
2. Em **Database Access**, crie um usuário com senha.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Connect → Drivers**, copie a string de conexão e acrescente o nome do banco `prisma`:
   `mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/prisma?retryWrites=true&w=majority`

### 2. Back-end (porta 8080)
```bash
cd backend
# Linux/macOS
export MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/prisma?retryWrites=true&w=majority"
# Windows (PowerShell)
$env:MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/prisma?retryWrites=true&w=majority"

mvn spring-boot:run
```
Na primeira execução, com o banco vazio, o sistema cria os dados de demonstração (5 cursos, 15 disciplinas, 5 professores, 15 alunos, o currículo 2027/1 com período aberto e matrículas de exemplo).

> ⚠️ Nunca coloque a string de conexão com senha no `application.properties`: ele vai para o GitHub.

### 3. Front-end (porta 5173)
```bash
cd frontend
npm install
npm run dev
```
Acesse **http://localhost:5173**. O Vite redireciona `/api` para o back-end em `localhost:8080`.

## 🔑 Acessos de demonstração

Senha de todos: **`prisma123`**

| Perfil | Usuário | Observação |
|---|---|---|
| Secretaria | `secretaria` | Helena Duarte |
| Professor | `prof.caio` | Música (também `prof.marina`, `prof.lia`, `prof.otavio`, `prof.clara`) |
| Aluno | `aluno.ana` | Começa sem matrículas, ideal para demonstrar |
| Aluno | `aluno.felipe` | Tem uma alternativa que será usada no encerramento |

**Roteiro rápido de teste:** entre como `aluno.ana` e escolha 4 disciplinas + 2 alternativas → tente uma 5ª (é recusada) → entre como `prof.caio` e veja as turmas → entre como `secretaria`, encerre o período e veja quais disciplinas foram canceladas (menos de 3 alunos) e quantas alternativas foram aplicadas.

## 🖼 Telas

| Login | Aluno — minha paleta |
|---|---|
| ![Login](docs/telas/login.png) | ![Aluno](docs/telas/aluno.png) |

| Professor — minhas turmas | Secretaria — semestre |
|---|---|
| ![Professor](docs/telas/professor.png) | ![Secretaria](docs/telas/secretaria.png) |

## 👩‍💻 Autora

**Maria Fernanda (Mafê Melo)** — [@mafemelo](https://github.com/mafemelo)
