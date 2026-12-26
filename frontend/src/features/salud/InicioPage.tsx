import { CircleCheck, CircleX, LoaderCircle } from 'lucide-react'
import { useEffect, useState } from 'react'
import logo from '../../assets/icons/logo.png'
import { consultarSalud } from './saludApi.ts'
import './InicioPage.css'

type EstadoConsulta = 'cargando' | 'conectada' | 'error'

function InicioPage() {
  const [estado, setEstado] = useState<EstadoConsulta>('cargando')

  useEffect(() => {
    const controlador = new AbortController()
    consultarSalud(controlador.signal)
      .then((salud) => setEstado(salud.baseDeDatosConectada ? 'conectada' : 'error'))
      .catch(() => {
        if (!controlador.signal.aborted) {
          setEstado('error')
        }
      })
    return () => controlador.abort()
  }, [])

  return (
    <main className="inicio">
      <img src={logo} alt="" width={160} height={160} />
      <h1>PideYa</h1>
      <p className="inicio-estado" role="status">
        {estado === 'cargando' && (
          <>
            <LoaderCircle aria-hidden /> Consultando el estado del sistema…
          </>
        )}
        {estado === 'conectada' && (
          <>
            <CircleCheck aria-hidden /> Base de datos conectada
          </>
        )}
        {estado === 'error' && (
          <>
            <CircleX aria-hidden /> El sistema no está disponible. Intenta más tarde.
          </>
        )}
      </p>
    </main>
  )
}

export default InicioPage
