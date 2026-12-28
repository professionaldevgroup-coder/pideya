import { pedir } from '../../api/http.ts'
import { leerLista, logico, numero, objeto, opcion, opcional, texto } from '../../api/lectura.ts'

export const ESTADOS_PEDIDO = [
  'CREADO',
  'PAGADO',
  'ACEPTADO',
  'EN_PREPARACION',
  'EN_CAMINO',
  'ENTREGADO',
  'CANCELADO',
] as const

export type EstadoPedido = (typeof ESTADOS_PEDIDO)[number]

export const RESULTADOS_PAGO = ['APROBADO', 'RECHAZADO', 'SIN_RESPUESTA'] as const

export type ResultadoPago = (typeof RESULTADOS_PAGO)[number]

export const RESPONSABLES_CANCELACION = ['CLIENTE', 'RESTAURANTE', 'SISTEMA'] as const

export type ResponsableCancelacion = (typeof RESPONSABLES_CANCELACION)[number]

/** Milisegundos entre las consultas de las páginas que se actualizan solas. */
export const ACTUALIZAR_CADA = 10_000

export interface LineaPedidoResponse {
  nombre: string
  precio: number
  cantidad: number
  nota: string
  valor: number
}

export interface CambioEstadoResponse {
  estado: EstadoPedido
  fecha: string
}

export interface PagoResponse {
  resultado: ResultadoPago
  motivo: string | null
  valor: number
  ultimosDigitos: string
  numeroAprobacion: string | null
  fecha: string
}

export interface CancelacionResponse {
  responsable: ResponsableCancelacion
  motivo: string | null
}

export interface ReembolsoResponse {
  valor: number
  numeroAprobacion: string
  fecha: string
}

export interface PedidoResponse {
  id: number
  estado: EstadoPedido
  restauranteNombre: string
  direccionId: number | null
  direccion: string
  indicaciones: string | null
  distanciaKm: number
  minutosEstimados: number
  lineas: LineaPedidoResponse[]
  subtotal: number
  costoEnvio: number
  descuento: number
  cuponCodigo: string | null
  total: number
  cambiosEstado: CambioEstadoResponse[]
  pagos: PagoResponse[]
  cancelable: boolean
  cancelacion: CancelacionResponse | null
  reembolso: ReembolsoResponse | null
}

export interface PagoRequest {
  total: number
  numero: string
  titular: string
  vencimiento: string
  codigo: string
}

const PEDIDOS = '/api/cliente/pedidos'

export async function continuarAlPago(direccionId: number, total: number): Promise<PedidoResponse> {
  return leerPedido(await pedir(PEDIDOS, { metodo: 'POST', cuerpo: { direccionId, total } }))
}

export async function pagarPedido(id: number, datos: PagoRequest): Promise<void> {
  await pedir(`${PEDIDOS}/${id}/pagos`, { metodo: 'POST', cuerpo: datos })
}

/** El estado es el que el cliente está viendo: si ya cambió, la API no cancela. */
export async function cancelarPedido(id: number, estado: EstadoPedido): Promise<void> {
  await pedir(`${PEDIDOS}/${id}/cancelaciones`, { metodo: 'POST', cuerpo: { estado } })
}

export async function consultarPedido(id: string, signal: AbortSignal): Promise<PedidoResponse> {
  return leerPedido(await pedir(`${PEDIDOS}/${encodeURIComponent(id)}`, { signal }))
}

function leerPedido(datos: unknown): PedidoResponse {
  const p = objeto(datos)
  return {
    id: numero(p.id),
    estado: opcion(p.estado, ESTADOS_PEDIDO),
    restauranteNombre: texto(p.restauranteNombre),
    direccionId: opcional(p.direccionId, numero),
    direccion: texto(p.direccion),
    indicaciones: opcional(p.indicaciones, texto),
    distanciaKm: numero(p.distanciaKm),
    minutosEstimados: numero(p.minutosEstimados),
    lineas: leerLista(p.lineas, leerLinea),
    subtotal: numero(p.subtotal),
    costoEnvio: numero(p.costoEnvio),
    descuento: numero(p.descuento),
    cuponCodigo: opcional(p.cuponCodigo, texto),
    total: numero(p.total),
    cambiosEstado: leerLista(p.cambiosEstado, leerCambioEstado),
    pagos: leerLista(p.pagos, leerPago),
    cancelable: logico(p.cancelable),
    cancelacion: opcional(p.cancelacion, leerCancelacion),
    reembolso: opcional(p.reembolso, leerReembolso),
  }
}

export function leerCancelacion(datos: unknown): CancelacionResponse {
  const c = objeto(datos)
  return { responsable: opcion(c.responsable, RESPONSABLES_CANCELACION), motivo: opcional(c.motivo, texto) }
}

function leerReembolso(datos: unknown): ReembolsoResponse {
  const r = objeto(datos)
  return { valor: numero(r.valor), numeroAprobacion: texto(r.numeroAprobacion), fecha: texto(r.fecha) }
}

export function leerLinea(datos: unknown): LineaPedidoResponse {
  const l = objeto(datos)
  return {
    nombre: texto(l.nombre),
    precio: numero(l.precio),
    cantidad: numero(l.cantidad),
    nota: texto(l.nota),
    valor: numero(l.valor),
  }
}

function leerCambioEstado(datos: unknown): CambioEstadoResponse {
  const c = objeto(datos)
  return { estado: opcion(c.estado, ESTADOS_PEDIDO), fecha: texto(c.fecha) }
}

function leerPago(datos: unknown): PagoResponse {
  const p = objeto(datos)
  return {
    resultado: opcion(p.resultado, RESULTADOS_PAGO),
    motivo: opcional(p.motivo, texto),
    valor: numero(p.valor),
    ultimosDigitos: texto(p.ultimosDigitos),
    numeroAprobacion: opcional(p.numeroAprobacion, texto),
    fecha: texto(p.fecha),
  }
}
