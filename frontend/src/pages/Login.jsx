import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { rotaInicial, useAuth } from '../auth'
import { Logo } from '../components/Layout'

const DEMO = [
  { rotulo: 'Secretaria', login: 'secretaria' },
  { rotulo: 'Professor', login: 'prof.caio' },
  { rotulo: 'Aluno', login: 'aluno.ana' },
]

export default function Login() {
  const { entrar } = useAuth()
  const navegar = useNavigate()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function enviar(e) {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const u = await entrar(login, senha)
      navegar(rotaInicial(u.perfil), { replace: true })
    } catch (err) {
      setErro(err.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="login">
      <section className="login__arte" aria-hidden="true">
        <div className="forma forma--1" />
        <div className="forma forma--2" />
        <div className="forma forma--3" />
        <div className="forma forma--4" />
        <div className="login__frase">
          <span>Semestre 2027/1</span>
          <h2>Monte a sua<br /><em>paleta</em> do semestre.</h2>
          <p>Artes Visuais · Música · Artes Cênicas · Cinema · Design</p>
        </div>
      </section>

      <section className="login__painel">
        <Logo grande />
        <form onSubmit={enviar} className="form">
          <h1>Entrar</h1>
          <p className="suave">Acesso para alunos, professores e secretaria.</p>
          <label>
            Usuário
            <input value={login} onChange={(e) => setLogin(e.target.value)} autoComplete="username" required autoFocus />
          </label>
          <label>
            Senha
            <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} autoComplete="current-password" required />
          </label>
          {erro && <div className="erro">{erro}</div>}
          <button className="btn btn--primario btn--largo" disabled={enviando}>
            {enviando ? 'Entrando…' : 'Entrar'}
          </button>
        </form>
        <div className="demo">
          <span>Acessos de demonstração (senha <code>prisma123</code>):</span>
          <div>
            {DEMO.map((d) => (
              <button key={d.login} type="button" className="chip" onClick={() => { setLogin(d.login); setSenha('prisma123') }}>
                {d.rotulo} · {d.login}
              </button>
            ))}
          </div>
        </div>
      </section>
    </div>
  )
}
