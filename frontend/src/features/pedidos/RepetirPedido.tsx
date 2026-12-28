import { useRef } from 'react'
import { useNavigate } from 'react-router'
import { ErrorApi } from '../../api/http.ts'
import { useCliente } from '../../compartido/clienteContext.ts'
import { useEnvio } from '../acceso/useEnvio.ts'
import BotonPrimeraDireccion from '../restaurantes/BotonPrimeraDireccion.tsx'
import { repetirPedido } from './historialApi.ts'

function RepetirPedido({ pedidoId }: { pedidoId: number }) {
  const { direcciones: { datos: direcciones, error, recargar }, direccion, elegirDireccion, carrito } = useCliente()
  const { mensaje, enviando, ejecutar } = useEnvio()
  const navegar = useNavigate()
  // El botón se deshabilita al redibujar: esto frena un segundo clic que llegue antes
  const enCurso = useRef(false)

  async function alPulsar(direccionId: number) {
    if (enCurso.current) {
      return
    }
    enCurso.current = true
    await ejecutar(() => repetir(direccionId))
    enCurso.current = false
  }

  async function repetir(direccionId: number) {
    let resultado
    try {
      resultado = await repetirPedido(pedidoId, direccionId, false)
    } catch (causa) {
      if (!(causa instanceof ErrorApi && causa.errores.reemplazar)) {
        throw causa
      }
      if (!window.confirm(`${causa.message} ¿Reemplazar el carrito?`)) {
        return ''
      }
      resultado = await repetirPedido(pedidoId, direccionId, true)
    }
    await carrito.recargar()
    await navegar('/cliente/carrito', { state: { repeticion: resultado } })
    return ''
  }

  return (
    <section className="resumen-tarjeta">
      <h2>Repetir pedido</h2>
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
        </>
      )}
      {!error && !direcciones && <p role="status">Cargando…</p>}
      {direcciones && !direccion && (
        <>
          <p>Registra una dirección para repetir este pedido.</p>
          <BotonPrimeraDireccion />
        </>
      )}
      {direcciones && direccion && (
        <>
          <label className="resumen-direccion">
            Entregar en
            <select value={direccion.id} disabled={enviando}
              onChange={(e) => elegirDireccion(Number(e.target.value))}>
              {direcciones.map((d) => <option key={d.id} value={d.id}>{d.nombre}: {d.direccion}</option>)}
            </select>
          </label>
          <p className="carrito-suave">Se usan los precios actuales y no se aplica el cupón anterior.</p>
          {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
          <button type="button" disabled={enviando} onClick={() => void alPulsar(direccion.id)}>
            Repetir pedido
          </button>
        </>
      )}
    </section>
  )
}

export default RepetirPedido
