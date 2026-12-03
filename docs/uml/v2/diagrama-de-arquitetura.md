# Diagrama de Arquitetura — v2

> Arquitetura em camadas: React (Vite) → API REST Spring Boot (security → controller → service → repository) → MongoDB Atlas.
> Imagem exportada: `diagrama-de-arquitetura.png`.

```mermaid
flowchart TB
    subgraph FRONT["Front-end · React + Vite (porta 5173)"]
        direction LR
        LOGIN["pages/Login"]
        PA["pages/aluno/AlunoHome"]
        PP["pages/professor/ProfessorHome"]
        PS["pages/secretaria<br/>SecretariaHome · Semestre · Crud"]
        API["api.js · auth.jsx<br/>fetch + token Bearer"]
        LOGIN --> API
        PA --> API
        PP --> API
        PS --> API
    end

    subgraph BACK["Back-end · Spring Boot 4 / Java 25 (porta 8080) · br.pucminas.prisma"]
        direction TB
        APP["PrismaApplication"]
        SEG["security<br/>TokenAuthFilter · TokenService · UsuarioAutenticado"]
        CFG["config<br/>SecurityConfig · DataSeeder"]
        CTRL["controller<br/>AuthController · AlunoController<br/>ProfessorController · SecretariaController"]
        DTO["dto<br/>LoginRequest · LoginResponse · AlunoForm · ProfessorForm · UsuarioDTO<br/>MatriculaRequest · MatriculaDTO · CurriculoRequest · CurriculoDTO<br/>DisciplinaDTO · TurmaDTO · AlunoNaTurmaDTO · CobrancaDTO · ResultadoEncerramento"]
        EXC["exception<br/>RegraNegocioException · RecursoNaoEncontradoException · TratadorDeErros"]
        SERV["service<br/>AuthService · MatriculaService · CurriculoService · DisciplinaService<br/>CursoService · UsuarioService · CobrancaService"]
        INT["integration<br/>SistemaCobrancas (interface) · SistemaCobrancasSimulado"]
        REPO["repository (Spring Data MongoDB)<br/>AlunoRepository · ProfessorRepository · SecretariaRepository · CursoRepository<br/>DisciplinaRepository · CurriculoRepository · MatriculaRepository · CobrancaRepository"]
        MODEL["model — ver diagrama de classes<br/>Usuario · Aluno · Professor · Secretaria · Curso · Disciplina · Curriculo<br/>PeriodoMatricula · Matricula · Cobranca · ItemCobranca · enums"]
        CFG -.-> SEG
        SEG --> CTRL
        CTRL --> SERV
        CTRL -.-> DTO
        SERV -.-> EXC
        SERV --> INT
        SERV --> REPO
        REPO -.-> MODEL
    end

    DB[("MongoDB Atlas · banco prisma<br/>alunos · professores · secretaria · cursos<br/>disciplinas · curriculos · matriculas · cobrancas")]
    COB["Sistema de Cobranças (externo)"]

    API -- "HTTP/JSON /api/**" --> SEG
    REPO --> DB
    INT -. "notificação" .-> COB
```

> Todas as classes do back-end aparecem neste diagrama, no pacote em que estão no código. As classes de domínio (`model`) estão detalhadas no [diagrama de classes](diagrama-de-classes.md).

## Endpoints da API

| Método | Rota | Perfil | Descrição |
|---|---|---|---|
| POST | `/api/auth/login` | público | Login (usuário e senha) → token |
| GET | `/api/auth/me` | qualquer | Dados do usuário logado |
| GET | `/api/aluno/curriculo` | ALUNO | Currículo do semestre com as disciplinas |
| GET | `/api/aluno/matriculas` | ALUNO | Minhas matrículas |
| POST | `/api/aluno/matriculas` | ALUNO | Matricular (`PRIMEIRA_OPCAO` ou `ALTERNATIVA`) |
| DELETE | `/api/aluno/matriculas/{id}` | ALUNO | Cancelar matrícula |
| GET | `/api/aluno/cobranca` | ALUNO | Minha cobrança no semestre |
| GET | `/api/professor/turmas` | PROFESSOR | Minhas disciplinas com os alunos matriculados |
| GET/POST/PUT/DELETE | `/api/secretaria/cursos` | SECRETARIA | Manter cursos |
| GET/POST/PUT/DELETE | `/api/secretaria/disciplinas` | SECRETARIA | Manter disciplinas |
| GET | `/api/secretaria/disciplinas/{id}/alunos` | SECRETARIA | Alunos de uma disciplina |
| GET/POST/PUT/DELETE | `/api/secretaria/alunos` | SECRETARIA | Manter alunos |
| GET/POST/PUT/DELETE | `/api/secretaria/professores` | SECRETARIA | Manter professores |
| GET | `/api/secretaria/curriculo-atual` | SECRETARIA | Currículo atual |
| POST | `/api/secretaria/curriculos` | SECRETARIA | Gerar currículo do semestre |
| POST | `/api/secretaria/curriculos/{id}/abrir` | SECRETARIA | Abrir período de matrículas |
| POST | `/api/secretaria/curriculos/{id}/encerrar` | SECRETARIA | Encerrar período (ativa/cancela disciplinas) |
| GET | `/api/secretaria/cobrancas` | SECRETARIA | Cobranças do semestre |