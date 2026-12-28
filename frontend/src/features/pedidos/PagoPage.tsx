import { useState } from 'react'
import { Link, Navigate, useNavigate, useParams } from 'react-router'
import { ErrorApi } from '../../api/http.ts'
import { useCliente } from '../../compartido/clienteContext.ts'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { enPesos } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import CancelarPedido from './CancelarPedido.tsx'
import DetallePedido from './DetallePedido.tsx'
import { consultarPedido, pagarPedido, type PedidoResponse } from './pedidosApi.ts'
import '../carrito/carrito.css'
import './pedidos.css'

function PagoPage() {
  const { id = '' } = useParams()
  const { datos: pedido, error, recargar } = useDatos((signal) => consultarPedido(id, signal))
  const [aviso, setAviso] = useState<string | null>(null)

  if (pedido && pedido.estado !== 'CREADO') {
    return <Navigate to={`/cliente/pedidos/${pedido.id}`} replace />
  }
  return (
    <main className="pagina resumen-pagina">
      <h1>Pagar el pedido</h1>
      {aviso && <p className="acceso-aviso" role="alert">{aviso}</p>}
      {error && (
        <>
          <p className="acceso-error" role="alert">{error}</p>
          <button type="button" className="secundario" onClick={recargar}>Reintentar</button>
        </>
      )}
      {!error && !pedido && <p role="status">Cargando…</p>}
      {!error && pedido && (
        <div className="pago-columnas">
          <DetallePedido pedido={pedido} />
          <div>
            <FormularioPago pedido={pedido} />
            <CancelarPedido pedido={pedido} onCambio={(nuevoAviso) => {
              setAviso(nuevoAviso)
              recargar()
            }} />
          </div>
        </div>
      )}
    </main>
  )
}

function FormularioPago({ pedido }: { pedido: PedidoResponse }) {
  const { errores, mensaje, enviando, enviar } = useEnvio()
  const navegar = useNavigate()
  const [numero, setNumero] = useState('')
  const [titular, setTitular] = useState('')
  const [vencimiento, setVencimiento] = useState('')
  const [codigo, setCodigo] = useState('')
  const { elegirDireccion } = useCliente()
  const resumen = '/cliente/resumen'

  /** El resumen se muestra con la dirección de este pedido. */
  function elegirLaDelPedido() {
    if (pedido.direccionId !== null) {
      elegirDireccion(pedido.direccionId)
    }
  }

  async function pagar() {
    try {
      await pagarPedido(pedido.id, { total: pedido.total, numero, titular, vencimiento, codigo })
    } catch (causa) {
      // Algo cambió: el cliente tiene que ver el resumen nuevo antes de pagar
      if (causa instanceof ErrorApi && causa.estado === 409) {
        elegirLaDelPedido()
        await navegar(resumen, { replace: true, state: { aviso: causa.message } })
        return ''
      }
      throw causa
    }
    await navegar(`/cliente/pedidos/${pedido.id}`, { replace: true })
    return ''
  }

  return (
    <section className="resumen-tarjeta pago-formulario">
      <h2>Tarjeta</h2>
      <form noValidate onSubmit={(evento) => enviar(evento, pagar)}>
        {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
        <CampoTexto etiqueta="Número de la tarjeta" tipo="text" autoComplete="off" valor={numero}
          error={errores.numero} onCambio={setNumero} />
        <CampoTexto etiqueta="Nombre del titular" tipo="text" autoComplete="off" valor={titular}
          error={errores.titular} onCambio={setTitular} />
        <CampoTexto etiqueta="Vencimiento (MM/AA)" tipo="text" autoComplete="off" valor={vencimiento}
          error={errores.vencimiento} onCambio={setVencimiento} />
        <CampoTexto etiqueta="Código de seguridad" tipo="password" autoComplete="off" valor={codigo}
          error={errores.codigo} onCambio={setCodigo} />
        <button type="submit" disabled={enviando}>
          {enviando ? 'Procesando el pago…' : `Pagar ${enPesos(pedido.total)}`}
        </button>
        <Link to={resumen} onClick={elegirLaDelPedido}>Volver al resumen</Link>
      </form>
      <div className="pago-pruebas">
        <p><strong>El pago es simulado. No uses una tarjeta real.</strong></p>
        <ul>
          <li>4000 0000 0000 0002: la rechaza el banco.</li>
          <li>4000 0000 0000 9995: no tiene fondos.</li>
          <li>4000 0000 0000 0408: la pasarela no responde.</li>
          <li>Cualquier otro número de 16 dígitos se aprueba.</li>
        </ul>
      </div>
    </section>
  )
}

export default PagoPage
