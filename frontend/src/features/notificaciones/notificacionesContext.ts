import { createContext, useContext } from 'react'

export interface Notificaciones {
  /** Nulo mientras no se haya podido consultar. */
  noLeidas: number | null
  recargar: () => void
}

export const NotificacionesContext = createContext<Notificaciones | null>(null)

export function useNotificaciones(): Notificaciones {
  const notificaciones = useContext(NotificacionesContext)
  if (!notificaciones) {
    throw new Error('useNotificaciones se debe usar dentro de NotificacionesProvider')
  }
  return notificaciones
}
