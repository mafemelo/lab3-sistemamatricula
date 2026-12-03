# Evolução dos modelos UML (v1 → v2)

O enunciado pede que a apresentação compare o protótipo com os modelos iniciais e mostre as modificações feitas.
As duas versões estão no repositório: `docs/uml/v1` (início) e `docs/uml/v2` (final).

| # | O que mudou | Por quê |
|---|---|---|
| 1 | `Matricula` ganhou `ordem`, `alunoId`, `disciplinaId`, `curriculoId` e os métodos `isPrimeiraOpcao()`, `isVigente()` e `efetivar()` | A ordem define qual alternativa é usada primeiro; o encerramento precisa efetivar as matrículas |
| 2 | `StatusMatricula` passou a ter `RESERVA`, `EFETIVADA`, `DISCIPLINA_CANCELADA` e `NAO_UTILIZADA` | Representar o ciclo completo da matrícula, inclusive as alternativas |
| 3 | `Cobranca` passou a ter `ItemCobranca` (composição) e `StatusCobranca` (`ABERTA`/`FECHADA`) | A cobrança é atualizada durante o período e fechada com o valor final no encerramento |
| 4 | `SistemaCobrancas` ganhou o parâmetro `valorFinal` e uma implementação `SistemaCobrancasSimulado` | Diferenciar notificação parcial e final; o sistema externo é simulado no protótipo |
| 5 | `Disciplina` ganhou `codigo`, `descricao` e `valor` | `valor` é necessário para a cobrança; `codigo` identifica a disciplina para o aluno |
| 6 | `Curriculo` ganhou `ofereceDisciplina()` e `dataGeracao` | Validar se a disciplina pertence ao semestre e identificar o semestre atual |
| 7 | `Curso` ganhou `descricao` e `cor` | Identidade visual de cada curso na interface |
| 8 | Casos de uso: novo UC15 (Acompanhar cobranças) e inclusão de "Promover alternativas" no UC13 | A secretaria precisa conferir as cobranças; a regra das alternativas acontece no encerramento |
| 9 | Novo diagrama de arquitetura listando todas as classes por pacote | Documenta as camadas (security → controller → service → repository) e a integração com o MongoDB Atlas |


## Decisões de projeto (premissas)

- **Alternativas são reservas.** Elas não ocupam vaga durante o período. No encerramento, cada disciplina de 1ª opção cancelada é substituída pela próxima alternativa (na ordem de escolha) que esteja ativa e tenha vaga.
- **Mínimo de 3 alunos** é contado com as matrículas de 1ª opção no fim do período; uma alternativa não "salva" uma disciplina cancelada.
- **Limite de 60 alunos** é garantido com uma atualização atômica no MongoDB (`findAndModify` com a condição `alunosInscritos < 60`), o que evita ultrapassar o limite com acessos simultâneos.
- **Cobrança**: o Sistema de Cobranças é notificado a cada inscrição ou cancelamento (valor parcial, só 1ª opção) e no encerramento (valor final, disciplinas efetivadas).
- **Usuários** ficam em três coleções (`alunos`, `professores`, `secretaria`), todas herdando de `Usuario`; o login é único entre elas e a senha é salva com BCrypt.