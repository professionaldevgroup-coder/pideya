import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { ErrorApi, mensajeDeError } from '../../api/http.ts'
import logo from '../../assets/icons/logo.png'
import { registrar } from './accesoApi.ts'
import CampoTexto from './CampoTexto.tsx'

function RegistroPage() {
  const navigate = useNavigate()
  const [nombre, setNombre] = useState('')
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
      await registrar({ nombre, correo, contrasena })
      await navigate('/ingresar', { state: { registrado: true } })
    } catch (causa) {
      setErrores(causa instanceof ErrorApi ? causa.errores : {})
      setMensaje(mensajeDeError(causa))
      setEnviando(false)
    }
  }

  return (
    <main className="acceso">
      <img src={logo} alt="" width={96} height={96} />
      <h1>Crea tu cuenta</h1>
      <form noValidate onSubmit={enviar}>
        {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
        <CampoTexto etiqueta="Nombre" tipo="text" autoComplete="name"
          valor={nombre} error={errores.nombre} onCambio={setNombre} />
        <CampoTexto etiqueta="Correo" tipo="email" autoComplete="email"
          valor={correo} error={errores.correo} onCambio={setCorreo} />
        <CampoTexto etiqueta="Contraseña" tipo="password" autoComplete="new-password"
          valor={contrasena} error={errores.contrasena} onCambio={setContrasena} />
        <button type="submit" disabled={enviando}>Crear cuenta</button>
      </form>
      <p>¿Ya tienes cuenta? <Link to="/ingresar">Inicia sesión</Link></p>
    </main>
  )
}

export default RegistroPage
