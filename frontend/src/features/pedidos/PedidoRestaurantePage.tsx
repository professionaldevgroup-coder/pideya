import { useState } from 'react'
import { Link, useParams } from 'react-router'
import { useDatos } from '../restaurantes/useDatos.ts'
import AvisoActualizacion from './AvisoActualizacion.tsx'
import PedidoRecibido from './PedidoRecibido.tsx'
import { ACTUALIZAR_CADA } from './pedidosApi.ts'
import { consultarPedidoRecibido } from './pedidosRestauranteApi.ts'
import '../carrito/carrito.css'
import './pedidos.css'

function PedidoRestaurantePage() {
  const { id = '' } = useParams()
  return <Pedido key={id} id={id} />
}

function Pedido({ id }: { id: string }) {
  const { datos: pedido, error, recargar } = useDatos((signal) => consultarPedidoRecibido(id, signal), {
    cada: ACTUALIZAR_CADA,
    terminado: ({ estado }) => estado === 'ENTREGADO' || estado === 'CANCELADO',
  })
  const [aviso, setAviso] = useState<string | null>(null)

  function alCambiar(nuevoAviso: string | null) {
    setAviso(nuevoAviso)
    recargar()
  }

  return (
    <main className="pagina resumen-pagina">
      <Link to="/restaurante/pedidos">Todos los pedidos</Link>
      <h1>Pedido</h1>
      {aviso && <p className="acceso-aviso" role="alert">{aviso}</p>}
      {error && <AvisoActualizacion error={error} hayDatos={pedido !== null} onReintentar={recargar} />}
      {!error && !pedido && <p role="status">Cargando…</p>}
      {pedido && (
        <ul className="restaurantes-lista">
          <PedidoRecibido pedido={pedido} onCambio={alCambiar} />
        </ul>
      )}
    </main>
  )
}

export default PedidoRestaurantePage
