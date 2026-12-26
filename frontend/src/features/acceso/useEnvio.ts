import { useState } from 'react'
import { ErrorApi, mensajeDeError } from '../../api/http.ts'
import { useSesion } from './sesionContext.ts'

/** Estado de una acción contra la API: errores por campo, mensaje general y éxito. */
export function useEnvio() {
  const { terminarSiSinSesion } = useSesion()
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [mensaje, setMensaje] = useState<string | null>(null)
  const [exito, setExito] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  async function ejecutar(accion: () => Promise<string>) {
    setEnviando(true)
    setErrores({})
    setMensaje(null)
    setExito(null)
    try {
      setExito(await accion())
    } catch (causa) {
      if (terminarSiSinSesion(causa)) {
        return
      }
      setErrores(causa instanceof ErrorApi ? causa.errores : {})
      setMensaje(mensajeDeError(causa))
    }
    setEnviando(false)
  }

  function enviar(evento: { preventDefault: () => void }, accion: () => Promise<string>) {
    evento.preventDefault()
    return ejecutar(accion)
  }

  return { errores, mensaje, exito, enviando, ejecutar, enviar }
}
