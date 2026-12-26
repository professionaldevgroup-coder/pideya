import { pedir } from '../../api/http.ts'
import { leerLista, logico, numero, objeto, opcional, texto } from '../../api/lectura.ts'
import { leerPunto, type Punto } from '../restaurantes/restaurantesApi.ts'

export const ESTADOS_COBERTURA = ['CON_COBERTURA', 'SIN_COBERTURA', 'SIN_RUTA', 'SIN_VERIFICAR'] as const
export type EstadoCobertura = (typeof ESTADOS_COBERTURA)[number]

export interface UbicacionResponse {
  texto: string
  punto: Punto
}

export interface DireccionRequest {
  nombre: string
  direccion: string
  indicaciones: string
  punto: Punto | null
}

export interface DireccionResponse {
  id: number
  nombre: string
  direccion: string
  indicaciones: string | null
  punto: Punto
  principal: boolean
}

const DIRECCIONES = '/api/cliente/direcciones'

export async function ubicar(direccion: string): Promise<UbicacionResponse[]> {
  return leerLista(await pedir('/api/cliente/ubicaciones', { metodo: 'POST', cuerpo: { texto: direccion } }),
    (elemento) => {
      const u = objeto(elemento)
      return { texto: texto(u.texto), punto: leerPunto(u.punto) }
    })
}

export async function listarDirecciones(signal: AbortSignal): Promise<DireccionResponse[]> {
  return leerLista(await pedir(DIRECCIONES, { signal }), leerDireccion)
}

export async function crearDireccion(direccion: DireccionRequest) {
  await pedir(DIRECCIONES, { metodo: 'POST', cuerpo: direccion })
}

export async function editarDireccion(id: number, direccion: DireccionRequest) {
  await pedir(`${DIRECCIONES}/${id}`, { metodo: 'PUT', cuerpo: direccion })
}

export async function marcarPrincipal(id: number) {
  await pedir(`${DIRECCIONES}/${id}/principal`, { metodo: 'PUT' })
}

export async function eliminarDireccion(id: number) {
  await pedir(`${DIRECCIONES}/${id}`, { metodo: 'DELETE' })
}

function leerDireccion(datos: unknown): DireccionResponse {
  const d = objeto(datos)
  return {
    id: numero(d.id),
    nombre: texto(d.nombre),
    direccion: texto(d.direccion),
    indicaciones: opcional(d.indicaciones, texto),
    punto: leerPunto(d.punto),
    principal: logico(d.principal),
  }
}
