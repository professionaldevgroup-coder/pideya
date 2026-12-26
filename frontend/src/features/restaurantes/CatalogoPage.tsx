import { useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import Encabezado from '../acceso/Encabezado.tsx'
import { listarDirecciones } from '../direcciones/direccionesApi.ts'
import BotonPrimeraDireccion from './BotonPrimeraDireccion.tsx'
import { listarCatalogo, type CatalogoResponse } from './catalogoApi.ts'
import FichaRestaurante from './FichaRestaurante.tsx'
import { filtrarRestaurantes } from './filtrarRestaurantes.ts'
import { TIPOS_COMIDA, type TipoComida } from './restaurantesApi.ts'
import { TIPO_COMIDA } from './tiposComida.ts'
import { useDatos } from './useDatos.ts'

function CatalogoPage() {
  const { datos: direcciones, error, recargar } = useDatos(listarDirecciones)
  const [parametros, setParametros] = useSearchParams()
  const [busqueda, setBusqueda] = useState('')
  const [tipo, setTipo] = useState<TipoComida | null>(null)
  // La principal llega de primera
  const direccion = direcciones?.find((d) => String(d.id) === parametros.get('direccion')) ?? direcciones?.[0]

  function limpiar() {
    setBusqueda('')
    setTipo(null)
  }

  return (
    <>
      <Encabezado />
      <main className="acceso restaurantes">
        <h1>¿Qué quieres pedir hoy?</h1>
        {error && (
          <>
            <p className="acceso-error" role="alert">{error}</p>
            <button type="button" onClick={recargar}>Reintentar</button>
          </>
        )}
        {!error && !direcciones && <p role="status">Cargando…</p>}
        {direcciones && direcciones.length === 0 && (
          <>
            <p>Para ver los restaurantes que te entregan necesitamos tu dirección.</p>
            <BotonPrimeraDireccion />
          </>
        )}
        {direcciones && direccion && (
          <>
            <div className="restaurantes-filtros">
              <label>
                Entregar en
                <select value={direccion.id}
                  onChange={(e) => setParametros({ direccion: e.target.value }, { replace: true })}>
                  {direcciones.map((d) => (
                    <option key={d.id} value={d.id}>{d.nombre}: {d.direccion}</option>
                  ))}
                </select>
              </label>
              <label>
                Buscar por nombre o tipo de comida
                <input type="search" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
              </label>
              <label>
                Tipo de comida
                <select value={tipo ?? ''}
                  onChange={(e) => setTipo(TIPOS_COMIDA.find((t) => t === e.target.value) ?? null)}>
                  <option value="">Todos</option>
                  {TIPOS_COMIDA.map((t) => <option key={t} value={t}>{TIPO_COMIDA[t].nombre}</option>)}
                </select>
              </label>
            </div>
            <Restaurantes key={direccion.id} direccionId={direccion.id} busqueda={busqueda} tipo={tipo}
              onLimpiar={limpiar} />
          </>
        )}
      </main>
    </>
  )
}

interface RestaurantesProps {
  direccionId: number
  busqueda: string
  tipo: TipoComida | null
  onLimpiar: () => void
}

function Restaurantes({ direccionId, busqueda, tipo, onLimpiar }: RestaurantesProps) {
  const { datos: restaurantes, error, recargar } = useDatos((signal) => listarCatalogo(direccionId, signal))
  const reintentar = <button type="button" onClick={recargar}>Reintentar</button>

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

  const visibles = filtrarRestaurantes(restaurantes, busqueda, tipo)
  if (visibles.length === 0) {
    return (
      <>
        <p>No hay resultados para tu búsqueda.</p>
        <button type="button" onClick={onLimpiar}>Limpiar búsqueda y filtro</button>
      </>
    )
  }

  const verificados = visibles.filter((r) => r.estadoCobertura !== 'SIN_VERIFICAR')
  const sinVerificar = visibles.filter((r) => r.estadoCobertura === 'SIN_VERIFICAR')
  return (
    <>
      <Lista restaurantes={verificados} direccionId={direccionId} />
      {sinVerificar.length > 0 && (
        <>
          <p className="acceso-aviso" role="alert">
            No pudimos verificar la cobertura de estos restaurantes. Intenta más tarde.
          </p>
          {reintentar}
          <Lista restaurantes={sinVerificar} direccionId={direccionId} />
        </>
      )}
    </>
  )
}

function Lista({ restaurantes, direccionId }: { restaurantes: CatalogoResponse[]; direccionId: number }) {
  return (
    <ul className="restaurantes-lista">
      {restaurantes.map((restaurante) => (
        <li key={restaurante.id}>
          <h2>
            <Link to={`/cliente/restaurantes/${restaurante.id}?direccion=${direccionId}`}>{restaurante.nombre}</Link>
          </h2>
          <FichaRestaurante restaurante={restaurante} />
        </li>
      ))}
    </ul>
  )
}

export default CatalogoPage
