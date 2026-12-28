import { useState } from 'react'
import { useDatos } from '../restaurantes/useDatos.ts'
import AvisoActualizacion from './AvisoActualizacion.tsx'
import PedidoRecibido from './PedidoRecibido.tsx'
import { ACTUALIZAR_CADA } from './pedidosApi.ts'
import { listarPedidosRecibidos, type PedidoRestauranteResponse } from './pedidosRestauranteApi.ts'
import '../carrito/carrito.css'
import './pedidos.css'

function PedidosRestaurantePage() {
  // No se pausa con la pestaña oculta: el plazo para responder sigue corriendo
  const { datos: pedidos, error, recargar } = useDatos(listarPedidosRecibidos, { cada: ACTUALIZAR_CADA })
  const [aviso, setAviso] = useState<string | null>(null)

  function alCambiar(nuevoAviso: string | null) {
    setAviso(nuevoAviso)
    recargar()
  }

  return (
    <main className="pagina resumen-pagina">
      <h1>Pedidos</h1>
      {aviso && <p className="acceso-aviso" role="alert">{aviso}</p>}
      {error && <AvisoActualizacion error={error} hayDatos={pedidos !== null} onReintentar={recargar} />}
      {!error && !pedidos && <p role="status">Cargando…</p>}
      {pedidos && pedidos.porAtender.length === 0 && pedidos.terminados.length === 0 && (
        <p>Aún no tienes pedidos. Cuando un cliente pague uno, aparecerá aquí.</p>
      )}
      {pedidos && (pedidos.porAtender.length > 0 || pedidos.terminados.length > 0) && (
        <>
          <h2>Por atender</h2>
          {pedidos.porAtender.length === 0
            ? <p>No tienes pedidos por atender.</p>
            : <Lista pedidos={pedidos.porAtender} onCambio={alCambiar} />}
        </>
      )}
      {pedidos && pedidos.terminados.length > 0 && (
        <>
          <h2>Terminados</h2>
          <Lista pedidos={pedidos.terminados} onCambio={alCambiar} />
        </>
      )}
    </main>
  )
}

interface ListaProps {
  pedidos: PedidoRestauranteResponse[]
  onCambio: (aviso: string | null) => void
}

function Lista({ pedidos, onCambio }: ListaProps) {
  return (
    <ul className="restaurantes-lista">
      {pedidos.map((pedido) => <PedidoRecibido key={pedido.id} pedido={pedido} onCambio={onCambio} />)}
    </ul>
  )
}

export default PedidosRestaurantePage
