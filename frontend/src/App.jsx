import { Navigate, Route, Routes } from 'react-router-dom'
import { rotaInicial, useAuth } from './auth'
import Login from './pages/Login'
import AlunoHome from './pages/aluno/AlunoHome'
import ProfessorHome from './pages/professor/ProfessorHome'
import SecretariaHome from './pages/secretaria/SecretariaHome'

// Rota protegida: exige login e o perfil correto.
function Protegida({ perfil, children }) {
  const { usuario } = useAuth()
  if (!usuario) return <Navigate to="/login" replace />
  if (usuario.perfil !== perfil) return <Navigate to={rotaInicial(usuario.perfil)} replace />
  return children
}

export default function App() {
  const { usuario } = useAuth()
  return (
    <Routes>
      <Route path="/login" element={usuario ? <Navigate to={rotaInicial(usuario.perfil)} replace /> : <Login />} />
      <Route path="/aluno" element={<Protegida perfil="ALUNO"><AlunoHome /></Protegida>} />
      <Route path="/professor" element={<Protegida perfil="PROFESSOR"><ProfessorHome /></Protegida>} />
      <Route path="/secretaria/*" element={<Protegida perfil="SECRETARIA"><SecretariaHome /></Protegida>} />
      <Route path="*" element={<Navigate to={usuario ? rotaInicial(usuario.perfil) : '/login'} replace />} />
    </Routes>
  )
}
