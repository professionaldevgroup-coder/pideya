import { leerLista, numero, objeto, opcion, opcional } from '../../api/lectura.ts'
import { leerPunto, type Punto } from '../restaurantes/restaurantesApi.ts'

export interface InicioSeguimientoResponse {
  restaurante: Punto
  destino: Punto
  /** Nula si el servicio de mapas no la entregó. */
  ruta: Punto[] | null
}

const ESTADOS_SEGUIMIENTO = ['EN_CAMINO', 'ENTREGADO'] as const

export interface PosicionResponse {
  estado: (typeof ESTADOS_SEGUIMIENTO)[number]
  punto: Punto | null
  /** Índice del último punto de la ruta por el que pasó la moto. */
  tramo: number | null
  segundosRestantes: number
}

interface Receptor {
  alIniciar: (inicio: InicioSeguimientoResponse) => void
  alMover: (posicion: PosicionResponse) => void
  alFallar: () => void
}

/** Abre la conexión y devuelve la función que la cierra. */
export function abrirSeguimiento(pedidoId: number, { alIniciar, alMover, alFallar }: Receptor): () => void {
  const conexion = new EventSource(`/api/cliente/pedidos/${pedidoId}/seguimientos`)
  conexion.addEventListener('inicio', (evento) => alIniciar(leerInicio(JSON.parse(evento.data))))
  conexion.addEventListener('posicion', (evento) => alMover(leerPosicion(JSON.parse(evento.data))))
  conexion.addEventListener('error', alFallar)
  return () => conexion.close()
}

function leerInicio(datos: unknown): InicioSeguimientoResponse {
  const i = objeto(datos)
  return {
    restaurante: leerPunto(i.restaurante),
    destino: leerPunto(i.destino),
    ruta: opcional(i.ruta, (ruta) => leerLista(ruta, leerPunto)),
  }
}

function leerPosicion(datos: unknown): PosicionResponse {
  const p = objeto(datos)
  return {
    estado: opcion(p.estado, ESTADOS_SEGUIMIENTO),
    punto: opcional(p.punto, leerPunto),
    tramo: opcional(p.tramo, numero),
    segundosRestantes: numero(p.segundosRestantes),
  }
}
