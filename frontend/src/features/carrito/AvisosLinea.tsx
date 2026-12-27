import { enPesos } from '../restaurantes/formatos.ts'
import type { EstadoLinea, LineaCarritoResponse } from './carritoApi.ts'

const AVISO_ESTADO: Record<EstadoLinea, string | null> = {
  DISPONIBLE: null,
  AGOTADO: 'Agotado: no suma al subtotal.',
  ELIMINADO: 'Eliminado del menú: no suma al subtotal.',
  NO_DISPONIBLE: 'El restaurante no está recibiendo pedidos: no suma al subtotal.',
}

interface AvisosLineaProps {
  linea: LineaCarritoResponse
  enviando: boolean
  onAceptarPrecio: () => void
}

function AvisosLinea({ linea, enviando, onAceptarPrecio }: AvisosLineaProps) {
  const aviso = AVISO_ESTADO[linea.estado]
  return (
    <>
      {aviso && <p><strong className="acceso-error">{aviso}</strong></p>}
      {linea.precioAnterior !== null && (
        <div className="acceso-aviso">
          <p>El precio cambió de {enPesos(linea.precioAnterior)} a {enPesos(linea.precio)}.</p>
          <button type="button" disabled={enviando} onClick={onAceptarPrecio}>Entendido</button>
        </div>
      )}
    </>
  )
}

export default AvisosLinea
