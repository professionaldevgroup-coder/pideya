import aceptado from '../../assets/icons/estado-aceptado.png'
import cancelado from '../../assets/icons/estado-cancelado.png'
import creado from '../../assets/icons/estado-creado.png'
import enCamino from '../../assets/icons/estado-en-camino.png'
import enPreparacion from '../../assets/icons/estado-en-preparacion.png'
import entregado from '../../assets/icons/estado-entregado.png'
import pagado from '../../assets/icons/estado-pagado.png'
import type { EstadoPedido } from './pedidosApi.ts'

export const ESTADOS: Record<EstadoPedido, { nombre: string; icono: string }> = {
  CREADO: { nombre: 'Creado', icono: creado },
  PAGADO: { nombre: 'Pagado', icono: pagado },
  ACEPTADO: { nombre: 'Aceptado', icono: aceptado },
  EN_PREPARACION: { nombre: 'En preparación', icono: enPreparacion },
  EN_CAMINO: { nombre: 'En camino', icono: enCamino },
  ENTREGADO: { nombre: 'Entregado', icono: entregado },
  CANCELADO: { nombre: 'Cancelado', icono: cancelado },
}
