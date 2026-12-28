import { pedir } from '../../api/http.ts'
import { leerLista, logico, numero, objeto, opcion, texto } from '../../api/lectura.ts'
import type { Rol } from '../acceso/accesoApi.ts'

export const ROLES = ['CLIENTE', 'RESTAURANTE', 'ADMINISTRADOR'] as const

export const NOMBRE_ROL: Record<Rol, string> = {
  CLIENTE: 'Cliente',
  RESTAURANTE: 'Restaurante',
  ADMINISTRADOR: 'Administrador',
}

export interface CuentaDto {
  id: number
  nombre: string
  correo: string
  rol: Rol
  bloqueado: boolean
}

export interface UsuariosResponse {
  usuarios: CuentaDto[]
  pagina: number
  totalPaginas: number
}

/** Un campo vacío no filtra. */
export interface FiltroUsuarios {
  texto: string
  rol: string
  bloqueado: string
}

const USUARIOS = '/api/administracion/usuarios'

export async function listarUsuarios(
  filtro: FiltroUsuarios,
  pagina: number,
  signal: AbortSignal,
): Promise<UsuariosResponse> {
  const consulta = new URLSearchParams({ ...filtro, pagina: String(pagina) })
  const r = objeto(await pedir(`${USUARIOS}?${consulta}`, { signal }))
  return {
    usuarios: leerLista(r.usuarios, leerCuenta),
    pagina: numero(r.pagina),
    totalPaginas: numero(r.totalPaginas),
  }
}

export async function cambiarBloqueo(id: number, bloqueado: boolean): Promise<void> {
  await pedir(`${USUARIOS}/${id}/estado`, { metodo: 'PUT', cuerpo: { bloqueado } })
}

function leerCuenta(datos: unknown): CuentaDto {
  const c = objeto(datos)
  return {
    id: numero(c.id),
    nombre: texto(c.nombre),
    correo: texto(c.correo),
    rol: opcion(c.rol, ROLES),
    bloqueado: logico(c.bloqueado),
  }
}
