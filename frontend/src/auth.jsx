import { createContext, useContext, useState } from 'react'
import { api, lerSessao, salvarSessao } from './api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => lerSessao())

  async function entrar(login, senha) {
    const resp = await api('/auth/login', { method: 'POST', body: { login, senha } })
    salvarSessao(resp)
    setUsuario(resp)
    return resp
  }

  function sair() {
    salvarSessao(null)
    setUsuario(null)
  }

  return <AuthContext.Provider value={{ usuario, entrar, sair }}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)

export const rotaInicial = (perfil) =>
  ({ ALUNO: '/aluno', PROFESSOR: '/professor', SECRETARIA: '/secretaria' })[perfil] ?? '/login'
