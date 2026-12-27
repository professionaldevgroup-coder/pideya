import { enKilometros, enPesos } from '../restaurantes/formatos.ts'
import type { PedidoResponse } from './pedidosApi.ts'

/** Lo comprado y sus costos, tal como se guardaron con el pedido. */
function DetallePedido({ pedido }: { pedido: PedidoResponse }) {
  return (
    <section className="resumen-tarjeta">
      <h2>{pedido.restauranteNombre}</h2>
      <p>Entregar en {pedido.direccion}{pedido.indicaciones && ` (${pedido.indicaciones})`}</p>
      <ul className="resumen-lineas">
        {pedido.lineas.map((linea, posicion) => (
          <li key={posicion}>
            <p className="carrito-linea-titulo">
              <span>{linea.cantidad} × {linea.nombre}</span>
              <strong>{enPesos(linea.valor)}</strong>
            </p>
            <p className="carrito-suave">{enPesos(linea.precio)} cada uno</p>
            {linea.nota && <p className="carrito-suave">Nota: {linea.nota}</p>}
          </li>
        ))}
      </ul>
      <div className="carrito-resumen">
        <p className="carrito-linea-titulo"><span>Subtotal</span><span>{enPesos(pedido.subtotal)}</span></p>
        <p className="carrito-linea-titulo">
          <span>Envío ({enKilometros(pedido.distanciaKm)})</span><span>{enPesos(pedido.costoEnvio)}</span>
        </p>
        <p className="carrito-linea-titulo">
          <span>Descuento{pedido.cuponCodigo && ` (${pedido.cuponCodigo})`}</span>
          <span>{pedido.descuento > 0 ? `- ${enPesos(pedido.descuento)}` : enPesos(0)}</span>
        </p>
        <p className="carrito-subtotal"><span>Total</span><span>{enPesos(pedido.total)}</span></p>
        <p className="carrito-cumple">Tiempo estimado: {pedido.minutosEstimados} minutos.</p>
      </div>
    </section>
  )
}

export default DetallePedido
