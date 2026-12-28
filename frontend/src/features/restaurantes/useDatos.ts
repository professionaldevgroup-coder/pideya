import { useEffect, useState } from 'react'
import { mensajeDeError } from '../../api/http.ts'
import { useSesion } from '../acceso/sesionContext.ts'

interface Actualizacion<T> {
  /** Milisegundos entre una respuesta, o un error, y la consulta siguiente. */
  cada: number
  /** Con la pestaña oculta no consulta, y al volver consulta de inmediato. */
  pausarSiOculta?: boolean
  /** Con estos datos ya no hace falta volver a consultar. */
  terminado?: (datos: T) => boolean
}

/**
 * Consulta al abrir la pantalla y cada vez que se llama a recargar, sin ocultar lo ya mostrado.
 * Con una actualización, además repite la consulta sola.
 */
export function useDatos<T>(consultar: (signal: AbortSignal) => Promise<T>, actualizacion?: Actualizacion<T>) {
  const { terminarSiSinSesion } = useSesion()
  const [datos, setDatos] = useState<T | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [version, setVersion] = useState(0)

  useEffect(() => {
    const controlador = new AbortController()
    let espera: number | undefined
    let terminado = actualizacion === undefined

    function recargarSola() {
      setVersion((actual) => actual + 1)
    }
    function enPausa() {
      return actualizacion?.pausarSiOculta === true && document.hidden
    }
    function programar() {
      if (!terminado && !enPausa()) {
        espera = window.setTimeout(recargarSola, actualizacion?.cada)
      }
    }
    function alCambiarVisibilidad() {
      window.clearTimeout(espera)
      if (!terminado && !enPausa()) {
        recargarSola()
      }
    }

    consultar(controlador.signal)
      .then((recibidos) => {
        setDatos(recibidos)
        setError(null)
        terminado ||= actualizacion?.terminado?.(recibidos) === true
        programar()
      })
      .catch((causa: unknown) => {
        if (!controlador.signal.aborted && !terminarSiSinSesion(causa)) {
          setError(mensajeDeError(causa))
          programar()
        }
      })
    if (actualizacion?.pausarSiOculta) {
      document.addEventListener('visibilitychange', alCambiarVisibilidad)
    }
    return () => {
      controlador.abort()
      window.clearTimeout(espera)
      document.removeEventListener('visibilitychange', alCambiarVisibilidad)
    }
    // Las funciones cambian en cada render: solo importa la versión
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [version])

  return { datos, error, recargar: () => setVersion((actual) => actual + 1) }
}
