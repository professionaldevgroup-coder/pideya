import { useState } from 'react'
import { Link } from 'react-router'
import { ErrorApi } from '../../api/http.ts'
import { useCliente } from '../../compartido/clienteContext.ts'
import { useEnvio } from '../acceso/useEnvio.ts'
import CampoNota from './CampoNota.tsx'
import { agregarProducto } from './carritoApi.ts'
import './carrito.css'

interface AgregarProductoProps {
  productoId: number
  direccionId: number
}

function AgregarProducto({ productoId, direccionId }: AgregarProductoProps) {
  const { errores, mensaje, exito, enviando, enviar } = useEnvio()
  const { carrito } = useCliente()
  // Nulo mientras el campo de la nota está cerrado
  const [nota, setNota] = useState<string | null>(null)

  async function agregar() {
    const datos = { productoId, cantidad: 1, nota: nota ?? '', direccionId, vaciar: false }
    try {
      await agregarProducto(datos)
    } catch (causa) {
      // El carrito tiene productos de otro restaurante: se vacía solo si el cliente confirma
      if (!(causa instanceof ErrorApi && causa.errores.restaurante)) {
        throw causa
      }
      if (!window.confirm(`${causa.message} ¿Vaciar y agregar?`)) {
        return ''
      }
      await agregarProducto({ ...datos, vaciar: true })
    }
    setNota(null)
    await carrito.recargar()
    return 'Agregado al carrito.'
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, agregar)}>
      <button type="submit" className="producto-agregar" aria-label="Agregar" disabled={enviando}>
        <span className="producto-agregar-texto">Agregar</span>
        <span className="producto-agregar-mas" aria-hidden>+</span>
      </button>
      {nota === null ? (
        <button type="button" className="enlace" onClick={() => setNota('')}>Agregar nota</button>
      ) : (
        <>
          <CampoNota valor={nota} error={errores.nota} disabled={enviando} onCambio={setNota} />
          <button type="button" className="enlace" disabled={enviando} onClick={() => setNota(null)}>
            Quitar nota
          </button>
        </>
      )}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      {exito && <p role="status">{exito} <Link to="/cliente/carrito">Ver mi carrito</Link></p>}
    </form>
  )
}

export default AgregarProducto
