import { useState } from 'react'
import CampoTexto from '../acceso/CampoTexto.tsx'
import Encabezado from '../acceso/Encabezado.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { aNumero } from '../restaurantes/formatos.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import { consultarTarifas, guardarTarifas, type Tarifas } from './tarifasApi.ts'

function TarifasPage() {
  const { datos: tarifas, error } = useDatos(consultarTarifas)

  return (
    <>
      <Encabezado />
      <main className="acceso">
        <h1>Tarifas de envío</h1>
        {error && <p className="acceso-error" role="alert">{error}</p>}
        {!error && !tarifas && <p role="status">Cargando…</p>}
        {tarifas && <FormularioTarifas tarifas={tarifas} />}
      </main>
    </>
  )
}

function FormularioTarifas({ tarifas }: { tarifas: Tarifas }) {
  const { errores, mensaje, exito, enviando, enviar } = useEnvio()
  const [base, setBase] = useState(String(tarifas.tarifaBase))
  const [distancia, setDistancia] = useState(String(tarifas.distanciaBaseKm))
  const [adicional, setAdicional] = useState(String(tarifas.tarifaAdicional))
  const [cobertura, setCobertura] = useState(String(tarifas.coberturaMaximaKm))

  async function guardar() {
    await guardarTarifas({
      tarifaBase: aNumero(base),
      distanciaBaseKm: aNumero(distancia),
      tarifaAdicional: aNumero(adicional),
      coberturaMaximaKm: aNumero(cobertura),
    })
    return 'Las tarifas fueron guardadas.'
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      {exito && <p className="acceso-aviso" role="status">{exito}</p>}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <CampoTexto etiqueta="Tarifa base (pesos)" tipo="number" autoComplete="off"
        valor={base} error={errores.tarifaBase} onCambio={setBase} />
      <CampoTexto etiqueta="Distancia incluida en la tarifa base (km)" tipo="number" autoComplete="off"
        valor={distancia} error={errores.distanciaBaseKm} onCambio={setDistancia} />
      <CampoTexto etiqueta="Tarifa por cada km adicional o fracción (pesos)" tipo="number" autoComplete="off"
        valor={adicional} error={errores.tarifaAdicional} onCambio={setAdicional} />
      <CampoTexto etiqueta="Cobertura máxima (km)" tipo="number" autoComplete="off"
        valor={cobertura} error={errores.coberturaMaximaKm} onCambio={setCobertura} />
      <button type="submit" disabled={enviando}>Guardar tarifas</button>
    </form>
  )
}

export default TarifasPage
