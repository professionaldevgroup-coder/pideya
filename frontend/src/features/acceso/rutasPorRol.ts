import type { Rol } from './accesoApi.ts'

export const RUTA_POR_ROL: Record<Rol, string> = {
  CLIENTE: '/cliente',
  RESTAURANTE: '/restaurante',
  ADMINISTRADOR: '/administracion',
}
