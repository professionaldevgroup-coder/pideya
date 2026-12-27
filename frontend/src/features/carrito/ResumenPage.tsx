import { Link, useLocation, useNavigate, useSearchParams } from 'react-router'
import { ErrorApi, esObjeto } from '../../api/http.ts'
import { useCliente } from '../../compartido/clienteContext.ts'
import { useEnvio } from '../acceso/useEnvio.ts'
import type { DireccionResponse } from '../direcciones/direccionesApi.ts'
import { continuarAlPago } from '../pedidos/pedidosApi.ts'
import BotonPrimeraDireccion from '../restaurantes/BotonPrimeraDireccion.tsx'
import { enKilometros, enPesos } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import CuponResumen from './CuponResumen.tsx'
import { consultarResumen, type ResumenResponse } from './resumenApi.ts'
import './carrito.css'

function ResumenPage() {
  const [parametros, setParametros] = useSearchParams()
  const aviso = leerAviso(useLocation().state)
  const { datos: direcciones, error, recargar } = useCliente().direcciones
  // La principal llega de primera
  const direccion = direcciones?.find((d) => String(d.id) === parametros.get('direccion')) ?? direcciones?.[0]

  return (
    <main className="pagina resumen-pagina">
      <h1>Resumen del pedido</h1>
      {aviso && <p className="acceso-aviso" role="alert">{aviso}</p>}
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
        </>
      )}
      {!error && !direcciones && <p role="status">Cargando…</p>}
      {direcciones && !direccion && (
        <>
          <p>Registra tu dirección para saber cuánto cuesta el envío y cuánto tarda tu pedido.</p>
          <BotonPrimeraDireccion />
        </>
      )}
      {direcciones && direccion && (
        <>
          <label className="resumen-direccion">
            Entregar en
            <select value={direccion.id}
              onChange={(e) => setParametros({ direccion: e.target.value }, { replace: true })}>
              {direcciones.map((d) => <option key={d.id} value={d.id}>{d.nombre}: {d.direccion}</option>)}
            </select>
          </label>
          <Resumen key={direccion.id} direccion={direccion} />
        </>
      )}
    </main>
  )
}

function Resumen({ direccion }: { direccion: DireccionResponse }) {
  const { datos: resumen, error, recargar } = useDatos((signal) => consultarResumen(direccion.id, signal))

  if (error) {
    return (
      <>
        <p className="acceso-error" role="alert">{error}</p>
        <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
      </>
    )
  }
  if (!resumen) {
    return <p role="status">Calculando tu pedido…</p>
  }
  if (resumen.carrito.lineas.length === 0) {
    return (
      <>
        <p>Tu carrito está vacío.</p>
        <Link to={`/cliente?direccion=${direccion.id}`}>Ver restaurantes</Link>
      </>
    )
  }
  const { carrito, impedimentos } = resumen
  const enlaceCarrito = `/cliente/carrito?direccion=${direccion.id}`

  return (
    <>
      <AvisoCobertura resumen={resumen} onReintentar={recargar} />
      {impedimentos.length > 0 && (
        <div className="resumen-impedimentos">
          <p><strong>Antes de pedir, revisa esto:</strong></p>
          <ul>{impedimentos.map((impedimento) => <li key={impedimento}>{impedimento}.</li>)}</ul>
          <Link to={enlaceCarrito}>Corregir en el carrito</Link>
        </div>
      )}
      <div className="carrito-columnas">
        <section className="resumen-tarjeta">
          <h2>{carrito.restauranteNombre}</h2>
          <ul className="resumen-lineas">
            {carrito.lineas.map((linea) => (
              <li key={linea.id}>
                <p className="carrito-linea-titulo">
                  <span>{linea.cantidad} × {linea.nombre}</span>
                  <strong>{linea.estado === 'DISPONIBLE' ? enPesos(linea.valor) : 'No disponible'}</strong>
                </p>
                {linea.nota && <p className="carrito-suave">Nota: {linea.nota}</p>}
              </li>
            ))}
          </ul>
          <Link to={enlaceCarrito}>Editar carrito</Link>
        </section>
        <div className="carrito-resumen">
          <Costos resumen={resumen} />
          <CuponResumen cupon={resumen.cupon} onCambio={recargar} />
          {resumen.total !== null && impedimentos.length === 0 && (
            <BotonPago direccionId={direccion.id} total={resumen.total} onCambio={recargar} />
          )}
        </div>
      </div>
    </>
  )
}

function BotonPago({ direccionId, total, onCambio }: { direccionId: number; total: number; onCambio: () => void }) {
  const { mensaje, enviando, ejecutar } = useEnvio()
  const navegar = useNavigate()

  async function continuar() {
    try {
      const pedido = await continuarAlPago(direccionId, total)
      await navegar(`/cliente/pedidos/${pedido.id}/pago`)
      return ''
    } catch (causa) {
      if (causa instanceof ErrorApi && causa.estado === 409) {
        onCambio()
      }
      throw causa
    }
  }

  return (
    <>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <button type="button" disabled={enviando} onClick={() => void ejecutar(continuar)}>Continuar al pago</button>
    </>
  )
}

/** El motivo por el que la pantalla de pago devolvió al cliente. */
function leerAviso(estado: unknown): string | null {
  return esObjeto(estado) && typeof estado.aviso === 'string' ? estado.aviso : null
}

function Costos({ resumen }: { resumen: ResumenResponse }) {
  const { carrito, distanciaKm, costoEnvio, descuento, total, minutosEstimados } = resumen
  return (
    <>
      <p className="carrito-linea-titulo"><span>Subtotal</span><span>{enPesos(carrito.subtotal)}</span></p>
      {carrito.faltante > 0 && carrito.pedidoMinimo !== null && (
        <p className="carrito-suave">
          El pedido mínimo es {enPesos(carrito.pedidoMinimo)}: te faltan {enPesos(carrito.faltante)}.
        </p>
      )}
      {costoEnvio !== null && distanciaKm !== null && (
        <p className="carrito-linea-titulo">
          <span>Envío ({enKilometros(distanciaKm)})</span><span>{enPesos(costoEnvio)}</span>
        </p>
      )}
      {descuento !== null && (
        <p className="carrito-linea-titulo">
          <span>Descuento</span><span>{descuento > 0 ? `- ${enPesos(descuento)}` : enPesos(0)}</span>
        </p>
      )}
      {total !== null && (
        <p className="carrito-subtotal"><span>Total</span><span>{enPesos(total)}</span></p>
      )}
      {minutosEstimados !== null && (
        <p className="carrito-cumple">Tiempo estimado: {minutosEstimados} minutos.</p>
      )}
    </>
  )
}

function AvisoCobertura({ resumen, onReintentar }: { resumen: ResumenResponse; onReintentar: () => void }) {
  switch (resumen.estadoCobertura) {
    case 'SIN_COBERTURA':
    case 'SIN_RUTA':
      return (
        <p className="acceso-aviso">
          {resumen.carrito.restauranteNombre} no entrega en esta dirección. Elige otra para ver el total.
        </p>
      )
    case 'SIN_VERIFICAR':
      return (
        <div className="acceso-aviso">
          <p>No pudimos verificar la cobertura, así que aún no podemos calcular el envío ni el total.</p>
          <button type="button" onClick={onReintentar}>Reintentar</button>
        </div>
      )
    case 'CON_COBERTURA':
    case null:
      return null
  }
}

export default ResumenPage
