import { useMemo, useState } from 'react'
import { api, dataHora, moeda } from '../../api'
import Layout from '../../components/Layout'
import { BarraVagas, Carregando, Selo, Vazio, useAviso, useDados } from '../../components/ui'

const MAX_PRIMEIRA = 4
const MAX_ALTERNATIVA = 2
const VIGENTES = ['INSCRITA', 'RESERVA', 'EFETIVADA']

export default function AlunoHome() {
  const aviso = useAviso()
  const [filtroCurso, setFiltroCurso] = useState('')
  const [busca, setBusca] = useState('')
  const [ocupado, setOcupado] = useState(null)

  const { dados, carregando, erro, recarregar } = useDados(async () => {
    const [curriculo, matriculas, cobranca] = await Promise.all([
      api('/aluno/curriculo'),
      api('/aluno/matriculas'),
      api('/aluno/cobranca'),
    ])
    return { curriculo, matriculas: matriculas ?? [], cobranca }
  })

  const curriculo = dados?.curriculo
  const matriculas = dados?.matriculas ?? []
  const vigentes = matriculas.filter((m) => VIGENTES.includes(m.status))
  const primeiras = vigentes.filter((m) => m.prioridade === 'PRIMEIRA_OPCAO')
  const alternativas = vigentes.filter((m) => m.prioridade === 'ALTERNATIVA')
  const escolhidas = new Set(vigentes.map((m) => m.disciplina?.id))
  const periodoAberto = !!curriculo?.periodoAberto

  const cursos = useMemo(() => {
    const mapa = new Map()
    curriculo?.disciplinas.forEach((d) => mapa.set(d.cursoId, { id: d.cursoId, nome: d.cursoNome, cor: d.cursoCor }))
    return [...mapa.values()]
  }, [curriculo])

  const visiveis = (curriculo?.disciplinas ?? []).filter(
    (d) =>
      (!filtroCurso || d.cursoId === filtroCurso) &&
      (!busca || `${d.codigo} ${d.nome} ${d.professorNome}`.toLowerCase().includes(busca.toLowerCase()))
  )

  async function matricular(disciplina, prioridade) {
    setOcupado(disciplina.id + prioridade)
    try {
      await api('/aluno/matriculas', { method: 'POST', body: { disciplinaId: disciplina.id, prioridade } })
      aviso.ok(`${disciplina.nome} adicionada como ${prioridade === 'PRIMEIRA_OPCAO' ? '1ª opção' : 'alternativa'}.`)
      await recarregar()
    } catch (e) {
      aviso.erro(e.message)
    } finally {
      setOcupado(null)
    }
  }

  async function cancelar(m) {
    if (!window.confirm(`Cancelar a matrícula em ${m.disciplina?.nome}?`)) return
    setOcupado(m.id)
    try {
      await api(`/aluno/matriculas/${m.id}`, { method: 'DELETE' })
      aviso.ok('Matrícula cancelada. A vaga foi liberada.')
      await recarregar()
    } catch (e) {
      aviso.erro(e.message)
    } finally {
      setOcupado(null)
    }
  }

  return (
    <Layout titulo="Minha paleta do semestre" subtitulo="Escolha até 4 disciplinas de 1ª opção e 2 alternativas de reserva.">
      {aviso.elemento}
      {carregando && !dados && <Carregando />}
      {erro && <div className="erro">{erro}</div>}
      {dados && !curriculo && <Vazio>A secretaria ainda não gerou o currículo do semestre.</Vazio>}

      {curriculo && (
        <>
          <div className={`faixa ${periodoAberto ? 'faixa--aberta' : 'faixa--fechada'}`}>
            <div>
              <strong>Semestre {curriculo.semestre}</strong>
              <span>
                {periodoAberto
                  ? 'Período de matrículas aberto: você pode se matricular e cancelar matrículas.'
                  : curriculo.status === 'ENCERRADO'
                    ? 'Período de matrículas encerrado. Confira abaixo a situação final das suas disciplinas.'
                    : 'O período de matrículas ainda não foi aberto pela secretaria.'}
              </span>
            </div>
            <Selo valor={curriculo.status} />
          </div>

          <div className="grade-aluno">
            <section>
              <div className="filtros">
                <input className="busca" placeholder="Buscar disciplina ou professor…" value={busca} onChange={(e) => setBusca(e.target.value)} />
                <div className="chips">
                  <button className={`chip ${!filtroCurso ? 'chip--ativo' : ''}`} onClick={() => setFiltroCurso('')}>Todos</button>
                  {cursos.map((c) => (
                    <button key={c.id} className={`chip ${filtroCurso === c.id ? 'chip--ativo' : ''}`} style={{ '--cor': c.cor }} onClick={() => setFiltroCurso(c.id)}>
                      <i className="ponto" /> {c.nome}
                    </button>
                  ))}
                </div>
              </div>

              <div className="cards">
                {visiveis.map((d) => {
                  const ja = escolhidas.has(d.id)
                  const indisponivel = !periodoAberto || d.status !== 'ABERTA'
                  return (
                    <article key={d.id} className="card-disc" style={{ '--cor': d.cursoCor }}>
                      <div className="card-disc__topo">
                        <span className="codigo">{d.codigo}</span>
                        <Selo valor={d.status} />
                      </div>
                      <h3>{d.nome}</h3>
                      <p className="suave">{d.descricao}</p>
                      <dl>
                        <div><dt>Curso</dt><dd>{d.cursoNome}</dd></div>
                        <div><dt>Professor</dt><dd>{d.professorNome}</dd></div>
                        <div><dt>Créditos</dt><dd>{d.creditos}</dd></div>
                        <div><dt>Valor</dt><dd>{moeda(d.valor)}</dd></div>
                      </dl>
                      <BarraVagas inscritos={d.alunosInscritos} maximo={d.vagasMaximas} />
                      <div className="card-disc__acoes">
                        {ja ? (
                          <span className="ja">✓ Na sua paleta</span>
                        ) : (
                          <>
                            <button className="btn btn--primario" disabled={indisponivel || primeiras.length >= MAX_PRIMEIRA || !!ocupado}
                              onClick={() => matricular(d, 'PRIMEIRA_OPCAO')}>
                              {ocupado === d.id + 'PRIMEIRA_OPCAO' ? '…' : '+ 1ª opção'}
                            </button>
                            <button className="btn" disabled={indisponivel || alternativas.length >= MAX_ALTERNATIVA || !!ocupado}
                              onClick={() => matricular(d, 'ALTERNATIVA')}>
                              {ocupado === d.id + 'ALTERNATIVA' ? '…' : '+ Alternativa'}
                            </button>
                          </>
                        )}
                      </div>
                    </article>
                  )
                })}
                {visiveis.length === 0 && <Vazio>Nenhuma disciplina encontrada.</Vazio>}
              </div>
            </section>

            <aside className="paleta">
              <h2>Minha paleta</h2>
              <h4>1ª opção <small>{primeiras.length}/{MAX_PRIMEIRA}</small></h4>
              <Slots itens={primeiras} total={MAX_PRIMEIRA} podeCancelar={periodoAberto} onCancelar={cancelar} ocupado={ocupado} />
              <h4>Alternativas (reserva) <small>{alternativas.length}/{MAX_ALTERNATIVA}</small></h4>
              <Slots itens={alternativas} total={MAX_ALTERNATIVA} podeCancelar={periodoAberto} onCancelar={cancelar} ocupado={ocupado} tracejado />
              <p className="nota">Se uma disciplina de 1ª opção for cancelada por ter menos de 3 alunos, uma alternativa assume o lugar dela no encerramento do período.</p>

              <Historico matriculas={matriculas.filter((m) => !VIGENTES.includes(m.status))} />
              <CartaoCobranca cobranca={dados.cobranca} />
            </aside>
          </div>
        </>
      )}
    </Layout>
  )
}

function Slots({ itens, total, podeCancelar, onCancelar, ocupado, tracejado }) {
  const vazios = Math.max(0, total - itens.length)
  return (
    <ul className="slots">
      {itens.map((m) => (
        <li key={m.id} className="slot" style={{ '--cor': m.disciplina?.cursoCor }}>
          <div>
            <strong>{m.disciplina?.nome}</strong>
            <span>{m.disciplina?.codigo} · {m.disciplina?.professorNome}</span>
          </div>
          <div className="slot__fim">
            <Selo valor={m.status} />
            {podeCancelar && (
              <button className="btn btn--mini" disabled={!!ocupado} onClick={() => onCancelar(m)} title="Cancelar matrícula">Cancelar</button>
            )}
          </div>
        </li>
      ))}
      {Array.from({ length: vazios }).map((_, i) => (
        <li key={`v${i}`} className={`slot slot--vazio ${tracejado ? 'slot--tracejado' : ''}`}>Espaço livre</li>
      ))}
    </ul>
  )
}

function Historico({ matriculas }) {
  if (matriculas.length === 0) return null
  return (
    <details className="historico">
      <summary>Histórico ({matriculas.length})</summary>
      <ul>
        {matriculas.map((m) => (
          <li key={m.id}>
            <span>{m.disciplina?.codigo} · {m.disciplina?.nome}</span>
            <Selo valor={m.status} />
          </li>
        ))}
      </ul>
    </details>
  )
}

function CartaoCobranca({ cobranca }) {
  return (
    <div className="cobranca">
      <div className="cobranca__topo">
        <h4>Cobrança do semestre</h4>
        {cobranca && <Selo valor={cobranca.status} />}
      </div>
      {!cobranca || cobranca.itens.length === 0 ? (
        <p className="suave">Nenhuma disciplina cobrada ainda.</p>
      ) : (
        <>
          <ul>
            {cobranca.itens.map((i) => (
              <li key={i.disciplinaId}><span>{i.disciplinaNome}</span><span>{moeda(i.valor)}</span></li>
            ))}
          </ul>
          <div className="cobranca__total"><span>Total</span><strong>{moeda(cobranca.valorTotal)}</strong></div>
          <p className="nota">Sistema de Cobranças notificado em {dataHora(cobranca.ultimaNotificacao)}. Alternativas só são cobradas se forem usadas.</p>
        </>
      )}
    </div>
  )
}
