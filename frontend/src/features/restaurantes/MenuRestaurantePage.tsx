import { useState } from 'react'
import { Link, useParams, useSearchParams } from 'react-router'
import { useCliente } from '../../compartido/clienteContext.ts'
import AgregarProducto from '../carrito/AgregarProducto.tsx'
import BarraCarrito from '../carrito/BarraCarrito.tsx'
import CarritoLateral from '../carrito/CarritoLateral.tsx'
import BotonPrimeraDireccion from './BotonPrimeraDireccion.tsx'
import { consultarMenu, type CatalogoResponse } from './catalogoApi.ts'
import FichaRestaurante from './FichaRestaurante.tsx'
import { enPesos } from './formatos.ts'
import { useDatos } from './useDatos.ts'

function MenuRestaurantePage() {
  const id = Number(useParams().id)
  const [parametros] = useSearchParams()
  const direccionPedida = parametros.get('direccion')
  const { datos: direcciones, error } = useCliente().direcciones
  // La principal llega de primera
  const direccion = direcciones?.find((d) => String(d.id) === direccionPedida) ?? direcciones?.[0]

  return (
    <main className="restaurante">
      <Link className="restaurante-volver" to={direccion ? `/cliente?direccion=${direccion.id}` : '/cliente'}>
        Volver a los restaurantes
      </Link>
      {!Number.isSafeInteger(id) && <p className="pagina acceso-error" role="alert">El restaurante no existe</p>}
      {Number.isSafeInteger(id) && (
        <>
          {error && <p className="pagina acceso-error" role="alert">{error}</p>}
          {!error && !direcciones && <p className="pagina" role="status">Cargando…</p>}
          {direcciones && (
            <Menu key={`${id}-${direccion?.id}`} id={id} direccionId={direccion?.id ?? null} />
          )}
        </>
      )}
    </main>
  )
}

function Menu({ id, direccionId }: { id: number; direccionId: number | null }) {
  const { datos: menu, error, recargar } = useDatos((signal) => consultarMenu(id, direccionId, signal))

  const [pestana, setPestana] = useState<number | null>(null)

  if (error) {
    return (
      <div className="pagina">
        <p className="acceso-error" role="alert">{error}</p>
        <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
      </div>
    )
  }
  if (!menu) {
    return <p className="pagina" role="status">Cargando el menú…</p>
  }
  const { restaurante, categorias } = menu
  const entrega = restaurante.estadoCobertura !== 'SIN_COBERTURA' && restaurante.estadoCobertura !== 'SIN_RUTA'
  const actual = pestana ?? categorias[0]?.id

  function irA(categoriaId: number) {
    setPestana(categoriaId)
    document.getElementById(`categoria-${categoriaId}`)?.scrollIntoView({ behavior: 'smooth' })
  }

  return (
    <>
      <div className="restaurante-encabezado">
        <FichaRestaurante restaurante={restaurante} titulo={<h1>{restaurante.nombre}</h1>} />
        {categorias.length > 0 && (
          <nav className="restaurante-pestanas" aria-label="Categorías">
            {categorias.map((categoria) => (
              <button key={categoria.id} type="button" aria-current={categoria.id === actual}
                onClick={() => irA(categoria.id)}>
                {categoria.nombre}
              </button>
            ))}
          </nav>
        )}
      </div>
      <div className="restaurante-columnas pagina">
        <div>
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
            <section key={categoria.id} id={`categoria-${categoria.id}`}>
              <h2>{categoria.nombre}</h2>
              <ul className="productos">
                {categoria.productos.map((producto) => (
                  <li key={producto.id} className={producto.disponible ? undefined : 'producto-agotado'}>
                    <div className="producto-datos">
                      <h3>{producto.nombre}</h3>
                      {producto.descripcion && <p className="ficha-suave">{producto.descripcion}</p>}
                      <p><strong>{enPesos(producto.precio)}</strong></p>
                    </div>
                    {!producto.disponible && <strong className="producto-etiqueta">Agotado</strong>}
                    {producto.disponible && direccionId !== null && entrega && (
                      <AgregarProducto productoId={producto.id} direccionId={direccionId} />
                    )}
                  </li>
                ))}
              </ul>
            </section>
          ))}
        </div>
        <CarritoLateral restauranteId={restaurante.id} />
      </div>
      <BarraCarrito />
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
