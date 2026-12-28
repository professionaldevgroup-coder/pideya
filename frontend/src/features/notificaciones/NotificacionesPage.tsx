import { useEffect, useRef } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { useEnvio } from '../acceso/useEnvio.ts'
import { useSesion } from '../acceso/sesionContext.ts'
import AvisoActualizacion from '../pedidos/AvisoActualizacion.tsx'
import { ESTADOS } from '../pedidos/estadosPedido.ts'
import { enFecha } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import {
  listarNotificaciones, marcarLeida, marcarTodasLeidas, type NotificacionResponse,
} from './notificacionesApi.ts'
import { useNotificaciones } from './notificacionesContext.ts'
import './notificaciones.css'
import '../pedidos/pedidos.css'

function NotificacionesPage() {
  const pedida = Number(useSearchParams()[0].get('pagina'))
  const pagina = Number.isSafeInteger(pedida) && pedida > 0 ? pedida : 1

  return (
    <main className="pagina">
      <h1>Notificaciones</h1>
      <Pagina key={pagina} pagina={pagina} />
    </main>
  )
}

function Pagina({ pagina }: { pagina: number }) {
  const { datos, error, recargar } = useDatos((signal) => listarNotificaciones(pagina, signal))
  const { noLeidas, recargar: recargarContador } = useNotificaciones()
  const { usuario } = useSesion()
  const navigate = useNavigate()
  const { mensaje, enviando, ejecutar } = useEnvio()

  // No consulta sola, para no alargar la sesión: se recarga cuando cambia el contador
  const contadas = useRef(noLeidas)
  useEffect(() => {
    if (contadas.current !== null && contadas.current !== noLeidas) {
      recargar()
    }
    contadas.current = noLeidas
    // recargar cambia en cada render: solo importa el contador
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [noLeidas])

  function abrir(notificacion: NotificacionResponse) {
    void ejecutar(async () => {
      if (!notificacion.leida) {
        await marcarLeida(notificacion.id)
        recargarContador()
      }
      const base = usuario?.rol === 'RESTAURANTE' ? '/restaurante' : '/cliente'
      await navigate(`${base}/pedidos/${notificacion.pedidoId}`)
      return ''
    })
  }

  function marcarTodas() {
    void ejecutar(async () => {
      await marcarTodasLeidas()
      recargar()
      recargarContador()
      return ''
    })
  }

  if (!datos) {
    return error
      ? <AvisoActualizacion error={error} hayDatos={false} onReintentar={recargar} />
      : <p role="status">Cargando…</p>
  }
  const { notificaciones, totalPaginas } = datos
  return (
    <>
      {error && <AvisoActualizacion error={error} hayDatos onReintentar={recargar} />}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      {totalPaginas === 0 && <p>No tienes notificaciones.</p>}
      {totalPaginas > 0 && notificaciones.length === 0 && (
        <>
          <p>Esta página no tiene notificaciones.</p>
          <Link to="?pagina=1">Ir a la primera página</Link>
        </>
      )}
      {((noLeidas ?? 0) > 0 || notificaciones.some(({ leida }) => !leida)) && (
        <button type="button" className="secundario" disabled={enviando} onClick={marcarTodas}>
          Marcar todas como leídas
        </button>
      )}
      <ul className="notificaciones-lista">
        {notificaciones.map((notificacion) => (
          <li key={notificacion.id}>
            <button type="button" disabled={enviando} onClick={() => abrir(notificacion)}
              className={notificacion.leida ? 'leida' : undefined}>
              <img src={ESTADOS[notificacion.estado].icono} alt="" width={40} height={40} />
              <span>
                <span className="notificaciones-mensaje">{notificacion.mensaje}</span>
                <span>{!notificacion.leida && 'Sin leer · '}{enFecha(notificacion.fecha)}</span>
              </span>
            </button>
          </li>
        ))}
      </ul>
      {totalPaginas > 1 && notificaciones.length > 0 && (
        <nav className="pedidos-paginas" aria-label="Páginas">
          {pagina > 1 && <Link to={`?pagina=${pagina - 1}`}>Anterior</Link>}
          <span>Página {pagina} de {totalPaginas}</span>
          {pagina < totalPaginas && <Link to={`?pagina=${pagina + 1}`}>Siguiente</Link>}
        </nav>
      )}
    </>
  )
}

export default NotificacionesPage
