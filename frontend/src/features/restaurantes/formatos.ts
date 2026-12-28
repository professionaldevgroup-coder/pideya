const PESOS = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })

export function enPesos(valor: number): string {
  return PESOS.format(valor)
}

/** Un campo vacío se envía como nulo para que la API indique el motivo. */
export function aNumero(valor: string): number | null {
  return valor.trim() === '' ? null : Number(valor)
}

const KM = new Intl.NumberFormat('es-CO', { style: 'unit', unit: 'kilometer', maximumFractionDigits: 3 })

export function enKilometros(valor: number): string {
  return KM.format(valor)
}

const FECHA_HORA = new Intl.DateTimeFormat('es-CO', { dateStyle: 'medium', timeStyle: 'short' })

/** La API ya entrega la hora de Bogotá, sin zona. */
export function enFecha(fechaHora: string): string {
  return FECHA_HORA.format(new Date(fechaHora))
}

const DIA = new Intl.DateTimeFormat('es-CO', { dateStyle: 'medium' })

/** Un día sin hora. Sin la medianoche local, el navegador lo tomaría en UTC y mostraría el anterior. */
export function enDia(fecha: string): string {
  return DIA.format(new Date(`${fecha}T00:00`))
}
