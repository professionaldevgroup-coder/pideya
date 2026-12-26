import { useState } from 'react'
import { mensajeDeError } from '../../api/http.ts'
import { useSesion } from './sesionContext.ts'

interface PaginaRolProps {
  titulo: string
  descripcion: string
  imagen: string
}

function PaginaRol({ titulo, descripcion, imagen }: PaginaRolProps) {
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
        <button type="button" onClick={salir}>Cerrar sesión</button>
      </header>
      <main className="acceso">
        {error && <p className="acceso-error" role="alert">{error}</p>}
        <img src={imagen} alt="" width={96} height={96} />
        <h1>{titulo}</h1>
        <p>{descripcion}</p>
      </main>
    </>
  )
}

export default PaginaRol
