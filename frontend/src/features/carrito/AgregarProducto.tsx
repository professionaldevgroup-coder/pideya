import { useState } from 'react'
import { Link } from 'react-router'
import { ErrorApi } from '../../api/http.ts'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { agregarProducto } from './carritoApi.ts'

interface AgregarProductoProps {
  productoId: number
  direccionId: number
}

function AgregarProducto({ productoId, direccionId }: AgregarProductoProps) {
  const { errores, mensaje, exito, enviando, enviar } = useEnvio()
  const [nota, setNota] = useState('')

  async function agregar() {
    const datos = { productoId, cantidad: 1, nota, direccionId, vaciar: false }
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
    setNota('')
    return 'Agregado al carrito.'
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, agregar)}>
      <CampoTexto etiqueta="Nota (opcional)" tipo="text" autoComplete="off"
        valor={nota} error={errores.nota} onCambio={setNota} />
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      {exito && <p role="status">{exito} <Link to="/cliente/carrito">Ver mi carrito</Link></p>}
      <button type="submit" disabled={enviando}>Agregar</button>
    </form>
  )
}

export default AgregarProducto
