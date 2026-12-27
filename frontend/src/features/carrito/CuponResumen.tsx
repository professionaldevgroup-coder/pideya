import { useState } from 'react'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { aplicarCupon, quitarCupon, type CuponAplicado } from './resumenApi.ts'

/** Aplicar, reemplazar o quitar el cupón. Un pedido admite uno solo. */
function CuponResumen({ cupon, onCambio }: { cupon: CuponAplicado | null; onCambio: () => void }) {
  const { errores, mensaje, enviando, ejecutar, enviar } = useEnvio()
  const [codigo, setCodigo] = useState('')

  async function aplicar() {
    await aplicarCupon(codigo)
    setCodigo('')
    onCambio()
    return ''
  }

  async function quitar() {
    await quitarCupon()
    onCambio()
    return ''
  }

  return (
    <section className="resumen-cupon">
      <h2>Cupón</h2>
      {cupon && (
        <div className="carrito-controles">
          <p>Cupón <strong>{cupon.codigo}</strong></p>
          <button type="button" className="secundario" disabled={enviando} onClick={() => void ejecutar(quitar)}>
            Quitar cupón
          </button>
        </div>
      )}
      {cupon?.motivoRechazo && (
        <p className="acceso-aviso">No se aplicó el descuento. {cupon.motivoRechazo}.</p>
      )}
      {cupon && cupon.descuento === null && (
        <p className="acceso-aviso">Este cupón descontará el envío cuando haya cobertura.</p>
      )}
      <form noValidate onSubmit={(evento) => enviar(evento, aplicar)}>
        {mensaje && !errores.codigo && <p className="acceso-error" role="alert">{mensaje}</p>}
        <CampoTexto etiqueta={cupon ? 'Cambiar por otro cupón' : 'Código del cupón'} tipo="text" autoComplete="off"
          valor={codigo} error={errores.codigo} onCambio={setCodigo} />
        <button type="submit" className="secundario" disabled={enviando}>Aplicar cupón</button>
      </form>
    </section>
  )
}

export default CuponResumen
