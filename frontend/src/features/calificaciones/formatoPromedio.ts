import type { PromedioDto } from './calificacionesApi.ts'

const UN_DECIMAL = new Intl.NumberFormat('es-CO', { minimumFractionDigits: 1, maximumFractionDigits: 1 })

/** Por ejemplo, "4,3 (12 calificaciones, 5 con comentario)". */
export function enPromedio({ promedio, cantidad, conComentario }: PromedioDto): string {
  if (promedio === null) {
    return 'Sin calificaciones'
  }
  const calificaciones = cantidad === 1 ? 'calificación' : 'calificaciones'
  return `${UN_DECIMAL.format(promedio)} (${cantidad} ${calificaciones}, ${conComentario} con comentario)`
}
