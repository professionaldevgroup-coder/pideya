const SISTEMA_NO_DISPONIBLE = 'El sistema no está disponible. Intenta más tarde.'

interface DetalleError {
  mensaje: string
  errores: Record<string, string>
  sesionExpirada: boolean
}

export class ErrorApi extends Error {
  readonly estado: number
  readonly errores: Record<string, string>
  readonly sesionExpirada: boolean

  constructor(estado: number, detalle: DetalleError) {
    super(detalle.mensaje)
    this.estado = estado
    this.errores = detalle.errores
    this.sesionExpirada = detalle.sesionExpirada
  }
}

interface Opciones {
  metodo?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  cuerpo?: unknown
  signal?: AbortSignal
}

export async function pedir(ruta: string, opciones: Opciones = {}): Promise<unknown> {
  const { metodo = 'GET', cuerpo, signal } = opciones
  const cabeceras: Record<string, string> = { Accept: 'application/json, application/problem+json' }
  if (metodo !== 'GET') {
    cabeceras['X-XSRF-TOKEN'] = leerTokenCsrf()
  }
  if (cuerpo !== undefined) {
    cabeceras['Content-Type'] = 'application/json'
  }

  const respuesta = await fetch(ruta, {
    method: metodo,
    headers: cabeceras,
    body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
    signal,
  })
  if (!respuesta.ok) {
    throw new ErrorApi(respuesta.status, await leerError(respuesta))
  }
  return respuesta.status === 204 ? undefined : respuesta.json()
}

export function mensajeDeError(error: unknown): string {
  return error instanceof ErrorApi ? error.message : SISTEMA_NO_DISPONIBLE
}

function leerTokenCsrf(): string {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='))
  return cookie ? cookie.slice('XSRF-TOKEN='.length) : ''
}

async function leerError(respuesta: Response): Promise<DetalleError> {
  const problema: unknown = await respuesta.json().catch(() => null)
  const datos = esObjeto(problema) ? problema : {}
  // El 503 trae un mensaje para el usuario; los demás errores del servidor, no
  const mostrarDetalle = respuesta.status < 500 || respuesta.status === 503
  return {
    mensaje: mostrarDetalle && typeof datos.detail === 'string' ? datos.detail : SISTEMA_NO_DISPONIBLE,
    errores: esObjeto(datos.errores) ? soloTextos(datos.errores) : {},
    sesionExpirada: datos.sesionExpirada === true,
  }
}

function soloTextos(datos: Record<string, unknown>): Record<string, string> {
  return Object.fromEntries(
    Object.entries(datos).filter((entrada): entrada is [string, string] => typeof entrada[1] === 'string'),
  )
}

export function esObjeto(valor: unknown): valor is Record<string, unknown> {
  return typeof valor === 'object' && valor !== null
}
