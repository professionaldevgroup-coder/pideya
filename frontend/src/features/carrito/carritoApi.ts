import { pedir } from '../../api/http.ts'
import { leerLista, logico, numero, objeto, opcion, opcional, texto } from '../../api/lectura.ts'

export const ESTADOS_LINEA = ['DISPONIBLE', 'AGOTADO', 'ELIMINADO', 'NO_DISPONIBLE'] as const

export type EstadoLinea = (typeof ESTADOS_LINEA)[number]

export interface LineaCarritoResponse {
  id: number
  nombre: string
  nota: string
  cantidad: number
  precio: number
  precioAnterior: number | null
  valor: number
  estado: EstadoLinea
}

export interface CarritoResponse {
  restauranteId: number | null
  restauranteNombre: string | null
  abierto: boolean
  lineas: LineaCarritoResponse[]
  subtotal: number
  pedidoMinimo: number | null
  faltante: number
  cumpleMinimo: boolean
}

export interface AgregarProductoRequest {
  productoId: number
  cantidad: number
  nota: string
  direccionId: number
  vaciar: boolean
}

export const CARRITO = '/api/cliente/carritos/actual'

export async function consultarCarrito(signal?: AbortSignal): Promise<CarritoResponse> {
  return leerCarrito(await pedir(CARRITO, { signal }))
}

export async function agregarProducto(datos: AgregarProductoRequest): Promise<void> {
  await pedir(`${CARRITO}/lineas`, { metodo: 'POST', cuerpo: datos })
}

export async function cambiarLinea(id: number, cantidad: number | null, nota: string): Promise<void> {
  await pedir(`${CARRITO}/lineas/${id}`, { metodo: 'PUT', cuerpo: { cantidad, nota } })
}

export async function aceptarPrecio(id: number, precio: number): Promise<void> {
  await pedir(`${CARRITO}/lineas/${id}/aceptacion-precio`, { metodo: 'POST', cuerpo: { precio } })
}

export async function quitarLinea(id: number): Promise<void> {
  await pedir(`${CARRITO}/lineas/${id}`, { metodo: 'DELETE' })
}

export async function vaciarCarrito(): Promise<void> {
  await pedir(CARRITO, { metodo: 'DELETE' })
}

export function leerCarrito(datos: unknown): CarritoResponse {
  const c = objeto(datos)
  return {
    restauranteId: opcional(c.restauranteId, numero),
    restauranteNombre: opcional(c.restauranteNombre, texto),
    abierto: logico(c.abierto),
    lineas: leerLista(c.lineas, leerLinea),
    subtotal: numero(c.subtotal),
    pedidoMinimo: opcional(c.pedidoMinimo, numero),
    faltante: numero(c.faltante),
    cumpleMinimo: logico(c.cumpleMinimo),
  }
}

function leerLinea(datos: unknown): LineaCarritoResponse {
  const l = objeto(datos)
  return {
    id: numero(l.id),
    nombre: texto(l.nombre),
    nota: texto(l.nota),
    cantidad: numero(l.cantidad),
    precio: numero(l.precio),
    precioAnterior: opcional(l.precioAnterior, numero),
    valor: numero(l.valor),
    estado: opcion(l.estado, ESTADOS_LINEA),
  }
}
