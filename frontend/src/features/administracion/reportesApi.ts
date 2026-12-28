import { pedir } from '../../api/http.ts'
import { leerLista, numero, objeto, texto } from '../../api/lectura.ts'

export interface CifrasDto {
  pedidos: number
  ventas: number
  cancelaciones: number
  reembolsado: number
  canceladosPorCliente: number
  canceladosPorRestaurante: number
  canceladosPorTiempo: number
}

export interface FilaReporteDto extends CifrasDto {
  restauranteId: number
  restauranteNombre: string
}

export interface ReporteResponse {
  desde: string
  hasta: string
  restaurantes: FilaReporteDto[]
  totales: CifrasDto
}

/** Sin fechas, la API usa los últimos 30 días. Un restaurante vacío son todos. */
export interface FiltroReporte {
  desde: string
  hasta: string
  restauranteId: string
}

export async function consultarReporte(filtro: FiltroReporte, signal: AbortSignal): Promise<ReporteResponse> {
  const consulta = new URLSearchParams(Object.entries(filtro).filter(([, valor]) => valor !== ''))
  const r = objeto(await pedir(`/api/administracion/reportes?${consulta}`, { signal }))
  return {
    desde: texto(r.desde),
    hasta: texto(r.hasta),
    restaurantes: leerLista(r.restaurantes, leerFila),
    totales: leerCifras(r.totales),
  }
}

function leerFila(datos: unknown): FilaReporteDto {
  const f = objeto(datos)
  return {
    restauranteId: numero(f.restauranteId),
    restauranteNombre: texto(f.restauranteNombre),
    ...leerCifras(datos),
  }
}

function leerCifras(datos: unknown): CifrasDto {
  const c = objeto(datos)
  return {
    pedidos: numero(c.pedidos),
    ventas: numero(c.ventas),
    cancelaciones: numero(c.cancelaciones),
    reembolsado: numero(c.reembolsado),
    canceladosPorCliente: numero(c.canceladosPorCliente),
    canceladosPorRestaurante: numero(c.canceladosPorRestaurante),
    canceladosPorTiempo: numero(c.canceladosPorTiempo),
  }
}
