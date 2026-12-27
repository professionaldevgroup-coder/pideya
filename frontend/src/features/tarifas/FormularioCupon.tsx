import { useId, useState } from 'react'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { aNumero } from '../restaurantes/formatos.ts'
import { guardarCupon, TIPOS_CUPON, type CuponResponse, type TipoCupon } from './cuponesApi.ts'
import { NOMBRE_TIPO } from './nombresCupon.ts'

interface FormularioCuponProps {
  /** Nulo al crear. */
  cupon: CuponResponse | null
  onGuardado: () => void
  onCancelar: () => void
}

function FormularioCupon({ cupon, onGuardado, onCancelar }: FormularioCuponProps) {
  const { errores, mensaje, enviando, enviar } = useEnvio()
  const idTipo = useId()
  const [codigo, setCodigo] = useState(cupon?.codigo ?? '')
  const [tipo, setTipo] = useState<TipoCupon>(cupon?.tipo ?? 'PORCENTAJE')
  const [valor, setValor] = useState(cupon ? String(cupon.valor ?? '') : '')
  const [compraMinima, setCompraMinima] = useState(String(cupon?.compraMinima ?? 0))
  const [inicio, setInicio] = useState(cupon?.inicio ?? '')
  const [fin, setFin] = useState(cupon?.fin ?? '')
  const [limiteUsos, setLimiteUsos] = useState(cupon ? String(cupon.limiteUsos) : '')

  async function guardar() {
    await guardarCupon(cupon?.id ?? null, {
      codigo,
      tipo,
      valor: tipo === 'ENVIO_GRATIS' ? null : aNumero(valor),
      compraMinima: aNumero(compraMinima),
      inicio: inicio || null,
      fin: fin || null,
      limiteUsos: aNumero(limiteUsos),
    })
    onGuardado()
    return ''
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      <h2>{cupon ? `Editar ${cupon.codigo}` : 'Crear cupón'}</h2>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <CampoTexto etiqueta="Código" tipo="text" autoComplete="off"
        valor={codigo} error={errores.codigo} onCambio={setCodigo} />
      <div className="acceso-campo">
        <label htmlFor={idTipo}>Tipo</label>
        <select id={idTipo} value={tipo} aria-invalid={errores.tipo !== undefined}
          onChange={(e) => setTipo(TIPOS_CUPON.find((t) => t === e.target.value) ?? tipo)}>
          {TIPOS_CUPON.map((t) => <option key={t} value={t}>{NOMBRE_TIPO[t]}</option>)}
        </select>
        {errores.tipo && <p className="acceso-error">{errores.tipo}</p>}
      </div>
      {tipo !== 'ENVIO_GRATIS' && (
        <CampoTexto etiqueta={tipo === 'PORCENTAJE' ? 'Porcentaje de descuento' : 'Valor del descuento (pesos)'}
          tipo="number" autoComplete="off" valor={valor} error={errores.valor} onCambio={setValor} />
      )}
      <CampoTexto etiqueta="Compra mínima, sin envío (pesos)" tipo="number" autoComplete="off"
        valor={compraMinima} error={errores.compraMinima} onCambio={setCompraMinima} />
      <CampoTexto etiqueta="Desde (hora de Bogotá)" tipo="datetime-local" autoComplete="off"
        valor={inicio} error={errores.inicio} onCambio={setInicio} />
      <CampoTexto etiqueta="Hasta (hora de Bogotá)" tipo="datetime-local" autoComplete="off"
        valor={fin} error={errores.fin} onCambio={setFin} />
      <CampoTexto etiqueta="Cantidad de usos" tipo="number" autoComplete="off"
        valor={limiteUsos} error={errores.limiteUsos} onCambio={setLimiteUsos} />
      <button type="submit" disabled={enviando}>Guardar cupón</button>
      <button type="button" className="secundario" disabled={enviando} onClick={onCancelar}>Cancelar</button>
    </form>
  )
}

export default FormularioCupon
