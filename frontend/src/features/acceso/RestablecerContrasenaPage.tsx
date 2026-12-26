import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { ErrorApi, mensajeDeError } from '../../api/http.ts'
import { restablecerContrasena } from './accesoApi.ts'
import CampoTexto from './CampoTexto.tsx'
import { useSesion } from './sesionContext.ts'

function RestablecerContrasenaPage() {
  const { olvidar } = useSesion()
  const navigate = useNavigate()
  const [parametros] = useSearchParams()
  const [contrasena, setContrasena] = useState('')
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [mensaje, setMensaje] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento: SubmitEvent) {
    evento.preventDefault()
    setEnviando(true)
    setErrores({})
    setMensaje(null)
    try {
      await restablecerContrasena({ token: parametros.get('token') ?? '', contrasena })
      olvidar()
      await navigate('/ingresar', { state: { contrasenaCambiada: true } })
    } catch (causa) {
      const detalle = causa instanceof ErrorApi ? causa.errores : {}
      setErrores(detalle)
      // Con errores de campo, el motivo del enlace es más útil que el mensaje general
      setMensaje(detalle.token ?? mensajeDeError(causa))
      setEnviando(false)
    }
  }

  return (
    <main className="acceso">
      <h1>Crea una contraseña nueva</h1>
      <form noValidate onSubmit={enviar}>
        {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
        <CampoTexto etiqueta="Contraseña nueva" tipo="password" autoComplete="new-password"
          valor={contrasena} error={errores.contrasena} onCambio={setContrasena} />
        <button type="submit" disabled={enviando}>Guardar contraseña</button>
      </form>
      <p><Link to="/recuperar-contrasena">Solicitar otro enlace</Link></p>
    </main>
  )
}

export default RestablecerContrasenaPage
