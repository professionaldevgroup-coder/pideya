import { useState, type SubmitEvent } from 'react'
import { Link, useLocation } from 'react-router'
import { ErrorApi, esObjeto, mensajeDeError } from '../../api/http.ts'
import logo from '../../assets/icons/logo.png'
import CampoTexto from './CampoTexto.tsx'
import { useSesion } from './sesionContext.ts'

function InicioSesionPage() {
  const { expirada, iniciar } = useSesion()
  const estadoNavegacion: unknown = useLocation().state
  const registrado = esObjeto(estadoNavegacion) && estadoNavegacion.registrado === true
  const contrasenaCambiada = esObjeto(estadoNavegacion) && estadoNavegacion.contrasenaCambiada === true
  const [correo, setCorreo] = useState('')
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
      await iniciar({ correo, contrasena })
    } catch (causa) {
      setErrores(causa instanceof ErrorApi ? causa.errores : {})
      setMensaje(mensajeDeError(causa))
      setEnviando(false)
    }
  }

  return (
    <main className="acceso">
      <img src={logo} alt="" width={96} height={96} />
      <h1>Inicia sesión</h1>
      {registrado && (
        <p className="acceso-aviso" role="status">Tu cuenta fue creada. Ya puedes iniciar sesión.</p>
      )}
      {contrasenaCambiada && (
        <p className="acceso-aviso" role="status">Tu contraseña fue cambiada. Ya puedes iniciar sesión.</p>
      )}
      {expirada && !registrado && !contrasenaCambiada && (
        <p className="acceso-aviso" role="status">Tu sesión expiró. Inicia sesión de nuevo.</p>
      )}
      <form noValidate onSubmit={enviar}>
        {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
        <CampoTexto etiqueta="Correo" tipo="email" autoComplete="email"
          valor={correo} error={errores.correo} onCambio={setCorreo} />
        <CampoTexto etiqueta="Contraseña" tipo="password" autoComplete="current-password"
          valor={contrasena} error={errores.contrasena} onCambio={setContrasena} />
        <button type="submit" disabled={enviando}>Ingresar</button>
      </form>
      <p><Link to="/recuperar-contrasena">¿Olvidaste tu contraseña?</Link></p>
      <p>¿No tienes cuenta? <Link to="/registro">Regístrate</Link></p>
    </main>
  )
}

export default InicioSesionPage
