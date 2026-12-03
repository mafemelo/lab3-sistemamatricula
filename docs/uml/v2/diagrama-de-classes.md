# Diagrama de Classes — v2 (versão final, alinhada ao código)

> Cada classe abaixo existe em `backend/src/main/java/br/pucminas/prisma/model` com os mesmos atributos e métodos.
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
        +getPerfil() Perfil*
        +validarSenha(senhaDigitada, encoder) boolean
    }
    class Aluno {
        +MAX_PRIMEIRA_OPCAO = 4$
        +MAX_ALTERNATIVAS = 2$
        -String matricula
        -String email
        -String cursoId
        +getPerfil() Perfil
    }
    class Professor {
        -String areaArtistica
        -String email
        +getPerfil() Perfil
    }
    class Secretaria {
        -String setor
        +getPerfil() Perfil
    }
    class Curso {
        -String id
        -String nome
        -int creditos
        -String descricao
        -String cor
    }
    class Disciplina {
        +MAX_ALUNOS = 60$
        +MIN_ALUNOS = 3$
        -String id
        -String codigo
        -String nome
        -String descricao
        -int creditos
        -double valor
        -String cursoId
        -String professorId
        -int alunosInscritos
        -StatusDisciplina status
        +temVaga() boolean
        +atingiuMinimo() boolean
        +encerrarPeriodo() void
    }
    class Curriculo {
        -String id
        -String semestre
        -List~String~ disciplinaIds
        -StatusCurriculo status
        -PeriodoMatricula periodo
        -LocalDateTime dataGeracao
        +isPeriodoAberto() boolean
        +ofereceDisciplina(disciplinaId) boolean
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
        -String alunoId
        -String disciplinaId
        -String curriculoId
        -PrioridadeMatricula prioridade
        -int ordem
        -StatusMatricula status
        -LocalDateTime dataInscricao
        +isPrimeiraOpcao() boolean
        +isVigente() boolean
        +cancelar() void
        +efetivar() void
    }
    class Cobranca {
        -String id
        -String alunoId
        -String curriculoId
        -String semestre
        -List~ItemCobranca~ itens
        -double valorTotal
        -StatusCobranca status
        -LocalDateTime ultimaNotificacao
        +calcularTotal() void
    }
    class ItemCobranca {
        -String disciplinaId
        -String disciplinaNome
        -double valor
    }
    class SistemaCobrancas {
        <<interface>>
        +notificarInscricao(aluno, curriculo, disciplinas, valorFinal) Cobranca
    }
    class SistemaCobrancasSimulado {
        +notificarInscricao(aluno, curriculo, disciplinas, valorFinal) Cobranca
    }

    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }
    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        LOTADA
        ATIVA
        CANCELADA
    }
    class PrioridadeMatricula {
        <<enumeration>>
        PRIMEIRA_OPCAO
        ALTERNATIVA
    }
    class StatusMatricula {
        <<enumeration>>
        INSCRITA
        RESERVA
        EFETIVADA
        CANCELADA
        DISCIPLINA_CANCELADA
        NAO_UTILIZADA
    }
    class StatusCurriculo {
        <<enumeration>>
        PLANEJADO
        MATRICULAS_ABERTAS
        ENCERRADO
    }
    class StatusCobranca {
        <<enumeration>>
        ABERTA
        FECHADA
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario ..> Perfil

    Curso "1" *-- "1..*" Disciplina : é constituído por
    Aluno "*" --> "1" Curso : cursa
    Professor "1" --> "*" Disciplina : leciona
    Secretaria ..> Curriculo : gera
    Curriculo "1" *-- "1" PeriodoMatricula
    Curriculo "*" o-- "1..*" Disciplina : oferta
    Aluno "1" --> "0..6" Matricula : realiza
    Matricula "*" --> "1" Disciplina
    Matricula "*" --> "1" Curriculo
    Cobranca "*" --> "1" Aluno
    Cobranca "1" *-- "0..6" ItemCobranca
    SistemaCobrancas <|.. SistemaCobrancasSimulado
    SistemaCobrancas ..> Cobranca : registra

    Disciplina ..> StatusDisciplina
    Matricula ..> PrioridadeMatricula
    Matricula ..> StatusMatricula
    Curriculo ..> StatusCurriculo
    Cobranca ..> StatusCobranca
```
