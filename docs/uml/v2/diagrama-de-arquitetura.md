# Diagrama de Arquitetura — v2

> Arquitetura em camadas: React (Vite) → API REST Spring Boot → MongoDB Atlas.
> Imagem exportada: `diagrama-de-arquitetura.png`.

```mermaid
flowchart LR
    subgraph FRONT["Front-end · React + Vite (porta 5173)"]
        direction TB
        LOGIN[Login]
        PA[Tela do Aluno<br/>Minha paleta]
        PP[Tela do Professor<br/>Minhas turmas]
        PS[Tela da Secretaria<br/>Semestre e cadastros]
        API[api.js<br/>fetch + token Bearer]
        LOGIN --> API
        PA --> API
        PP --> API
        PS --> API
    end

    subgraph BACK["Back-end · Spring Boot 4 / Java 25 (porta 8080)"]
        direction TB
        SEG["security<br/>TokenAuthFilter · TokenService<br/>SecurityConfig · BCrypt"]
        CTRL["controller<br/>AuthController · AlunoController<br/>ProfessorController · SecretariaController"]
        SERV["service<br/>AuthService · MatriculaService · CurriculoService<br/>DisciplinaService · CursoService · UsuarioService · CobrancaService"]
        REPO["repository<br/>Spring Data MongoDB"]
        MODEL["model<br/>Usuario, Aluno, Professor, Secretaria, Curso,<br/>Disciplina, Curriculo, Matricula, Cobranca"]
        INT["integration<br/>SistemaCobrancas (interface)<br/>SistemaCobrancasSimulado"]
        SEG --> CTRL --> SERV --> REPO
        SERV --> INT
        REPO -.-> MODEL
    end

    DB[("MongoDB Atlas<br/>alunos · professores · secretaria · cursos<br/>disciplinas · curriculos · matriculas · cobrancas")]
    COB["Sistema de Cobranças<br/>(externo)"]

    API -- "HTTP/JSON /api/**" --> SEG
    REPO --> DB
    INT -. "notificação" .-> COB
```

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
