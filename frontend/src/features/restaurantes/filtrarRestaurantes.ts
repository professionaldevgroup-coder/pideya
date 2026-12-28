import type { CatalogoResponse } from './catalogoApi.ts'
import type { TipoComida } from './restaurantesApi.ts'
import { TIPO_COMIDA } from './tiposComida.ts'

/** El texto se busca en el nombre y en el tipo de comida, sin distinguir mayúsculas ni tildes. */
export function filtrarRestaurantes(
  restaurantes: CatalogoResponse[],
  busqueda: string,
  tipo: TipoComida | null,
  soloAbiertos: boolean,
  minimo: number,
): CatalogoResponse[] {
  const buscado = normalizar(busqueda)
  return restaurantes.filter(
    (restaurante) =>
      (tipo === null || restaurante.tipoComida === tipo) &&
      (!soloAbiertos || restaurante.abierto) &&
      // Cero es sin filtro. Con filtro, los que no tienen calificaciones no aparecen
      (minimo === 0 || (restaurante.resumen.promedio !== null && restaurante.resumen.promedio >= minimo)) &&
      [restaurante.nombre, TIPO_COMIDA[restaurante.tipoComida].nombre].some((campo) =>
        normalizar(campo).includes(buscado),
      ),
  )
}

function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase().trim().replace(/\s+/g, ' ')
}
