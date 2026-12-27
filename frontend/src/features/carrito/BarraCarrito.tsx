import { Link, useSearchParams } from 'react-router'
import { useCliente } from '../../compartido/clienteContext.ts'
import { enPesos } from '../restaurantes/formatos.ts'
import { unidades } from './unidades.ts'
import './carrito.css'

/** Barra inferior en celular. */
function BarraCarrito() {
  const { datos } = useCliente().carrito
  const direccion = useSearchParams()[0].get('direccion')
  if (!datos || datos.lineas.length === 0) {
    return null
  }
  return (
    <div className="barra-carrito">
      <Link to={direccion ? `/cliente/carrito?direccion=${direccion}` : '/cliente/carrito'}>
        <span>Ver carrito, {unidades(datos)}</span>
        <span>{enPesos(datos.subtotal)}</span>
      </Link>
    </div>
  )
}

export default BarraCarrito
