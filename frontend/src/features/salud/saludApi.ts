export interface SaludResponse {
  baseDeDatosConectada: boolean
}

function esSaludResponse(datos: unknown): datos is SaludResponse {
  return (
    typeof datos === 'object' &&
    datos !== null &&
    'baseDeDatosConectada' in datos &&
    typeof datos.baseDeDatosConectada === 'boolean'
  )
}

export async function consultarSalud(signal: AbortSignal): Promise<SaludResponse> {
  const respuesta = await fetch('/api/salud', { signal })
  if (!respuesta.ok) {
    throw new Error(`Error ${respuesta.status} al consultar el estado del sistema`)
  }
  const datos: unknown = await respuesta.json()
  if (!esSaludResponse(datos)) {
    throw new Error('Respuesta inesperada al consultar el estado del sistema')
  }
  return datos
}
