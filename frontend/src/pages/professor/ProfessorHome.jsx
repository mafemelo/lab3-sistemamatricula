import { useState } from 'react'
import { api } from '../../api'
import Layout from '../../components/Layout'
import { BarraVagas, Carregando, Selo, Vazio, useDados } from '../../components/ui'

export default function ProfessorHome() {
  const { dados: turmas, carregando, erro } = useDados(() => api('/professor/turmas'))
  const [aberta, setAberta] = useState(undefined) // por padrão, a 1ª turma começa aberta

  const total = (turmas ?? []).reduce((s, t) => s + t.alunos.length, 0)

  return (
    <Layout titulo="Minhas turmas" subtitulo="Alunos matriculados em cada disciplina que você leciona neste semestre.">
      {carregando && !turmas && <Carregando />}
      {erro && <div className="erro">{erro}</div>}
      {turmas && turmas.length === 0 && <Vazio>Você não tem disciplinas no currículo deste semestre.</Vazio>}

      {turmas && turmas.length > 0 && (
        <>
          <div className="indicadores">
            <div className="indicador"><span>Disciplinas</span><strong>{turmas.length}</strong></div>
            <div className="indicador"><span>Alunos matriculados</span><strong>{total}</strong></div>
            <div className="indicador"><span>Abaixo do mínimo (3)</span><strong>{turmas.filter((t) => t.disciplina.alunosInscritos < 3).length}</strong></div>
          </div>

          <div className="turmas">
            {turmas.map((t, idx) => {
              const d = t.disciplina
              const expandida = aberta === undefined ? idx === 0 : aberta === d.id
              return (
                <article key={d.id} className="turma" style={{ '--cor': d.cursoCor }}>
                  <button className="turma__topo" onClick={() => setAberta(expandida ? null : d.id)}>
                    <div>
                      <span className="codigo">{d.codigo} · {d.cursoNome}</span>
                      <h3>{d.nome}</h3>
                    </div>
                    <div className="turma__resumo">
                      <BarraVagas inscritos={d.alunosInscritos} maximo={d.vagasMaximas} />
                      <Selo valor={d.status} />
                      <span className="seta">{expandida ? '▴' : '▾'}</span>
                    </div>
                  </button>
                  {expandida && (
                    t.alunos.length === 0 ? (
                      <Vazio>Nenhum aluno matriculado ainda.</Vazio>
                    ) : (
                      <table className="tabela">
                        <thead>
                          <tr><th>#</th><th>Aluno</th><th>Matrícula</th><th>Curso</th><th>E-mail</th><th>Entrou como</th><th>Situação</th></tr>
                        </thead>
                        <tbody>
                          {t.alunos.map((a, i) => (
                            <tr key={a.alunoId}>
                              <td>{i + 1}</td>
                              <td><strong>{a.nome}</strong></td>
                              <td>{a.matricula}</td>
                              <td>{a.cursoNome}</td>
                              <td>{a.email}</td>
                              <td><Selo valor={a.prioridade} /></td>
                              <td><Selo valor={a.status} /></td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    )
                  )}
                </article>
              )
            })}
          </div>
        </>
      )}
    </Layout>
  )
}
