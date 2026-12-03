import { useCallback, useEffect, useState } from 'react'

const STATUS = {
  ABERTA: ['Aberta', 'verde'],
  LOTADA: ['Lotada', 'vermelho'],
  ATIVA: ['Ativa', 'azul'],
  CANCELADA: ['Cancelada', 'cinza'],
  INSCRITA: ['Inscrita', 'verde'],
  RESERVA: ['Reserva', 'amarelo'],
  EFETIVADA: ['Efetivada', 'azul'],
  DISCIPLINA_CANCELADA: ['Disciplina cancelada', 'cinza'],
  NAO_UTILIZADA: ['Alternativa não usada', 'cinza'],
  PLANEJADO: ['Planejado', 'amarelo'],
  MATRICULAS_ABERTAS: ['Matrículas abertas', 'verde'],
  ENCERRADO: ['Encerrado', 'cinza'],
  PRIMEIRA_OPCAO: ['1ª opção', 'tinta'],
  ALTERNATIVA: ['Alternativa', 'amarelo'],
  FECHADA: ['Valor final', 'azul'],
}

export function Selo({ valor }) {
  const [texto, cor] = STATUS[valor] ?? [valor, 'cinza']
  return <span className={`selo selo--${cor}`}>{texto}</span>
}

/** Barra de ocupação da disciplina (ex.: 42/60). */
export function BarraVagas({ inscritos, maximo = 60 }) {
  const pct = Math.min(100, Math.round((inscritos / maximo) * 100))
  const nivel = inscritos >= maximo ? 'cheia' : inscritos < 3 ? 'baixa' : pct >= 80 ? 'alta' : 'ok'
  return (
    <div className="vagas" title={`${inscritos} de ${maximo} vagas ocupadas`}>
      <div className="vagas__trilho">
        <div className={`vagas__barra vagas__barra--${nivel}`} style={{ width: `${Math.max(pct, 2)}%` }} />
        <div className="vagas__minimo" style={{ left: `${(3 / maximo) * 100}%` }} />
      </div>
      <span>{inscritos}/{maximo}</span>
    </div>
  )
}

export function Modal({ titulo, aberto, onFechar, children }) {
  if (!aberto) return null
  return (
    <div className="modal" onMouseDown={onFechar}>
      <div className="modal__caixa" onMouseDown={(e) => e.stopPropagation()}>
        <div className="modal__topo">
          <h2>{titulo}</h2>
          <button className="btn btn--fantasma" onClick={onFechar} aria-label="Fechar">✕</button>
        </div>
        {children}
      </div>
    </div>
  )
}

export function Carregando({ texto = 'Carregando…' }) {
  return <div className="vazio"><div className="spinner" />{texto}</div>
}

export function Vazio({ children }) {
  return <div className="vazio">{children}</div>
}

/** Mensagens rápidas (sucesso/erro) no canto da tela. */
export function useAviso() {
  const [aviso, setAviso] = useState(null)
  useEffect(() => {
    if (!aviso) return
    const t = setTimeout(() => setAviso(null), 4500)
    return () => clearTimeout(t)
  }, [aviso])
  const ok = useCallback((msg) => setAviso({ tipo: 'ok', msg }), [])
  const erro = useCallback((msg) => setAviso({ tipo: 'erro', msg }), [])
  const elemento = aviso ? <div className={`aviso aviso--${aviso.tipo}`} role="status">{aviso.msg}</div> : null
  return { ok, erro, elemento }
}

/** Carrega dados da API e expõe recarregar(). */
export function useDados(carregar, deps = []) {
  const [dados, setDados] = useState(null)
  const [erro, setErro] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const recarregar = useCallback(async () => {
    setCarregando(true)
    try {
      setDados(await carregar())
      setErro(null)
    } catch (e) {
      setErro(e.message)
    } finally {
      setCarregando(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps)
  useEffect(() => { recarregar() }, [recarregar])
  return { dados, erro, carregando, recarregar, setDados }
}
