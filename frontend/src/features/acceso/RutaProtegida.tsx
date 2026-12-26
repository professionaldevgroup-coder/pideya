import type { ReactNode } from 'react'
import { Navigate } from 'react-router'
import type { Rol } from './accesoApi.ts'
import { useSesion } from './sesionContext.ts'
import SinPermiso from './SinPermiso.tsx'

/** Sin rol, admite cualquier usuario con sesión. */
function RutaProtegida({ rol, children }: { rol?: Rol; children: ReactNode }) {
  const { usuario } = useSesion()

  if (!usuario) {
    return <Navigate to="/ingresar" replace />
  }
  return !rol || usuario.rol === rol ? children : <SinPermiso rol={usuario.rol} />
}

export default RutaProtegida
