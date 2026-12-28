import { pedir } from '../../api/http.ts'
import { leerLista, numero, objeto, opcional, texto } from '../../api/lectura.ts'

export interface PromedioDto {
  promedio: number | null
  cantidad: number
  conComentario: number
}

export interface CalificacionResponse {
  puntaje: number
  comentario: string | null
  fecha: string
}

export interface ComentariosResponse {
  resumen: PromedioDto
  comentarios: CalificacionResponse[]
  pagina: number
  totalPaginas: number
}

const PEDIDOS = '/api/cliente/pedidos'

export async function consultarCalificacion(pedidoId: number, signal: AbortSignal): Promise<CalificacionResponse[]> {
  return leerLista(await pedir(`${PEDIDOS}/${pedidoId}/calificaciones`, { signal }), leerCalificacion)
}

export async function calificar(pedidoId: number, puntaje: number | null, comentario: string): Promise<void> {
  await pedir(`${PEDIDOS}/${pedidoId}/calificaciones`, { metodo: 'POST', cuerpo: { puntaje, comentario } })
}

export async function listarComentarios(
  restauranteId: number,
  pagina: number,
  signal: AbortSignal,
): Promise<ComentariosResponse> {
  const ruta = `/api/cliente/restaurantes/${restauranteId}/calificaciones?pagina=${pagina}`
  return leerComentarios(await pedir(ruta, { signal }))
}

export async function listarComentariosPropios(pagina: number, signal: AbortSignal): Promise<ComentariosResponse> {
  return leerComentarios(await pedir(`/api/restaurante/calificaciones?pagina=${pagina}`, { signal }))
}

export function leerPromedio(datos: unknown): PromedioDto {
  const p = objeto(datos)
  return { promedio: opcional(p.promedio, numero), cantidad: numero(p.cantidad), conComentario: numero(p.conComentario) }
}

function leerComentarios(datos: unknown): ComentariosResponse {
  const c = objeto(datos)
  return {
    resumen: leerPromedio(c.resumen),
    comentarios: leerLista(c.comentarios, leerCalificacion),
    pagina: numero(c.pagina),
    totalPaginas: numero(c.totalPaginas),
  }
}

function leerCalificacion(datos: unknown): CalificacionResponse {
  const c = objeto(datos)
  return { puntaje: numero(c.puntaje), comentario: opcional(c.comentario, texto), fecha: texto(c.fecha) }
}
