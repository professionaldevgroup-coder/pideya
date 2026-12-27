import { useState } from 'react'
import { Link } from 'react-router'
import CampoTexto from '../acceso/CampoTexto.tsx'
import Encabezado from '../acceso/Encabezado.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { aNumero, enPesos } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import {
  aceptarPrecio, cambiarLinea, consultarCarrito, quitarLinea, vaciarCarrito,
  type CarritoResponse, type EstadoLinea, type LineaCarritoResponse,
} from './carritoApi.ts'
import './carrito.css'

const AVISO_ESTADO: Record<EstadoLinea, string | null> = {
  DISPONIBLE: null,
  AGOTADO: 'Agotado: no suma al subtotal.',
  ELIMINADO: 'Eliminado del menú: no suma al subtotal.',
  NO_DISPONIBLE: 'El restaurante no está recibiendo pedidos: no suma al subtotal.',
}

function CarritoPage() {
  const { datos: carrito, error, recargar } = useDatos(consultarCarrito)

  return (
    <>
      <Encabezado />
      <main className="acceso restaurantes">
        <h1>Mi carrito</h1>
        {error && (
          <>
            <p className="acceso-error" role="alert">{error}</p>
            <button type="button" onClick={recargar}>Reintentar</button>
          </>
        )}
        {!error && !carrito && <p role="status">Cargando…</p>}
        {carrito && carrito.lineas.length === 0 && (
          <>
            <p>Tu carrito está vacío.</p>
            <Link to="/cliente">Ver restaurantes</Link>
          </>
        )}
        {carrito && carrito.lineas.length > 0 && <Contenido carrito={carrito} onCambio={recargar} />}
      </main>
    </>
  )
}

function Contenido({ carrito, onCambio }: { carrito: CarritoResponse; onCambio: () => void }) {
  const { mensaje, enviando, ejecutar } = useEnvio()

  function vaciar() {
    if (window.confirm('¿Vaciar el carrito?')) {
      void ejecutar(async () => {
        await vaciarCarrito()
        onCambio()
        return ''
      })
    }
  }

  return (
    <>
      <h2>
        <Link to={`/cliente/restaurantes/${carrito.restauranteId}`}>{carrito.restauranteNombre}</Link>
      </h2>
      {!carrito.abierto && <p className="acceso-aviso">Este restaurante está cerrado en este momento.</p>}
      <ul className="restaurantes-lista">
        {carrito.lineas.map((linea) => (
          // Al cambiar lo guardado, los campos vuelven a partir de ello
          <Linea key={`${linea.id}-${linea.cantidad}-${linea.nota}`} linea={linea} onCambio={onCambio} />
        ))}
      </ul>
      <p><strong>Subtotal: {enPesos(carrito.subtotal)}</strong></p>
      {carrito.pedidoMinimo !== null && <p>Pedido mínimo: {enPesos(carrito.pedidoMinimo)}</p>}
      {carrito.cumpleMinimo && <p className="restaurantes-abierto">Ya cumples el pedido mínimo.</p>}
      {carrito.faltante > 0 && (
        <p className="acceso-aviso">Te faltan {enPesos(carrito.faltante)} para el pedido mínimo.</p>
      )}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <button type="button" disabled={enviando} onClick={vaciar}>Vaciar carrito</button>
    </>
  )
}

function Linea({ linea, onCambio }: { linea: LineaCarritoResponse; onCambio: () => void }) {
  const { errores, mensaje, enviando, enviar, ejecutar } = useEnvio()
  const [cantidad, setCantidad] = useState(String(linea.cantidad))
  const [nota, setNota] = useState(linea.nota)
  const disponible = linea.estado === 'DISPONIBLE'
  const aviso = AVISO_ESTADO[linea.estado]

  function accion(llamada: () => Promise<void>) {
    return async () => {
      try {
        await llamada()
      } finally {
        // También tras un rechazo: el menú pudo haber cambiado
        onCambio()
      }
      return ''
    }
  }

  return (
    <li>
      <p><strong>{linea.nombre}</strong> · {enPesos(linea.precio)}</p>
      {aviso && <p><strong className="restaurantes-cerrado">{aviso}</strong></p>}
      {linea.precioAnterior !== null && (
        <div className="acceso-aviso">
          <p>El precio cambió de {enPesos(linea.precioAnterior)} a {enPesos(linea.precio)}.</p>
          <button type="button" disabled={enviando}
            onClick={() => void ejecutar(accion(() => aceptarPrecio(linea.id, linea.precio)))}>
            Entendido
          </button>
        </div>
      )}
      <p>{linea.cantidad} × {enPesos(linea.precio)} = {enPesos(linea.valor)}</p>
      {!disponible && linea.nota && <p>Nota: {linea.nota}</p>}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      {disponible && (
        <form noValidate
          onSubmit={(evento) => enviar(evento, accion(() => cambiarLinea(linea.id, aNumero(cantidad), nota)))}>
          <CampoTexto etiqueta="Cantidad" tipo="number" autoComplete="off"
            valor={cantidad} error={errores.cantidad} onCambio={setCantidad} />
          <CampoTexto etiqueta="Nota (opcional)" tipo="text" autoComplete="off"
            valor={nota} error={errores.nota} onCambio={setNota} />
          <button type="submit" disabled={enviando}>Guardar cambios</button>
        </form>
      )}
      <button type="button" disabled={enviando}
        onClick={() => void ejecutar(accion(() => quitarLinea(linea.id)))}>
        Quitar
      </button>
    </li>
  )
}

export default CarritoPage
