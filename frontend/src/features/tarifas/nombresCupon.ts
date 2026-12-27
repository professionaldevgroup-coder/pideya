import type { EstadoCupon, TipoCupon } from './cuponesApi.ts'

export const NOMBRE_TIPO: Record<TipoCupon, string> = {
  PORCENTAJE: 'Porcentaje',
  VALOR_FIJO: 'Valor fijo',
  ENVIO_GRATIS: 'Envío gratis',
}

export const NOMBRE_ESTADO: Record<EstadoCupon, string> = {
  INACTIVO: 'Inactivo',
  VENCIDO: 'Vencido',
  AGOTADO: 'Agotado',
  PROGRAMADO: 'Programado',
  VIGENTE: 'Vigente',
}
