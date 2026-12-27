import type { CarritoResponse } from './carritoApi.ts'

export function unidades(carrito: CarritoResponse | null): number {
  return carrito?.lineas.reduce((total, linea) => total + linea.cantidad, 0) ?? 0
}
