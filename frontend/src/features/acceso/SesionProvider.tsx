import { useEffect, useState, type ReactNode } from 'react'
import { ErrorApi, mensajeDeError } from '../../api/http.ts'
import {
  cerrarSesion,
  consultarSesion,
  iniciarSesion,
  type InicioSesionRequest,
  type UsuarioResponse,
} from './accesoApi.ts'
import { SesionContext } from './sesionContext.ts'

function SesionProvider({ children }: { children: ReactNode }) {
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [usuario, setUsuario] = useState<UsuarioResponse | null>(null)
  const [expirada, setExpirada] = useState(false)

  useEffect(() => {
    const controlador = new AbortController()
    consultarSesion(controlador.signal)
      .then((actual) => {
        setUsuario(actual)
        setCargando(false)
      })
      .catch((causa: unknown) => {
        if (controlador.signal.aborted) {
          return
        }
        if (causa instanceof ErrorApi && causa.estado === 401) {
          setExpirada(causa.sesionExpirada)
        } else {
          setError(mensajeDeError(causa))
        }
        setCargando(false)
      })
    return () => controlador.abort()
  }, [])

  useEffect(() => {
    // Al volver atrás, el navegador puede restaurar la página tal como estaba, aunque la sesión ya no exista
    function recargarSiFueRestaurada(evento: PageTransitionEvent) {
      if (evento.persisted) {
        window.location.reload()
      }
    }
    window.addEventListener('pageshow', recargarSiFueRestaurada)
    return () => window.removeEventListener('pageshow', recargarSiFueRestaurada)
  }, [])

  async function iniciar(inicio: InicioSesionRequest) {
    setUsuario(await iniciarSesion(inicio))
    setExpirada(false)
  }

  function olvidar() {
    setExpirada(false)
    setUsuario(null)
  }

  function terminarSiSinSesion(causa: unknown): boolean {
    if (!(causa instanceof ErrorApi) || causa.estado !== 401) {
      return false
    }
    setExpirada(causa.sesionExpirada)
    setUsuario(null)
    return true
  }

  async function cerrar() {
    try {
      await cerrarSesion()
      olvidar()
    } catch (causa) {
      if (!terminarSiSinSesion(causa)) {
        throw causa
      }
    }
  }

  if (cargando) {
    return <p className="acceso-aviso" role="status">Cargando…</p>
  }
  if (error) {
    return <p className="acceso-aviso" role="alert">{error}</p>
  }
  const sesion = { usuario, expirada, iniciar, cerrar, actualizar: setUsuario, olvidar, terminarSiSinSesion }
  return <SesionContext value={sesion}>{children}</SesionContext>
}

export default SesionProvider
