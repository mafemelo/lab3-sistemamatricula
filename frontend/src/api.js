// Cliente HTTP da API do Spring Boot. Envia o token de login em todas as requisições.
const BASE = import.meta.env.VITE_API_URL ?? ''
const CHAVE = 'prisma.sessao'

export function lerSessao() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE))
  } catch {
    return null
  }
}

export function salvarSessao(sessao) {
  try {
    if (sessao) localStorage.setItem(CHAVE, JSON.stringify(sessao))
    else localStorage.removeItem(CHAVE)
  } catch {
    /* navegador sem armazenamento: a sessão fica só em memória */
  }
}

export async function api(caminho, { method = 'GET', body } = {}) {
  const sessao = lerSessao()
  const headers = { 'Content-Type': 'application/json' }
  if (sessao?.token) headers.Authorization = `Bearer ${sessao.token}`

  let resp
  try {
    resp = await fetch(`${BASE}/api${caminho}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new Error('Não foi possível conectar à API. O back-end está rodando na porta 8080?')
  }

  if (resp.status === 401) {
    salvarSessao(null)
    if (!caminho.startsWith('/auth/login')) window.location.href = '/login'
    throw new Error('Sessão expirada. Faça login novamente.')
  }
  if (resp.status === 403) throw new Error('Você não tem permissão para esta ação.')
  if (resp.status === 204) return null

  const texto = await resp.text()
  const dados = texto ? JSON.parse(texto) : null
  if (!resp.ok) throw new Error(dados?.erro ?? `Erro ${resp.status}`)
  return dados
}

export const moeda = (v) =>
  (v ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

export const dataHora = (v) =>
  v ? new Date(v).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' }) : '—'
