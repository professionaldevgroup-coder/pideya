import { Link, useParams } from 'react-router'
import { enFecha, enPesos } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import DetallePedido from './DetallePedido.tsx'
import { ESTADOS } from './estadosPedido.ts'
import { consultarPedido, type PedidoResponse } from './pedidosApi.ts'
import '../carrito/carrito.css'
import './pedidos.css'

function ComprobantePage() {
  const { id = '' } = useParams()
  const { datos: pedido, error, recargar } = useDatos((signal) => consultarPedido(id, signal))

  return (
    <main className="pagina resumen-pagina">
      <h1>{pedido ? `Pedido n.º ${pedido.id}` : 'Pedido'}</h1>
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
        </>
      )}
      {!error && !pedido && <p role="status">Cargando…</p>}
      {!error && pedido && (
        <div className="pago-columnas">
          <DetallePedido pedido={pedido} />
          <div>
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
          </div>
        </div>
      )}
    </main>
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
