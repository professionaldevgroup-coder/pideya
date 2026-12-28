import { useState, type SubmitEvent } from 'react'
import { enPesos } from '../restaurantes/formatos.ts'
import { listarRestaurantes } from '../restaurantes/restaurantesApi.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import { consultarReporte, type CifrasDto, type FiltroReporte } from './reportesApi.ts'
import './administracion.css'

function ReportesPage() {
  const restaurantes = useDatos(listarRestaurantes)
  const [filtro, setFiltro] = useState<FiltroReporte>({ desde: '', hasta: '', restauranteId: '' })
  const [consulta, setConsulta] = useState({ filtro, numero: 0 })

  function consultar(evento: SubmitEvent) {
    evento.preventDefault()
    setConsulta({ filtro, numero: consulta.numero + 1 })
  }

  return (
    <main className="pagina">
      <h1>Reportes</h1>
      <form className="administracion-filtros" onSubmit={consultar}>
        <label>
          Desde
          <input type="date" value={filtro.desde} onChange={(e) => setFiltro({ ...filtro, desde: e.target.value })} />
        </label>
        <label>
          Hasta
          <input type="date" value={filtro.hasta} onChange={(e) => setFiltro({ ...filtro, hasta: e.target.value })} />
        </label>
        <label>
          Restaurante
          <select value={filtro.restauranteId}
            onChange={(e) => setFiltro({ ...filtro, restauranteId: e.target.value })}>
            <option value="">Todos</option>
            {restaurantes.datos?.map((r) => <option key={r.id} value={r.id}>{r.nombre}</option>)}
          </select>
        </label>
        <button type="submit">Consultar</button>
      </form>
      {restaurantes.error && <p className="acceso-error" role="alert">{restaurantes.error}</p>}
      <Reporte key={consulta.numero} filtro={consulta.filtro} />
    </main>
  )
}

function Reporte({ filtro }: { filtro: FiltroReporte }) {
  const { datos, error } = useDatos((signal) => consultarReporte(filtro, signal))

  if (!datos) {
    return error
      ? <p className="acceso-error" role="alert">{error}</p>
      : <p role="status">Cargando…</p>
  }
  return (
    <>
      <p>Pedidos pagados del {enDia(datos.desde)} al {enDia(datos.hasta)}.</p>
      <section className="resumen-tarjeta">
        <h2>Totales</h2>
        <Cifras cifras={datos.totales} />
      </section>
      {datos.restaurantes.length === 0 && <p>No hay pedidos pagados en estas fechas.</p>}
      <ul className="restaurantes-lista">
        {datos.restaurantes.map((fila) => (
          <li key={fila.restauranteId}>
            <h2>{fila.restauranteNombre}</h2>
            <Cifras cifras={fila} />
          </li>
        ))}
      </ul>
    </>
  )
}

function Cifras({ cifras }: { cifras: CifrasDto }) {
  return (
    <dl className="administracion-cifras">
      <dt>Pedidos</dt>
      <dd>{cifras.pedidos}</dd>
      <dt>Ventas</dt>
      <dd>{enPesos(cifras.ventas)}</dd>
      <dt>Cancelaciones</dt>
      <dd>{cifras.cancelaciones}</dd>
      <dt>Reembolsado</dt>
      <dd>{enPesos(cifras.reembolsado)}</dd>
      <dt>Canceló el cliente</dt>
      <dd>{cifras.canceladosPorCliente}</dd>
      <dt>Rechazó el restaurante</dt>
      <dd>{cifras.canceladosPorRestaurante}</dd>
      <dt>Venció el tiempo</dt>
      <dd>{cifras.canceladosPorTiempo}</dd>
    </dl>
  )
}

/** De 2026-12-31 a 31/12/2026, sin pasar por Date para no cambiar de día según la zona. */
function enDia(fecha: string): string {
  return fecha.split('-').reverse().join('/')
}

export default ReportesPage
