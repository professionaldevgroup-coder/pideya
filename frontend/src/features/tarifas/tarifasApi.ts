import { pedir } from '../../api/http.ts'
import { numero, objeto } from '../../api/lectura.ts'

export interface Tarifas {
  tarifaBase: number
  distanciaBaseKm: number
  tarifaAdicional: number
  coberturaMaximaKm: number
}

/** Un campo vacío se envía como nulo para que la API indique el motivo. */
export type TarifasRequest = { [Campo in keyof Tarifas]: number | null }

const RUTA = '/api/administracion/tarifas/actual'

export async function consultarTarifas(signal: AbortSignal): Promise<Tarifas> {
  return leerTarifas(await pedir(RUTA, { signal }))
}

export async function guardarTarifas(tarifas: TarifasRequest): Promise<void> {
  await pedir(RUTA, { metodo: 'PUT', cuerpo: tarifas })
}

function leerTarifas(datos: unknown): Tarifas {
  const t = objeto(datos)
  return {
    tarifaBase: numero(t.tarifaBase),
    distanciaBaseKm: numero(t.distanciaBaseKm),
    tarifaAdicional: numero(t.tarifaAdicional),
    coberturaMaximaKm: numero(t.coberturaMaximaKm),
  }
}
