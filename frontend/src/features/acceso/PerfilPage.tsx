import { useEffect, useState, type SubmitEvent } from 'react'
import { ErrorApi, mensajeDeError } from '../../api/http.ts'
import { cambiarContrasena, consultarPerfil, guardarPerfil, type Rol, type UsuarioResponse } from './accesoApi.ts'
import CampoTexto from './CampoTexto.tsx'
import Encabezado from './Encabezado.tsx'
import { useSesion } from './sesionContext.ts'

const NOMBRE_ROL: Record<Rol, string> = {
  CLIENTE: 'Cliente',
  RESTAURANTE: 'Restaurante',
  ADMINISTRADOR: 'Administrador',
}

function PerfilPage() {
  const { terminarSiSinSesion } = useSesion()
  const [perfil, setPerfil] = useState<UsuarioResponse | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const controlador = new AbortController()
    consultarPerfil(controlador.signal)
      .then(setPerfil)
      .catch((causa: unknown) => {
        if (!controlador.signal.aborted && !terminarSiSinSesion(causa)) {
          setError(mensajeDeError(causa))
        }
      })
    return () => controlador.abort()
    // Solo al abrir la pantalla: la función de la sesión cambia en cada render
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  return (
    <>
      <Encabezado />
      <main className="acceso">
        <h1>Mi perfil</h1>
        {error && <p className="acceso-error" role="alert">{error}</p>}
        {!error && !perfil && <p role="status">Cargando…</p>}
        {perfil && (
          <>
            <dl className="acceso-datos">
              <dt>Correo</dt>
              <dd>{perfil.correo}</dd>
              <dt>Rol</dt>
              <dd>{NOMBRE_ROL[perfil.rol]}</dd>
            </dl>
            <FormularioNombre nombreInicial={perfil.nombre} />
            <FormularioContrasena />
          </>
        )}
      </main>
    </>
  )
}

function useEnvio() {
  const { terminarSiSinSesion } = useSesion()
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [mensaje, setMensaje] = useState<string | null>(null)
  const [exito, setExito] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento: SubmitEvent, accion: () => Promise<string>) {
    evento.preventDefault()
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

  return { errores, mensaje, exito, enviando, enviar }
}

function FormularioNombre({ nombreInicial }: { nombreInicial: string }) {
  const { actualizar } = useSesion()
  const { errores, mensaje, exito, enviando, enviar } = useEnvio()
  const [nombre, setNombre] = useState(nombreInicial)

  async function guardar() {
    const guardado = await guardarPerfil(nombre)
    actualizar(guardado)
    setNombre(guardado.nombre)
    return 'Tus datos fueron guardados.'
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      {exito && <p className="acceso-aviso" role="status">{exito}</p>}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <CampoTexto etiqueta="Nombre" tipo="text" autoComplete="name"
        valor={nombre} error={errores.nombre} onCambio={setNombre} />
      <button type="submit" disabled={enviando}>Guardar datos</button>
    </form>
  )
}

function FormularioContrasena() {
  const { errores, mensaje, exito, enviando, enviar } = useEnvio()
  const [actual, setActual] = useState('')
  const [nueva, setNueva] = useState('')

  async function guardar() {
    await cambiarContrasena({ contrasenaActual: actual, contrasenaNueva: nueva })
    setActual('')
    setNueva('')
    return 'Tu contraseña fue cambiada.'
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      <h2>Cambiar contraseña</h2>
      {exito && <p className="acceso-aviso" role="status">{exito}</p>}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <CampoTexto etiqueta="Contraseña actual" tipo="password" autoComplete="current-password"
        valor={actual} error={errores.contrasenaActual} onCambio={setActual} />
      <CampoTexto etiqueta="Contraseña nueva" tipo="password" autoComplete="new-password"
        valor={nueva} error={errores.contrasenaNueva} onCambio={setNueva} />
      <button type="submit" disabled={enviando}>Cambiar contraseña</button>
    </form>
  )
}

export default PerfilPage
