import { useState } from 'react'
import { useSearchParams } from 'react-router'
import { useCliente } from '../../compartido/clienteContext.ts'
import { useEnvio } from '../acceso/useEnvio.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import { eliminarDireccion, listarDirecciones, marcarPrincipal, type DireccionResponse } from './direccionesApi.ts'
import FormularioDireccion from './FormularioDireccion.tsx'

function DireccionesPage() {
  const { datos: direcciones, error, recargar } = useDatos(listarDirecciones)
  const [parametros] = useSearchParams()
  const cabecera = useCliente().direcciones

  function actualizar() {
    recargar()
    cabecera.recargar()
  }
  const [editada, setEditada] = useState<DireccionResponse | 'nueva' | null>(parametros.has('nueva') ? 'nueva' : null)

  return (
    <>
      <main className="pagina">
        <h1>Mis direcciones</h1>
        {error && <p className="acceso-error" role="alert">{error}</p>}
        {!error && !direcciones && <p role="status">Cargando…</p>}
        {direcciones && editada && (
          <FormularioDireccion
            guardada={editada === 'nueva' ? null : editada}
            onGuardado={() => {
              setEditada(null)
              actualizar()
            }}
            onCancelar={() => setEditada(null)}
          />
        )}
        {direcciones && !editada && (
          <>
            <button type="button" onClick={() => setEditada('nueva')}>Agregar dirección</button>
            {direcciones.length === 0 && <p>Aún no tienes direcciones. Agrega la primera.</p>}
            <ul className="restaurantes-lista">
              {direcciones.map((direccion) => (
                <Fila key={direccion.id} direccion={direccion}
                  onEditar={() => setEditada(direccion)} onCambio={actualizar} />
              ))}
            </ul>
          </>
        )}
      </main>
    </>
  )
}

interface FilaProps {
  direccion: DireccionResponse
  onEditar: () => void
  onCambio: () => void
}

function Fila({ direccion, onEditar, onCambio }: FilaProps) {
  const { mensaje, enviando, ejecutar } = useEnvio()

  function accion(llamada: () => Promise<void>) {
    void ejecutar(async () => {
      await llamada()
      onCambio()
      return ''
    })
  }

  return (
    <li>
      <h2>{direccion.nombre}</h2>
      {direccion.principal && <p><strong>Principal</strong></p>}
      <p>{direccion.direccion}</p>
      {direccion.indicaciones && <p>{direccion.indicaciones}</p>}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <div className="restaurantes-acciones">
        {!direccion.principal && (
          <button type="button" className="secundario" disabled={enviando} onClick={() => accion(() => marcarPrincipal(direccion.id))}>
            Usar como principal
          </button>
        )}
        <button type="button" className="secundario" onClick={onEditar}>Editar</button>
        <button type="button" className="secundario" disabled={enviando} onClick={() => {
          if (window.confirm(`¿Eliminar "${direccion.nombre}"?`)) {
            accion(() => eliminarDireccion(direccion.id))
          }
        }}>
          Eliminar
        </button>
      </div>
    </li>
  )
}

export default DireccionesPage
