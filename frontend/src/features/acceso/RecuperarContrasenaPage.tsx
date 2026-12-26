import { useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { ErrorApi, mensajeDeError } from '../../api/http.ts'
import { solicitarRecuperacion } from './accesoApi.ts'
import CampoTexto from './CampoTexto.tsx'

function RecuperarContrasenaPage() {
  const [correo, setCorreo] = useState('')
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [mensaje, setMensaje] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)
  const [enviado, setEnviado] = useState(false)

  async function enviar(evento: SubmitEvent) {
    evento.preventDefault()
    setEnviando(true)
    setErrores({})
    setMensaje(null)
    setEnviado(false)
    try {
      await solicitarRecuperacion(correo)
      setEnviado(true)
    } catch (causa) {
      setErrores(causa instanceof ErrorApi ? causa.errores : {})
      setMensaje(mensajeDeError(causa))
    }
    setEnviando(false)
  }

  return (
    <main className="acceso">
      <h1>Recupera tu contraseña</h1>
      {enviado && (
        <p className="acceso-aviso" role="status">
          Si el correo está registrado, recibirás un enlace para crear una nueva contraseña.
        </p>
      )}
      <form noValidate onSubmit={enviar}>
        {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
        <CampoTexto etiqueta="Correo" tipo="email" autoComplete="email"
          valor={correo} error={errores.correo} onCambio={setCorreo} />
        <button type="submit" disabled={enviando}>Enviar enlace</button>
      </form>
      <p><Link to="/ingresar">Volver al inicio de sesión</Link></p>
    </main>
  )
}

export default RecuperarContrasenaPage
