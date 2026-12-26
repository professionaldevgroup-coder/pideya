import arepas from '../../assets/icons/categoria-arepas.png'
import bebidas from '../../assets/icons/categoria-bebidas.png'
import comidaTipica from '../../assets/icons/categoria-comida-tipica.png'
import hamburguesas from '../../assets/icons/categoria-hamburguesas.png'
import pizza from '../../assets/icons/categoria-pizza.png'
import pollo from '../../assets/icons/categoria-pollo.png'
import postres from '../../assets/icons/categoria-postres.png'
import saludable from '../../assets/icons/categoria-saludable.png'
import sushi from '../../assets/icons/categoria-sushi.png'
import type { TipoComida } from './restaurantesApi.ts'

export const TIPO_COMIDA: Record<TipoComida, { nombre: string; icono: string }> = {
  HAMBURGUESAS: { nombre: 'Hamburguesas', icono: hamburguesas },
  PIZZA: { nombre: 'Pizza', icono: pizza },
  POLLO: { nombre: 'Pollo', icono: pollo },
  COMIDA_TIPICA: { nombre: 'Comida típica', icono: comidaTipica },
  AREPAS: { nombre: 'Arepas', icono: arepas },
  SUSHI: { nombre: 'Sushi', icono: sushi },
  SALUDABLE: { nombre: 'Saludable', icono: saludable },
  POSTRES: { nombre: 'Postres', icono: postres },
  BEBIDAS: { nombre: 'Bebidas', icono: bebidas },
}
