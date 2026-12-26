import { esObjeto } from './http.ts'

/** Validan que la respuesta de la API tenga la forma esperada. */

function inesperada(): never {
  throw new Error('Respuesta inesperada de la API')
}

export function leerLista<T>(datos: unknown, leer: (elemento: unknown) => T): T[] {
  return Array.isArray(datos) ? datos.map(leer) : inesperada()
}

export function objeto(datos: unknown): Record<string, unknown> {
  return esObjeto(datos) ? datos : inesperada()
}

export function texto(valor: unknown): string {
  return typeof valor === 'string' ? valor : inesperada()
}

export function numero(valor: unknown): number {
  return typeof valor === 'number' ? valor : inesperada()
}

export function logico(valor: unknown): boolean {
  return typeof valor === 'boolean' ? valor : inesperada()
}

export function opcion<T extends string>(valor: unknown, opciones: readonly T[]): T {
  return opciones.find((o) => o === valor) ?? inesperada()
}

export function opcional<T>(valor: unknown, leer: (valor: unknown) => T): T | null {
  return valor === null ? null : leer(valor)
}
