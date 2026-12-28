import MapaSeguimiento from './MapaSeguimiento.tsx'
import type { PosicionResponse } from './seguimientoApi.ts'
import { useSeguimiento } from './useSeguimiento.ts'
import './seguimiento.css'

interface SeguimientoProps {
  pedidoId: number
  onEntregado: () => void
}

/** El tiempo restante no se anuncia al lector de pantalla: cambia cada pocos segundos. */
function Seguimiento({ pedidoId, onEntregado }: SeguimientoProps) {
  const { inicio, posicion, reconectando } = useSeguimiento(pedidoId, onEntregado)

  return (
    <section className="resumen-tarjeta">
      <h2>Tu pedido va en camino</h2>
      {posicion && <p className="seguimiento-tiempo">{enTexto(posicion)}</p>}
      {reconectando && (
        <p className="seguimiento-aviso">
          Se perdió la conexión con el seguimiento. {posicion && 'Esto es lo último que recibimos. '}
          Nos estamos reconectando.
        </p>
      )}
      {inicio && !inicio.ruta && (
        <p className="seguimiento-aviso">El mapa no está disponible para este pedido, pero sigue en camino.</p>
      )}
      {inicio?.ruta && (
        <MapaSeguimiento restaurante={inicio.restaurante} destino={inicio.destino} ruta={inicio.ruta}
          posicion={posicion} />
      )}
    </section>
  )
}

function enTexto({ estado, segundosRestantes }: PosicionResponse): string {
  if (estado === 'ENTREGADO') {
    return 'Tu pedido fue entregado'
  }
  if (segundosRestantes === 0) {
    return 'La moto está llegando'
  }
  const segundos = String(segundosRestantes % 60).padStart(2, '0')
  return `Llega en ${Math.floor(segundosRestantes / 60)}:${segundos} minutos`
}

export default Seguimiento
