import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import { api, dataHora, moeda } from '../../api'
import Layout from '../../components/Layout'
import { Carregando, Selo, Vazio, useDados } from '../../components/ui'
import Crud from './Crud'
import Semestre from './Semestre'

const ABAS = [
  ['semestre', 'Semestre'],
  ['disciplinas', 'Disciplinas'],
  ['cursos', 'Cursos'],
  ['alunos', 'Alunos'],
  ['professores', 'Professores'],
  ['cobrancas', 'Cobranças'],
]

export default function SecretariaHome() {
  // listas auxiliares para os campos de seleção
  const { dados: aux, recarregar: recarregarAux } = useDados(async () => {
    const [cursos, professores] = await Promise.all([api('/secretaria/cursos'), api('/secretaria/professores')])
    return { cursos, professores }
  })
  const opCursos = (aux?.cursos ?? []).map((c) => ({ valor: c.id, rotulo: c.nome }))
  const opProfs = (aux?.professores ?? []).map((p) => ({ valor: p.id, rotulo: p.nome }))
  const nomeCurso = (id) => aux?.cursos.find((c) => c.id === id)?.nome ?? '—'

  const nav = ABAS.map(([rota, rotulo]) => (
    <NavLink key={rota} to={`/secretaria/${rota}`} className={({ isActive }) => `aba ${isActive ? 'aba--ativa' : ''}`} onClick={recarregarAux}>
      {rotulo}
    </NavLink>
  ))

  return (
    <Layout titulo="Secretaria acadêmica" subtitulo="Currículo do semestre, período de matrículas e cadastros da Prisma." nav={nav}>
      <Routes>
        <Route index element={<Navigate to="semestre" replace />} />
        <Route path="semestre" element={<Semestre />} />
        <Route path="disciplinas" element={
          <Crud titulo="Disciplinas" singular="Disciplina" endpoint="/secretaria/disciplinas"
            colunas={[
              { rotulo: 'Código', render: (d) => <span className="codigo">{d.codigo}</span> },
              { rotulo: 'Disciplina', render: (d) => <strong>{d.nome}</strong> },
              { rotulo: 'Curso', render: (d) => <span className="com-ponto" style={{ '--cor': d.cursoCor }}><i className="ponto" />{d.cursoNome}</span> },
              { rotulo: 'Professor', render: (d) => d.professorNome },
              { rotulo: 'Créditos', render: (d) => d.creditos },
              { rotulo: 'Valor', render: (d) => moeda(d.valor) },
              { rotulo: 'Status', render: (d) => <Selo valor={d.status} /> },
            ]}
            campos={[
              { nome: 'codigo', rotulo: 'Código', obrigatorio: true, dica: 'Ex.: MUS104' },
              { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
              { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', opcoes: opCursos, obrigatorio: true },
              { nome: 'professorId', rotulo: 'Professor', tipo: 'select', opcoes: opProfs, obrigatorio: true },
              { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
              { nome: 'valor', rotulo: 'Valor no semestre (R$)', tipo: 'number', obrigatorio: true },
              { nome: 'descricao', rotulo: 'Ementa', tipo: 'textarea' },
            ]}
            formVazio={{ codigo: '', nome: '', cursoId: '', professorId: '', creditos: 4, valor: 500, descricao: '' }}
            paraForm={(d) => ({ codigo: d.codigo, nome: d.nome, cursoId: d.cursoId, professorId: d.professorId, creditos: d.creditos, valor: d.valor, descricao: d.descricao })}
          />} />
        <Route path="cursos" element={
          <Crud titulo="Cursos" singular="Curso" endpoint="/secretaria/cursos"
            colunas={[
              { rotulo: 'Curso', render: (c) => <span className="com-ponto" style={{ '--cor': c.cor }}><i className="ponto" /><strong>{c.nome}</strong></span> },
              { rotulo: 'Créditos', render: (c) => c.creditos },
              { rotulo: 'Descrição', render: (c) => <span className="suave">{c.descricao}</span> },
            ]}
            campos={[
              { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
              { nome: 'creditos', rotulo: 'Número de créditos', tipo: 'number', obrigatorio: true },
              { nome: 'cor', rotulo: 'Cor na interface', tipo: 'color' },
              { nome: 'descricao', rotulo: 'Descrição', tipo: 'textarea' },
            ]}
            formVazio={{ nome: '', creditos: 240, cor: '#6C5CE7', descricao: '' }}
          />} />
        <Route path="alunos" element={
          <Crud titulo="Alunos" singular="Aluno" endpoint="/secretaria/alunos"
            colunas={[
              { rotulo: 'Nome', render: (a) => <strong>{a.nome}</strong> },
              { rotulo: 'Matrícula', render: (a) => a.matricula },
              { rotulo: 'Usuário', render: (a) => <code>{a.login}</code> },
              { rotulo: 'Curso', render: (a) => nomeCurso(a.cursoId) },
              { rotulo: 'E-mail', render: (a) => a.email },
            ]}
            campos={[
              { nome: 'nome', rotulo: 'Nome completo', obrigatorio: true },
              { nome: 'matricula', rotulo: 'Nº de matrícula', obrigatorio: true },
              { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', opcoes: opCursos, obrigatorio: true },
              { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
              { nome: 'login', rotulo: 'Usuário (login)', obrigatorio: true },
              { nome: 'senha', rotulo: 'Senha', tipo: 'password', obrigatorio: true, dica: 'Mínimo de 6 caracteres' },
            ]}
            formVazio={{ nome: '', matricula: '', cursoId: '', email: '', login: '', senha: '' }}
            paraForm={(a) => ({ nome: a.nome, matricula: a.matricula, cursoId: a.cursoId, email: a.email, login: a.login, senha: '' })}
          />} />
        <Route path="professores" element={
          <Crud titulo="Professores" singular="Professor" endpoint="/secretaria/professores"
            colunas={[
              { rotulo: 'Nome', render: (p) => <strong>{p.nome}</strong> },
              { rotulo: 'Área artística', render: (p) => p.areaArtistica },
              { rotulo: 'Usuário', render: (p) => <code>{p.login}</code> },
              { rotulo: 'E-mail', render: (p) => p.email },
            ]}
            campos={[
              { nome: 'nome', rotulo: 'Nome completo', obrigatorio: true },
              { nome: 'areaArtistica', rotulo: 'Área artística' },
              { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
              { nome: 'login', rotulo: 'Usuário (login)', obrigatorio: true },
              { nome: 'senha', rotulo: 'Senha', tipo: 'password', obrigatorio: true, dica: 'Mínimo de 6 caracteres' },
            ]}
            formVazio={{ nome: '', areaArtistica: '', email: '', login: '', senha: '' }}
            paraForm={(p) => ({ nome: p.nome, areaArtistica: p.areaArtistica, email: p.email, login: p.login, senha: '' })}
          />} />
        <Route path="cobrancas" element={<Cobrancas />} />
        <Route path="*" element={<Navigate to="semestre" replace />} />
      </Routes>
    </Layout>
  )
}

function Cobrancas() {
  const { dados, carregando, erro } = useDados(() => api('/secretaria/cobrancas'))
  const total = (dados ?? []).reduce((s, c) => s + c.cobranca.valorTotal, 0)
  return (
    <section>
      <div className="barra">
        <h2>Cobranças enviadas <small>{dados?.length ?? 0}</small></h2>
        <div className="indicador indicador--inline"><span>Total do semestre</span><strong>{moeda(total)}</strong></div>
      </div>
      <p className="suave">Registro das notificações enviadas pelo Sistema de Matrículas ao Sistema de Cobranças.</p>
      {carregando && !dados && <Carregando />}
      {erro && <div className="erro">{erro}</div>}
      {dados && dados.length === 0 && <Vazio>Nenhuma cobrança neste semestre.</Vazio>}
      {dados && dados.length > 0 && (
        <div className="tabela-wrap">
          <table className="tabela">
            <thead><tr><th>Aluno</th><th>Matrícula</th><th>Semestre</th><th>Disciplinas</th><th>Total</th><th>Situação</th><th>Última notificação</th></tr></thead>
            <tbody>
              {dados.map(({ cobranca: c, alunoNome, alunoMatricula }) => (
                <tr key={c.id}>
                  <td><strong>{alunoNome}</strong></td>
                  <td>{alunoMatricula}</td>
                  <td>{c.semestre}</td>
                  <td className="suave">{c.itens.map((i) => i.disciplinaNome.split(' · ')[0]).join(', ') || '—'}</td>
                  <td><strong>{moeda(c.valorTotal)}</strong></td>
                  <td><Selo valor={c.status} /></td>
                  <td>{dataHora(c.ultimaNotificacao)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
