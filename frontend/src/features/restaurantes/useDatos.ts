import { useEffect, useState } from 'react'
import { mensajeDeError } from '../../api/http.ts'
import { useSesion } from '../acceso/sesionContext.ts'

/** Consulta al abrir la pantalla y cada vez que se llama a recargar, sin ocultar lo ya mostrado. */
export function useDatos<T>(consultar: (signal: AbortSignal) => Promise<T>) {
  const { terminarSiSinSesion } = useSesion()
  const [datos, setDatos] = useState<T | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [version, setVersion] = useState(0)

  useEffect(() => {
    const controlador = new AbortController()
    consultar(controlador.signal)
      .then((recibidos) => {
        setDatos(recibidos)
        setError(null)
      })
      .catch((causa: unknown) => {
        if (!controlador.signal.aborted && !terminarSiSinSesion(causa)) {
          setError(mensajeDeError(causa))
        }
      })
    return () => controlador.abort()
    // Las funciones cambian en cada render: solo importa la versión
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [version])

  return { datos, error, recargar: () => setVersion((actual) => actual + 1) }
}
