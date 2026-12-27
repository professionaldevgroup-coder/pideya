import { useState } from 'react'
import { useEnvio } from '../acceso/useEnvio.ts'
import { enPesos } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import { cambiarEstadoCupon, listarCupones, type CuponResponse } from './cuponesApi.ts'
import './cupones.css'
import FormularioCupon from './FormularioCupon.tsx'
import { NOMBRE_ESTADO, NOMBRE_TIPO } from './nombresCupon.ts'

const FECHA_HORA = new Intl.DateTimeFormat('es-CO', { dateStyle: 'medium', timeStyle: 'short' })

/** La API entrega la hora de Bogotá sin zona: se muestra tal cual, sin convertirla. */
function enFecha(fechaHora: string): string {
  return FECHA_HORA.format(new Date(fechaHora))
}

function descuento(cupon: CuponResponse): string {
  if (cupon.valor === null) {
    return NOMBRE_TIPO[cupon.tipo]
  }
  return cupon.tipo === 'PORCENTAJE' ? `${cupon.valor} % de descuento` : `${enPesos(cupon.valor)} de descuento`
}

function CuponesPage() {
  const { datos: cupones, error, recargar } = useDatos(listarCupones)
  const [editado, setEditado] = useState<CuponResponse | 'nuevo' | null>(null)

  return (
    <main className="pagina cupones">
      <h1>Cupones</h1>
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
        </>
      )}
      {!error && !cupones && <p role="status">Cargando…</p>}
      {cupones && editado && (
        <FormularioCupon
          cupon={editado === 'nuevo' ? null : editado}
          onGuardado={() => {
            setEditado(null)
            recargar()
          }}
          onCancelar={() => setEditado(null)}
        />
      )}
      {cupones && !editado && (
        <>
          <button type="button" onClick={() => setEditado('nuevo')}>Crear cupón</button>
          {cupones.length === 0 && <p>Aún no hay cupones. Crea el primero.</p>}
          <ul className="restaurantes-lista">
            {cupones.map((cupon) => (
              <Fila key={cupon.id} cupon={cupon} onEditar={() => setEditado(cupon)} onCambio={recargar} />
            ))}
          </ul>
        </>
      )}
    </main>
  )
}

interface FilaProps {
  cupon: CuponResponse
  onEditar: () => void
  onCambio: () => void
}

function Fila({ cupon, onEditar, onCambio }: FilaProps) {
  const { mensaje, enviando, ejecutar } = useEnvio()

  function alternar() {
    return ejecutar(async () => {
      await cambiarEstadoCupon(cupon.id, !cupon.activo)
      onCambio()
      return ''
    })
  }

  return (
    <li>
      <h2>{cupon.codigo}</h2>
      <p><strong>{NOMBRE_ESTADO[cupon.estado]}</strong> · {descuento(cupon)}</p>
      <p>{cupon.compraMinima > 0 ? `Compra mínima ${enPesos(cupon.compraMinima)}` : 'Sin compra mínima'}</p>
      <p>Desde {enFecha(cupon.inicio)} hasta {enFecha(cupon.fin)}</p>
      <p>{cupon.usos} de {cupon.limiteUsos} usos</p>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <div className="restaurantes-acciones">
        <button type="button" className="secundario" aria-label={`Editar ${cupon.codigo}`} onClick={onEditar}>
          Editar
        </button>
        <button type="button" className="secundario" disabled={enviando} onClick={alternar}
          aria-label={`${cupon.activo ? 'Desactivar' : 'Activar'} ${cupon.codigo}`}>
          {cupon.activo ? 'Desactivar' : 'Activar'}
        </button>
      </div>
    </li>
  )
}

export default CuponesPage
