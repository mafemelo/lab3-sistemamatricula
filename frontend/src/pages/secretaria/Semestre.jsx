import { useState } from 'react'
import { api, dataHora } from '../../api'
import { BarraVagas, Carregando, Modal, Selo, Vazio, useAviso, useDados } from '../../components/ui'

export default function Semestre() {
  const aviso = useAviso()
  const { dados, carregando, erro, recarregar } = useDados(async () => {
    const [atual, historico] = await Promise.all([api('/secretaria/curriculo-atual'), api('/secretaria/curriculos')])
    return { atual, historico }
  })
  const [resultado, setResultado] = useState(null)
  const [turma, setTurma] = useState(null)
  const [gerando, setGerando] = useState(false)
  const [ocupado, setOcupado] = useState(false)

  const c = dados?.atual
  const discs = c?.disciplinas ?? []

  async function acao(fn, msg) {
    setOcupado(true)
    try {
      const r = await fn()
      if (msg) aviso.ok(msg)
      await recarregar()
      return r
    } catch (e) {
      aviso.erro(e.message)
    } finally {
      setOcupado(false)
    }
  }

  const abrir = () => acao(() => api(`/secretaria/curriculos/${c.id}/abrir`, { method: 'POST' }), 'Período de matrículas aberto.')

  async function encerrar() {
    if (!window.confirm('Encerrar o período de matrículas? Disciplinas com menos de 3 alunos serão canceladas e as alternativas serão aplicadas. Não é possível desfazer.')) return
    const r = await acao(() => api(`/secretaria/curriculos/${c.id}/encerrar`, { method: 'POST' }))
    if (r) setResultado(r)
  }

  async function verTurma(d) {
    try {
      setTurma(await api(`/secretaria/disciplinas/${d.id}/alunos`))
    } catch (e) {
      aviso.erro(e.message)
    }
  }

  return (
    <section>
      {aviso.elemento}
      {carregando && !dados && <Carregando />}
      {erro && <div className="erro">{erro}</div>}

      {dados && !c && (
        <Vazio>
          Nenhum currículo gerado ainda.
          <button className="btn btn--primario" onClick={() => setGerando(true)}>Gerar currículo do semestre</button>
        </Vazio>
      )}

      {c && (
        <>
          <div className="semestre">
            <div>
              <span className="sobretitulo">Currículo do semestre</span>
              <h2>{c.semestre}</h2>
              <div className="semestre__info">
                <Selo valor={c.status} />
                <span>Gerado em {dataHora(c.dataGeracao)}</span>
                {c.periodo?.dataInicio && <span>Aberto em {dataHora(c.periodo.dataInicio)}</span>}
                {c.periodo?.dataFim && <span>Encerrado em {dataHora(c.periodo.dataFim)}</span>}
              </div>
            </div>
            <div className="semestre__acoes">
              {c.status === 'PLANEJADO' && <button className="btn btn--primario" disabled={ocupado} onClick={abrir}>Abrir período de matrículas</button>}
              {c.status === 'MATRICULAS_ABERTAS' && <button className="btn btn--perigo-cheio" disabled={ocupado} onClick={encerrar}>Encerrar período de matrículas</button>}
              {c.status !== 'MATRICULAS_ABERTAS' && <button className="btn" onClick={() => setGerando(true)}>Gerar novo currículo</button>}
            </div>
          </div>

          <div className="indicadores">
            <div className="indicador"><span>Disciplinas ofertadas</span><strong>{discs.length}</strong></div>
            <div className="indicador"><span>Matrículas de 1ª opção</span><strong>{discs.reduce((s, d) => s + d.alunosInscritos, 0)}</strong></div>
            <div className="indicador indicador--alerta"><span>Abaixo do mínimo (3)</span><strong>{discs.filter((d) => d.alunosInscritos < 3).length}</strong></div>
            <div className="indicador"><span>Lotadas (60)</span><strong>{discs.filter((d) => d.status === 'LOTADA').length}</strong></div>
          </div>

          <div className="tabela-wrap">
            <table className="tabela">
              <thead><tr><th>Código</th><th>Disciplina</th><th>Curso</th><th>Professor</th><th>Ocupação</th><th>Status</th><th /></tr></thead>
              <tbody>
                {discs.map((d) => (
                  <tr key={d.id}>
                    <td><span className="codigo">{d.codigo}</span></td>
                    <td><strong>{d.nome}</strong></td>
                    <td><span className="com-ponto" style={{ '--cor': d.cursoCor }}><i className="ponto" />{d.cursoNome}</span></td>
                    <td>{d.professorNome}</td>
                    <td style={{ minWidth: 160 }}><BarraVagas inscritos={d.alunosInscritos} maximo={d.vagasMaximas} /></td>
                    <td><Selo valor={d.status} /></td>
                    <td className="acoes"><button className="btn btn--mini" onClick={() => verTurma(d)}>Ver alunos</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="nota">A marca na barra indica o mínimo de 3 alunos para a disciplina acontecer. Ao atingir 60 alunos, as matrículas da disciplina são encerradas automaticamente.</p>

          {dados.historico.length > 1 && (
            <details className="historico">
              <summary>Semestres anteriores</summary>
              <ul>{dados.historico.slice(1).map((h) => <li key={h.id}><span>{h.semestre}</span><Selo valor={h.status} /></li>)}</ul>
            </details>
          )}
        </>
      )}

      <Modal titulo="Resultado do encerramento" aberto={!!resultado} onFechar={() => setResultado(null)}>
        {resultado && (
          <div className="resultado">
            <p>Semestre <strong>{resultado.semestre}</strong> encerrado. {resultado.alternativasPromovidas} alternativa(s) aplicada(s) e {resultado.cobrancasEnviadas} cobrança(s) final(is) enviada(s).</p>
            <div className="resultado__colunas">
              <div>
                <h4>✅ Ativas ({resultado.disciplinasAtivas.length})</h4>
                <ul>{resultado.disciplinasAtivas.map((d) => <li key={d}>{d}</li>)}</ul>
              </div>
              <div>
                <h4>⛔ Canceladas ({resultado.disciplinasCanceladas.length})</h4>
                <ul>{resultado.disciplinasCanceladas.map((d) => <li key={d}>{d}</li>)}</ul>
                {resultado.disciplinasCanceladas.length === 0 && <p className="suave">Nenhuma.</p>}
              </div>
            </div>
          </div>
        )}
      </Modal>

      <Modal titulo={turma ? `${turma.disciplina.codigo} · ${turma.disciplina.nome}` : ''} aberto={!!turma} onFechar={() => setTurma(null)}>
        {turma && (turma.alunos.length === 0 ? <Vazio>Nenhum aluno matriculado.</Vazio> : (
          <table className="tabela">
            <thead><tr><th>Aluno</th><th>Matrícula</th><th>Curso</th><th>Entrou como</th><th>Situação</th></tr></thead>
            <tbody>
              {turma.alunos.map((a) => (
                <tr key={a.alunoId}><td>{a.nome}</td><td>{a.matricula}</td><td>{a.cursoNome}</td><td><Selo valor={a.prioridade} /></td><td><Selo valor={a.status} /></td></tr>
              ))}
            </tbody>
          </table>
        ))}
      </Modal>

      {gerando && <GerarCurriculo onFechar={() => setGerando(false)} onGerado={() => { setGerando(false); aviso.ok('Currículo gerado. Abra o período de matrículas quando quiser.'); recarregar() }} />}
    </section>
  )
}

function GerarCurriculo({ onFechar, onGerado }) {
  const { dados: disciplinas, carregando } = useDados(() => api('/secretaria/disciplinas'))
  const [semestre, setSemestre] = useState('')
  const [selecionadas, setSelecionadas] = useState(new Set())
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)

  const porCurso = {}
  ;(disciplinas ?? []).forEach((d) => { (porCurso[d.cursoNome] ??= []).push(d) })

  const alternar = (id) => {
    const s = new Set(selecionadas)
    s.has(id) ? s.delete(id) : s.add(id)
    setSelecionadas(s)
  }

  async function gerar(e) {
    e.preventDefault()
    setSalvando(true)
    setErro('')
    try {
      await api('/secretaria/curriculos', { method: 'POST', body: { semestre, disciplinaIds: [...selecionadas] } })
      onGerado()
    } catch (err) {
      setErro(err.message)
    } finally {
      setSalvando(false)
    }
  }

  return (
    <Modal titulo="Gerar currículo do semestre" aberto onFechar={onFechar}>
      {carregando ? <Carregando /> : (
        <form className="form" onSubmit={gerar}>
          <label>Semestre *<input value={semestre} onChange={(e) => setSemestre(e.target.value)} placeholder="Ex.: 2027/2" required /></label>
          <div className="barra barra--compacta">
            <strong>Disciplinas ofertadas ({selecionadas.size})</strong>
            <button type="button" className="btn btn--mini" onClick={() => setSelecionadas(new Set((disciplinas ?? []).map((d) => d.id)))}>Selecionar todas</button>
          </div>
          <div className="checagem">
            {Object.entries(porCurso).map(([curso, lista]) => (
              <fieldset key={curso}>
                <legend>{curso}</legend>
                {lista.map((d) => (
                  <label key={d.id} className="check">
                    <input type="checkbox" checked={selecionadas.has(d.id)} onChange={() => alternar(d.id)} />
                    <span><span className="codigo">{d.codigo}</span> {d.nome}</span>
                  </label>
                ))}
              </fieldset>
            ))}
          </div>
          <p className="nota">As disciplinas selecionadas começam o novo semestre com 0 alunos e status "Aberta".</p>
          {erro && <div className="erro">{erro}</div>}
          <div className="form__rodape">
            <button type="button" className="btn" onClick={onFechar}>Cancelar</button>
            <button className="btn btn--primario" disabled={salvando || selecionadas.size === 0}>{salvando ? 'Gerando…' : 'Gerar currículo'}</button>
          </div>
        </form>
      )}
    </Modal>
  )
}
