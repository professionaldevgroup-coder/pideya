import { useState } from 'react'
import { useEnvio } from '../acceso/useEnvio.ts'
import { DIAS, guardarHorario, type DiaHorario, type DiaSemana } from './restaurantesApi.ts'

const NOMBRE_DIA: Record<DiaSemana, string> = {
  LUNES: 'Lunes',
  MARTES: 'Martes',
  MIERCOLES: 'Miércoles',
  JUEVES: 'Jueves',
  VIERNES: 'Viernes',
  SABADO: 'Sábado',
  DOMINGO: 'Domingo',
}

interface FilaDia {
  dia: DiaSemana
  abre: boolean
  apertura: string
  cierre: string
}

function FormularioHorario({ horario, onGuardado }: { horario: DiaHorario[]; onGuardado: () => void }) {
  const { errores, mensaje, exito, enviando, enviar } = useEnvio()
  const [filas, setFilas] = useState<FilaDia[]>(() =>
    DIAS.map((dia) => {
      const franja = horario.find((f) => f.dia === dia)
      return { dia, abre: franja !== undefined, apertura: franja?.apertura ?? '', cierre: franja?.cierre ?? '' }
    }),
  )

  function cambiar(dia: DiaSemana, cambios: Partial<FilaDia>) {
    setFilas(filas.map((fila) => (fila.dia === dia ? { ...fila, ...cambios } : fila)))
  }

  async function guardar() {
    await guardarHorario(
      filas.filter((f) => f.abre).map(({ dia, apertura, cierre }) => ({ dia, apertura, cierre })),
    )
    onGuardado()
    return 'El horario fue guardado.'
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      <h2>Horario</h2>
      {exito && <p className="acceso-aviso" role="status">{exito}</p>}
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      {filas.map((fila) => (
        <fieldset key={fila.dia} className="restaurantes-dia">
          <legend>{NOMBRE_DIA[fila.dia]}</legend>
          <label>
            <input type="checkbox" checked={fila.abre}
              onChange={(evento) => cambiar(fila.dia, { abre: evento.target.checked })} />
            Abre
          </label>
          {fila.abre ? (
            <>
              <label>
                Desde
                <input type="time" value={fila.apertura}
                  onChange={(evento) => cambiar(fila.dia, { apertura: evento.target.value })} />
              </label>
              <label>
                Hasta
                <input type="time" value={fila.cierre}
                  onChange={(evento) => cambiar(fila.dia, { cierre: evento.target.value })} />
              </label>
              {fila.apertura && fila.cierre && fila.cierre < fila.apertura && <span>Cierra al día siguiente</span>}
            </>
          ) : (
            <span>Cerrado</span>
          )}
          {errores[fila.dia] && <p className="acceso-error">{errores[fila.dia]}</p>}
        </fieldset>
      ))}
      <button type="submit" disabled={enviando}>Guardar horario</button>
    </form>
  )
}

export default FormularioHorario
