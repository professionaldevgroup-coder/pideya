import { Link, useSearchParams } from 'react-router'
import { enFecha, enPesos } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import AvisoActualizacion from './AvisoActualizacion.tsx'
import { ESTADOS } from './estadosPedido.ts'
import { listarPedidos, type PedidoResumenResponse } from './historialApi.ts'
import { ACTUALIZAR_CADA, type EstadoPedido } from './pedidosApi.ts'
import './pedidos.css'

function enCurso(estado: EstadoPedido): boolean {
  return estado !== 'ENTREGADO' && estado !== 'CANCELADO'
}

function MisPedidosPage() {
  const pedida = Number(useSearchParams()[0].get('pagina'))
  const pagina = Number.isSafeInteger(pedida) && pedida > 0 ? pedida : 1

  return (
    <main className="pagina">
      <h1>Mis pedidos</h1>
      <Pagina key={pagina} pagina={pagina} />
    </main>
  )
}

function Pagina({ pagina }: { pagina: number }) {
  const { datos, error, recargar } = useDatos((signal) => listarPedidos(pagina, signal), {
    cada: ACTUALIZAR_CADA,
    pausarSiOculta: true,
    terminado: ({ pedidos }) => !pedidos.some(({ estado }) => enCurso(estado)),
  })

  if (!datos) {
    return error
      ? <AvisoActualizacion error={error} hayDatos={false} onReintentar={recargar} />
      : <p role="status">Cargando…</p>
  }
  const { pedidos, totalPaginas } = datos
  return (
    <>
      {error && <AvisoActualizacion error={error} hayDatos onReintentar={recargar} />}
      {totalPaginas === 0 && (
        <>
          <p>Todavía no tienes pedidos.</p>
          <Link to="/cliente">Ver restaurantes</Link>
        </>
      )}
      {totalPaginas > 0 && pedidos.length === 0 && (
        <>
          <p>Esta página no tiene pedidos.</p>
          <Link to="/cliente/pedidos">Ir a la primera página</Link>
        </>
      )}
      <Grupo titulo="En curso" pedidos={pedidos.filter(({ estado }) => enCurso(estado))} />
      <Grupo titulo="Anteriores" pedidos={pedidos.filter(({ estado }) => !enCurso(estado))} />
      {totalPaginas > 1 && pedidos.length > 0 && (
        <nav className="pedidos-paginas" aria-label="Páginas">
          {pagina > 1 && <Link to={`?pagina=${pagina - 1}`}>Anterior</Link>}
          <span>Página {pagina} de {totalPaginas}</span>
          {pagina < totalPaginas && <Link to={`?pagina=${pagina + 1}`}>Siguiente</Link>}
        </nav>
      )}
    </>
  )
}

function Grupo({ titulo, pedidos }: { titulo: string; pedidos: PedidoResumenResponse[] }) {
  if (pedidos.length === 0) {
    return null
  }
  return (
    <section>
      <h2>{titulo}</h2>
      <ul className="pedidos-lista">
        {pedidos.map((pedido) => (
          <li key={pedido.id} className="resumen-tarjeta">
            <img src={ESTADOS[pedido.estado].icono} alt="" width="40" height="40" />
            <div>
              <h3>
                <Link to={`/cliente/pedidos/${pedido.id}`}>Pedido n.º {pedido.id} · {pedido.restauranteNombre}</Link>
              </h3>
              <p>{ESTADOS[pedido.estado].nombre} · {enFecha(pedido.fecha)} · {enPesos(pedido.total)}</p>
            </div>
            {pedido.estado === 'CREADO' && (
              <Link className="restaurantes-boton" to={`/cliente/pedidos/${pedido.id}/pago`}>Continuar al pago</Link>
            )}
            {pedido.estado === 'EN_CAMINO' && (
              <Link className="restaurantes-boton" to={`/cliente/pedidos/${pedido.id}`}>Ver seguimiento</Link>
            )}
          </li>
        ))}
      </ul>
    </section>
  )
}

export default MisPedidosPage
