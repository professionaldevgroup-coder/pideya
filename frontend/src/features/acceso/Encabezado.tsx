import { Menu, X } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { mensajeDeError } from '../../api/http.ts'
import { RUTA_POR_ROL } from './rutasPorRol.ts'
import { useSesion } from './sesionContext.ts'

function Encabezado() {
  const { usuario, cerrar } = useSesion()
  const [error, setError] = useState<string | null>(null)
  const [abierto, setAbierto] = useState(false)
  const menu = useRef<HTMLDivElement>(null)
  const boton = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    if (!abierto) {
      return
    }
    function alTocarFuera(evento: PointerEvent) {
      if (evento.target instanceof Node && !menu.current?.contains(evento.target)) {
        setAbierto(false)
      }
    }
    function alPulsarTecla(evento: KeyboardEvent) {
      if (evento.key === 'Escape') {
        setAbierto(false)
        boton.current?.focus()
      }
    }
    document.addEventListener('pointerdown', alTocarFuera)
    document.addEventListener('keydown', alPulsarTecla)
    return () => {
      document.removeEventListener('pointerdown', alTocarFuera)
      document.removeEventListener('keydown', alPulsarTecla)
    }
  }, [abierto])

  async function salir() {
    setError(null)
    try {
      await cerrar()
    } catch (causa) {
      setError(mensajeDeError(causa))
    }
  }

  return (
    <>
      <header className="acceso-encabezado">
        <span>Hola, {usuario?.nombre}</span>
        <div ref={menu} className="acceso-menu">
          <button ref={boton} type="button" className="acceso-menu-boton" aria-expanded={abierto}
            aria-label={abierto ? 'Cerrar menú' : 'Abrir menú'} onClick={() => setAbierto(!abierto)}>
            {abierto ? <X aria-hidden /> : <Menu aria-hidden />}
          </button>
          {abierto && (
            <nav onClick={() => setAbierto(false)}>
              {usuario && <Link to={RUTA_POR_ROL[usuario.rol]}>Inicio</Link>}
              {usuario?.rol === 'CLIENTE' && <Link to="/cliente/carrito">Mi carrito</Link>}
              {usuario?.rol === 'CLIENTE' && <Link to="/cliente/direcciones">Mis direcciones</Link>}
              {usuario?.rol === 'ADMINISTRADOR' && <Link to="/administracion/tarifas">Tarifas</Link>}
              <Link to="/perfil">Mi perfil</Link>
              <button type="button" onClick={salir}>Cerrar sesión</button>
            </nav>
          )}
        </div>
      </header>
      {error && <p className="acceso-error" role="alert">{error}</p>}
    </>
  )
}

export default Encabezado
