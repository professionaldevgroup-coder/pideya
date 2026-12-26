import { createContext, useContext } from 'react'
import type { InicioSesionRequest, UsuarioResponse } from './accesoApi.ts'

export interface Sesion {
  usuario: UsuarioResponse | null
  expirada: boolean
  iniciar: (inicio: InicioSesionRequest) => Promise<void>
  cerrar: () => Promise<void>
}

export const SesionContext = createContext<Sesion | null>(null)

export function useSesion(): Sesion {
  const sesion = useContext(SesionContext)
  if (!sesion) {
    throw new Error('useSesion se debe usar dentro de SesionProvider')
  }
  return sesion
}
