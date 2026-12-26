import type { ReactNode } from 'react'
import { Navigate } from 'react-router'
import { RUTA_POR_ROL } from './rutasPorRol.ts'
import { useSesion } from './sesionContext.ts'

function RutaSinSesion({ children }: { children: ReactNode }) {
  const { usuario } = useSesion()

  return usuario ? <Navigate to={RUTA_POR_ROL[usuario.rol]} replace /> : children
}

export default RutaSinSesion
