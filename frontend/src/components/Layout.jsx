import { useAuth } from '../auth'

const NOMES_PERFIL = { ALUNO: 'Aluno', PROFESSOR: 'Professor', SECRETARIA: 'Secretaria' }

export function Logo({ grande = false }) {
  return (
    <div className={`logo ${grande ? 'logo--grande' : ''}`}>
      <img src="/prisma.svg" alt="" />
      <div>
        <strong>Prisma</strong>
        <span>Universidade de Artes</span>
      </div>
    </div>
  )
}

export default function Layout({ titulo, subtitulo, children, nav }) {
  const { usuario, sair } = useAuth()
  return (
    <div className="app">
      <header className="topo">
        <Logo />
        {nav && <nav className="topo__nav">{nav}</nav>}
        <div className="topo__usuario">
          <div>
            <strong>{usuario?.nome}</strong>
            <span>{NOMES_PERFIL[usuario?.perfil]}</span>
          </div>
          <button className="btn btn--fantasma" onClick={sair}>Sair</button>
        </div>
      </header>
      <main className="conteudo">
        <div className="cabecalho">
          <h1>{titulo}</h1>
          {subtitulo && <p>{subtitulo}</p>}
        </div>
        {children}
      </main>
      <footer className="rodape">Prisma — Universidade de Artes · Sistema de Matrículas · LAB03 DIAW · PUC Minas</footer>
    </div>
  )
}
