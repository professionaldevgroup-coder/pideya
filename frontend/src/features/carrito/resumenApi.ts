import { pedir } from '../../api/http.ts'
import { leerLista, numero, objeto, opcion, opcional, texto } from '../../api/lectura.ts'
import { ESTADOS_COBERTURA, type EstadoCobertura } from '../direcciones/direccionesApi.ts'
import { TIPOS_CUPON, type TipoCupon } from '../tarifas/cuponesApi.ts'
import { CARRITO, leerCarrito, type CarritoResponse } from './carritoApi.ts'

export interface CuponAplicado {
  codigo: string
  tipo: TipoCupon
  descuento: number | null
  motivoRechazo: string | null
}

export interface ResumenResponse {
  carrito: CarritoResponse
  estadoCobertura: EstadoCobertura | null
  distanciaKm: number | null
  costoEnvio: number | null
  descuento: number | null
  total: number | null
  minutosEstimados: number | null
  cupon: CuponAplicado | null
  impedimentos: string[]
}

export async function consultarResumen(direccionId: number, signal: AbortSignal): Promise<ResumenResponse> {
  const r = objeto(await pedir(`${CARRITO}/resumen?direccionId=${direccionId}`, { signal }))
  return {
    carrito: leerCarrito(r.carrito),
    estadoCobertura: opcional(r.estadoCobertura, (estado) => opcion(estado, ESTADOS_COBERTURA)),
    distanciaKm: opcional(r.distanciaKm, numero),
    costoEnvio: opcional(r.costoEnvio, numero),
    descuento: opcional(r.descuento, numero),
    total: opcional(r.total, numero),
    minutosEstimados: opcional(r.minutosEstimados, numero),
    cupon: opcional(r.cupon, leerCupon),
    impedimentos: leerLista(r.impedimentos, texto),
  }
}

export async function aplicarCupon(codigo: string): Promise<void> {
  await pedir(`${CARRITO}/cupon`, { metodo: 'PUT', cuerpo: { codigo } })
}

export async function quitarCupon(): Promise<void> {
  await pedir(`${CARRITO}/cupon`, { metodo: 'DELETE' })
}

function leerCupon(datos: unknown): CuponAplicado {
  const c = objeto(datos)
  return {
    codigo: texto(c.codigo),
    tipo: opcion(c.tipo, TIPOS_CUPON),
    descuento: opcional(c.descuento, numero),
    motivoRechazo: opcional(c.motivoRechazo, texto),
  }
}
