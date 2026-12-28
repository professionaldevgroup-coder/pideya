import { useEffect, useState } from 'react'
import { ErrorApi } from '../../api/http.ts'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { enFecha, enPesos } from '../restaurantes/formatos.ts'
import { CANCELADO_POR, ESTADOS } from './estadosPedido.ts'
import {
  aceptarPedido, despacharPedido, prepararPedido, rechazarPedido, type PedidoRestauranteResponse,
} from './pedidosRestauranteApi.ts'

interface PedidoRecibidoProps {
  pedido: PedidoRestauranteResponse
  /** Recibe el motivo si la acción no se pudo hacer porque el pedido cambió. */
  onCambio: (aviso: string | null) => void
}

function PedidoRecibido({ pedido, onCambio }: PedidoRecibidoProps) {
  const { errores, mensaje, enviando, ejecutar } = useEnvio()
  const [rechazando, setRechazando] = useState(false)
  const [motivo, setMotivo] = useState('')
  const { id, acciones, cancelacion } = pedido

  function accion(llamada: () => Promise<void>) {
    void ejecutar(async () => {
      try {
        await llamada()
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
    <li>
      <div className="pedido-encabezado">
        <img src={ESTADOS[pedido.estado].icono} alt="" width={40} height={40} />
        <h3>Pedido n.º {id}</h3>
        <strong>{ESTADOS[pedido.estado].nombre}</strong>
      </div>
      <p className="carrito-suave">Pagado: {enFecha(pedido.pagadoEn)}</p>
      {pedido.segundosRestantes !== null && <TiempoRestante pedido={pedido} segundos={pedido.segundosRestantes} />}
      {cancelacion && (
        <p>{CANCELADO_POR[cancelacion.responsable].restaurante}{cancelacion.motivo && ` Motivo: ${cancelacion.motivo}`}</p>
      )}
      <ul className="resumen-lineas">
        {pedido.lineas.map((linea, posicion) => (
          <li key={posicion}>
            <p><strong>{linea.cantidad} × {linea.nombre}</strong></p>
            {linea.nota && <p className="pedido-nota">Nota: {linea.nota}</p>}
          </li>
        ))}
      </ul>
      <p className="carrito-subtotal"><span>Total</span><span>{enPesos(pedido.total)}</span></p>
      {mensaje && !errores.motivo && <p className="acceso-error" role="alert">{mensaje}</p>}
      {rechazando && acciones.includes('RECHAZAR') ? (
        <form noValidate onSubmit={(evento) => {
          evento.preventDefault()
          accion(() => rechazarPedido(id, motivo))
        }}>
          <CampoTexto etiqueta="Motivo del rechazo. El cliente lo verá" tipo="text" autoComplete="off" valor={motivo}
            error={errores.motivo} onCambio={setMotivo} />
          <div className="restaurantes-acciones">
            <button type="submit" disabled={enviando}>Rechazar pedido</button>
            <button type="button" className="secundario" disabled={enviando} onClick={() => setRechazando(false)}>
              Volver
            </button>
          </div>
        </form>
      ) : acciones.length > 0 && (
        <div className="restaurantes-acciones">
          {acciones.includes('ACEPTAR') && (
            <button type="button" disabled={enviando} onClick={() => accion(() => aceptarPedido(id))}>Aceptar</button>
          )}
          {acciones.includes('RECHAZAR') && (
            <button type="button" className="secundario" disabled={enviando} onClick={() => setRechazando(true)}>
              Rechazar
            </button>
          )}
          {acciones.includes('PREPARAR') && (
            <button type="button" disabled={enviando} onClick={() => accion(() => prepararPedido(id))}>
              Empezar a preparar
            </button>
          )}
          {acciones.includes('DESPACHAR') && (
            <button type="button" disabled={enviando} onClick={() => accion(() => despacharPedido(id))}>
              Despachar
            </button>
          )}
        </div>
      )}
    </li>
  )
}

/** Cuenta hacia atrás desde lo que dijo la API, y se corrige con cada actualización. */
function TiempoRestante({ pedido, segundos }: { pedido: PedidoRestauranteResponse; segundos: number }) {
  const [restantes, setRestantes] = useState(segundos)

  useEffect(() => {
    const fin = Date.now() + segundos * 1000
    function actualizar() {
      setRestantes(Math.max(0, Math.round((fin - Date.now()) / 1000)))
    }
    actualizar()
    const intervalo = window.setInterval(actualizar, 1000)
    return () => window.clearInterval(intervalo)
  }, [pedido, segundos])

  if (restantes === 0) {
    return <p className="pedido-tiempo">Se agotó el tiempo para responder</p>
  }
  const minutos = Math.floor(restantes / 60)
  return (
    <p className="pedido-tiempo">
      Te quedan {minutos}:{String(restantes % 60).padStart(2, '0')} para responder
    </p>
  )
}

export default PedidoRecibido
