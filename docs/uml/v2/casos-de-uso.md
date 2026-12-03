# Diagrama de Casos de Uso — v2 (versão final)

> Versão corrigida após a implementação. Mudanças em relação à v1: novo UC15 (Acompanhar cobranças), UC13 passa a incluir a promoção de alternativas e UC14 também é acionado no encerramento.
> O GitHub renderiza o diagrama abaixo automaticamente (Mermaid). A imagem exportada está em `casos-de-uso.png`.

```mermaid
flowchart LR
    %% Atores
    ALU["🎨 Aluno"]
    PRO["🎼 Professor"]
    SEC["🗂️ Secretaria"]
    COB["💳 Sistema de Cobranças<br/>(sistema externo)"]

    subgraph PRISMA["Prisma — Sistema de Matrículas"]
        direction TB
        UC01([UC01 Fazer login])
        UC02([UC02 Matricular-se em disciplina<br/>1ª opção — máx. 4])
        UC03([UC03 Escolher disciplina alternativa<br/>reserva — máx. 2])
        UC04([UC04 Cancelar matrícula])
        UC05([UC05 Consultar minha grade e cobrança])
        UC06([UC06 Consultar alunos por disciplina])
        UC07([UC07 Manter cursos])
        UC08([UC08 Manter disciplinas])
        UC09([UC09 Manter alunos])
        UC10([UC10 Manter professores])
        UC11([UC11 Gerar currículo do semestre])
        UC12([UC12 Abrir período de matrículas])
        UC13([UC13 Encerrar período de matrículas])
        UC14([UC14 Notificar cobrança])
        UC15([UC15 Acompanhar cobranças])
        UCP([Promover alternativas])
        UCV([Validar período e vagas])
    end

    ALU --- UC01
    PRO --- UC01
    SEC --- UC01

    ALU --- UC02
    ALU --- UC03
    ALU --- UC04
    ALU --- UC05

    PRO --- UC06

    SEC --- UC07
    SEC --- UC08
    SEC --- UC09
    SEC --- UC10
    SEC --- UC11
    SEC --- UC12
    SEC --- UC13
    SEC --- UC15
    UC13 -. "&lt;&lt;include&gt;&gt;" .-> UCP
    UC13 -. "&lt;&lt;include&gt;&gt;" .-> UC14

    UC02 -. "&lt;&lt;include&gt;&gt;" .-> UCV
    UC03 -. "&lt;&lt;include&gt;&gt;" .-> UCV
    UC02 -. "&lt;&lt;include&gt;&gt;" .-> UC14
    UC04 -. "&lt;&lt;include&gt;&gt;" .-> UC14
    UC14 --- COB
```

## Descrição resumida dos casos de uso

| ID | Caso de uso | Ator | Regra principal |
|---|---|---|---|
| UC01 | Fazer login | Todos | Usuário e senha obrigatórios; a senha é validada no login |
| UC02 | Matricular-se em disciplina | Aluno | Até 4 disciplinas de 1ª opção; só dentro do período; máx. 60 alunos por disciplina |
| UC03 | Escolher disciplina alternativa | Aluno | Até 2 alternativas, usadas como reserva se uma de 1ª opção for cancelada |
| UC04 | Cancelar matrícula | Aluno | Só dentro do período de matrículas |
| UC05 | Consultar grade e cobrança | Aluno | Mostra as disciplinas escolhidas e a cobrança gerada |
| UC06 | Consultar alunos por disciplina | Professor | Professor vê os alunos das disciplinas que leciona |
| UC07–UC10 | Manter cursos, disciplinas, alunos e professores | Secretaria | Cadastro, edição e exclusão |
| UC11 | Gerar currículo do semestre | Secretaria | Define quais disciplinas serão ofertadas no semestre |
| UC12 | Abrir período de matrículas | Secretaria | Libera matrículas e cancelamentos |
| UC13 | Encerrar período de matrículas | Secretaria | Disciplina com < 3 alunos é cancelada; com ≥ 3 fica ativa; alternativas substituem disciplinas canceladas |
| UC14 | Notificar cobrança | Sistema de Cobranças | A cada inscrição/cancelamento (valor parcial) e no encerramento (valor final) |
| UC15 | Acompanhar cobranças | Secretaria | Lista as cobranças enviadas no semestre |
