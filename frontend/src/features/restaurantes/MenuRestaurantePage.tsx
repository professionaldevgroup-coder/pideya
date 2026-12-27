import { Link, useParams, useSearchParams } from 'react-router'
import Encabezado from '../acceso/Encabezado.tsx'
import AgregarProducto from '../carrito/AgregarProducto.tsx'
import { listarDirecciones } from '../direcciones/direccionesApi.ts'
import BotonPrimeraDireccion from './BotonPrimeraDireccion.tsx'
import { consultarMenu, type CatalogoResponse } from './catalogoApi.ts'
import FichaRestaurante from './FichaRestaurante.tsx'
import { enPesos } from './formatos.ts'
import { useDatos } from './useDatos.ts'

function MenuRestaurantePage() {
  const id = Number(useParams().id)
  const [parametros] = useSearchParams()
  const direccionPedida = parametros.get('direccion')
  const { datos: direcciones, error } = useDatos(listarDirecciones)
  // La principal llega de primera
  const direccion = direcciones?.find((d) => String(d.id) === direccionPedida) ?? direcciones?.[0]

  return (
    <>
      <Encabezado />
      <main className="acceso restaurantes">
        <Link to={direccion ? `/cliente?direccion=${direccion.id}` : '/cliente'}>Volver a los restaurantes</Link>
        {!Number.isSafeInteger(id) && <p className="acceso-error" role="alert">El restaurante no existe</p>}
        {Number.isSafeInteger(id) && (
          <>
            {error && <p className="acceso-error" role="alert">{error}</p>}
            {!error && !direcciones && <p role="status">Cargando…</p>}
            {direcciones && (
              <Menu key={`${id}-${direccion?.id}`} id={id} direccionId={direccion?.id ?? null} />
            )}
          </>
        )}
      </main>
    </>
  )
}

function Menu({ id, direccionId }: { id: number; direccionId: number | null }) {
  const { datos: menu, error, recargar } = useDatos((signal) => consultarMenu(id, direccionId, signal))

  if (error) {
    return (
      <>
        <p className="acceso-error" role="alert">{error}</p>
        <button type="button" onClick={recargar}>Reintentar</button>
      </>
    )
  }
  if (!menu) {
    return <p role="status">Cargando el menú…</p>
  }
  const { restaurante, categorias } = menu
  const entrega = restaurante.estadoCobertura !== 'SIN_COBERTURA' && restaurante.estadoCobertura !== 'SIN_RUTA'
  return (
    <>
      <h1>{restaurante.nombre}</h1>
      <FichaRestaurante restaurante={restaurante} />
      {!restaurante.abierto && <p className="acceso-aviso">Este restaurante está cerrado en este momento.</p>}
      <AvisoCobertura restaurante={restaurante} />
      {direccionId === null && (
        <>
          <p>Registra tu dirección para agregar productos, saber si te entrega y cuánto cuesta el envío.</p>
          <BotonPrimeraDireccion />
        </>
      )}
      {categorias.length === 0 && <p>Este restaurante todavía no tiene productos.</p>}
      {categorias.map((categoria) => (
        <section key={categoria.id} className="restaurantes-categoria">
          <h2>{categoria.nombre}</h2>
          <ul className="restaurantes-lista">
            {categoria.productos.map((producto) => (
              <li key={producto.id}>
                <h3>{producto.nombre}</h3>
                {producto.descripcion && <p>{producto.descripcion}</p>}
                <p>{enPesos(producto.precio)}</p>
                {!producto.disponible && <p><strong className="restaurantes-cerrado">Agotado</strong></p>}
                {producto.disponible && direccionId !== null && entrega && (
                  <AgregarProducto productoId={producto.id} direccionId={direccionId} />
                )}
              </li>
            ))}
          </ul>
        </section>
      ))}
    </>
  )
}

function AvisoCobertura({ restaurante }: { restaurante: CatalogoResponse }) {
  switch (restaurante.estadoCobertura) {
    case 'SIN_COBERTURA':
    case 'SIN_RUTA':
      return <p className="acceso-aviso">Este restaurante no entrega en esta dirección.</p>
    case 'SIN_VERIFICAR':
      return <p className="acceso-aviso">No pudimos verificar la cobertura. Intenta más tarde.</p>
    case 'CON_COBERTURA':
    case null:
      return null
  }
}

export default MenuRestaurantePage
