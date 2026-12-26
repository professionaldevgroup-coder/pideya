import { Link } from 'react-router'
import type { Rol } from './accesoApi.ts'
import { RUTA_POR_ROL } from './rutasPorRol.ts'

function SinPermiso({ rol }: { rol: Rol }) {
  return (
    <main className="acceso">
      <h1>No tienes permiso para ver esta página</h1>
      <Link to={RUTA_POR_ROL[rol]}>Volver a mi página inicial</Link>
    </main>
  )
}

export default SinPermiso
