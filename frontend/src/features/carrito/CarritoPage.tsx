import { useState } from 'react'
import { Link, useLocation } from 'react-router'
import { esObjeto } from '../../api/http.ts'
import { useCliente } from '../../compartido/clienteContext.ts'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { leerRepeticion, type RepeticionResponse } from '../pedidos/historialApi.ts'
import { aNumero, enPesos } from '../restaurantes/formatos.ts'
import AvisosLinea from './AvisosLinea.tsx'
import CampoNota from './CampoNota.tsx'
import {
  aceptarPrecio, cambiarLinea, quitarLinea, type CarritoResponse, type LineaCarritoResponse,
} from './carritoApi.ts'
import ResumenCarrito from './ResumenCarrito.tsx'
import { useCambioLinea } from './useCambioLinea.ts'
import './carrito.css'

function CarritoPage() {
  const { datos: carrito, error, recargar } = useCliente().carrito
  const [desaparecida, setDesaparecida] = useState<string | null>(null)

  return (
    <main className="pagina carrito-pagina">
      <h1>Mi carrito</h1>
      <AvisoRepeticion />
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={() => void recargar()}>Reintentar</button>
        </>
      )}
      {!error && !carrito && <p role="status">Cargando…</p>}
      {desaparecida && <p className="acceso-error" role="alert">{desaparecida}</p>}
      {carrito && carrito.lineas.length === 0 && (
        <>
          <p>Tu carrito está vacío.</p>
          <Link to="/cliente">Ver restaurantes</Link>
        </>
      )}
      {carrito && carrito.lineas.length > 0 && <Contenido carrito={carrito} onDesaparecida={setDesaparecida} />}
    </main>
  )
}

/** Lo que faltó o cambió al repetir un pedido. */
function AvisoRepeticion() {
  const repeticion = leerAviso(useLocation().state)
  if (!repeticion || (repeticion.noAgregados.length === 0 && repeticion.cambiosPrecio.length === 0)) {
    return null
  }
  return (
    <div className="acceso-aviso" role="alert">
      {repeticion.noAgregados.length > 0 && (
        <p>No se agregaron porque no están disponibles: {repeticion.noAgregados.join(', ')}.</p>
      )}
      {repeticion.cambiosPrecio.map((cambio) => (
        <p key={`${cambio.nombre}-${cambio.precioAnterior}`}>
          {cambio.nombre} cambió de precio: antes {enPesos(cambio.precioAnterior)}, ahora {enPesos(cambio.precioActual)}.
        </p>
      ))}
    </div>
  )
}

function leerAviso(estado: unknown): RepeticionResponse | null {
  return esObjeto(estado) && esObjeto(estado.repeticion) ? leerRepeticion(estado.repeticion) : null
}

function Contenido({ carrito, onDesaparecida }: {
  carrito: CarritoResponse
  onDesaparecida: (mensaje: string) => void
}) {
  return (
    <>
      <h2>
        <Link to={`/cliente/restaurantes/${carrito.restauranteId}`}>{carrito.restauranteNombre}</Link>
      </h2>
      {!carrito.abierto && <p className="acceso-aviso">Este restaurante está cerrado en este momento.</p>}
      <div className="carrito-columnas">
        <ul className="restaurantes-lista">
          {carrito.lineas.map((linea) => (
            // Al cambiar lo guardado, los campos vuelven a partir de ello
            <Linea key={`${linea.id}-${linea.cantidad}-${linea.nota}`} linea={linea}
              onDesaparecida={onDesaparecida} />
          ))}
        </ul>
        <ResumenCarrito carrito={carrito} />
      </div>
    </>
  )
}

function Linea({ linea, onDesaparecida }: {
  linea: LineaCarritoResponse
  onDesaparecida: (mensaje: string) => void
}) {
  const { errores, mensaje, enviando, cambiar } = useCambioLinea(onDesaparecida)
  const [cantidad, setCantidad] = useState(String(linea.cantidad))
  const [nota, setNota] = useState(linea.nota)
  const disponible = linea.estado === 'DISPONIBLE'

  function descartar() {
    setCantidad(String(linea.cantidad))
    setNota(linea.nota)
  }

  return (
    <li>
      <p><strong>{linea.nombre}</strong> · {enPesos(linea.precio)}</p>
      <AvisosLinea linea={linea} enviando={enviando}
        onAceptarPrecio={() => void cambiar(() => aceptarPrecio(linea.id, linea.precio))} />
      <p>{linea.cantidad} × {enPesos(linea.precio)} = {enPesos(linea.valor)}</p>
      {!disponible && linea.nota && <p>Nota: {linea.nota}</p>}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      {disponible && (
        <form noValidate onSubmit={(evento) => {
          evento.preventDefault()
          void cambiar(() => cambiarLinea(linea.id, aNumero(cantidad), nota), descartar)
        }}>
          <fieldset disabled={enviando}>
            <CampoTexto etiqueta="Cantidad" tipo="number" autoComplete="off"
              valor={cantidad} error={errores.cantidad} onCambio={setCantidad} />
            <CampoNota valor={nota} error={errores.nota} onCambio={setNota} />
            {nota && <button type="button" className="enlace" onClick={() => setNota('')}>Quitar nota</button>}
            <button type="submit">Guardar cambios</button>
          </fieldset>
        </form>
      )}
      <button type="button" className="secundario" disabled={enviando}
        onClick={() => void cambiar(() => quitarLinea(linea.id))}>
        Quitar
      </button>
    </li>
  )
}

export default CarritoPage
