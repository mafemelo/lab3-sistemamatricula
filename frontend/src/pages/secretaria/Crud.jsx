import { useState } from 'react'
import { api } from '../../api'
import { Carregando, Modal, Vazio, useAviso, useDados } from '../../components/ui'

/**
 * Tela genérica de cadastro (listar, criar, editar, excluir) usada pela secretaria.
 * campos: [{ nome, rotulo, tipo: 'text'|'number'|'password'|'select'|'textarea'|'color', opcoes, obrigatorio, dica }]
 */
export default function Crud({ titulo, singular, endpoint, colunas, campos, formVazio, paraForm, filtro }) {
  const aviso = useAviso()
  const { dados, carregando, erro, recarregar } = useDados(() => api(endpoint), [endpoint])
  const [form, setForm] = useState(null)
  const [editandoId, setEditandoId] = useState(null)
  const [salvando, setSalvando] = useState(false)
  const [busca, setBusca] = useState('')

  function novo() {
    setEditandoId(null)
    setForm({ ...formVazio })
  }

  function editar(item) {
    setEditandoId(item.id)
    setForm(paraForm ? paraForm(item) : { ...item })
  }

  async function salvar(e) {
    e.preventDefault()
    setSalvando(true)
    try {
      const corpo = { ...form }
      campos.filter((c) => c.tipo === 'number').forEach((c) => { corpo[c.nome] = Number(corpo[c.nome] || 0) })
      if (editandoId) await api(`${endpoint}/${editandoId}`, { method: 'PUT', body: corpo })
      else await api(endpoint, { method: 'POST', body: corpo })
      aviso.ok(`${singular} ${editandoId ? 'atualizado(a)' : 'cadastrado(a)'} com sucesso.`)
      setForm(null)
      recarregar()
    } catch (err) {
      aviso.erro(err.message)
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(item) {
    if (!window.confirm(`Excluir ${singular.toLowerCase()} "${item.nome}"? Esta ação não pode ser desfeita.`)) return
    try {
      await api(`${endpoint}/${item.id}`, { method: 'DELETE' })
      aviso.ok(`${singular} excluído(a).`)
      recarregar()
    } catch (err) {
      aviso.erro(err.message)
    }
  }

  const lista = (dados ?? []).filter((i) => !busca || JSON.stringify(i).toLowerCase().includes(busca.toLowerCase()))
    .filter((i) => !filtro || filtro(i))

  return (
    <section>
      {aviso.elemento}
      <div className="barra">
        <h2>{titulo} <small>{dados?.length ?? 0}</small></h2>
        <div className="barra__acoes">
          <input className="busca" placeholder="Buscar…" value={busca} onChange={(e) => setBusca(e.target.value)} />
          <button className="btn btn--primario" onClick={novo}>+ Novo(a) {singular.toLowerCase()}</button>
        </div>
      </div>

      {carregando && !dados && <Carregando />}
      {erro && <div className="erro">{erro}</div>}
      {dados && lista.length === 0 && <Vazio>Nenhum registro encontrado.</Vazio>}
      {lista.length > 0 && (
        <div className="tabela-wrap">
          <table className="tabela">
            <thead>
              <tr>{colunas.map((c) => <th key={c.rotulo}>{c.rotulo}</th>)}<th /></tr>
            </thead>
            <tbody>
              {lista.map((item) => (
                <tr key={item.id}>
                  {colunas.map((c) => <td key={c.rotulo}>{c.render(item)}</td>)}
                  <td className="acoes">
                    <button className="btn btn--mini" onClick={() => editar(item)}>Editar</button>
                    <button className="btn btn--mini btn--perigo" onClick={() => excluir(item)}>Excluir</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal titulo={`${editandoId ? 'Editar' : 'Cadastrar'} ${singular.toLowerCase()}`} aberto={!!form} onFechar={() => setForm(null)}>
        {form && (
          <form className="form form--grade" onSubmit={salvar}>
            {campos.map((c) => (
              <label key={c.nome} className={c.tipo === 'textarea' ? 'largo' : ''}>
                {c.rotulo}{c.obrigatorio && (!editandoId || c.tipo !== 'password') ? ' *' : ''}
                {c.tipo === 'select' ? (
                  <select value={form[c.nome] ?? ''} onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })} required={c.obrigatorio}>
                    <option value="">Selecione…</option>
                    {(c.opcoes ?? []).map((o) => <option key={o.valor} value={o.valor}>{o.rotulo}</option>)}
                  </select>
                ) : c.tipo === 'textarea' ? (
                  <textarea rows={3} value={form[c.nome] ?? ''} onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })} />
                ) : (
                  <input
                    type={c.tipo ?? 'text'}
                    step={c.tipo === 'number' ? 'any' : undefined}
                    value={form[c.nome] ?? ''}
                    onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })}
                    required={c.obrigatorio && !(editandoId && c.tipo === 'password')}
                    placeholder={editandoId && c.tipo === 'password' ? 'Deixe em branco para manter a senha' : c.dica}
                  />
                )}
              </label>
            ))}
            <div className="form__rodape largo">
              <button type="button" className="btn" onClick={() => setForm(null)}>Cancelar</button>
              <button className="btn btn--primario" disabled={salvando}>{salvando ? 'Salvando…' : 'Salvar'}</button>
            </div>
          </form>
        )}
      </Modal>
    </section>
  )
}
