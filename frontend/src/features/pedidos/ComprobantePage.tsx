import { useState } from 'react'
import { Link, useParams } from 'react-router'
import Calificacion from '../calificaciones/Calificacion.tsx'
import { enFecha, enPesos } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import Seguimiento from '../seguimiento/Seguimiento.tsx'
import AvisoActualizacion from './AvisoActualizacion.tsx'
import CancelarPedido from './CancelarPedido.tsx'
import DetallePedido from './DetallePedido.tsx'
import { CANCELADO_POR, ESTADOS } from './estadosPedido.ts'
import { ACTUALIZAR_CADA, consultarPedido, type PedidoResponse } from './pedidosApi.ts'
import RepetirPedido from './RepetirPedido.tsx'
import '../carrito/carrito.css'
import './pedidos.css'

function ComprobantePage() {
  const { id = '' } = useParams()
  const { datos: pedido, error, recargar } = useDatos((signal) => consultarPedido(id, signal), {
    cada: ACTUALIZAR_CADA,
    pausarSiOculta: true,
    terminado: ({ estado }) => estado === 'ENTREGADO' || estado === 'CANCELADO',
  })
  const [aviso, setAviso] = useState<string | null>(null)

  function alCambiar(nuevoAviso: string | null) {
    setAviso(nuevoAviso)
    recargar()
  }

  return (
    <main className="pagina resumen-pagina">
      <Link to="/cliente/pedidos">Mis pedidos</Link>
      <h1>{pedido ? `Pedido n.º ${pedido.id}` : 'Pedido'}</h1>
      {aviso && <p className="acceso-aviso" role="alert">{aviso}</p>}
      {error && <AvisoActualizacion error={error} hayDatos={pedido !== null} onReintentar={recargar} />}
      {!error && !pedido && <p role="status">Cargando…</p>}
      {pedido && <p role="status">Estado: <strong>{ESTADOS[pedido.estado].nombre}</strong></p>}
      {pedido?.estado === 'EN_CAMINO' && <Seguimiento pedidoId={pedido.id} onEntregado={recargar} />}
      {pedido && (
        <div className="pago-columnas">
          <DetallePedido pedido={pedido} />
          <div>
            <Cancelacion pedido={pedido} />
            {pedido.estado === 'ENTREGADO' && <Calificacion pedidoId={pedido.id} />}
            {(pedido.estado === 'ENTREGADO' || pedido.estado === 'CANCELADO') && (
              <RepetirPedido pedidoId={pedido.id} />
            )}
            <Comprobante pedido={pedido} />
            <section className="resumen-tarjeta">
              <h2>Estados del pedido</h2>
              <ol className="pedido-estados">
                {pedido.cambiosEstado.map((cambio) => (
                  <li key={cambio.estado}>
                    <img src={ESTADOS[cambio.estado].icono} alt="" width="40" height="40" />
                    <span><strong>{ESTADOS[cambio.estado].nombre}</strong><br />{enFecha(cambio.fecha)}</span>
                  </li>
                ))}
              </ol>
            </section>
            <CancelarPedido pedido={pedido} onCambio={alCambiar} />
          </div>
        </div>
      )}
    </main>
  )
}

function Cancelacion({ pedido: { cancelacion, reembolso } }: { pedido: PedidoResponse }) {
  if (!cancelacion) {
    return null
  }
  return (
    <section className="resumen-tarjeta">
      <h2>Pedido cancelado</h2>
      <p>{CANCELADO_POR[cancelacion.responsable].cliente}</p>
      {cancelacion.motivo && <p>Motivo: {cancelacion.motivo}</p>}
      {reembolso && (
        <dl className="pedido-comprobante">
          <dt>Reembolso</dt>
          <dd>{enPesos(reembolso.valor)}</dd>
          <dt>Fecha</dt>
          <dd>{enFecha(reembolso.fecha)}</dd>
          <dt>Aprobación</dt>
          <dd>{reembolso.numeroAprobacion}</dd>
        </dl>
      )}
    </section>
  )
}

function Comprobante({ pedido }: { pedido: PedidoResponse }) {
  const pago = pedido.pagos.find((intento) => intento.resultado === 'APROBADO')
  if (!pago) {
    return (
      <section className="resumen-tarjeta">
        <h2>Este pedido no está pagado</h2>
        {pedido.estado === 'CREADO' && <Link to={`/cliente/pedidos/${pedido.id}/pago`}>Ir a pagar</Link>}
      </section>
    )
  }
  return (
    <section className="resumen-tarjeta">
      <h2>Comprobante de pago</h2>
      <dl className="pedido-comprobante">
        <dt>Valor</dt>
        <dd>{enPesos(pago.valor)}</dd>
        <dt>Fecha</dt>
        <dd>{enFecha(pago.fecha)}</dd>
        <dt>Tarjeta</dt>
        <dd>Terminada en {pago.ultimosDigitos}</dd>
        <dt>Aprobación</dt>
        <dd>{pago.numeroAprobacion}</dd>
      </dl>
    </section>
  )
}

export default ComprobantePage
