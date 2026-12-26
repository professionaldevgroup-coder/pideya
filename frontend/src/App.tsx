import { Route, Routes } from 'react-router'
import InicioPage from './features/salud/InicioPage.tsx'

function App() {
  return (
    <Routes>
      <Route path="/" element={<InicioPage />} />
    </Routes>
  )
}

export default App
