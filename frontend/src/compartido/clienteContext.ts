import { createContext, useContext } from 'react'
import type { CarritoResponse } from '../features/carrito/carritoApi.ts'
import type { DireccionResponse } from '../features/direcciones/direccionesApi.ts'

export interface Consulta<T> {
  datos: T | null
  error: string | null
  recargar: () => void
}

export interface Cliente {
  direcciones: Consulta<DireccionResponse[]>
  /** La elegida para pedir, igual en toda la aplicación. Sin direcciones registradas no hay ninguna. */
  direccion: DireccionResponse | undefined
  elegirDireccion: (id: number) => void
  carrito: {
    datos: CarritoResponse | null
    error: string | null
    /** Termina cuando ya se muestra lo que dice el servidor. */
    recargar: () => Promise<void>
  }
  busqueda: string
  setBusqueda: (busqueda: string) => void
}

export const ClienteContext = createContext<Cliente | null>(null)

export function useCliente(): Cliente {
  const cliente = useContext(ClienteContext)
  if (!cliente) {
    throw new Error('Falta ClienteProvider')
  }
  return cliente
}
