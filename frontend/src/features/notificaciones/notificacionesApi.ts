import { pedir } from '../../api/http.ts'
import { leerLista, logico, numero, objeto, opcion, texto } from '../../api/lectura.ts'
import { ESTADOS_PEDIDO, type EstadoPedido } from '../pedidos/pedidosApi.ts'

export interface NotificacionResponse {
  id: number
  pedidoId: number
  estado: EstadoPedido
  mensaje: string
  fecha: string
  leida: boolean
}

export interface NotificacionesResponse {
  notificaciones: NotificacionResponse[]
  totalPaginas: number
}

const NOTIFICACIONES = '/api/notificaciones'

export async function listarNotificaciones(pagina: number, signal: AbortSignal): Promise<NotificacionesResponse> {
  const n = objeto(await pedir(`${NOTIFICACIONES}?pagina=${pagina}`, { signal }))
  return { notificaciones: leerLista(n.notificaciones, leerNotificacion), totalPaginas: numero(n.totalPaginas) }
}

export async function contarNoLeidas(signal: AbortSignal): Promise<number> {
  return numero(objeto(await pedir(`${NOTIFICACIONES}/no-leidas`, { signal })).cantidad)
}

export async function marcarLeida(id: number): Promise<void> {
  await pedir(`${NOTIFICACIONES}/${id}/lecturas`, { metodo: 'POST' })
}

export async function marcarTodasLeidas(): Promise<void> {
  await pedir(`${NOTIFICACIONES}/lecturas`, { metodo: 'POST' })
}

function leerNotificacion(datos: unknown): NotificacionResponse {
  const n = objeto(datos)
  return {
    id: numero(n.id),
    pedidoId: numero(n.pedidoId),
    estado: opcion(n.estado, ESTADOS_PEDIDO),
    mensaje: texto(n.mensaje),
    fecha: texto(n.fecha),
    leida: logico(n.leida),
  }
}
