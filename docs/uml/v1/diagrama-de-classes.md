# Diagrama de Classes — v1 (Projeto Estrutural)

> Versão inicial do modelo de domínio. Pacote `br.pucminas.prisma.model`.
> Imagem exportada: `diagrama-de-classes.png`.

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senha
        +getPerfil() Perfil
        +validarSenha(senhaDigitada, encoder) boolean
    }
    class Aluno {
        -String matricula
        -String email
        -String cursoId
        +MAX_PRIMEIRA_OPCAO = 4$
        +MAX_ALTERNATIVAS = 2$
    }
    class Professor {
        -String areaArtistica
        -String email
    }
    class Secretaria {
        -String setor
    }
    class Curso {
        -String id
        -String nome
        -int creditos
    }
    class Disciplina {
        -String id
        -String codigo
        -String nome
        -int creditos
        -double valor
        -int alunosInscritos
        -StatusDisciplina status
        +MAX_ALUNOS = 60$
        +MIN_ALUNOS = 3$
        +temVaga() boolean
        +atingiuMinimo() boolean
        +encerrarPeriodo() void
    }
    class Curriculo {
        -String id
        -String semestre
        -List~String~ disciplinaIds
        -StatusCurriculo status
        +isPeriodoAberto() boolean
    }
    class PeriodoMatricula {
        -LocalDateTime dataInicio
        -LocalDateTime dataFim
        -boolean aberto
        +abrir() void
        +encerrar() void
    }
    class Matricula {
        -String id
        -PrioridadeMatricula prioridade
        -StatusMatricula status
        -LocalDateTime dataInscricao
        +cancelar() void
    }
    class Cobranca {
        -String id
        -String semestre
        -double valorTotal
        +calcularTotal() void
    }
    class SistemaCobrancas {
        <<interface>>
        +notificarInscricao(aluno, curriculo, disciplinas) Cobranca
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria

    Curso "1" *-- "1..*" Disciplina : é constituído por
    Aluno "*" --> "1" Curso : cursa
    Professor "1" --> "*" Disciplina : leciona
    Secretaria ..> Curriculo : gera
    Curriculo "1" *-- "1" PeriodoMatricula
    Curriculo "*" o-- "*" Disciplina : oferta
    Aluno "1" --> "0..6" Matricula : realiza
    Matricula "*" --> "1" Disciplina
    Matricula "*" --> "1" Curriculo
    SistemaCobrancas ..> Cobranca : registra
    Cobranca "*" --> "1" Aluno
```
