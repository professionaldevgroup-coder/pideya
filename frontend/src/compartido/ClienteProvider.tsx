import { useEffect, useRef, useState, type ReactNode } from 'react'
import { useLocation } from 'react-router'
import { mensajeDeError } from '../api/http.ts'
import { useSesion } from '../features/acceso/sesionContext.ts'
import { consultarCarrito, type CarritoResponse } from '../features/carrito/carritoApi.ts'
import { listarDirecciones } from '../features/direcciones/direccionesApi.ts'
import { useDatos } from '../features/restaurantes/useDatos.ts'
import { ClienteContext } from './clienteContext.ts'

/** Datos del cliente que comparten la cabecera y las pantallas. Se descartan al cerrar sesión. */
function ClienteProvider({ children }: { children: ReactNode }) {
  const { terminarSiSinSesion } = useSesion()
  const { pathname } = useLocation()
  const direcciones = useDatos(listarDirecciones)
  const [carrito, setCarrito] = useState<CarritoResponse | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [busqueda, setBusqueda] = useState('')
  const ultima = useRef<Promise<CarritoResponse> | null>(null)

  /** Si mientras tanto salió otra consulta, se espera esa: una respuesta vieja no pisa una nueva. */
  async function aplicar(consulta: Promise<CarritoResponse>): Promise<void> {
    try {
      const recibido = await consulta
      if (ultima.current && ultima.current !== consulta) {
        return aplicar(ultima.current)
      }
      setCarrito(recibido)
      setError(null)
    } catch (causa) {
      if (ultima.current && ultima.current !== consulta) {
        return aplicar(ultima.current)
      }
      if (!terminarSiSinSesion(causa)) {
        setError(mensajeDeError(causa))
      }
    }
  }

  function recargarCarrito() {
    const consulta = consultarCarrito()
    ultima.current = consulta
    return aplicar(consulta)
  }

  // Al cambiar de pantalla se ve lo que haya cambiado el menú o las direcciones
  useEffect(() => {
    void recargarCarrito()
    direcciones.recargar()
    // Las funciones cambian en cada render: solo importa la ruta
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pathname])

  return (
    <ClienteContext value={{
      direcciones,
      carrito: { datos: carrito, error, recargar: recargarCarrito },
      busqueda,
      setBusqueda,
    }}>
      {children}
    </ClienteContext>
  )
}

export default ClienteProvider
