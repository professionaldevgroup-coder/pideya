import type { ReactNode } from 'react'
import { Navigate } from 'react-router'
import type { Rol } from './accesoApi.ts'
import { useSesion } from './sesionContext.ts'
import SinPermiso from './SinPermiso.tsx'

function RutaProtegida({ rol, children }: { rol: Rol; children: ReactNode }) {
  const { usuario } = useSesion()

  if (!usuario) {
    return <Navigate to="/ingresar" replace />
  }
  return usuario.rol === rol ? children : <SinPermiso rol={usuario.rol} />
}

export default RutaProtegida
