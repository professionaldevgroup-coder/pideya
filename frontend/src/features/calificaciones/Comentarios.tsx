import { useState } from 'react'
import { enDia } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import type { ComentariosResponse } from './calificacionesApi.ts'
import Estrellas from './Estrellas.tsx'
import { enPromedio } from './formatoPromedio.ts'
import './calificaciones.css'

type Consultar = (pagina: number, signal: AbortSignal) => Promise<ComentariosResponse>

function Comentarios({ consultar }: { consultar: Consultar }) {
  const [pagina, setPagina] = useState(1)
  return (
    <section className="comentarios">
      <h2>Comentarios</h2>
      <Pagina key={pagina} pagina={pagina} consultar={consultar} onCambio={setPagina} />
    </section>
  )
}

interface PaginaProps {
  pagina: number
  consultar: Consultar
  onCambio: (pagina: number) => void
}

function Pagina({ pagina, consultar, onCambio }: PaginaProps) {
  const { datos, error, recargar } = useDatos((signal) => consultar(pagina, signal))

  if (error) {
    return (
      <>
        <p className="acceso-error" role="alert">{error}</p>
        <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
      </>
    )
  }
  if (!datos) {
    return <p role="status">Cargando comentarios…</p>
  }
  const { resumen, comentarios, totalPaginas } = datos
  return (
    <>
      <p><strong>{enPromedio(resumen)}</strong></p>
      {comentarios.length === 0 && <p>Todavía no hay comentarios.</p>}
      <ul className="comentarios-lista">
        {comentarios.map((c, posicion) => (
          <li key={posicion}>
            <p><Estrellas puntaje={c.puntaje} /> <span className="ficha-suave">{enDia(c.fecha)}</span></p>
            <p className="comentario-texto">{c.comentario}</p>
          </li>
        ))}
      </ul>
      {totalPaginas > 1 && (
        <nav className="comentarios-paginas" aria-label="Páginas de comentarios">
          <button type="button" className="secundario" disabled={pagina <= 1} onClick={() => onCambio(pagina - 1)}>
            Anterior
          </button>
          <span>Página {pagina} de {totalPaginas}</span>
          <button type="button" className="secundario" disabled={pagina >= totalPaginas}
            onClick={() => onCambio(pagina + 1)}>
            Siguiente
          </button>
        </nav>
      )}
    </>
  )
}

export default Comentarios
