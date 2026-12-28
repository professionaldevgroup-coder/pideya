import { pedir } from '../../api/http.ts'
import { leerPromedio, type PromedioDto } from '../calificaciones/calificacionesApi.ts'
import { leerLista, logico, numero, objeto, opcion, opcional, texto } from '../../api/lectura.ts'
import { ESTADOS_COBERTURA, type EstadoCobertura } from '../direcciones/direccionesApi.ts'
import { leerCategoria, TIPOS_COMIDA, type CategoriaResponse, type TipoComida } from './restaurantesApi.ts'

export interface CatalogoResponse {
  id: number
  nombre: string
  descripcion: string
  tipoComida: TipoComida
  pedidoMinimo: number
  abierto: boolean
  estadoCobertura: EstadoCobertura | null
  distanciaKm: number | null
  costoEnvio: number | null
  resumen: PromedioDto
}

export interface MenuCatalogoResponse {
  restaurante: CatalogoResponse
  categorias: CategoriaResponse[]
}

const CATALOGO = '/api/cliente/restaurantes'

export async function listarCatalogo(direccionId: number, signal: AbortSignal): Promise<CatalogoResponse[]> {
  return leerLista(await pedir(`${CATALOGO}?direccionId=${direccionId}`, { signal }), leerRestaurante)
}

export async function consultarMenu(
  id: number,
  direccionId: number | null,
  signal: AbortSignal,
): Promise<MenuCatalogoResponse> {
  const consulta = direccionId === null ? '' : `?direccionId=${direccionId}`
  const menu = objeto(await pedir(`${CATALOGO}/${id}${consulta}`, { signal }))
  return { restaurante: leerRestaurante(menu.restaurante), categorias: leerLista(menu.categorias, leerCategoria) }
}

function leerRestaurante(datos: unknown): CatalogoResponse {
  const r = objeto(datos)
  return {
    id: numero(r.id),
    nombre: texto(r.nombre),
    descripcion: texto(r.descripcion),
    tipoComida: opcion(r.tipoComida, TIPOS_COMIDA),
    pedidoMinimo: numero(r.pedidoMinimo),
    abierto: logico(r.abierto),
    estadoCobertura: opcional(r.estadoCobertura, (valor) => opcion(valor, ESTADOS_COBERTURA)),
    distanciaKm: opcional(r.distanciaKm, numero),
    costoEnvio: opcional(r.costoEnvio, numero),
    resumen: leerPromedio(r.resumen),
  }
}
