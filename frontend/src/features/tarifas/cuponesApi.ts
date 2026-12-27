import { pedir } from '../../api/http.ts'
import { leerLista, logico, numero, objeto, opcion, opcional, texto } from '../../api/lectura.ts'

export const TIPOS_CUPON = ['PORCENTAJE', 'VALOR_FIJO', 'ENVIO_GRATIS'] as const

export type TipoCupon = (typeof TIPOS_CUPON)[number]

export const ESTADOS_CUPON = ['INACTIVO', 'VENCIDO', 'AGOTADO', 'PROGRAMADO', 'VIGENTE'] as const

export type EstadoCupon = (typeof ESTADOS_CUPON)[number]

export interface CuponResponse {
  id: number
  codigo: string
  tipo: TipoCupon
  valor: number | null
  compraMinima: number
  /** Fecha y hora de Bogotá, sin zona. */
  inicio: string
  fin: string
  limiteUsos: number
  usos: number
  activo: boolean
  estado: EstadoCupon
}

/** Un campo vacío se envía como nulo para que la API indique el motivo. */
export interface CuponRequest {
  codigo: string
  tipo: TipoCupon
  valor: number | null
  compraMinima: number | null
  inicio: string | null
  fin: string | null
  limiteUsos: number | null
}

const CUPONES = '/api/administracion/cupones'

export async function listarCupones(signal: AbortSignal): Promise<CuponResponse[]> {
  return leerLista(await pedir(CUPONES, { signal }), leerCupon)
}

/** Sin id, crea el cupón. */
export async function guardarCupon(id: number | null, cupon: CuponRequest): Promise<void> {
  await (id === null
    ? pedir(CUPONES, { metodo: 'POST', cuerpo: cupon })
    : pedir(`${CUPONES}/${id}`, { metodo: 'PUT', cuerpo: cupon }))
}

export async function cambiarEstadoCupon(id: number, activo: boolean): Promise<void> {
  await pedir(`${CUPONES}/${id}/estado`, { metodo: 'PUT', cuerpo: { activo } })
}

function leerCupon(datos: unknown): CuponResponse {
  const c = objeto(datos)
  return {
    id: numero(c.id),
    codigo: texto(c.codigo),
    tipo: opcion(c.tipo, TIPOS_CUPON),
    valor: opcional(c.valor, numero),
    compraMinima: numero(c.compraMinima),
    inicio: texto(c.inicio),
    fin: texto(c.fin),
    limiteUsos: numero(c.limiteUsos),
    usos: numero(c.usos),
    activo: logico(c.activo),
    estado: opcion(c.estado, ESTADOS_CUPON),
  }
}
