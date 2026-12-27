import { useState } from 'react'
import { Link } from 'react-router'
import { useCliente } from '../../compartido/clienteContext.ts'
import { enPesos } from '../restaurantes/formatos.ts'
import AvisosLinea from './AvisosLinea.tsx'
import CampoNota from './CampoNota.tsx'
import { aceptarPrecio, cambiarLinea, quitarLinea, type LineaCarritoResponse } from './carritoApi.ts'
import ResumenCarrito from './ResumenCarrito.tsx'
import { useCambioLinea } from './useCambioLinea.ts'
import './carrito.css'

/** El carrito junto al menú del restaurante, en escritorio. */
function CarritoLateral({ restauranteId }: { restauranteId: number }) {
  const { carrito } = useCliente()
  const [desaparecida, setDesaparecida] = useState<string | null>(null)
  const { datos, error, recargar } = carrito

  return (
    <aside className="carrito-lateral" aria-label="Tu carrito">
      <h2>Tu carrito</h2>
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={() => void recargar()}>Reintentar</button>
        </>
      )}
      {!error && !datos && <p role="status">Cargando…</p>}
      {desaparecida && <p className="acceso-error" role="alert">{desaparecida}</p>}
      {datos && datos.lineas.length === 0 && <p>Tu carrito está vacío.</p>}
      {datos && datos.lineas.length > 0 && (
        <>
          <p className="carrito-restaurante">
            {datos.restauranteId === restauranteId ? datos.restauranteNombre : (
              <Link to={`/cliente/restaurantes/${datos.restauranteId}`}>{datos.restauranteNombre}</Link>
            )}
          </p>
          {datos.restauranteId !== restauranteId && !datos.abierto && (
            <p className="acceso-aviso">Este restaurante está cerrado en este momento.</p>
          )}
          <ul>
            {datos.lineas.map((linea) => (
              <Linea key={linea.id} linea={linea} onDesaparecida={setDesaparecida} />
            ))}
          </ul>
          <ResumenCarrito carrito={datos} />
        </>
      )}
    </aside>
  )
}

interface LineaProps {
  linea: LineaCarritoResponse
  onDesaparecida: (mensaje: string) => void
}

function Linea({ linea, onDesaparecida }: LineaProps) {
  const { mensaje, enviando, cambiar } = useCambioLinea(onDesaparecida)
  // Nulo mientras no se está editando
  const [nota, setNota] = useState<string | null>(null)
  const disponible = linea.estado === 'DISPONIBLE'

  function cantidad(nueva: number) {
    void cambiar(() => cambiarLinea(linea.id, nueva, linea.nota))
  }

  function guardarNota(nueva: string) {
    void cambiar(async () => {
      await cambiarLinea(linea.id, linea.cantidad, nueva)
      setNota(null)
    }, () => setNota(null))
  }

  return (
    <li>
      <p className="carrito-linea-titulo"><strong>{linea.nombre}</strong><strong>{enPesos(linea.valor)}</strong></p>
      {linea.nota && <p className="carrito-suave">Nota: {linea.nota}</p>}
      <AvisosLinea linea={linea} enviando={enviando}
        onAceptarPrecio={() => void cambiar(() => aceptarPrecio(linea.id, linea.precio))} />
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <div className="carrito-controles">
        {disponible ? (
          <div className="carrito-cantidad">
            <button type="button" aria-label={`Quitar una unidad de ${linea.nombre}`}
              disabled={enviando || linea.cantidad <= 1} onClick={() => cantidad(linea.cantidad - 1)}>-</button>
            <output>{linea.cantidad}</output>
            <button type="button" aria-label={`Agregar una unidad de ${linea.nombre}`}
              disabled={enviando || linea.cantidad >= 50} onClick={() => cantidad(linea.cantidad + 1)}>+</button>
          </div>
        ) : <span>{linea.cantidad} × {enPesos(linea.precio)}</span>}
        <button type="button" className="enlace" disabled={enviando}
          onClick={() => void cambiar(() => quitarLinea(linea.id))}>
          Eliminar
        </button>
      </div>
      {disponible && nota === null && (
        <button type="button" className="enlace" disabled={enviando} onClick={() => setNota(linea.nota)}>
          {linea.nota ? 'Editar nota' : 'Agregar nota'}
        </button>
      )}
      {disponible && nota !== null && (
        <form noValidate onSubmit={(evento) => {
          evento.preventDefault()
          guardarNota(nota)
        }}>
          <CampoNota valor={nota} disabled={enviando} onCambio={setNota} />
          <div className="carrito-controles">
            <button type="submit" disabled={enviando}>Guardar nota</button>
            {linea.nota && (
              <button type="button" className="enlace" disabled={enviando} onClick={() => guardarNota('')}>
                Quitar nota
              </button>
            )}
            <button type="button" className="secundario" disabled={enviando} onClick={() => setNota(null)}>
              Cancelar
            </button>
          </div>
        </form>
      )}
    </li>
  )
}

export default CarritoLateral
