import { useState } from 'react'
import { Link } from 'react-router'
import { mensajeDeError } from '../../api/http.ts'
import { RUTA_POR_ROL } from './rutasPorRol.ts'
import { useSesion } from './sesionContext.ts'

function Encabezado() {
  const { usuario, cerrar } = useSesion()
  const [error, setError] = useState<string | null>(null)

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
        <nav>
          {usuario && <Link to={RUTA_POR_ROL[usuario.rol]}>Inicio</Link>}
          <Link to="/perfil">Mi perfil</Link>
          <button type="button" onClick={salir}>Cerrar sesión</button>
        </nav>
      </header>
      {error && <p className="acceso-error" role="alert">{error}</p>}
    </>
  )
}

export default Encabezado
