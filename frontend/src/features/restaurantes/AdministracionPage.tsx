import { useState } from 'react'
import Encabezado from '../acceso/Encabezado.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import FormularioRestaurante from './FormularioRestaurante.tsx'
import { cambiarEstado, listarRestaurantes, type RestauranteResponse } from './restaurantesApi.ts'
import { TIPO_COMIDA } from './tiposComida.ts'
import { useDatos } from './useDatos.ts'

function AdministracionPage() {
  const { datos: restaurantes, error, recargar } = useDatos(listarRestaurantes)
  const [editado, setEditado] = useState<RestauranteResponse | 'nuevo' | null>(null)

  function cerrar() {
    setEditado(null)
  }

  return (
    <>
      <Encabezado />
      <main className="acceso restaurantes">
        <h1>Restaurantes</h1>
        {error && <p className="acceso-error" role="alert">{error}</p>}
        {!error && !restaurantes && <p role="status">Cargando…</p>}
        {restaurantes && editado && (
          <FormularioRestaurante
            key={editado === 'nuevo' ? 'nuevo' : editado.id}
            restaurante={editado === 'nuevo' ? null : editado}
            onGuardado={() => {
              cerrar()
              recargar()
            }}
            onCancelar={cerrar}
          />
        )}
        {restaurantes && !editado && (
          <>
            <button type="button" onClick={() => setEditado('nuevo')}>Registrar restaurante</button>
            {restaurantes.length === 0 && <p>Aún no hay restaurantes. Registra el primero.</p>}
            <ul className="restaurantes-lista">
              {restaurantes.map((restaurante) => (
                <Fila key={restaurante.id} restaurante={restaurante}
                  onEditar={() => setEditado(restaurante)} onCambio={recargar} />
              ))}
            </ul>
          </>
        )}
      </main>
    </>
  )
}

interface FilaProps {
  restaurante: RestauranteResponse
  onEditar: () => void
  onCambio: () => void
}

function Fila({ restaurante, onEditar, onCambio }: FilaProps) {
  const { mensaje, enviando, ejecutar } = useEnvio()
  const activo = restaurante.estado === 'ACTIVO'
  const tipo = TIPO_COMIDA[restaurante.tipoComida]

  function alternar() {
    return ejecutar(async () => {
      await cambiarEstado(restaurante.id, activo ? 'SUSPENDIDO' : 'ACTIVO')
      onCambio()
      return ''
    })
  }

  return (
    <li>
      <div className="restaurantes-titulo">
        <img src={tipo.icono} alt="" width={48} height={48} />
        <h2>{restaurante.nombre}</h2>
      </div>
      <p>{tipo.nombre} · {restaurante.direccion}</p>
      <p>{restaurante.correo} · <strong>{activo ? 'Activo' : 'Suspendido'}</strong></p>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <div className="restaurantes-acciones">
        <button type="button" onClick={onEditar}>Editar</button>
        <button type="button" disabled={enviando} onClick={alternar}>{activo ? 'Suspender' : 'Activar'}</button>
      </div>
    </li>
  )
}

export default AdministracionPage
