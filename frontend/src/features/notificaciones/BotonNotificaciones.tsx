import { Bell } from 'lucide-react'
import { Link } from 'react-router'
import { useNotificaciones } from './notificacionesContext.ts'
import './notificaciones.css'

function BotonNotificaciones({ ruta }: { ruta: string }) {
  const noLeidas = useNotificaciones().noLeidas ?? 0
  return (
    <Link className="cabecera-notificaciones" to={ruta}
      aria-label={noLeidas > 0 ? `Notificaciones, ${noLeidas} sin leer` : 'Notificaciones'}>
      <Bell aria-hidden />
      {noLeidas > 0 && <span aria-hidden>{noLeidas > 99 ? '99+' : noLeidas}</span>}
    </Link>
  )
}

export default BotonNotificaciones
