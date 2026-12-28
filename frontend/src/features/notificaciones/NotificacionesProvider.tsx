import type { ReactNode } from 'react'
import { useDatos } from '../restaurantes/useDatos.ts'
import { contarNoLeidas } from './notificacionesApi.ts'
import { NotificacionesContext } from './notificacionesContext.ts'

const CONTAR_CADA = 10_000

function NotificacionesProvider({ children }: { children: ReactNode }) {
  // Si falla se conserva el último número, sin avisar: la sesión vencida la termina useDatos
  const { datos: noLeidas, recargar } = useDatos(contarNoLeidas, { cada: CONTAR_CADA, pausarSiOculta: true })
  return <NotificacionesContext value={{ noLeidas, recargar }}>{children}</NotificacionesContext>
}

export default NotificacionesProvider
