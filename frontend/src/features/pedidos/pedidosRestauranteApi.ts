import { pedir } from '../../api/http.ts'
import { leerLista, numero, objeto, opcion, opcional, texto } from '../../api/lectura.ts'
import {
  ESTADOS_PEDIDO, leerCancelacion, leerLinea, type CancelacionResponse, type EstadoPedido, type LineaPedidoResponse,
} from './pedidosApi.ts'

export const ACCIONES_RESTAURANTE = ['ACEPTAR', 'RECHAZAR', 'PREPARAR', 'DESPACHAR'] as const

export type AccionRestaurante = (typeof ACCIONES_RESTAURANTE)[number]

export interface PedidoRestauranteResponse {
  id: number
  estado: EstadoPedido
  pagadoEn: string
  segundosRestantes: number | null
  lineas: LineaPedidoResponse[]
  total: number
  cancelacion: CancelacionResponse | null
  acciones: AccionRestaurante[]
}

export interface PedidosRestauranteResponse {
  porAtender: PedidoRestauranteResponse[]
  terminados: PedidoRestauranteResponse[]
}

const PEDIDOS = '/api/restaurante/pedidos'

export async function listarPedidosRecibidos(signal: AbortSignal): Promise<PedidosRestauranteResponse> {
  const p = objeto(await pedir(PEDIDOS, { signal }))
  return { porAtender: leerLista(p.porAtender, leerPedido), terminados: leerLista(p.terminados, leerPedido) }
}

export async function consultarPedidoRecibido(id: string, signal: AbortSignal): Promise<PedidoRestauranteResponse> {
  return leerPedido(await pedir(`${PEDIDOS}/${encodeURIComponent(id)}`, { signal }))
}

export async function aceptarPedido(id: number): Promise<void> {
  await pedir(`${PEDIDOS}/${id}/aceptaciones`, { metodo: 'POST' })
}

export async function rechazarPedido(id: number, motivo: string): Promise<void> {
  await pedir(`${PEDIDOS}/${id}/rechazos`, { metodo: 'POST', cuerpo: { motivo } })
}

export async function prepararPedido(id: number): Promise<void> {
  await pedir(`${PEDIDOS}/${id}/preparaciones`, { metodo: 'POST' })
}

export async function despacharPedido(id: number): Promise<void> {
  await pedir(`${PEDIDOS}/${id}/despachos`, { metodo: 'POST' })
}

function leerPedido(datos: unknown): PedidoRestauranteResponse {
  const p = objeto(datos)
  return {
    id: numero(p.id),
    estado: opcion(p.estado, ESTADOS_PEDIDO),
    pagadoEn: texto(p.pagadoEn),
    segundosRestantes: opcional(p.segundosRestantes, numero),
    lineas: leerLista(p.lineas, leerLinea),
    total: numero(p.total),
    cancelacion: opcional(p.cancelacion, leerCancelacion),
    acciones: leerLista(p.acciones, (accion) => opcion(accion, ACCIONES_RESTAURANTE)),
  }
}
