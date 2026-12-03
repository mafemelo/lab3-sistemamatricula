# 🎨 Prisma — Universidade de Artes · Sistema de Matrículas

> Laboratório 03 — DIAW (Desenvolvimento e Integração de Aplicações Web) · Engenharia de Software · PUC Minas

## 📝 Sobre o projeto

Sistema de matrículas da **Prisma — Universidade de Artes**, com cursos de Artes Visuais, Música, Artes Cênicas, Cinema e Audiovisual e Design.

## 🧭 Modelo de Análise

- Diagrama de Casos de Uso: [docs/uml/v1/casos-de-uso.md](docs/uml/v1/casos-de-uso.md)

## 📖 Histórias de Usuário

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
