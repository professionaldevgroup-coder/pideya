import { Link, useSearchParams } from 'react-router'
import { useCliente } from '../../compartido/clienteContext.ts'
import { useEnvio } from '../acceso/useEnvio.ts'
import { enPesos } from '../restaurantes/formatos.ts'
import { vaciarCarrito, type CarritoResponse } from './carritoApi.ts'

/** Subtotal, mínimo y vaciar: igual en la pantalla del carrito y junto al menú. */
function ResumenCarrito({ carrito }: { carrito: CarritoResponse }) {
  const { carrito: consulta } = useCliente()
  const direccion = useSearchParams()[0].get('direccion')
  const { mensaje, enviando, ejecutar } = useEnvio()

  function vaciar() {
    if (window.confirm('¿Vaciar el carrito?')) {
      void ejecutar(async () => {
        try {
          await vaciarCarrito()
        } finally {
          await consulta.recargar()
        }
        return ''
      })
    }
  }

  return (
    <div className="carrito-resumen">
      <p className="carrito-subtotal"><span>Subtotal: </span><span>{enPesos(carrito.subtotal)}</span></p>
      {carrito.pedidoMinimo !== null && <p>Pedido mínimo: {enPesos(carrito.pedidoMinimo)}</p>}
      {carrito.cumpleMinimo && <p className="carrito-cumple">Ya cumples el pedido mínimo.</p>}
      {carrito.faltante > 0 && (
        <p className="acceso-aviso">Te faltan {enPesos(carrito.faltante)} para el pedido mínimo.</p>
      )}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <Link className="restaurantes-boton resumen-enlace"
        to={direccion ? `/cliente/resumen?direccion=${direccion}` : '/cliente/resumen'}>
        Ver resumen
      </Link>
      <button type="button" className="secundario" disabled={enviando} onClick={vaciar}>Vaciar carrito</button>
    </div>
  )
}

export default ResumenCarrito
