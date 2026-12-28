import { Star } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { useEnvio } from '../acceso/useEnvio.ts'
import { enDia } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import { calificar, consultarCalificacion } from './calificacionesApi.ts'
import Estrellas from './Estrellas.tsx'
import './calificaciones.css'

const MAXIMO = 300

/** La calificación de un pedido entregado, o el formulario para hacerla. */
function Calificacion({ pedidoId }: { pedidoId: number }) {
  const { datos, error, recargar } = useDatos((signal) => consultarCalificacion(pedidoId, signal))
  const calificacion = datos?.[0]

  return (
    <section className="resumen-tarjeta">
      <h2>{calificacion ? 'Tu calificación' : 'Califica tu pedido'}</h2>
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
        </>
      )}
      {!error && !datos && <p role="status">Cargando…</p>}
      {datos && !calificacion && <Formulario pedidoId={pedidoId} onEnviada={recargar} />}
      {calificacion && (
        <>
          <p><Estrellas puntaje={calificacion.puntaje} /> {enDia(calificacion.fecha)}</p>
          {calificacion.comentario && <p className="comentario-texto">{calificacion.comentario}</p>}
        </>
      )}
    </section>
  )
}

function Formulario({ pedidoId, onEnviada }: { pedidoId: number; onEnviada: () => void }) {
  const [puntaje, setPuntaje] = useState<number | null>(null)
  const [comentario, setComentario] = useState('')
  const { errores, mensaje, enviando, enviar } = useEnvio()
  // La API cuenta sin los espacios de los extremos
  const largo = comentario.trim().length

  function guardar(evento: FormEvent) {
    void enviar(evento, async () => {
      await calificar(pedidoId, puntaje, comentario)
      onEnviada()
      return 'Gracias por calificar.'
    })
  }

  return (
    <form className="calificacion-formulario" onSubmit={guardar} noValidate>
      <fieldset className="calificacion-puntaje">
        <legend>Puntaje</legend>
        {[1, 2, 3, 4, 5].map((n) => (
          <label key={n}>
            <input type="radio" name="puntaje" value={n} checked={puntaje === n} onChange={() => setPuntaje(n)}
              aria-label={n === 1 ? '1 estrella' : `${n} estrellas`} />
            <Star aria-hidden className={puntaje !== null && n <= puntaje ? 'estrella llena' : 'estrella'} />
          </label>
        ))}
      </fieldset>
      {errores.puntaje && <p className="acceso-error" role="alert">{errores.puntaje}</p>}
      <label className="calificacion-comentario">
        Comentario (opcional). Lo verán otros clientes, sin tu nombre.
        <textarea rows={4} value={comentario} aria-invalid={errores.comentario !== undefined}
          onChange={(e) => setComentario(e.target.value)} />
      </label>
      <small className={largo > MAXIMO ? 'acceso-error' : 'nota-contador'}>{largo}/{MAXIMO}</small>
      {errores.comentario && <p className="acceso-error" role="alert">{errores.comentario}</p>}
      {mensaje && !errores.puntaje && !errores.comentario && <p className="acceso-error" role="alert">{mensaje}</p>}
      <button type="submit" disabled={enviando}>Enviar calificación</button>
    </form>
  )
}

export default Calificacion
