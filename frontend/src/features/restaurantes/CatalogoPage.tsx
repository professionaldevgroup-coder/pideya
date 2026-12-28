import { LayoutGrid } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router'
import { useCliente } from '../../compartido/clienteContext.ts'
import BotonPrimeraDireccion from './BotonPrimeraDireccion.tsx'
import { listarCatalogo, type CatalogoResponse } from './catalogoApi.ts'
import FichaRestaurante from './FichaRestaurante.tsx'
import { filtrarRestaurantes } from './filtrarRestaurantes.ts'
import { TIPOS_COMIDA, type TipoComida } from './restaurantesApi.ts'
import { TIPO_COMIDA } from './tiposComida.ts'
import { useDatos } from './useDatos.ts'

function CatalogoPage() {
  const { direcciones: consulta, direccion, busqueda, setBusqueda } = useCliente()
  const { datos: direcciones, error, recargar } = consulta
  const [tipo, setTipo] = useState<TipoComida | null>(null)
  const [soloAbiertos, setSoloAbiertos] = useState(false)

  const [minimo, setMinimo] = useState(0)

  function limpiar() {
    setBusqueda('')
    setTipo(null)
    setSoloAbiertos(false)
    setMinimo(0)
  }

  return (
    <main className="catalogo">
      <section className="catalogo-encabezado">
        <h1>¿Qué quieres pedir hoy?</h1>
        {direccion && (
          <div className="catalogo-tipos" role="group" aria-label="Tipo de comida">
            <button type="button" aria-pressed={tipo === null} onClick={() => setTipo(null)}>
              <LayoutGrid aria-hidden />
              Todos
            </button>
            {TIPOS_COMIDA.map((t) => (
              <button key={t} type="button" aria-pressed={tipo === t} onClick={() => setTipo(tipo === t ? null : t)}>
                <img src={TIPO_COMIDA[t].icono} alt="" />
                {TIPO_COMIDA[t].nombre}
              </button>
            ))}
          </div>
        )}
      </section>
      <section className="pagina">
        {error && (
          <>
            <p className="acceso-error" role="alert">{error}</p>
            <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
          </>
        )}
        {!error && !direcciones && <p role="status">Cargando…</p>}
        {direcciones && direcciones.length === 0 && (
          <>
            <p>Para ver los restaurantes que te entregan necesitamos tu dirección.</p>
            <BotonPrimeraDireccion />
          </>
        )}
        {direccion && (
          <>
            <div className="catalogo-titulo">
              <h2>Restaurantes que llegan a tu dirección</h2>
              <div className="catalogo-filtros">
                <label>
                  Calificación
                  <select value={minimo} onChange={(e) => setMinimo(Number(e.target.value))}>
                    <option value={0}>Todas</option>
                    <option value={3}>3 o más</option>
                    <option value={4}>4 o más</option>
                  </select>
                </label>
                <label>
                  <input type="checkbox" checked={soloAbiertos} onChange={(e) => setSoloAbiertos(e.target.checked)} />
                  Solo abiertos
                </label>
              </div>
            </div>
            <Restaurantes key={direccion.id} direccionId={direccion.id} busqueda={busqueda} tipo={tipo}
              soloAbiertos={soloAbiertos} minimo={minimo} onLimpiar={limpiar} />
          </>
        )}
      </section>
    </main>
  )
}

interface RestaurantesProps {
  direccionId: number
  busqueda: string
  tipo: TipoComida | null
  soloAbiertos: boolean
  minimo: number
  onLimpiar: () => void
}

function Restaurantes({ direccionId, busqueda, tipo, soloAbiertos, minimo, onLimpiar }: RestaurantesProps) {
  const { datos: restaurantes, error, recargar } = useDatos((signal) => listarCatalogo(direccionId, signal))
  const reintentar = <button type="button" className="secundario" onClick={recargar}>Reintentar</button>

  if (error) {
    return (
      <>
        <p className="acceso-error" role="alert">{error}</p>
        {reintentar}
      </>
    )
  }
  if (!restaurantes) {
    return <p role="status">Buscando restaurantes…</p>
  }
  if (restaurantes.length === 0) {
    return <p>Ningún restaurante entrega en esta dirección. Prueba con otra.</p>
  }

  const visibles = filtrarRestaurantes(restaurantes, busqueda, tipo, soloAbiertos, minimo)
  if (visibles.length === 0) {
    return (
      <>
        <p>No hay resultados para tu búsqueda.</p>
        <button type="button" className="secundario" onClick={onLimpiar}>Limpiar búsqueda y filtros</button>
      </>
    )
  }

  const verificados = visibles.filter((r) => r.estadoCobertura !== 'SIN_VERIFICAR')
  const sinVerificar = visibles.filter((r) => r.estadoCobertura === 'SIN_VERIFICAR')
  return (
    <>
      <Lista restaurantes={verificados} />
      {sinVerificar.length > 0 && (
        <>
          <p className="acceso-aviso" role="alert">
            No pudimos verificar la cobertura de estos restaurantes. Intenta más tarde.
          </p>
          {reintentar}
          <Lista restaurantes={sinVerificar} />
        </>
      )}
    </>
  )
}

function Lista({ restaurantes }: { restaurantes: CatalogoResponse[] }) {
  return (
    <ul className="catalogo-lista">
      {restaurantes.map((restaurante) => (
        <li key={restaurante.id}>
          <FichaRestaurante restaurante={restaurante} titulo={
            <h3>
              <Link to={`/cliente/restaurantes/${restaurante.id}`}>{restaurante.nombre}</Link>
            </h3>
          } />
        </li>
      ))}
    </ul>
  )
}

export default CatalogoPage
