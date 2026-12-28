import { pedir } from '../../api/http.ts'
import { leerLista, numero, objeto, opcion, texto } from '../../api/lectura.ts'
import { ESTADOS_PEDIDO, type EstadoPedido } from './pedidosApi.ts'

export interface PedidoResumenResponse {
  id: number
  estado: EstadoPedido
  restauranteNombre: string
  fecha: string
  total: number
}

export interface MisPedidosResponse {
  pedidos: PedidoResumenResponse[]
  pagina: number
  totalPaginas: number
}

export interface CambioPrecioResponse {
  nombre: string
  precioAnterior: number
  precioActual: number
}

export interface RepeticionResponse {
  noAgregados: string[]
  cambiosPrecio: CambioPrecioResponse[]
}

const PEDIDOS = '/api/cliente/pedidos'

export async function listarPedidos(pagina: number, signal: AbortSignal): Promise<MisPedidosResponse> {
  const r = objeto(await pedir(`${PEDIDOS}?pagina=${pagina}`, { signal }))
  return {
    pedidos: leerLista(r.pedidos, leerResumen),
    pagina: numero(r.pagina),
    totalPaginas: numero(r.totalPaginas),
  }
}

export async function repetirPedido(id: number, direccionId: number, reemplazar: boolean): Promise<RepeticionResponse> {
  const datos = await pedir(`${PEDIDOS}/${id}/repeticiones`, { metodo: 'POST', cuerpo: { direccionId, reemplazar } })
  return leerRepeticion(datos)
}

export function leerRepeticion(datos: unknown): RepeticionResponse {
  const r = objeto(datos)
  return { noAgregados: leerLista(r.noAgregados, texto), cambiosPrecio: leerLista(r.cambiosPrecio, leerCambioPrecio) }
}

function leerResumen(datos: unknown): PedidoResumenResponse {
  const p = objeto(datos)
  return {
    id: numero(p.id),
    estado: opcion(p.estado, ESTADOS_PEDIDO),
    restauranteNombre: texto(p.restauranteNombre),
    fecha: texto(p.fecha),
    total: numero(p.total),
  }
}

function leerCambioPrecio(datos: unknown): CambioPrecioResponse {
  const c = objeto(datos)
  return { nombre: texto(c.nombre), precioAnterior: numero(c.precioAnterior), precioActual: numero(c.precioActual) }
}
