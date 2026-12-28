import { ErrorApi } from '../../api/http.ts'
import { useEnvio } from '../acceso/useEnvio.ts'
import { cancelarPedido, type PedidoResponse } from './pedidosApi.ts'

interface CancelarPedidoProps {
  pedido: PedidoResponse
  /** Recibe el motivo si no se pudo cancelar porque el pedido cambió. */
  onCambio: (aviso: string | null) => void
}

function CancelarPedido({ pedido, onCambio }: CancelarPedidoProps) {
  const { mensaje, enviando, ejecutar } = useEnvio()

  if (!pedido.cancelable) {
    return null
  }

  function cancelar() {
    const reembolso = pedido.estado === 'CREADO' ? '' : ' Te reembolsaremos el total.'
    if (!window.confirm(`¿Cancelar el pedido n.º ${pedido.id}?${reembolso}`)) {
      return
    }
    void ejecutar(async () => {
      try {
        await cancelarPedido(pedido.id, pedido.estado)
      } catch (causa) {
        if (causa instanceof ErrorApi && causa.estado === 409) {
          onCambio(causa.message)
          return ''
        }
        throw causa
      }
      onCambio(null)
      return ''
    })
  }

  return (
    <div className="pedido-cancelar">
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <button type="button" className="secundario" disabled={enviando} onClick={cancelar}>
        {enviando ? 'Cancelando…' : 'Cancelar pedido'}
      </button>
    </div>
  )
}

export default CancelarPedido
